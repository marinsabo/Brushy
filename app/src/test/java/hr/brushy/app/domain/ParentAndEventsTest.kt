package hr.brushy.app.domain

import hr.brushy.app.domain.events.ActivityEvent
import hr.brushy.app.domain.events.ActivityEventBus
import hr.brushy.app.domain.events.ActivityObserver
import hr.brushy.app.domain.events.ParentAnalyticsObserver
import hr.brushy.app.domain.parent.CalendarDay
import hr.brushy.app.domain.parent.DayRing
import hr.brushy.app.domain.parent.ElapsedClock
import hr.brushy.app.domain.parent.GateResult
import hr.brushy.app.domain.parent.InMemoryPinAttemptStore
import hr.brushy.app.domain.parent.ParentAccessDeniedException
import hr.brushy.app.domain.parent.ParentCalendar
import hr.brushy.app.domain.parent.ParentSettings
import hr.brushy.app.domain.parent.ParentSettingsProxy
import hr.brushy.app.domain.streak.RepairKind
import hr.brushy.app.domain.streak.RepairResult
import hr.brushy.app.testing.FakeClock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth

class ParentAndEventsTest {
    private val clock = FakeClock.at(LocalDateTime.parse("2026-04-20T10:00"))

    private class RealSettings : ParentSettings {
        var duration = 2
        var sound = true
        var voice = true
        var pro = false
        override suspend fun setProBrushing(enabled: Boolean) { pro = enabled }
        var bedtime = true
        override suspend fun setHapticsEnabled(enabled: Boolean) = Unit
        override suspend fun setBrushingSound(enabled: Boolean) { sound = enabled }
        override suspend fun setBedtimeEnding(enabled: Boolean) { bedtime = enabled }
        var maintenance = false
        override suspend fun setMaintenanceMode(enabled: Boolean) { maintenance = enabled }
        override suspend fun setBrushingVoice(enabled: Boolean) { voice = enabled }
        var wiped = false
        override suspend fun setBrushingDuration(minutes: Int) { duration = minutes }
        override suspend fun setMorningReminder(time: LocalTime) = Unit
        override suspend fun setEveningReminder(time: LocalTime) = Unit
        override suspend fun setMorningReminderEnabled(enabled: Boolean) = Unit
        override suspend fun setEveningReminderEnabled(enabled: Boolean) = Unit
        override suspend fun setDentistDate(date: LocalDate?) = Unit
        override suspend fun setDentistReminderEnabled(enabled: Boolean) = Unit
        override suspend fun confirmDentistVisit(date: LocalDate) = hr.brushy.app.domain.parent.DentistConfirmation.CONFIRMED
        override suspend fun changePin(oldPin: String, newPin: String) = true
        override suspend fun approveMissedDay(date: LocalDate): RepairResult = RepairResult.NotAllowed(RepairResult.Reason.NO_BREAK)
        override suspend fun calendar(month: YearMonth): List<CalendarDay> = emptyList()
        override suspend fun deleteAllData() { wiped = true }
    }

    private val real = RealSettings()
    private val proxy = ParentSettingsProxy(real, { it == "1234" }, clock)

    @Test(expected = ParentAccessDeniedException::class)
    fun lockedProxyRefusesCalls() = runTest { proxy.setBrushingDuration(3) }

    @Test fun unlockDelegatesUntilSessionEnds() = runTest {
        assertEquals(GateResult.Granted, proxy.unlock("1234"))
        proxy.setBrushingDuration(3)
        proxy.setBrushingSound(false)
        proxy.setBrushingVoice(false)
        proxy.setProBrushing(true)
        assertTrue(real.pro)
        proxy.setBedtimeEnding(false)
        proxy.setMaintenanceMode(true)
        assertTrue(real.maintenance)
        assertFalse(real.sound)
        assertFalse(real.bedtime)
        assertFalse(real.voice)
        assertEquals(3, real.duration)
        proxy.endSession()
        assertFalse(proxy.isAuthorized)
        assertTrue(runCatching { proxy.setBrushingSound(true) }.exceptionOrNull() is ParentAccessDeniedException)
        assertTrue(runCatching { proxy.setBrushingVoice(true) }.exceptionOrNull() is ParentAccessDeniedException)
        assertTrue(runCatching { proxy.setProBrushing(false) }.exceptionOrNull() is ParentAccessDeniedException)
        assertTrue(runCatching { proxy.setBedtimeEnding(true) }.exceptionOrNull() is ParentAccessDeniedException)
        assertTrue(runCatching { proxy.setMaintenanceMode(false) }.exceptionOrNull() is ParentAccessDeniedException)
        assertTrue(runCatching { proxy.setBrushingDuration(2) }.exceptionOrNull() is ParentAccessDeniedException)
    }

    @Test fun fiveWrongAttemptsLockFor30Seconds() = runTest {
        repeat(4) { assertEquals(GateResult.Wrong(4 - it), proxy.unlock("0000")) }
        assertEquals(GateResult.LockedOut(30), proxy.unlock("0000"))
        assertEquals(GateResult.LockedOut(30), proxy.unlock("1234")) // correct PIN still locked out
        clock.advance(Duration.ofSeconds(12))
        assertEquals(18, proxy.lockoutSecondsLeft())
        clock.advance(Duration.ofSeconds(18))
        assertEquals(0, proxy.lockoutSecondsLeft())
        assertEquals(GateResult.Granted, proxy.unlock("1234"))
    }

    @Test fun repeatedLockoutsGrowAndOnlyTheRightPinResetsThem() = runTest {
        suspend fun fiveWrong() = (1..5).map { proxy.unlock("0000") }.last()
        assertEquals(GateResult.LockedOut(30), fiveWrong())
        clock.advance(Duration.ofSeconds(30))
        assertEquals(GateResult.LockedOut(5 * 60), fiveWrong())
        clock.advance(Duration.ofMinutes(5))
        assertEquals(GateResult.LockedOut(30 * 60), fiveWrong())
        clock.advance(Duration.ofMinutes(30))
        assertEquals(GateResult.Granted, proxy.unlock("1234"))
        proxy.endSession()
        assertEquals(GateResult.Wrong(4), proxy.unlock("0000")) // back to the first level
    }

    /** Elapsed time the test controls; [boot] changes on a simulated reboot. */
    private class FakeElapsed(var millis: Long = 1_000_000, var boot: Int = 1) : ElapsedClock {
        override fun elapsedMillis() = millis
        override fun bootCount() = boot
    }

    @Test fun lockoutSurvivesAppRestartAndWallClockChanges() = runTest {
        val store = InMemoryPinAttemptStore()
        val elapsed = FakeElapsed()
        repeat(5) { ParentSettingsProxy(real, { it == "1234" }, clock, store, elapsed).unlock("0000") }
        // A new process (force-stop) reads the same store: still locked.
        val restarted = ParentSettingsProxy(real, { it == "1234" }, clock, store, elapsed)
        restarted.restore()
        clock.advance(Duration.ofDays(1)) // moving the wall clock doesn't help
        assertEquals(GateResult.LockedOut(30), restarted.unlock("1234"))
        elapsed.millis += 30_000
        assertEquals(GateResult.Granted, restarted.unlock("1234"))
    }

    @Test fun rebootReArmsTheLockout() = runTest {
        val store = InMemoryPinAttemptStore()
        val elapsed = FakeElapsed()
        val before = ParentSettingsProxy(real, { it == "1234" }, clock, store, elapsed)
        repeat(5) { before.unlock("0000") }
        elapsed.boot = 2
        elapsed.millis = 5_000 // elapsed time restarts after a reboot
        val after = ParentSettingsProxy(real, { it == "1234" }, clock, store, elapsed)
        assertEquals(GateResult.LockedOut(30), after.unlock("1234"))
        elapsed.millis += 30_000
        assertEquals(GateResult.Granted, after.unlock("1234"))
    }

    @Test fun deleteEndsSession() = runTest {
        proxy.unlock("1234")
        proxy.deleteAllData()
        assertTrue(real.wiped)
        assertFalse(proxy.isAuthorized)
    }

    @Test fun calendarRings() {
        val today = LocalDate.of(2026, 4, 20)
        val days = ParentCalendar.month(
            YearMonth.of(2026, 4), today,
            mapOf(LocalDate.of(2026, 4, 1) to 2, LocalDate.of(2026, 4, 2) to 1, LocalDate.of(2026, 4, 20) to 1),
            setOf(LocalDate.of(2026, 4, 4)),
            firstDay = LocalDate.of(2026, 4, 1),
        ).associateBy { it.date.dayOfMonth }
        assertEquals(30, days.size)
        assertEquals(DayRing.GREEN, days[1]!!.ring)
        assertEquals(DayRing.YELLOW, days[2]!!.ring)
        assertEquals(DayRing.RED, days[3]!!.ring)
        assertEquals(DayRing.RED, days[4]!!.ring)
        assertTrue(days[4]!!.repaired)
        assertEquals(DayRing.YELLOW, days[20]!!.ring)
        assertEquals(DayRing.NONE, days[21]!!.ring)
        assertEquals(DayRing.NONE, ParentCalendar.month(YearMonth.of(2026, 4), LocalDate.of(2026, 4, 2), emptyMap(), emptySet(), null)[1].ring)
        assertEquals(YearMonth.of(2026, 3), ParentCalendar.firstMonth(LocalDate.of(2026, 3, 15), today))
    }

    @Test fun busNotifiesInOrderAndSupportsUnsubscribe() = runTest {
        val bus = ActivityEventBus()
        val calls = mutableListOf<String>()
        val a = ActivityObserver { calls += "a" }
        val b = ActivityObserver { calls += "b" }
        bus.subscribe(a); bus.subscribe(b); bus.subscribe(a)
        val event = ActivityEvent.StreakRepaired(LocalDate.of(2026, 4, 1), RepairKind.PARENT)
        bus.publish(event)
        bus.unsubscribe(a)
        bus.publish(event)
        assertEquals(listOf("a", "b", "b"), calls)
    }

    @Test fun parentAnalyticsOnlyCountsWhileSubscribed() = runTest {
        val bus = ActivityEventBus()
        val analytics = ParentAnalyticsObserver()
        val event = ActivityEvent.StreakRepaired(LocalDate.of(2026, 4, 1), RepairKind.PARENT)
        bus.publish(event)
        bus.subscribe(analytics)
        bus.publish(event)
        bus.unsubscribe(analytics)
        bus.publish(event)
        assertEquals(1, analytics.revision.value)
    }
}
