package hr.brushy.app.reminders

import java.time.LocalTime

/**
 * Morning/evening brushing reminders (PRODUCT_SPEC §12). The Reminders department provides the
 * AlarmManager implementation (+ receivers) and swaps it in `AppContainer`.
 */
interface ReminderScheduler {
    /** (Re)schedules both daily reminders; replaces any previous schedule. */
    fun schedule(morning: LocalTime, evening: LocalTime)
    fun cancelAll()
}

/** Placeholder until reminders are implemented. */
object NoOpReminderScheduler : ReminderScheduler {
    override fun schedule(morning: LocalTime, evening: LocalTime) = Unit
    override fun cancelAll() = Unit
}
