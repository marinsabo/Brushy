package hr.brushy.app.reminders

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import hr.brushy.app.MainActivity
import hr.brushy.app.R
import hr.brushy.app.navigation.Route

/** Reminder notifications on the "Podsjetnici" channel. */
object NotificationHelper {
    const val CHANNEL_ID = "reminders"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, context.applicationContext.getString(R.string.reminders_channel), NotificationManager.IMPORTANCE_DEFAULT),
        )
    }

    /** Posts [kind]'s reminder; silently nothing when the parent didn't allow notifications. */
    @SuppressLint("MissingPermission") // Checked via areNotificationsEnabled (POST_NOTIFICATIONS on 33+).
    fun show(context: Context, kind: ReminderKind) {
        val notifications = NotificationManagerCompat.from(context)
        if (!notifications.areNotificationsEnabled()) return
        ensureChannel(context)
        val text = context.applicationContext.getString(when (kind) {
            ReminderKind.MORNING -> R.string.reminders_morning
            ReminderKind.EVENING -> R.string.reminders_evening
            ReminderKind.DENTIST -> R.string.reminders_dentist
        })
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_brushy)
            .setContentTitle(context.applicationContext.getString(R.string.app_name))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openApp(context, kind))
            .setVisibility(if (kind == ReminderKind.DENTIST) NotificationCompat.VISIBILITY_SECRET else NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
        notifications.notify(kind.requestCode, notification)
    }

    fun cancel(context: Context, kind: ReminderKind) {
        NotificationManagerCompat.from(context).cancel(kind.requestCode)
    }

    private fun openApp(context: Context, kind: ReminderKind): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (kind != ReminderKind.DENTIST) intent.putExtra(Route.EXTRA_OPEN, Route.OPEN_TIMER)
        return PendingIntent.getActivity(context, kind.requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
}
