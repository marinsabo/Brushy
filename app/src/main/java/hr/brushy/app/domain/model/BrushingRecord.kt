package hr.brushy.app.domain.model

import hr.brushy.app.core.time.DayRules
import hr.brushy.app.core.time.Slot
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * One brushing session as the domain sees it. [localDate] and [slot] are derived once, from
 * [startedAt] in the zone the child was in ([zoneId]), and then stored — a later time-zone change
 * never moves an old session to another day.
 */
data class BrushingRecord(
    val id: Long = 0,
    val startedAt: Instant,
    val endedAt: Instant,
    val zoneId: ZoneId,
    val localDate: LocalDate,
    val slot: Slot,
    val durationSec: Int,
    val completedQuadrants: Int,
    val completed: Boolean,
    val rewarded: Boolean,
) {
    /** Date of the slot instance this session belongs to (see [DayRules]). */
    val slotDate: LocalDate get() = DayRules.slotDate(startedAt, zoneId)

    companion object {
        fun create(
            startedAt: Instant,
            endedAt: Instant,
            zoneId: ZoneId,
            durationSec: Int,
            completedQuadrants: Int,
            completed: Boolean,
            rewarded: Boolean = false,
        ) = BrushingRecord(
            startedAt = startedAt,
            endedAt = endedAt,
            zoneId = zoneId,
            localDate = DayRules.localDate(startedAt, zoneId),
            slot = DayRules.slot(startedAt, zoneId),
            durationSec = durationSec,
            completedQuadrants = completedQuadrants,
            completed = completed,
            rewarded = rewarded,
        )
    }
}

/** A finished quiz level attempt (history for weekly tasks). */
data class QuizAttemptRecord(
    val levelId: String,
    val correct: Int,
    val total: Int,
    val completedAt: Instant,
    val localDate: LocalDate,
) {
    val perfect: Boolean get() = total > 0 && correct == total
}
