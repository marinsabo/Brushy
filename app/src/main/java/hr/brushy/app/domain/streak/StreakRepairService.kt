package hr.brushy.app.domain.streak

import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.core.time.today
import hr.brushy.app.domain.economy.Ledger
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.events.ActivityEvent
import hr.brushy.app.domain.events.ActivityEventBus
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.LocalDate

enum class RepairKind { PAID, PARENT }

data class Repair(val date: LocalDate, val kind: RepairKind, val createdAt: Instant)

/** Persistence the streak needs (implemented by `BrushingRepository`). */
interface StreakHistory {
    /** Dates with ≥ 1 completed session, plus repaired dates. */
    suspend fun streakDays(): Set<LocalDate>
    suspend fun repairs(): List<Repair>
    suspend fun acknowledgedBreaks(): Set<LocalDate>
    suspend fun acknowledgeBreak(firstMissedDay: LocalDate)

    /** Debits [cost] (refKey `streak-repair:<date>`) and marks [date] repaired in one transaction. */
    suspend fun recordPaidRepair(date: LocalDate, cost: Int, at: Instant): Boolean
    suspend fun recordParentRepair(date: LocalDate, at: Instant): Boolean

    /** Date the child profile was created (earliest day the parent may repair), if any. */
    suspend fun firstDay(): LocalDate?
}

/** What the StreakBroken screen offers. */
sealed interface RepairOption {
    data object Hidden : RepairOption
    data class Available(val cost: Int) : RepairOption
    data class NeedMore(val missing: Int) : RepairOption
}

sealed interface RepairResult {
    data class Repaired(val restored: StreakSnapshot) : RepairResult
    data class InsufficientBalance(val missing: Int) : RepairResult
    data class NotAllowed(val reason: Reason) : RepairResult

    enum class Reason { NO_BREAK, MORE_THAN_ONE_DAY, NOT_A_MISSED_DAY, FUTURE_OR_TODAY, BEFORE_PROFILE, WEEKLY_LIMIT }
}

/**
 * Memento caretaker (thesis 8.7): holds the [StreakSnapshot] taken before a break and restores the
 * streak to it, either paid by the child (exactly one missed day, 200 Zubići) or approved by the
 * parent (free, max one per ISO week of approval).
 */
class StreakRepairService(
    private val history: StreakHistory,
    private val ledger: Ledger,
    private val bus: ActivityEventBus,
    private val clock: Clock,
) {
    private val repairLock = Mutex()

    suspend fun calculator() = StreakCalculator(history.streakDays())

    suspend fun pendingBreak(): StreakBreak? = calculator().pendingBreak(clock.today(), history.acknowledgedBreaks())

    suspend fun pendingDashboardBreak(): StreakBreak? {
        val today = clock.today()
        val calc = calculator()
        return if (calc.isStreakDay(today)) null else calc.pendingBreak(today, history.acknowledgedBreaks())
    }

    suspend fun restartedOn(date: LocalDate): Boolean {
        val calc = calculator()
        return calc.isStreakDay(date) && calc.pendingBreak(date, history.acknowledgedBreaks()) != null
    }

    suspend fun paidRepairOption(): RepairOption = paidRepairOption(pendingBreak())

    suspend fun paidRepairOption(streakBreak: StreakBreak?): RepairOption {
        if (streakBreak?.repairableByChild != true) return RepairOption.Hidden
        val missing = RewardRules.STREAK_REPAIR_COST - ledger.balance()
        return if (missing > 0) RepairOption.NeedMore(missing) else RepairOption.Available(RewardRules.STREAK_REPAIR_COST)
    }

    /** Repairs the one missed day shown on the child’s streak screen. */
    suspend fun repairPaid(expectedDay: LocalDate? = null): RepairResult = repairLock.withLock {
        val brk = pendingBreak() ?: return RepairResult.NotAllowed(RepairResult.Reason.NO_BREAK)
        if (!brk.repairableByChild) return RepairResult.NotAllowed(RepairResult.Reason.MORE_THAN_ONE_DAY)
        if (expectedDay != null && expectedDay != brk.firstMissedDay) {
            return RepairResult.NotAllowed(RepairResult.Reason.NOT_A_MISSED_DAY)
        }
        val missing = RewardRules.STREAK_REPAIR_COST - ledger.balance()
        if (missing > 0) return RepairResult.InsufficientBalance(missing)
        val day = brk.firstMissedDay
        if (!history.recordPaidRepair(day, RewardRules.STREAK_REPAIR_COST, clock.now())) {
            return RepairResult.InsufficientBalance((RewardRules.STREAK_REPAIR_COST - ledger.balance()).coerceAtLeast(0))
        }
        return restored(brk.before, day, RepairKind.PAID)
    }

    /** A dismissed break is not shown again. */
    suspend fun dismissBreak() {
        pendingBreak()?.let { history.acknowledgeBreak(it.firstMissedDay) }
    }

    suspend fun parentRepairUsedThisWeek(): Boolean {
        val week = DayRules.weekId(clock.today())
        return history.repairs().any {
            it.kind == RepairKind.PARENT && DayRules.weekId(DayRules.localDate(it.createdAt, clock.zone())) == week
        }
    }

    /** Parent approves a red past day from the panel calendar. */
    suspend fun repairByParent(date: LocalDate): RepairResult = repairLock.withLock {
        val today = clock.today()
        val calc = calculator()
        when {
            date >= today -> return RepairResult.NotAllowed(RepairResult.Reason.FUTURE_OR_TODAY)
            calc.isStreakDay(date) -> return RepairResult.NotAllowed(RepairResult.Reason.NOT_A_MISSED_DAY)
            history.firstDay()?.let { date < it } == true -> return RepairResult.NotAllowed(RepairResult.Reason.BEFORE_PROFILE)
            parentRepairUsedThisWeek() -> return RepairResult.NotAllowed(RepairResult.Reason.WEEKLY_LIMIT)
        }
        if (!history.recordParentRepair(date, clock.now())) {
            return RepairResult.NotAllowed(RepairResult.Reason.NOT_A_MISSED_DAY)
        }
        return restored(calc.snapshot(date.minusDays(1)), date, RepairKind.PARENT)
    }

    private suspend fun restored(before: StreakSnapshot, repairedDay: LocalDate, kind: RepairKind): RepairResult {
        bus.publish(ActivityEvent.StreakRepaired(repairedDay, kind))
        // Restoring from the memento: the repaired day continues the streak captured before the break.
        return RepairResult.Repaired(StreakSnapshot(repairedDay, before.length + 1))
    }
}
