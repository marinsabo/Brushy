package hr.brushy.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import hr.brushy.app.AppContainer
import hr.brushy.app.BrushyApp
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * Delivers an enabled reminder. Brushing reminders skip completed slots and book the next day.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMIND) return
        val kind = intent.getStringExtra(EXTRA_KIND)?.let { runCatching { ReminderKind.valueOf(it) }.getOrNull() } ?: return
        val container = (context.applicationContext as BrushyApp).container
        val pending = goAsync()
        container.appScope.launch {
            try {
                val trigger = intent.getLongExtra(EXTRA_TRIGGER_AT, container.clock.now().toEpochMilli())
                deliverReminder(context, container, kind, Instant.ofEpochMilli(trigger))
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_REMIND = "hr.brushy.app.action.REMIND"
        const val EXTRA_KIND = "kind"
        const val EXTRA_TRIGGER_AT = "trigger_at"
    }
}

internal suspend fun deliverReminder(context: Context, container: AppContainer, kind: ReminderKind, bookedFor: Instant) {
    val settings = container.settingsRepository.current()
    if (!settings.onboardingDone) return
    val now = container.clock.now()
    val zone = container.clock.zone()
    val schedule = settings.reminderSchedule()
    if (kind == ReminderKind.DENTIST) {
        val visit = schedule.dentistDate ?: return
        if (bookedFor == ReminderRules.dentistTrigger(visit, zone) &&
            now >= bookedFor && now.atZone(zone).toLocalDate() < visit
        ) NotificationHelper.show(context, kind)
        return
    }

    val time = schedule.time(kind) ?: return
    val date = ReminderRules.slotDate(bookedFor, zone)
    val sessions = container.brushingRepository.sessionsBetween(date, date.plusDays(1))
    val latest = container.settingsRepository.current()
    if (!latest.onboardingDone || latest.reminderSchedule().time(kind) != time) return
    if (!ReminderRules.alreadyBrushed(kind, bookedFor, zone, sessions)) NotificationHelper.show(context, kind)

    // Never before the trigger we were booked for, so an early delivery can't re-book today.
    val scheduler = container.reminderScheduler
    if (scheduler is AlarmReminderScheduler) scheduler.scheduleNext(kind, time, maxOf(now, bookedFor))
    else scheduler.schedule(latest.reminderSchedule())
}

/** Alarms don't survive reboot and need re-booking after time or time-zone changes. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in RESCHEDULE_ACTIONS) return
        val container = (context.applicationContext as BrushyApp).container
        val pending = goAsync()
        container.appScope.launch {
            try {
                val settings = container.settingsRepository.current()
                if (settings.onboardingDone) container.reminderScheduler.schedule(settings.reminderSchedule())
            } finally {
                pending.finish()
            }
        }
    }

    private companion object {
        val RESCHEDULE_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )
    }
}
