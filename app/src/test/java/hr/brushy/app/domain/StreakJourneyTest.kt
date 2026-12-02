package hr.brushy.app.domain

import hr.brushy.app.core.time.Slot
import hr.brushy.app.domain.activity.ActivityResult
import hr.brushy.app.domain.activity.BrushingOutcome
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.streak.StreakCalculator
import hr.brushy.app.domain.timer.TimerResult
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.FakeWorld
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

class StreakJourneyTest {
    @Test fun bonusesArePostedExactlyOnceAcrossNinetyConsecutiveDays() = runTest {
        val first = LocalDate.parse("2026-01-01")
        val world = FakeWorld(FakeClock.at(first.atTime(8, 0)))
        val milestones = mapOf(
            7 to 25, 14 to 50, 21 to 25, 28 to 25, 30 to 100, 35 to 25,
            42 to 25, 49 to 25, 56 to 25, 60 to 100, 63 to 25, 70 to 25,
            77 to 25, 84 to 25, 90 to 100,
        )
        for (day in 1..90) {
            val date = first.plusDays(day - 1L)
            world.brush(date.atTime(8, 0))
            world.brush(date.atTime(8, 30))
            world.brush(date.atTime(20, 0))
            assertEquals(day, StreakCalculator(world.streakDays()).current(date))
            val bonuses = world.entries.filter { it.reason == LedgerReason.STREAK_BONUS }
            val expected = milestones.filterKeys { it <= day }.map { (index, amount) ->
                FakeWorld.Entry(amount, LedgerReason.STREAK_BONUS, "streak-bonus:${first.plusDays(index - 1L)}")
            }
            assertEquals("Streak day $day", expected, bonuses)
        }
    }

    @Test fun bothOccurrencesOfRepeatedZagrebHourShareTheEveningSlotAndCalendarDay() = runTest {
        val clock = FakeClock.at(LocalDateTime.parse("2026-10-24T20:00"))
        val world = FakeWorld(clock)
        world.brush(LocalDateTime.parse("2026-10-24T20:00"))
        for (instant in listOf("2026-10-25T00:30:00Z", "2026-10-25T01:30:00Z")) {
            clock.instant = Instant.parse(instant)
            val result = world.brushing.execute(TimerResult(clock.instant, clock.instant.plusSeconds(120), 120, 4, true))
            val outcome = (result as ActivityResult.Done<BrushingOutcome>).outcome
            assertEquals(0, outcome.reward)
            assertEquals(LocalDate.parse("2026-10-25"), world.sessions.last().localDate)
            assertEquals(LocalDate.parse("2026-10-24"), world.sessions.last().slotDate)
            assertEquals(Slot.EVENING, world.sessions.last().slot)
        }
        assertEquals(100, world.balance())
        assertEquals(2, StreakCalculator(world.streakDays()).current(LocalDate.parse("2026-10-25")))
    }
}
