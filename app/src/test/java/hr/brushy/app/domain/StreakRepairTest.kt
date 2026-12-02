package hr.brushy.app.domain

import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.streak.RepairKind
import hr.brushy.app.domain.streak.RepairOption
import hr.brushy.app.domain.streak.RepairResult
import hr.brushy.app.domain.streak.StreakCalculator
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.FakeWorld
import hr.brushy.app.testing.daysUntil
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class StreakRepairTest {
    private val thursday = LocalDate.of(2026, 12, 3)
    private val world = FakeWorld(FakeClock.at(thursday.atTime(9, 0)), profileCreated = LocalDate.of(2026, 11, 1))

    private suspend fun fund(amount: Int) = world.post(amount, LedgerReason.BRUSHING, "fund:${world.entries.size}")
    private suspend fun streak() = StreakCalculator(world.streakDays()).current(world.clock.instant.atZone(world.clock.zoneId).toLocalDate())

    @Test fun paidRepairRestoresStreakFromMemento() = runTest {
        world.seedStreakDays(LocalDate.of(2026, 11, 28).daysUntil(LocalDate.of(2026, 12, 1))) // 4 days, Wed missed
        fund(250)
        assertEquals(0, streak())
        assertEquals(RepairOption.Available(200), world.repairs.paidRepairOption())
        val result = world.repairs.repairPaid() as RepairResult.Repaired
        assertEquals(5, result.restored.length)
        assertEquals(LocalDate.of(2026, 12, 2), result.restored.date)
        assertEquals(StreakCalculator(world.streakDays()).snapshot(LocalDate.of(2026, 12, 2)), result.restored)
        assertEquals(5, streak())
        assertEquals(50, world.balance())
        assertNull(world.repairs.pendingBreak())
        assertEquals(RepairKind.PAID, world.repaired.single().kind)
    }

    @Test fun repairWithInsufficientBalance() = runTest {
        world.seedStreakDays(listOf(LocalDate.of(2026, 12, 1)))
        fund(199)
        assertEquals(RepairOption.NeedMore(1), world.repairs.paidRepairOption())
        assertEquals(RepairResult.InsufficientBalance(1), world.repairs.repairPaid())
        assertEquals(199, world.balance())
        assertTrue(world.repaired.isEmpty())
    }

    @Test fun twoMissedDaysHidesPaidRepair() = runTest {
        world.seedStreakDays(listOf(LocalDate.of(2026, 11, 30)))
        fund(1000)
        assertEquals(RepairOption.Hidden, world.repairs.paidRepairOption())
        assertEquals(RepairResult.NotAllowed(RepairResult.Reason.MORE_THAN_ONE_DAY), world.repairs.repairPaid())
        assertEquals(1000, world.balance())
    }

    @Test fun repairAfterRepair() = runTest {
        world.seedStreakDays(LocalDate.of(2026, 11, 28).daysUntil(LocalDate.of(2026, 12, 1)))
        fund(400)
        world.repairs.repairPaid() // repairs Wed Dec 2 (seen on Thu)
        assertEquals(RepairResult.NotAllowed(RepairResult.Reason.NO_BREAK), world.repairs.repairPaid()) // same day can't be paid twice
        // Thursday also missed; on Friday the child repairs again.
        world.clock.setLocal(LocalDate.of(2026, 12, 4).atTime(9, 0))
        val again = world.repairs.repairPaid() as RepairResult.Repaired
        assertEquals(6, again.restored.length)
        assertEquals(6, streak())
        assertEquals(0, world.balance())
        assertEquals(2, world.entries.count { it.reason == LedgerReason.STREAK_REPAIR })
    }

    @Test fun dismissHidesBreakAndStreakStartsOver() = runTest {
        world.seedStreakDays(listOf(LocalDate.of(2026, 12, 1)))
        world.repairs.dismissBreak()
        assertNull(world.repairs.pendingBreak())
        assertEquals(0, streak())
        // Next day the same break (same first missed day) is still dismissed.
        world.clock.setLocal(LocalDate.of(2026, 12, 4).atTime(9, 0))
        assertNull(world.repairs.pendingBreak())
    }

    @Test fun parentRepairOncePerIsoWeek() = runTest {
        world.seedStreakDays(LocalDate.of(2026, 11, 23).daysUntil(LocalDate.of(2026, 12, 3)) - setOf(LocalDate.of(2026, 11, 25), LocalDate.of(2026, 11, 27)))
        assertTrue(world.repairs.repairByParent(LocalDate.of(2026, 11, 25)) is RepairResult.Repaired)
        assertEquals(RepairResult.NotAllowed(RepairResult.Reason.WEEKLY_LIMIT), world.repairs.repairByParent(LocalDate.of(2026, 11, 27)))
        // Next ISO week (Monday 00:00) the parent may approve again.
        world.clock.setLocal(LocalDate.of(2026, 12, 7).atTime(0, 0))
        assertTrue(world.repairs.repairByParent(LocalDate.of(2026, 11, 27)) is RepairResult.Repaired)
        assertEquals(0, world.balance { it.reason == LedgerReason.STREAK_REPAIR })
    }

    @Test fun parentRepairRejectsInvalidDays() = runTest {
        world.seedStreakDays(listOf(LocalDate.of(2026, 12, 1)))
        assertEquals(RepairResult.NotAllowed(RepairResult.Reason.FUTURE_OR_TODAY), world.repairs.repairByParent(thursday))
        assertEquals(RepairResult.NotAllowed(RepairResult.Reason.NOT_A_MISSED_DAY), world.repairs.repairByParent(LocalDate.of(2026, 12, 1)))
        assertEquals(RepairResult.NotAllowed(RepairResult.Reason.BEFORE_PROFILE), world.repairs.repairByParent(LocalDate.of(2026, 10, 31)))
        assertTrue(world.repaired.isEmpty())
    }

    @Test fun bonusesNotDoublePaid() = runTest {
        world.seedStreakDays(LocalDate.of(2026, 11, 27).daysUntil(LocalDate.of(2026, 12, 2))) // 6 days
        world.brush(LocalDateTime.parse("2026-12-03T08:00")) // day 7
        world.brush(LocalDateTime.parse("2026-12-03T20:00")) // same day again
        world.brush(LocalDateTime.parse("2026-12-03T21:00"))
        assertEquals(25, world.total(LedgerReason.STREAK_BONUS))
    }

    @Test fun repairThatCompletesMilestonePaysItOnce() = runTest {
        // 6 days, missed Wed, brushed Thu: repairing Wed makes Thu day 8 and Wed day 7.
        world.seedStreakDays(LocalDate.of(2026, 11, 26).daysUntil(LocalDate.of(2026, 12, 1)))
        world.brush(LocalDateTime.parse("2026-12-03T08:00"))
        assertEquals(0, world.total(LedgerReason.STREAK_BONUS))
        fund(200)
        assertTrue(world.repairs.repairPaid() is RepairResult.Repaired)
        assertEquals(25, world.total(LedgerReason.STREAK_BONUS))
        world.brush(LocalDateTime.parse("2026-12-03T20:00"))
        assertEquals(25, world.total(LedgerReason.STREAK_BONUS))
    }

    @Test fun parentRepairOfHistoricalRunPaysNewMilestone() = runTest {
        val start = LocalDate.of(2026, 11, 20)
        world.seedStreakDays(start.daysUntil(start.plusDays(5)))
        assertTrue(world.repairs.repairByParent(start.plusDays(6)) is RepairResult.Repaired)
        assertEquals(25, world.total(LedgerReason.STREAK_BONUS))
        assertEquals(0, streak())
    }

    private suspend fun FakeWorld.balance(filter: (FakeWorld.Entry) -> Boolean) = entries.filter(filter).sumOf { it.amount }
}
