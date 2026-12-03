package hr.brushy.app.reminders

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import hr.brushy.app.core.time.Clock
import hr.brushy.app.data.prefs.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalTime

/**
 * AlarmManager reminders. Exact (`setExactAndAllowWhileIdle`) when the system allows exact alarms,
 * otherwise an inexact ten-minute window — the app never requests SCHEDULE_EXACT_ALARM /
 * USE_EXACT_ALARM (PRODUCT_SPEC §12). Each alarm is one-shot; [ReminderReceiver] books the next day.
 */
class AlarmReminderScheduler(private val context: Context, private val clock: Clock) : ReminderScheduler {
    private val alarms: AlarmManager get() = context.getSystemService(AlarmManager::class.java)

    override fun schedule(schedule: ReminderSchedule) {
        val now = clock.now()
        for (kind in ReminderKind.entries) {
            val at = if (kind == ReminderKind.DENTIST) {
                schedule.dentistDate?.let { ReminderRules.dentistTrigger(it, clock.zone()) }?.takeIf { it > now }
            } else {
                schedule.time(kind)?.let { ReminderRules.nextTrigger(now, clock.zone(), it) }
            }
            if (at == null) {
                alarms.cancel(pendingIntent(kind))
                if (kind != ReminderKind.DENTIST || schedule.dentistDate == null) NotificationHelper.cancel(context, kind)
            } else {
                book(kind, at)
            }
        }
    }

    override fun cancelAll() = ReminderKind.entries.forEach(::cancel)

    private fun cancel(kind: ReminderKind) {
        alarms.cancel(pendingIntent(kind))
        NotificationHelper.cancel(context, kind)
    }

    /** Books the next daily reminder after this delivery. */
    fun scheduleNext(kind: ReminderKind, time: LocalTime, after: Instant) {
        book(kind, ReminderRules.nextTrigger(after, clock.zone(), time))
    }

    @SuppressLint("MissingPermission") // Exact alarms are gated by canScheduleExact().
    private fun book(kind: ReminderKind, at: Instant) {
        val pi = pendingIntent(kind, at)
        val manager = alarms
        if (canScheduleExact(manager)) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toEpochMilli(), pi)
        } else {
            manager.setWindow(AlarmManager.RTC_WAKEUP, at.toEpochMilli(), 10 * 60 * 1000L, pi)
        }
    }

    private fun canScheduleExact(manager: AlarmManager) =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()

    private fun pendingIntent(kind: ReminderKind, at: Instant? = null): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(ReminderReceiver.ACTION_REMIND)
            .putExtra(ReminderReceiver.EXTRA_KIND, kind.name)
        at?.let { intent.putExtra(ReminderReceiver.EXTRA_TRIGGER_AT, it.toEpochMilli()) }
        return PendingIntent.getBroadcast(
            context, kind.requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

/**
 * Keeps the alarms in line with the settings: observed once in the app scope, it schedules enabled
 * reminders whenever onboarding is done and a reminder setting changes (also on every app start), and cancels
 * them when the data was wiped (a fresh install has nothing to cancel).
 */
fun CoroutineScope.launchReminderSync(settings: Flow<AppSettings>, scheduler: ReminderScheduler): Job = launch {
    var scheduled = false
    settings
        .map { it.onboardingDone to it.reminderSchedule() }
        .distinctUntilChanged()
        .collect { (done, schedule) ->
            when {
                done -> scheduler.schedule(schedule)
                scheduled -> scheduler.cancelAll()
            }
            scheduled = done
        }
}
