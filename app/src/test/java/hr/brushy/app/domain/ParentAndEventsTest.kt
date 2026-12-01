package hr.brushy.app.domain

import hr.brushy.app.domain.events.ActivityEvent
import hr.brushy.app.domain.events.ActivityEventBus
import hr.brushy.app.domain.events.ActivityObserver
import hr.brushy.app.domain.events.ParentAnalyticsObserver
import hr.brushy.app.domain.parent.CalendarDay
import hr.brushy.app.domain.parent.DayRing
import hr.brushy.app.domain.parent.GateResult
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
        var wiped = false
        override suspend fun setBrushingDuration(minutes: Int) { duration = minutes }
        override suspend fun setMorningReminder(time: LocalTime) = Unit
        override suspend fun setEveningReminder(time: LocalTime) = Unit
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
        assertEquals(3, real.duration)
        proxy.endSession()
        assertFalse(proxy.isAuthorized)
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
