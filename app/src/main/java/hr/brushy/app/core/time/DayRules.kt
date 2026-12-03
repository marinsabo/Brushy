package hr.brushy.app.core.time

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.IsoFields
import java.time.temporal.TemporalAdjusters
import java.util.Locale

/** Brushing reward slot (PRODUCT_SPEC §3): morning 04:00–13:59, evening 14:00–03:59 local time. */
enum class Slot { MORNING, EVENING }

/**
 * The one place where instants become local dates, slots and ISO weeks (PRODUCT_SPEC §3, §4, §6).
 *
 * - Streak day = calendar date at local midnight in the zone the session happened in.
 * - Slot instance date ("slot date"): the evening slot crosses midnight, so 00:00–03:59 belongs to
 *   the *previous* date's evening. The 2-rewarded-sessions/day cap and slot-based weekly tasks
 *   are keyed by slot date; the streak is keyed by calendar date.
 */
object DayRules {
    val MORNING_START: LocalTime = LocalTime.of(4, 0)
    val EVENING_START: LocalTime = LocalTime.of(14, 0)
    /** From here until [MORNING_START] an evening brushing ends the day ("Laku noć"). */
    val BEDTIME_START: LocalTime = LocalTime.of(18, 0)

    fun localDate(instant: Instant, zone: ZoneId): LocalDate = instant.atZone(zone).toLocalDate()

    fun slot(time: LocalTime): Slot =
        if (time >= MORNING_START && time < EVENING_START) Slot.MORNING else Slot.EVENING

    fun slot(instant: Instant, zone: ZoneId): Slot = slot(instant.atZone(zone).toLocalTime())

    fun isBedtime(time: LocalTime): Boolean = time >= BEDTIME_START || time < MORNING_START

    fun slotDate(instant: Instant, zone: ZoneId): LocalDate {
        val local = instant.atZone(zone)
        return if (local.toLocalTime() < MORNING_START) local.toLocalDate().minusDays(1) else local.toLocalDate()
    }

    /** ISO week id, e.g. `2026-W49` (week-based year, so 2027-01-01 can be `2026-W53`). */
    fun weekId(date: LocalDate): String =
        "%d-W%02d".format(Locale.ROOT, date.get(IsoFields.WEEK_BASED_YEAR), date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR))

    fun weekStart(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    /** Monday..Sunday of the ISO week containing [date]. */
    fun weekDays(date: LocalDate): List<LocalDate> = weekStart(date).let { start -> (0L..6L).map(start::plusDays) }
}
