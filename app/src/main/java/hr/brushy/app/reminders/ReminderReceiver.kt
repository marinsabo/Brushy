package hr.brushy.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import hr.brushy.app.BrushyApp
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * A reminder alarm fired: notify unless a session was already completed in that slot today
 * (PRODUCT_SPEC §12), then book the same reminder for the next day.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMIND) return
        val kind = intent.getStringExtra(EXTRA_KIND)?.let { runCatching { ReminderKind.valueOf(it) }.getOrNull() } ?: return
        val container = (context.applicationContext as BrushyApp).container
        val pending = goAsync()
        container.appScope.launch {
            try {
                val settings = container.settingsRepository.current()
                if (!settings.onboardingDone) return@launch
                val now = container.clock.now()
                val zone = container.clock.zone()
                val bookedFor = Instant.ofEpochMilli(intent.getLongExtra(EXTRA_TRIGGER_AT, now.toEpochMilli()))
                val date = ReminderRules.slotDate(bookedFor, zone)
                val sessions = container.brushingRepository.sessionsBetween(date, date.plusDays(1))
                if (!ReminderRules.muted(kind, settings.maintenanceMode) && !ReminderRules.alreadyBrushed(kind, bookedFor, zone, sessions)) {
                    NotificationHelper.show(context, kind)
                }

                // Never before the trigger we were booked for, so an early delivery can't re-book today.
                val time = if (kind == ReminderKind.MORNING) settings.morningReminder else settings.eveningReminder
                (container.reminderScheduler as? AlarmReminderScheduler)?.scheduleNext(kind, time, maxOf(now, bookedFor))
                    ?: container.reminderScheduler.schedule(settings.morningReminder, settings.eveningReminder)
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

/** Alarms don't survive reboot and need re-booking after time or time-zone changes. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in RESCHEDULE_ACTIONS) return
        val container = (context.applicationContext as BrushyApp).container
        val pending = goAsync()
        container.appScope.launch {
            try {
                val settings = container.settingsRepository.current()
                if (settings.onboardingDone) container.reminderScheduler.schedule(settings.morningReminder, settings.eveningReminder)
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
