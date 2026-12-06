package hr.brushy.app.domain.activity

import hr.brushy.app.core.time.Clock
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.events.ActivityEvent
import hr.brushy.app.domain.events.ActivityEventBus
import hr.brushy.app.domain.model.BrushingRecord
import hr.brushy.app.domain.timer.TimerResult
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Brushing-session persistence (implemented by `BrushingRepository`). */
interface BrushingLog {
    /** Sessions whose stored local date is within [from]..[to] inclusive. */
    suspend fun sessionsBetween(from: LocalDate, to: LocalDate): List<BrushingRecord>
    /** Inserts and returns the new id. */
    suspend fun record(session: BrushingRecord): Long
}

data class BrushingEvaluation(
    val completed: Boolean,
    /** No earlier rewarded session in the same slot instance. */
    val firstInSlot: Boolean,
    /** Rewarded sessions already on this slot date. */
    val rewardedThatDay: Int,
    /** First completed session of this calendar day → StreakExtended screen. */
    val firstOfDay: Boolean,
)

/** What TimerEnd needs: coins (+100 or +0), and whether to show StreakExtended next. */
data class BrushingOutcome(val session: BrushingRecord, val reward: Int, val firstCompletedToday: Boolean)

/**
 * Template Method step implementation for a brushing session. Input is the engine's [TimerResult]
 * (completed or abandoned). Rewards: first completed session per slot instance earns 100, max 2
 * rewarded sessions per slot date; everything else is recorded with 0. Abandoned → no reward, no streak.
 */
class BrushingActivity(
    private val log: BrushingLog,
    private val clock: Clock,
    bus: ActivityEventBus,
    transactor: Transactor = Transactor.Direct,
) : RewardableActivity<TimerResult, BrushingRecord, BrushingEvaluation, BrushingOutcome>(bus, transactor) {

    /** Whether a session finished now, started at [at], would still earn this slot's Zubići. */
    suspend fun rewardAvailable(at: Instant, zone: ZoneId): Boolean = computeReward(
        evaluate(BrushingRecord.create(at, at, zone, durationSec = 0, completedQuadrants = 0, completed = true)),
    ) > 0

    override suspend fun canStart(input: TimerResult): String? =
        if (input.endedAt < input.startedAt) "ended before start" else null

    override suspend fun perform(input: TimerResult) = BrushingRecord.create(
        startedAt = input.startedAt,
        endedAt = input.endedAt,
        zoneId = input.zoneId ?: clock.zone(),
        durationSec = input.brushedSec,
        completedQuadrants = input.completedQuadrants,
        completed = input.completed,
    )

    override suspend fun evaluate(performed: BrushingRecord): BrushingEvaluation {
        val slotDate = performed.slotDate
        // Slot dates lag calendar dates by at most one day, so this window covers both lookups.
        val nearby = log.sessionsBetween(slotDate, slotDate.plusDays(1))
        val rewardedSameDay = nearby.filter { it.rewarded && it.slotDate == slotDate }
        return BrushingEvaluation(
            completed = performed.completed,
            firstInSlot = rewardedSameDay.none { it.slot == performed.slot },
            rewardedThatDay = rewardedSameDay.size,
            firstOfDay = performed.completed && nearby.none { it.completed && it.localDate == performed.localDate },
        )
    }

    override fun computeReward(evaluation: BrushingEvaluation): Int =
        if (evaluation.completed && evaluation.firstInSlot &&
            evaluation.rewardedThatDay < RewardRules.MAX_REWARDED_SESSIONS_PER_DAY
        ) RewardRules.PER_SESSION else 0

    override suspend fun record(
        performed: BrushingRecord,
        evaluation: BrushingEvaluation,
        reward: Int,
    ): Pair<BrushingOutcome, ActivityEvent> {
        val saved = performed.copy(rewarded = reward > 0).let { it.copy(id = log.record(it)) }
        val event = if (saved.completed) ActivityEvent.BrushingCompleted(saved, reward) else ActivityEvent.BrushingAbandoned(saved)
        return BrushingOutcome(saved, reward, evaluation.firstOfDay) to event
    }
}
