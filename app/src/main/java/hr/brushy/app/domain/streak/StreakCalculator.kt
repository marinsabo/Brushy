package hr.brushy.app.domain.streak

import hr.brushy.app.core.time.DayRules
import java.time.DayOfWeek
import java.time.LocalDate

/** Week-strip cell (DESIGN_SPEC §3.4). */
enum class DayMark { DONE, MISSED, EMPTY, CHEST }

/**
 * Memento (thesis 8.7): immutable snapshot of the streak as it stood at the end of [date].
 * Only [StreakCalculator] creates one; [StreakRepairService] keeps it and restores to it.
 */
class StreakSnapshot internal constructor(val date: LocalDate, val length: Int) {
    override fun equals(other: Any?) = other is StreakSnapshot && other.date == date && other.length == length
    override fun hashCode() = date.hashCode() * 31 + length
    override fun toString() = "StreakSnapshot($date, $length)"
}

/** A streak that ended before yesterday and that the child has not dismissed yet. */
data class StreakBreak(
    /** First day without brushing; identifies the break (key of `StreakBreakAck`). */
    val firstMissedDay: LocalDate,
    /** Missed days up to and including yesterday. */
    val missedDays: Int,
    /** Memento of the streak just before the break. */
    val before: StreakSnapshot,
) {
    /** The paid "POPRAVI NIZ" button only exists when exactly yesterday is missing. */
    val repairableByChild: Boolean get() = missedDays == 1
}

/**
 * Originator of [StreakSnapshot]: computes the streak from the set of streak days (calendar dates
 * with ≥ 1 completed session, plus repaired dates — PRODUCT_SPEC §4). Pure and stateless apart from
 * that set, so the streak can always be recomputed from history.
 */
class StreakCalculator(private val streakDays: Set<LocalDate>) {

    fun isStreakDay(date: LocalDate) = date in streakDays

    /** Consecutive streak days ending at [date] (0 if [date] isn't a streak day). */
    fun runEndingAt(date: LocalDate): Int {
        var n = 0
        var d = date
        while (d in streakDays) { n++; d = d.minusDays(1) }
        return n
    }

    /** Current streak: ends today if today is a streak day, otherwise yesterday. Today never breaks it. */
    fun current(today: LocalDate): Int = runEndingAt(currentEnd(today))

    /** Dates of the current streak, oldest first (empty if none). */
    fun currentRun(today: LocalDate): List<LocalDate> {
        val end = currentEnd(today)
        val length = runEndingAt(end)
        return (length - 1 downTo 0).map { end.minusDays(it.toLong()) }
    }

    /** A strict personal best or one of the four path milestones, reached on this day. */
    fun achievedMilestone(today: LocalDate): Boolean {
        val length = runEndingAt(today)
        if (length in setOf(7, 14, 30, 66)) return true
        if (length == 0) return false
        val currentStart = today.minusDays(length.toLong() - 1)
        return streakDays.none { it < currentStart && it.plusDays(1) !in streakDays && runEndingAt(it) >= length }
    }

    fun snapshot(at: LocalDate) = StreakSnapshot(at, runEndingAt(at))

    /** Returns the break to show on app start, or null (PRODUCT_SPEC §4 "Broken"). */
    fun pendingBreak(today: LocalDate, acknowledged: Set<LocalDate>): StreakBreak? {
        val yesterday = today.minusDays(1)
        if (yesterday in streakDays) return null
        val last = streakDays.filter { it < yesterday }.maxOrNull() ?: return null
        val firstMissed = last.plusDays(1)
        if (firstMissed in acknowledged) return null
        val missed = (yesterday.toEpochDay() - last.toEpochDay()).toInt()
        return StreakBreak(firstMissed, missed, snapshot(last))
    }

    /**
     * Mon..Sun of the current week: done / missed (past) / empty (today, future, or before the
     * profile existed on [startDate]) / chest (Sunday).
     */
    fun weekStrip(today: LocalDate, startDate: LocalDate? = null): List<DayMark> = DayRules.weekDays(today).map { d ->
        when {
            d in streakDays -> DayMark.DONE
            d.dayOfWeek == DayOfWeek.SUNDAY -> DayMark.CHEST
            d < today && (startDate == null || d >= startDate) -> DayMark.MISSED
            else -> DayMark.EMPTY
        }
    }

    private fun currentEnd(today: LocalDate) = if (today in streakDays) today else today.minusDays(1)
}
