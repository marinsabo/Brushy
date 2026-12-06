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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

/**
 * Every app sound except Brushy's voice (docs/content/audio/generate_cues.py). Loaded once so each lands on the
 * same frame as its haptic beat. [night] is the darker bedtime twin; [vary] adds a little pitch and volume
 * jitter to sounds that repeat quickly, so a run of them doesn't sound like a machine.
 */
enum class UiSound(val resource: Int, val night: Int = resource, val vary: Boolean = false) {
    ZONE_1(R.raw.brushy_zone_1, R.raw.brushy_zone_1_night),
    ZONE_2(R.raw.brushy_zone_2, R.raw.brushy_zone_2_night),
    ZONE_3(R.raw.brushy_zone_3, R.raw.brushy_zone_3_night),
    ZONE_4(R.raw.brushy_zone_4, R.raw.brushy_zone_4_night),
    ZONE_5(R.raw.brushy_zone_5, R.raw.brushy_zone_5_night),
    ZONE_6(R.raw.brushy_zone_6, R.raw.brushy_zone_6_night),
    ZONE_7(R.raw.brushy_zone_7, R.raw.brushy_zone_7_night),
    ZONE_8(R.raw.brushy_zone_8, R.raw.brushy_zone_8_night),
    ZONE_9(R.raw.brushy_zone_9, R.raw.brushy_zone_9_night),
    HALFWAY(R.raw.brushy_halfway, R.raw.brushy_halfway_night),
    LAST_TEN(R.raw.brushy_last_ten, R.raw.brushy_last_ten_night),
    COUNTDOWN_3(R.raw.brushy_countdown_3, R.raw.brushy_countdown_3_night),
    COUNTDOWN_2(R.raw.brushy_countdown_2, R.raw.brushy_countdown_2_night),
    COUNTDOWN_1(R.raw.brushy_countdown_1, R.raw.brushy_countdown_1_night),
    FINISH(R.raw.brushy_finish),
    REWARD_CALM(R.raw.brushy_reward_calm),
    REWARD_MILESTONE(R.raw.brushy_reward_milestone),
    GOODNIGHT(R.raw.brushy_goodnight),
    QUIZ_CORRECT(R.raw.brushy_quiz_correct),
    QUIZ_CORRECT_2(R.raw.brushy_quiz_correct_2),
    QUIZ_STREAK(R.raw.brushy_quiz_streak),
    QUIZ_CORRECT_4(R.raw.brushy_quiz_correct_4),
    QUIZ_PERFECT(R.raw.brushy_quiz_perfect),
    QUIZ_WRONG(R.raw.brushy_quiz_wrong),
    COIN_TICK(R.raw.brushy_coin_tick, vary = true),
    COIN_DONE(R.raw.brushy_coin_done),
    LAB_GOOD(R.raw.brushy_lab_good),
    LAB_BAD(R.raw.brushy_lab_bad),
    TASK_CLAIM(R.raw.brushy_task_claim),
    BRUSHY_BOOP(R.raw.brushy_boop, vary = true),
    BRUSHY_GIGGLE(R.raw.brushy_giggle),
    PURCHASE(R.raw.brushy_purchase),
    EQUIP(R.raw.brushy_equip),
}

/** One loudness for every sound and voice line; the files carry the mix (PRODUCT_SPEC §3). Bedtime is about 7 dB down. */
internal const val DAY_VOLUME = 0.9f
internal const val BEDTIME_VOLUME = 0.4f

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
    /**
     * [pitch] is a playback rate (1 = as recorded), used to climb the scale while coins count up.
     * [bedtime] null follows the clock (DayRules.isBedtime), like the haptics.
     */
    fun play(sound: UiSound, bedtime: Boolean? = null, pitch: Float = 1f)

    /** How long [sound] rings, so a voice line can follow it without talking over it. */
    fun lengthMillis(sound: UiSound): Long
}

val LocalUiSounds = staticCompositionLocalOf<UiSounds> { NoUiSounds }

object NoUiSounds : UiSounds {
    override fun play(sound: UiSound, bedtime: Boolean?, pitch: Float) = Unit
    override fun lengthMillis(sound: UiSound) = 0L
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

/** C D E G A C: pitches as playback rates, so repeated sounds climb the pentatonic scale and fit any app sound. */
val pentatonicSteps = floatArrayOf(1f, 1.1225f, 1.2599f, 1.4983f, 1.6818f, 2f)

/**
 * Poking Brushy: each quick poke boops one rung higher; the fifth in a row makes him giggle and starts over.
 * [quickPokes] counts the pokes before this one that came in quick succession.
 */
fun boopSound(quickPokes: Int): Pair<UiSound, Float> =
    if (quickPokes >= 4) UiSound.BRUSHY_GIGGLE to 1f
    else UiSound.BRUSHY_BOOP to pentatonicSteps[quickPokes]

/** Timer zone chimes climb the scale: C E G C for the four quadrants, every rung of C5 to E6 and G6 in Pro pranje. */
fun zoneChime(zoneIndex: Int, pro: Boolean): UiSound {
    val step = if (pro) zoneIndex else listOf(0, 2, 3, 5)[zoneIndex.coerceIn(0, 3)]
    return UiSound.entries[UiSound.ZONE_1.ordinal + step.coerceIn(0, 8)]
}

internal class SoundPoolUiSounds(
    context: Context,
    settings: SettingsRepository,
    private val isBedtime: () -> Boolean,
) : UiSounds {
    private val app = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    // Read synchronously, so play() never waits on a coroutine hop; silent until settings have loaded.
    private val soundOn = settings.settings.map { it.brushingSound }.stateIn(scope, SharingStarted.Eagerly, false)
    private val pool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val ids = UiSound.entries.flatMap { listOf(it.resource, it.night) }.distinct()
        .associateWith { pool.load(app, it, 1) }
    private val lengths = ConcurrentHashMap<Int, Long>()

    override fun play(sound: UiSound, bedtime: Boolean?, pitch: Float) {
        if (!soundOn.value || !app.deviceAllowsAppAudio()) return
        val night = bedtime ?: isBedtime()
        var rate = pitch
        var volume = if (night) BEDTIME_VOLUME else DAY_VOLUME
        if (sound.vary) {
            rate *= 1f + Random.nextFloat() * 0.05f - 0.025f
            volume *= 0.85f + Random.nextFloat() * 0.15f
        }
        val id = ids.getValue(if (night) sound.night else sound.resource)
        pool.play(id, volume, volume, 1, 0, rate.coerceIn(0.5f, 2f))
    }

    override fun lengthMillis(sound: UiSound): Long = lengths.getOrPut(sound.resource) { wavMillis(sound.resource) }

    /** The cues are plain 16-bit PCM WAV files, so the length follows from the header and the file size. */
    private fun wavMillis(resource: Int): Long = try {
        app.resources.openRawResourceFd(resource).use { fd ->
            val header = ByteArray(44)
            fd.createInputStream().use { it.read(header) }
            val bytes = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
            val channels = bytes.getShort(22)
            val rate = bytes.getInt(24)
            val bits = bytes.getShort(34)
            (fd.length - 44) * 1000 / (rate.toLong() * channels * bits / 8)
        }
    } catch (_: Exception) {
        500L
    }
}
