package hr.brushy.app.reminders

import hr.brushy.app.data.prefs.AppSettings
import java.time.LocalDate
import java.time.LocalTime

data class ReminderSchedule(
    val morning: LocalTime?,
    val evening: LocalTime?,
    val dentistDate: LocalDate? = null,
) {
    fun time(kind: ReminderKind): LocalTime? = when (kind) {
        ReminderKind.MORNING -> morning
        ReminderKind.EVENING -> evening
        ReminderKind.DENTIST -> null
    }
}

fun AppSettings.reminderSchedule() = ReminderSchedule(
    morningReminder.takeIf { morningReminderEnabled && !maintenanceMode },
    eveningReminder.takeIf { eveningReminderEnabled },
    dentistDate.takeIf { dentistReminderEnabled && !maintenanceMode },
)

interface ReminderScheduler {
    /** Replaces the schedule, cancelling alarms for disabled reminders. */
    fun schedule(schedule: ReminderSchedule)
    fun cancelAll()
}

object NoOpReminderScheduler : ReminderScheduler {
    override fun schedule(schedule: ReminderSchedule) = Unit
    override fun cancelAll() = Unit
}
