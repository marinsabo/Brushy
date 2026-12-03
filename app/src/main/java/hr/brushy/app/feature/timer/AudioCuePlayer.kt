package hr.brushy.app.feature.timer

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import hr.brushy.app.R
import hr.brushy.app.core.time.Clock
import hr.brushy.app.data.repo.SettingsRepository
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.domain.reward.RewardIntensity
import java.io.IOException
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

enum class AudioCue(val voiceName: String, val sound: Int = 0) {
    START("start", R.raw.brushy_chime),
    UPPER_LEFT("upper_left", R.raw.brushy_chime),
    LOWER_RIGHT("lower_right", R.raw.brushy_chime),
    LOWER_LEFT("lower_left", R.raw.brushy_chime),
    PRO_INNER("pro_inner", R.raw.brushy_chime),
    PRO_FINISH("pro_finish", R.raw.brushy_chime),
    HALFWAY("halfway"),
    LAST_TEN("last_ten"),
    FINISH("finish", R.raw.brushy_finish),
}

/** Plays cues in order. Cancelling the caller releases the active player and drops queued clips. */
internal class AudioCuePlayer(
    context: Context,
    private val clock: Clock,
    private val settings: SettingsRepository,
) {
    private val app = context.applicationContext
    private val audio = app.getSystemService(AudioManager::class.java)
    private val notifications = app.getSystemService(NotificationManager::class.java)

    suspend fun play(cues: List<AudioCue>) {
        val prefs = settings.current()
        if (!prefs.brushingSound || !deviceAllowsAudio()) return
        val evening = clock.now().atZone(clock.zone()).hour >= 21
        val volume = if (evening) 0.22f else 0.45f
        for (cue in cues) {
            if (cue.sound != 0) playClip(cue.sound, volume, AudioAttributes.CONTENT_TYPE_SONIFICATION)
            if (prefs.brushingVoice) {
                val voice = voiceResource(cue, evening)
                if (voice != 0) playClip(voice, volume, AudioAttributes.CONTENT_TYPE_SPEECH)
            }
        }
    }

    suspend fun playReward(feedback: RewardFeedback) {
        if (feedback.volume == 0f || !settings.current().brushingSound) return
        val resource = when {
            feedback.bedtime -> R.raw.brushy_reward_calm
            feedback.event.intensity == RewardIntensity.MILESTONE -> R.raw.brushy_reward_milestone
            else -> R.raw.brushy_finish
        }
        playClip(resource, feedback.volume, AudioAttributes.CONTENT_TYPE_SONIFICATION)
        if (feedback.event in BrushingRewards && settings.current().brushingVoice) {
            val voice = voiceResource(AudioCue.FINISH, feedback.bedtime)
            if (voice != 0) playClip(voice, feedback.volume, AudioAttributes.CONTENT_TYPE_SPEECH)
        }
    }

    internal fun deviceAllowsAudio(): Boolean =
        audio.ringerMode == AudioManager.RINGER_MODE_NORMAL &&
            !audio.isStreamMute(AudioManager.STREAM_MUSIC) &&
            audio.getStreamVolume(AudioManager.STREAM_MUSIC) > 0 &&
            notifications.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_ALL

    @SuppressLint("DiscouragedApi") // Recordings can be added to res/raw without a code change.
    private fun voiceResource(cue: AudioCue, evening: Boolean): Int {
        val set = if (evening) "evening" else "day"
        return app.resources.getIdentifier("brushy_voice_${set}_${cue.voiceName}", "raw", app.packageName)
    }

    private suspend fun playClip(resource: Int, volume: Float, contentType: Int) {
        if (!deviceAllowsAudio()) return
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(contentType)
            .build()
        val player = MediaPlayer()
        try {
            player.setAudioAttributes(attributes)
            app.resources.openRawResourceFd(resource).use { fd ->
                player.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
            player.setVolume(volume, volume)
            suspendCancellableCoroutine { continuation ->
                player.setOnCompletionListener {
                    if (continuation.isActive) continuation.resume(Unit)
                }
                player.setOnErrorListener { _, _, _ ->
                    if (continuation.isActive) continuation.resume(Unit)
                    true
                }
                player.setOnPreparedListener {
                    if (continuation.isActive) {
                        if (deviceAllowsAudio()) player.start() else continuation.resume(Unit)
                    }
                }
                player.prepareAsync()
            }
        } catch (_: IOException) {
            // An unreadable recording should not interrupt brushing.
        } catch (_: IllegalStateException) {
            // A media service failure should not interrupt brushing.
        } finally {
            player.release()
        }
    }
}


private val BrushingRewards = setOf(RewardEvent.FINISHED_BRUSHING, RewardEvent.STREAK, RewardEvent.JOURNEY_STOP)
