package hr.brushy.app.core.haptics

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import hr.brushy.app.core.haptics.HapticPattern.*

internal enum class HapticTier { COMPOSITION, PRESET, AMPLITUDE, ON_OFF, VIEW, SILENT }

internal class HapticCapabilities(
    val sdk: Int,
    val vibrator: Boolean,
    val amplitude: Boolean,
    val primitives: Set<Primitive>,
    val permission: Boolean = true,
    /** Predefined effects the vibrator reports as supported (API 29+). */
    val presets: Set<Preset> = emptySet(),
) {
    fun tier(spec: PatternSpec): HapticTier = when {
        !vibrator -> HapticTier.SILENT
        permission && sdk >= 30 && spec.beats.isNotEmpty() &&
            spec.beats.all { sdk >= it.primitive.minSdk && it.primitive in primitives } -> HapticTier.COMPOSITION
        // A deliberately empty preset (KEY_UP) stays quiet on preset-only devices.
        permission && sdk >= 29 && presets.isNotEmpty() && spec.presets.isEmpty() -> HapticTier.SILENT
        permission && sdk >= 29 && presets.isNotEmpty() && spec.presets.isNotEmpty() &&
            spec.presets.all { it.preset == Preset.TEXTURE || it.preset in presets } -> HapticTier.PRESET
        permission && amplitude && spec.pulses.isNotEmpty() -> HapticTier.AMPLITUDE
        permission && spec.onOff.isNotEmpty() -> HapticTier.ON_OFF
        spec.feedback.isNotEmpty() -> HapticTier.VIEW
        else -> HapticTier.SILENT
    }
}

@Suppress("DEPRECATION")
internal class AndroidHaptics(
    private val context: Context,
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        context.getSystemService(Vibrator::class.java)
    },
    private val capabilities: HapticCapabilities = HapticCapabilities(
        Build.VERSION.SDK_INT,
        vibrator?.hasVibrator() == true,
        vibrator?.hasAmplitudeControl() == true,
        Primitive.entries.filter {
            Build.VERSION.SDK_INT >= 30 && Build.VERSION.SDK_INT >= it.minSdk &&
                vibrator?.areAllPrimitivesSupported(it.id) == true
        }.toSet(),
        context.checkSelfPermission(Manifest.permission.VIBRATE) == PackageManager.PERMISSION_GRANTED,
        if (Build.VERSION.SDK_INT >= 30 && vibrator != null) {
            Preset.entries.filter {
                it != Preset.TEXTURE &&
                    vibrator.areAllEffectsSupported(it.effectId) == Vibrator.VIBRATION_EFFECT_SUPPORT_YES
            }.toSet()
        } else emptySet(),
    ),
    private val defaultMood: () -> HapticMood = { HapticMood.NORMAL },
    private val uptime: () -> Long = SystemClock::uptimeMillis,
) : Haptics {
    private val power = context.getSystemService(PowerManager::class.java)
    private var view: View? = null
    private var enabled = false
    private val handler = Handler(Looper.getMainLooper())
    private val lastPlayed = mutableMapOf<HapticPattern, Long>()
    private var segmentStep = 0
    private val tiers = buildMap {
        for (pattern in HapticPattern.entries) for (mood in HapticMood.entries)
            for (bar in listOf(false, true)) for (reduced in listOf(false, true)) {
                val key = Variant(pattern, mood, bar, reduced)
                put(key, capabilities.tier(score(key, 0f)))
            }
    }

    private data class Variant(val pattern: HapticPattern, val mood: HapticMood, val bar: Boolean, val reduced: Boolean)

    private fun score(key: Variant, value: Float): PatternSpec {
        val base = HapticScore.spec(key.pattern, value, key.bar)
        val quiet = if (key.mood == HapticMood.EVENING) base.evening(key.pattern) else base
        return if (key.reduced && (key.pattern in rewards || key.pattern == COUNT_DONE)) quiet.reduced() else quiet
    }

    fun attach(view: View) {
        this.view = view
        enabled = false
    }

    fun detach(view: View) {
        if (this.view === view) {
            this.view = null
            cancel()
        }
    }

    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
        if (!enabled) cancel()
    }

    private fun allowed() = view != null && enabled && capabilities.vibrator && power?.isInteractive != false &&
        Settings.System.getInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0

    override fun play(pattern: HapticPattern, value: Float, mood: HapticMood?, bar: Boolean, withCountUp: Boolean) {
        runCatching { play(pattern, value, mood ?: defaultMood(), bar, forceView = false, withCountUp = withCountUp) }
    }

    fun diagnostics() = buildString {
        appendLine("hasVibrator = ${capabilities.vibrator}")
        appendLine("hasAmplitudeControl = ${capabilities.amplitude}")
        Primitive.entries.forEach { appendLine("${it.name} = ${it in capabilities.primitives}") }
        appendLine("presets = ${capabilities.presets.joinToString()}")
    }

    fun tier(pattern: HapticPattern, mood: HapticMood) = tiers.getValue(Variant(pattern, mood, false, false))

    fun play(pattern: HapticPattern, value: Float, mood: HapticMood, bar: Boolean, forceView: Boolean, withCountUp: Boolean = false) {
        runCatching {
            if (!allowed()) return
            val reduced = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
            if (pattern == COUNT_TICK && (reduced || mood == HapticMood.EVENING)) return
            val now = uptime()
            val interval = if (pattern == COUNT_TICK) 60 else 40
            if (lastPlayed[pattern]?.let { now - it < interval } == true) return
            lastPlayed[pattern] = now
            if (pattern == COUNT_DONE) segmentStep = 0
            val key = Variant(pattern, mood, bar, reduced)
            val full = score(key, value)
            // The value animation supplies the middle beats and COUNT_DONE supplies the landing.
            val spec = if (withCountUp && !reduced) {
                full.copy(beats = full.beats.take(1), pulses = full.pulses.take(1),
                    onOff = full.onOff.take(1), feedback = full.feedback.take(1))
            } else full
            val tier = if (forceView) {
                if (spec.feedback.isEmpty()) HapticTier.SILENT else HapticTier.VIEW
            } else tiers.getValue(key)
            when (tier) {
                HapticTier.COMPOSITION -> if (Build.VERSION.SDK_INT >= 30) {
                    val composition = VibrationEffect.startComposition()
                    spec.beats.forEach { composition.addPrimitive(it.primitive.id, it.scale, it.gap) }
                    vibrate(composition.compose())
                }
                HapticTier.PRESET -> {
                    var at = 0L
                    spec.presets.forEachIndexed { index, step ->
                        at += step.gap
                        if (index == 0) playPreset(step.preset)
                        else handler.postDelayed({ runCatching { if (allowed()) playPreset(step.preset) } }, at)
                    }
                }
                HapticTier.AMPLITUDE -> {
                    val timings = spec.pulses.flatMap { listOf(it.gap.toLong(), it.length.toLong()) }.toLongArray()
                    val amplitudes = spec.pulses.flatMap { listOf(0, it.amplitude) }.toIntArray()
                    vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                }
                HapticTier.ON_OFF -> vibrate(
                    VibrationEffect.createWaveform((listOf(0) + spec.onOff).map(Int::toLong).toLongArray(), -1)
                )
                HapticTier.VIEW -> {
                    if (pattern == COUNT_TICK && capabilities.sdk < 34 && ++segmentStep % 2 != 0) return
                    spec.feedback.forEachIndexed { index, feedback ->
                        if (index == 0) perform(feedback)
                        else handler.postDelayed({ runCatching { if (allowed()) perform(feedback) } }, 150L * index)
                    }
                }
                HapticTier.SILENT -> Unit
            }
        }
    }

    private fun vibrate(effect: VibrationEffect) {
        if (Build.VERSION.SDK_INT >= 33) {
            vibrator?.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH))
        } else {
            vibrator?.vibrate(effect, AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build())
        }
    }

    private fun playPreset(preset: Preset) {
        if (preset == Preset.TEXTURE) view?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        else if (Build.VERSION.SDK_INT >= 29) vibrate(VibrationEffect.createPredefined(preset.effectId))
    }

    private fun perform(feedback: Feedback) {
        val sdk = capabilities.sdk
        val constant = when (feedback) {
            Feedback.DOWN -> HapticFeedbackConstants.VIRTUAL_KEY
            Feedback.UP -> if (sdk >= 27) HapticFeedbackConstants.VIRTUAL_KEY_RELEASE else return
            Feedback.CONTEXT -> HapticFeedbackConstants.CONTEXT_CLICK
            Feedback.ON -> if (sdk >= 34) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.CONTEXT_CLICK
            Feedback.OFF -> if (sdk >= 34) HapticFeedbackConstants.TOGGLE_OFF else HapticFeedbackConstants.CONTEXT_CLICK
            Feedback.CONFIRM -> if (sdk >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.VIRTUAL_KEY
            Feedback.ZONE -> if (sdk >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS
            Feedback.TICK -> HapticFeedbackConstants.CLOCK_TICK
            Feedback.SEGMENT -> if (sdk >= 34) HapticFeedbackConstants.SEGMENT_TICK else HapticFeedbackConstants.CLOCK_TICK
            Feedback.LONG -> HapticFeedbackConstants.LONG_PRESS
        }
        view?.performHapticFeedback(constant)
    }

    override fun cancel() {
        handler.removeCallbacksAndMessages(null)
        runCatching { vibrator?.cancel() }
    }

    private companion object {
        val rewards = setOf(CORRECT, PURCHASE, EQUIP, BRUSHING_DONE, STREAK, JOURNEY_STOP, LEVEL_UP, DIPLOMA, QUIZ_LEVEL_DONE, DAILY_QUIZ)
    }
}
