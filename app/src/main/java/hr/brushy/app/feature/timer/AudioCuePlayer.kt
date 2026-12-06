package hr.brushy.app.feature.timer

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import hr.brushy.app.R
import hr.brushy.app.core.audio.deviceAllowsAppAudio
import hr.brushy.app.core.time.Clock
import hr.brushy.app.data.repo.SettingsRepository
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
    SPIT("spit"),
}

/**
 * Brushy's spoken lines outside the brushing zones (docs/content/audio/VOICE_SCRIPT.md). Each one reads
 * aloud what the screen shows, for children who can't read it yet. A missing recording is skipped.
 */
enum class VoiceLine(val fileName: String) {
    READY("ready"),
    BRAVO_MORNING("bravo_morning"),
    BRAVO_AFTERNOON("bravo_afternoon"),
    BRAVO_EVENING("bravo_evening"),
    GOODNIGHT("goodnight"),
    TUTORIAL_HELLO("tutorial_hello"),
    TUTORIAL_TODAY("tutorial_today"),
    TUTORIAL_WEEK("tutorial_week"),
    TUTORIAL_TASKS("tutorial_tasks"),
    TUTORIAL_ZUBICI("tutorial_zubici"),
    TUTORIAL_BRUSH("tutorial_brush"),
    TUTORIAL_QUIZ_TONIGHT("tutorial_quiz_tonight"),
    TUTORIAL_QUIZ_MORNING("tutorial_quiz_morning"),
}

/** Plays cues in order. Cancelling the caller releases the active player and drops queued clips. */
internal class AudioCuePlayer(
    context: Context,
    private val clock: Clock,
    private val settings: SettingsRepository,
) {
    private val app = context.applicationContext

    suspend fun play(cues: List<AudioCue>) {
        val prefs = settings.current()
        if (!prefs.brushingSound || !deviceAllowsAudio()) return
        val evening = isEvening()
        val volume = volume(evening)
        for (cue in cues) {
            if (cue.sound != 0) playClip(cue.sound, volume, AudioAttributes.CONTENT_TYPE_SONIFICATION)
            if (prefs.brushingVoice) {
                val voice = voiceResource(cue, evening)
                if (voice != 0) playClip(voice, volume, AudioAttributes.CONTENT_TYPE_SPEECH)
            }
        }
    }

    /** One [VoiceLine], if sound and Brushy's voice are on and the recording exists. */
    suspend fun say(line: VoiceLine) {
        val prefs = settings.current()
        if (!prefs.brushingSound || !prefs.brushingVoice || !deviceAllowsAudio()) return
        val resource = rawVoice("brushy_voice_${line.fileName}")
        if (resource != 0) playClip(resource, volume(isEvening()), AudioAttributes.CONTENT_TYPE_SPEECH)
    }

    private fun isEvening() = clock.now().atZone(clock.zone()).hour >= 21

    private fun volume(evening: Boolean) = if (evening) 0.45f else 0.9f

    suspend fun playReward(feedback: RewardFeedback) {
        if (feedback.volume == 0f || !settings.current().brushingSound) return
        val resource = when {
            feedback.bedtime -> R.raw.brushy_reward_calm
            feedback.event.intensity == RewardIntensity.MILESTONE -> R.raw.brushy_reward_milestone
            else -> R.raw.brushy_finish
        }
        playClip(resource, feedback.volume, AudioAttributes.CONTENT_TYPE_SONIFICATION)
    }

    internal fun deviceAllowsAudio(): Boolean = app.deviceAllowsAppAudio()

    private fun voiceResource(cue: AudioCue, evening: Boolean): Int {
        val set = if (evening) "evening" else "day"
        return rawVoice("brushy_voice_${set}_${cue.voiceName}")
    }

    @SuppressLint("DiscouragedApi") // Recordings can be added to res/raw without a code change.
    private fun rawVoice(name: String): Int = app.resources.getIdentifier(name, "raw", app.packageName)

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
