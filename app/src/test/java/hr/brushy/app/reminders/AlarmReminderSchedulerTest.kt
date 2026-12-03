package hr.brushy.app.reminders

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.LocaleList
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.R
import hr.brushy.app.navigation.Route
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.ZAGREB
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowAlarmManager
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class AlarmReminderSchedulerTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val clock = FakeClock.at(LocalDateTime.parse("2026-12-01T09:00"))
    private val alarms = shadowOf(context.getSystemService(AlarmManager::class.java))

    private fun at(s: String) = LocalDateTime.parse(s).atZone(ZAGREB).toInstant().toEpochMilli()

    @Test fun schedulesBothAtNextOccurrence() {
        AlarmReminderScheduler(context, clock).schedule(ReminderSchedule(LocalTime.of(8, 0), LocalTime.of(20, 0)))
        val times = alarms.scheduledAlarms.map { it.triggerAtMs }.sorted()
        assertEquals(listOf(at("2026-12-01T20:00"), at("2026-12-02T08:00")), times)
        assertTrue(alarms.scheduledAlarms.all { it.type == AlarmManager.RTC_WAKEUP })
    }

    @Test fun withoutExactAlarmPermissionStillSchedulesInexact() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
        try {
            AlarmReminderScheduler(context, clock).schedule(ReminderSchedule(LocalTime.of(8, 0), LocalTime.of(20, 0)))
            assertEquals(listOf(600_000L, 600_000L), alarms.scheduledAlarms.map { it.windowLengthMs })
        } finally {
            ShadowAlarmManager.setCanScheduleExactAlarms(true)
        }
    }

    @Test fun rescheduleReplacesAndCancelAllClears() {
        val scheduler = AlarmReminderScheduler(context, clock)
        scheduler.schedule(ReminderSchedule(LocalTime.of(8, 0), LocalTime.of(20, 0)))
        scheduler.schedule(ReminderSchedule(LocalTime.of(7, 30), LocalTime.of(19, 0)))
        assertEquals(listOf(at("2026-12-01T19:00"), at("2026-12-02T07:30")), alarms.scheduledAlarms.map { it.triggerAtMs }.sorted())
        scheduler.cancelAll()
        assertTrue(alarms.scheduledAlarms.isEmpty())
    }

    @Test fun independentSwitchesCancelOnlyTheirAlarms() {
        val scheduler = AlarmReminderScheduler(context, clock)
        val morning = LocalTime.of(8, 0)
        val evening = LocalTime.of(20, 0)
        val schedule = ReminderSchedule(morning, evening, LocalDate.parse("2026-12-06"))
        scheduler.schedule(schedule)
        assertEquals(
            listOf(at("2026-12-01T20:00"), at("2026-12-02T08:00"), at("2026-12-03T18:00")),
            alarms.scheduledAlarms.map { it.triggerAtMs }.sorted(),
        )
        scheduler.schedule(schedule.copy(morning = null))
        assertEquals(
            listOf(at("2026-12-01T20:00"), at("2026-12-03T18:00")),
            alarms.scheduledAlarms.map { it.triggerAtMs }.sorted(),
        )
        scheduler.schedule(schedule.copy(evening = null, dentistDate = null))
        assertEquals(listOf(at("2026-12-02T08:00")), alarms.scheduledAlarms.map { it.triggerAtMs })
    }

    @Test fun dentistNotificationOpensTheAppOnTheSameChannel() {
        NotificationHelper.show(context, ReminderKind.DENTIST)
        val manager = context.getSystemService(NotificationManager::class.java)
        val posted = shadowOf(manager).allNotifications.single()
        assertEquals(NotificationHelper.CHANNEL_ID, posted.channelId)
        assertEquals(context.getString(R.string.reminders_dentist), shadowOf(posted).contentText)
        assertEquals(null, shadowOf(posted.contentIntent).savedIntent.getStringExtra(Route.EXTRA_OPEN))
    }

    @Test fun manifestRoutesBootAndClockChangesToRescheduler() {
        listOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED).forEach { action ->
            val receivers = context.packageManager.queryBroadcastReceivers(Intent(action).setPackage(context.packageName), 0)
            assertTrue(action, receivers.any { it.activityInfo.name == BootReceiver::class.java.name })
        }
    }

    @Test fun notificationUsesChannelCopyAndOpensTimer() {
        val receiverContext = context.createConfigurationContext(Configuration().apply {
            setLocales(LocaleList.forLanguageTags("en"))
        })
        NotificationHelper.show(receiverContext, ReminderKind.MORNING)
        val manager = context.getSystemService(NotificationManager::class.java)
        assertEquals(context.getString(R.string.reminders_channel), manager.getNotificationChannel(NotificationHelper.CHANNEL_ID).name)
        val posted = shadowOf(manager).allNotifications.single()
        assertEquals(R.drawable.ic_stat_brushy, posted.smallIcon.resId)
        assertEquals("Dobro jutro! ☀️ Vrijeme je za jutarnje pranje zuba s Brushyjem.", shadowOf(posted).contentText)
        val tap = shadowOf(posted.contentIntent).savedIntent
        assertEquals(Route.OPEN_TIMER, tap.getStringExtra(Route.EXTRA_OPEN))
    }
}
