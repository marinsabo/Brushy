package hr.brushy.app.core.audio

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import androidx.compose.runtime.staticCompositionLocalOf
import hr.brushy.app.R
import hr.brushy.app.data.repo.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Short sounds for moments outside brushing. Loaded once so they land on the same frame as the haptic beat. */
enum class UiSound(val resource: Int) {
    QUIZ_CORRECT(R.raw.brushy_quiz_correct),
    QUIZ_CORRECT_2(R.raw.brushy_quiz_correct_2),
    QUIZ_STREAK(R.raw.brushy_quiz_streak),
    QUIZ_CORRECT_4(R.raw.brushy_quiz_correct_4),
    QUIZ_PERFECT(R.raw.brushy_quiz_perfect),
    QUIZ_WRONG(R.raw.brushy_quiz_wrong),
    COIN_TICK(R.raw.brushy_coin_tick),
    COIN_DONE(R.raw.brushy_coin_done),
    LAB_GOOD(R.raw.brushy_lab_good),
    LAB_BAD(R.raw.brushy_lab_bad),
    TASK_CLAIM(R.raw.brushy_task_claim),
    BRUSHY_BOOP(R.raw.brushy_boop),
    PURCHASE(R.raw.brushy_purchase),
    EQUIP(R.raw.brushy_equip),
}

/**
 * Sound follows the parent's sound switch, Do Not Disturb and media volume (PRODUCT_SPEC §3).
 * The ringer's silent mode is a ringtone setting, so app sounds still play on media volume, like games.
 */
internal fun Context.deviceAllowsAppAudio(): Boolean {
    val audio = getSystemService(AudioManager::class.java)
    val notifications = getSystemService(NotificationManager::class.java)
    return !audio.isStreamMute(AudioManager.STREAM_MUSIC) &&
        audio.getStreamVolume(AudioManager.STREAM_MUSIC) > 0 &&
        notifications.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_ALL
}

interface UiSounds {
    /** [pitch] is a playback rate (1 = as recorded), used to climb the scale while coins count up. */
    fun play(sound: UiSound, bedtime: Boolean = false, pitch: Float = 1f)
}

val LocalUiSounds = staticCompositionLocalOf<UiSounds> { NoUiSounds }

object NoUiSounds : UiSounds {
    override fun play(sound: UiSound, bedtime: Boolean, pitch: Float) = Unit
}

/**
 * A run of right answers climbs the C major chord one rung per answer (C-E, E-G, G-C, C-E, E-G-C), so the
 * 3rd lands on C an octave up (QUIZ_STREAK, with Brushy's cheer) and the 5th, a perfect quiz, on C two
 * octaves up (QUIZ_PERFECT). A wrong answer starts over; a run that stops mid-climb is resolved by the
 * end-of-quiz jingle.
 */
fun rightAnswerSound(inARow: Int): UiSound = when {
    inARow <= 1 -> UiSound.QUIZ_CORRECT
    inARow == 2 -> UiSound.QUIZ_CORRECT_2
    inARow == 3 -> UiSound.QUIZ_STREAK
    inARow == 4 -> UiSound.QUIZ_CORRECT_4
    else -> UiSound.QUIZ_PERFECT
}

internal class SoundPoolUiSounds(context: Context, private val settings: SettingsRepository) : UiSounds {
    private val app = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val ids = UiSound.entries.associateWith { pool.load(app, it.resource, 1) }

    override fun play(sound: UiSound, bedtime: Boolean, pitch: Float) {
        scope.launch {
            if (!settings.current().brushingSound || !app.deviceAllowsAppAudio()) return@launch
            val volume = if (bedtime) 0.3f else 0.85f
            pool.play(ids.getValue(sound), volume, volume, 1, 0, pitch)
        }
    }
}
