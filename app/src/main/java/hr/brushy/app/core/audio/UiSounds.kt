package hr.brushy.app.core.audio

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import hr.brushy.app.R
import hr.brushy.app.data.repo.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Short sounds for moments outside brushing. Loaded once so they land on the same frame as the haptic beat. */
enum class UiSound(val resource: Int) {
    QUIZ_CORRECT(R.raw.brushy_quiz_correct),
    QUIZ_WRONG(R.raw.brushy_quiz_wrong),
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
    /** [step] transposes up the pentatonic scale (0 = as recorded), used for a run of right answers. */
    fun play(sound: UiSound, bedtime: Boolean = false, step: Int = 0)
}

object NoUiSounds : UiSounds {
    override fun play(sound: UiSound, bedtime: Boolean, step: Int) = Unit
}

/** C → D → E: whole tone, then major third, so a run of right answers climbs and stays in key. */
internal fun pentatonicRate(step: Int): Float = when (step.coerceIn(0, 2)) {
    0 -> 1f
    1 -> 1.1225f
    else -> 1.2599f
}

internal class SoundPoolUiSounds(context: Context, private val settings: SettingsRepository) : UiSounds {
    private val app = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val pool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val ids = UiSound.entries.associateWith { pool.load(app, it.resource, 1) }

    override fun play(sound: UiSound, bedtime: Boolean, step: Int) {
        scope.launch {
            if (!settings.current().brushingSound || !app.deviceAllowsAppAudio()) return@launch
            val volume = if (bedtime) 0.14f else 0.4f
            pool.play(ids.getValue(sound), volume, volume, 1, 0, pentatonicRate(step))
        }
    }
}
