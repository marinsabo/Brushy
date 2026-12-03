package hr.brushy.app.reminders

import hr.brushy.app.data.prefs.AppSettings
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.FakeWorld
import hr.brushy.app.testing.ZAGREB
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class ReminderRulesTest {
    private fun local(s: String, zone: ZoneId = ZAGREB): Instant = LocalDateTime.parse(s).atZone(zone).toInstant()

    @Test fun nextOccurrenceLaterToday() {
        assertEquals(local("2026-12-01T20:00"), ReminderRules.nextTrigger(local("2026-12-01T09:15"), ZAGREB, LocalTime.of(20, 0)))
    }

    @Test fun pastOrExactlyNowMovesToTomorrow() {
        assertEquals(local("2026-12-02T08:00"), ReminderRules.nextTrigger(local("2026-12-01T09:15"), ZAGREB, LocalTime.of(8, 0)))
        assertEquals(local("2026-12-02T08:00"), ReminderRules.nextTrigger(local("2026-12-01T08:00"), ZAGREB, LocalTime.of(8, 0)))
    }

    @Test fun crossesMonthAndYear() {
        assertEquals(local("2027-01-01T08:00"), ReminderRules.nextTrigger(local("2026-12-31T21:00"), ZAGREB, LocalTime.of(8, 0)))
    }

    @Test fun dstSpringForwardGapShiftsForward() {
        // 2026-03-29 02:00 → 03:00 in Zagreb: 02:30 doesn't exist that night.
        val next = ReminderRules.nextTrigger(local("2026-03-28T22:00"), ZAGREB, LocalTime.of(2, 30))
        assertEquals(LocalDateTime.parse("2026-03-29T03:30"), LocalDateTime.ofInstant(next, ZAGREB))
        // Ordinary times on that day keep their wall-clock time (23 h day).
        assertEquals(local("2026-03-29T08:00"), ReminderRules.nextTrigger(local("2026-03-28T20:30"), ZAGREB, LocalTime.of(8, 0)))
    }

    @Test fun dstFallBackFiresOnceAtEarlierOffset() {
        // 2026-10-25 03:00 → 02:00: 02:30 happens twice; the first one is used.
        val next = ReminderRules.nextTrigger(local("2026-10-25T00:00"), ZAGREB, LocalTime.of(2, 30))
        assertEquals(Instant.parse("2026-10-25T00:30:00Z"), next)
        // After it fired, the next one is the following day, not the repeated 02:30.
        assertEquals(local("2026-10-26T02:30"), ReminderRules.nextTrigger(next, ZAGREB, LocalTime.of(2, 30)))
    }

    @Test fun followsCurrentZone() {
        val tokyo = ZoneId.of("Asia/Tokyo")
        assertEquals(local("2026-12-01T20:00", tokyo), ReminderRules.nextTrigger(local("2026-12-01T09:00", tokyo), tokyo, LocalTime.of(20, 0)))
    }

    @Test fun skipRuleUsesTheReminderSlotOfToday() = runTest {
        val world = FakeWorld(FakeClock.at(LocalDateTime.parse("2026-12-01T07:00")))
        world.brush(LocalDateTime.parse("2026-12-01T07:10"))
        val morning = local("2026-12-01T08:00")
        val evening = local("2026-12-01T20:00")
        assertTrue(ReminderRules.alreadyBrushed(ReminderKind.MORNING, morning, ZAGREB, world.sessions))
        assertFalse(ReminderRules.alreadyBrushed(ReminderKind.EVENING, evening, ZAGREB, world.sessions))
        // Yesterday's morning doesn't count today.
        assertFalse(ReminderRules.alreadyBrushed(ReminderKind.MORNING, local("2026-12-02T08:00"), ZAGREB, world.sessions))
    }

    @Test fun skipRuleIgnoresAbandonedSessions() = runTest {
        val world = FakeWorld(FakeClock.at(LocalDateTime.parse("2026-12-01T19:00")))
        world.brush(LocalDateTime.parse("2026-12-01T19:30"), completed = false)
        assertFalse(ReminderRules.alreadyBrushed(ReminderKind.EVENING, local("2026-12-01T20:00"), ZAGREB, world.sessions))
    }

    @Test fun lateEveningReminderAfterMidnightBelongsToPreviousEvening() = runTest {
        val world = FakeWorld(FakeClock.at(LocalDateTime.parse("2026-12-01T21:00")))
        world.brush(LocalDateTime.parse("2026-12-01T21:00"))
        // Evening reminder set to 00:30 → still the Dec 1 evening slot, already brushed.
        assertTrue(ReminderRules.alreadyBrushed(ReminderKind.EVENING, local("2026-12-02T00:30"), ZAGREB, world.sessions))
        assertEquals(LocalDate.of(2026, 12, 1), ReminderRules.slotDate(local("2026-12-02T00:30"), ZAGREB))
    }

    private class RecordingScheduler : ReminderScheduler {
        val calls = mutableListOf<String>()
        override fun schedule(schedule: ReminderSchedule) { calls += "schedule ${schedule.morning} ${schedule.evening}" }
        override fun cancelAll() { calls += "cancel" }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test fun syncReschedulesOnlyWhenRelevantSettingsChange() = runTest {
        val settings = MutableStateFlow(AppSettings())
        val scheduler = RecordingScheduler()
        val job = backgroundScope.launchReminderSync(settings, scheduler)
        runCurrent()
        settings.value = settings.value.copy(onboardingDone = true)
        runCurrent()
        settings.value = settings.value.copy(tutorialDone = true) // unrelated
        runCurrent()
        settings.value = settings.value.copy(eveningReminder = LocalTime.of(19, 30))
        runCurrent()
        settings.value = settings.value.copy(eveningReminderEnabled = false)
        runCurrent()
        settings.value = settings.value.copy(morningReminderEnabled = false)
        runCurrent()
        settings.value = AppSettings() // data wiped
        runCurrent()
        assertEquals(listOf("schedule 08:00 20:00", "schedule 08:00 19:30", "schedule 08:00 null", "schedule null null", "cancel"), scheduler.calls)
        job.cancel()
    }
}
