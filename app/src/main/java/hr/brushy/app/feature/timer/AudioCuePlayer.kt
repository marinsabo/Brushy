package hr.brushy.app.feature.timer

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.AssetFileDescriptor
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import hr.brushy.app.core.audio.BEDTIME_VOLUME
import hr.brushy.app.core.audio.DAY_VOLUME
import hr.brushy.app.core.audio.UiSound
import hr.brushy.app.core.audio.UiSounds
import hr.brushy.app.core.audio.deviceAllowsAppAudio
import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.data.repo.SettingsRepository
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.domain.reward.RewardIntensity
import java.io.IOException
import kotlin.coroutines.resume
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine

/** Brushy's spoken timer lines. Zone lines follow the zone chime; halfway and ten seconds left have a sound of their own. */
enum class AudioCue(val voiceName: String, val sound: UiSound? = null) {
    START("start"),
    UPPER_LEFT("upper_left"),
    LOWER_RIGHT("lower_right"),
    LOWER_LEFT("lower_left"),
    PRO_INNER("pro_inner"),
    PRO_FINISH("pro_finish"),
    HALFWAY("halfway", UiSound.HALFWAY),
    LAST_TEN("last_ten", UiSound.LAST_TEN),
}

/** What the timer plays at one moment: [sound] (a zone chime or a countdown tick) first, then [cues] in order. */
data class TimerAudio(val sound: UiSound? = null, val cues: List<AudioCue> = emptyList())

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

/**
 * Plays timer audio in order: sounds come from the preloaded [sounds] pool, so they land on the zone change,
 * and voice lines from a player that ducks other apps' audio. Cancelling the caller releases the active
 * player and drops queued clips.
 */
internal class AudioCuePlayer(
    context: Context,
    private val clock: Clock,
    private val settings: SettingsRepository,
    private val sounds: UiSounds,
) {
    private val app = context.applicationContext

    suspend fun play(audio: TimerAudio) {
        val prefs = settings.current()
        if (!prefs.brushingSound || !deviceAllowsAudio()) return
        val bedtime = isBedtime()
        val volume = volume(bedtime)
        audio.sound?.let { sound(it, bedtime) }
        for (cue in audio.cues) {
            cue.sound?.let { sound(it, bedtime) }
            if (prefs.brushingVoice) {
                val voice = voiceResource(cue, bedtime)
                if (voice != 0) playClip({ app.resources.openRawResourceFd(voice) }, volume, AudioAttributes.CONTENT_TYPE_SPEECH)
            }
        }
    }

    /** Plays [sound] and waits until it has mostly rung out, so the next line starts on its tail. */
    private suspend fun sound(sound: UiSound, bedtime: Boolean) {
        sounds.play(sound, bedtime)
        delay(sounds.lengthMillis(sound) * 3 / 4)
    }

    /** One [VoiceLine], if sound and Brushy's voice are on and the recording exists. */
    suspend fun say(line: VoiceLine) {
        val prefs = settings.current()
        if (!prefs.brushingSound || !prefs.brushingVoice || !deviceAllowsAudio()) return
        val resource = rawVoice("brushy_voice_${line.fileName}")
        if (resource != 0) playClip({ app.resources.openRawResourceFd(resource) }, volume(isBedtime()), AudioAttributes.CONTENT_TYPE_SPEECH)
    }

    /** A quiz story panel read aloud (`content/<path>`), under the same switches as Brushy's voice; silent when missing. */
    suspend fun sayStory(path: String) {
        val prefs = settings.current()
        if (!prefs.brushingSound || !prefs.brushingVoice || !deviceAllowsAudio()) return
        playClip({ app.assets.openFd("content/$path") }, volume(isBedtime()), AudioAttributes.CONTENT_TYPE_SPEECH)
    }

    /** [sound] first, then [line], so the two never talk over each other (the sleep screen). */
    suspend fun say(sound: UiSound, line: VoiceLine) {
        if (!settings.current().brushingSound) return
        sound(sound, isBedtime())
        say(line)
    }

    /** The same evening as BRAVO's "Laku noć" and the soft haptics (DayRules.isBedtime). */
    private fun isBedtime() = DayRules.isBedtime(clock.now().atZone(clock.zone()).toLocalTime())

    private fun volume(bedtime: Boolean) = if (bedtime) BEDTIME_VOLUME else DAY_VOLUME

    /** Brushy's motif for a finished brushing (calm at bedtime) or the fanfare for a milestone; returns when it has rung. */
    suspend fun playReward(feedback: RewardFeedback) {
        if (feedback.event.intensity == RewardIntensity.LIGHT || !settings.current().brushingSound) return
        val sound = when {
            feedback.bedtime -> UiSound.REWARD_CALM
            feedback.event.intensity == RewardIntensity.MILESTONE -> UiSound.REWARD_MILESTONE
            else -> UiSound.FINISH
        }
        sounds.play(sound, feedback.bedtime)
        delay(sounds.lengthMillis(sound))
    }

    internal fun deviceAllowsAudio(): Boolean = app.deviceAllowsAppAudio()

    private fun voiceResource(cue: AudioCue, bedtime: Boolean): Int {
        val set = if (bedtime) "evening" else "day"
        return rawVoice("brushy_voice_${set}_${cue.voiceName}")
    }

    @SuppressLint("DiscouragedApi") // Recordings can be added to res/raw without a code change.
    private fun rawVoice(name: String): Int = app.resources.getIdentifier(name, "raw", app.packageName)

    private suspend fun playClip(open: () -> AssetFileDescriptor, volume: Float, contentType: Int) {
        if (!deviceAllowsAudio()) return
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(contentType)
            .build()
        val player = MediaPlayer()
        // Speech asks other apps (the child's music) to duck for the line; the system lowers or pauses them.
        val focus = if (contentType == AudioAttributes.CONTENT_TYPE_SPEECH) {
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).setAudioAttributes(attributes).build()
        } else null
        val audio = app.getSystemService(AudioManager::class.java)
        try {
            focus?.let { audio.requestAudioFocus(it) }
            player.setAudioAttributes(attributes)
            open().use { fd ->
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
            focus?.let { audio.abandonAudioFocusRequest(it) }
        }
    }
}
