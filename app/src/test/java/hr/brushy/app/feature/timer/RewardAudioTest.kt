package hr.brushy.app.feature.timer

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.AppContainer
import hr.brushy.app.reminders.NoOpReminderScheduler
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

@RunWith(AndroidJUnit4::class)
class RewardAudioTest {
    @Test fun audioRequiresMediaVolumeAndDndOff() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = AppContainer(context, reminderScheduler = NoOpReminderScheduler)
        val player = AudioCuePlayer(context, container.clock, container.settingsRepository, container.uiSounds)
        val audio = context.getSystemService(AudioManager::class.java)
        val notifications = context.getSystemService(NotificationManager::class.java)
        shadowOf(notifications).setNotificationPolicyAccessGranted(true)
        notifications.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
        audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 4, 0)
        assertTrue(player.deviceAllowsAudio())

        // Silent and vibrate are ringtone modes; app sounds play on media volume, like games (owner, 2026-12-04).
        audio.ringerMode = AudioManager.RINGER_MODE_SILENT
        assertTrue(player.deviceAllowsAudio())
        audio.ringerMode = AudioManager.RINGER_MODE_VIBRATE
        assertTrue(player.deviceAllowsAudio())
        audio.ringerMode = AudioManager.RINGER_MODE_NORMAL

        notifications.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        assertFalse(player.deviceAllowsAudio())
        notifications.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
        assertFalse(player.deviceAllowsAudio())
    }
}
