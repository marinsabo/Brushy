package hr.brushy.app.domain

import hr.brushy.app.domain.activity.ActivityResult
import hr.brushy.app.domain.activity.BrushingOutcome
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.FakeWorld
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class BrushingActivityTest {
    private val world = FakeWorld(FakeClock.at(LocalDateTime.parse("2026-12-01T08:00")))

    private suspend fun brush(s: String, completed: Boolean = true): BrushingOutcome =
        (world.brush(LocalDateTime.parse(s), completed) as ActivityResult.Done).outcome

    @Test fun firstSessionPerSlotPaysAndCreditsWallet() = runTest {
        val first = brush("2026-12-01T08:00")
        assertEquals(100, first.reward)
        assertTrue(first.firstCompletedToday)
        assertEquals(100, world.balance())
    }

    @Test fun doubleBrushingSameSlotPaysZeroButIsRecorded() = runTest {
        brush("2026-12-01T07:00")
        val second = brush("2026-12-01T07:10")
        assertEquals(0, second.reward)
        assertFalse(second.firstCompletedToday)
        assertEquals(2, world.sessions.size)
        assertFalse(world.sessions[1].rewarded)
        assertEquals(100, world.total(LedgerReason.BRUSHING))
    }

    @Test fun twoRewardedSessionsPerDayMax() = runTest {
        assertEquals(100, brush("2026-12-01T08:00").reward)
        assertEquals(100, brush("2026-12-01T20:00").reward)
        assertEquals(0, brush("2026-12-01T21:00").reward)
        assertEquals(0, brush("2026-12-01T12:00").reward)
        assertEquals(200, world.total(LedgerReason.BRUSHING))
    }

    @Test fun boundaryAt14() = runTest {
        assertEquals(100, brush("2026-12-01T13:59").reward)
        assertEquals(100, brush("2026-12-01T14:00").reward)
    }

    @Test fun boundaryAt04SessionAfterMidnightIsPreviousEvening() = runTest {
        assertEquals(100, brush("2026-12-01T21:00").reward)
        // 03:59 next day is still the evening slot of Dec 1 → already rewarded.
        val late = brush("2026-12-02T03:59")
        assertEquals(0, late.reward)
        // …but it is a new calendar day for the streak.
        assertTrue(late.firstCompletedToday)
        assertEquals(LocalDate.of(2026, 12, 2), world.sessions.last().localDate)
        // 04:00 is Dec 2 morning → paid.
        assertEquals(100, brush("2026-12-02T04:00").reward)
        // Dec 2 evening is still open: the 03:59 session belonged to Dec 1.
        assertEquals(100, brush("2026-12-02T20:00").reward)
    }

    @Test fun abandonedSessionRecordedWithoutRewardOrStreak() = runTest {
        val out = brush("2026-12-01T08:00", completed = false)
        assertEquals(0, out.reward)
        assertFalse(out.firstCompletedToday)
        assertEquals(1, world.sessions.size)
        assertFalse(world.sessions.single().completed)
        assertEquals(0, world.balance())
        assertTrue(world.streakDays().isEmpty())
        // The slot is still open afterwards.
        assertEquals(100, brush("2026-12-01T08:10").reward)
    }

    @Test fun dstSpringForwardDay() = runTest {
        world.clock.zoneId = ZoneId.of("Europe/Zagreb")
        assertEquals(100, brush("2026-03-29T03:30").reward) // evening slot of Mar 28
        assertEquals(100, brush("2026-03-29T09:00").reward)
        assertEquals(100, brush("2026-03-29T21:00").reward)
        assertEquals(setOf(LocalDate.of(2026, 3, 29)), world.streakDays())
    }

    @Test fun midnightRolloverMakesNewDayFirstAgain() = runTest {
        assertTrue(brush("2026-12-01T23:59").firstCompletedToday)
        assertTrue(brush("2026-12-02T00:01").firstCompletedToday)
        assertEquals(2, world.streakDays().size)
    }
}
