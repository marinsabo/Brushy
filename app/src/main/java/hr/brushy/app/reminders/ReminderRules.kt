package hr.brushy.app.reminders

import hr.brushy.app.core.time.DayRules
import hr.brushy.app.core.time.Slot
import hr.brushy.app.domain.model.BrushingRecord
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

enum class ReminderKind(val slot: Slot?, val requestCode: Int) {
    MORNING(Slot.MORNING, 1),
    EVENING(Slot.EVENING, 2),
    DENTIST(null, 3),
}

/** Pure timing and skip rules of the reminders (no Android; tested with a fake clock). */
object ReminderRules {

    /**
     * Next local [time] strictly after [after] in [zone]. A time that falls into a DST gap is moved
     * forward by the gap (02:30 on spring-forward day → 03:30); in an overlap the earlier offset wins.
     */
    fun nextTrigger(after: Instant, zone: ZoneId, time: LocalTime): Instant {
        val today = after.atZone(zone).toLocalDate()
        val candidate = ZonedDateTime.of(today, time, zone).toInstant()
        return if (candidate.isAfter(after)) candidate else ZonedDateTime.of(today.plusDays(1), time, zone).toInstant()
    }

    fun dentistTrigger(date: LocalDate, zone: ZoneId): Instant =
        date.minusDays(3).atTime(18, 0).atZone(zone).toInstant()

    /** Slot instance the reminder firing at [now] is about (the evening slot runs past midnight). */
    fun slotDate(now: Instant, zone: ZoneId): LocalDate = DayRules.slotDate(now, zone)

    /** Skip rule: a completed session already exists in [kind]'s slot of the current slot date. */
    fun alreadyBrushed(kind: ReminderKind, now: Instant, zone: ZoneId, sessions: List<BrushingRecord>): Boolean {
        val date = slotDate(now, zone)
        return sessions.any { it.completed && it.slot == kind.slot && it.slotDate == date }
    }
}
