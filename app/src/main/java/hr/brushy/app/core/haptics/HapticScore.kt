package hr.brushy.app.core.haptics

import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.core.haptics.Primitive.*
import hr.brushy.app.core.haptics.HapticPattern.*

enum class HapticPattern {
    KEY_DOWN, KEY_UP, TAB, TOGGLE_ON, TOGGLE_OFF, CORRECT, WRONG, HINT,
    COUNT_TICK, COUNT_DONE, ZONE_CHANGE, COUNTDOWN_TICK, COUNTDOWN_GO,
    PURCHASE, EQUIP, BRUSHING_DONE, STREAK, JOURNEY_STOP, LEVEL_UP, DIPLOMA, QUIZ_LEVEL_DONE, DAILY_QUIZ,
}

enum class HapticMood { NORMAL, EVENING }

internal enum class Primitive(val id: Int, val minSdk: Int = 30) {
    CLICK(1), THUD(2, 31), SPIN(3, 31), QUICK_RISE(4), SLOW_RISE(5), QUICK_FALL(6), TICK(7), LOW_TICK(8, 31)
}

internal enum class Feedback { DOWN, UP, CONTEXT, ON, OFF, CONFIRM, ZONE, TICK, SEGMENT, LONG }

/**
 * The phone maker's own tuned effects (API 29+). Phones without primitives (the owner's OPPO) play these
 * instead of raw on/off waveforms, which feel buzzy and can be heard. TEXTURE is the lightest the system has
 * (reached through the CLOCK_TICK view constant), for taps that should be felt, not noticed.
 */
internal enum class Preset(val effectId: Int) { TEXTURE(-1), TICK(2), CLICK(0), DOUBLE(1), HEAVY(5) }

internal data class Step(val preset: Preset, val gap: Int = 0)

internal data class Beat(val primitive: Primitive, val scale: Float, val gap: Int = 0)
internal data class Pulse(val length: Int, val amplitude: Int, val gap: Int = 0)
internal data class PatternSpec(
    val beats: List<Beat>,
    val pulses: List<Pulse>,
    val onOff: List<Int>,
    val feedback: List<Feedback>,
    /** Empty means this pattern stays silent on preset-only phones. */
    val presets: List<Step> = emptyList(),
)

internal object HapticScore {
    private fun beat(p: Primitive, scale: Double, gap: Int = 0) = Beat(p, scale.toFloat(), gap)
    private fun pulse(length: Int, amplitude: Int, gap: Int = 0) = Pulse(length, amplitude, gap)

    fun spec(pattern: HapticPattern, value: Float = 0f, bar: Boolean = false): PatternSpec {
        val p = value.coerceIn(0f, 1f)
        fun score(beats: List<Beat>, pulses: List<Pulse>, onOff: List<Int>, vararg feedback: Feedback) =
            PatternSpec(beats, pulses, onOff, feedback.toList())
        return presets(pattern).let { steps -> when (pattern) {
            KEY_DOWN -> score(listOf(beat(TICK, .6)),
                listOf(pulse(10, 90)), listOf(10), Feedback.DOWN)
            KEY_UP -> score(listOf(beat(LOW_TICK, .4)),
                listOf(pulse(8, 50)), listOf(), Feedback.UP)
            TAB -> score(listOf(beat(TICK, .5), beat(LOW_TICK, .3, 40)),
                listOf(pulse(10, 70)), listOf(10), Feedback.CONTEXT)
            TOGGLE_ON -> score(listOf(beat(LOW_TICK, .5), beat(TICK, .7, 50)),
                listOf(pulse(8, 60), pulse(12, 110, 50)), listOf(10), Feedback.ON)
            TOGGLE_OFF -> score(listOf(beat(TICK, .7), beat(LOW_TICK, .4, 50)),
                listOf(pulse(12, 110), pulse(8, 50, 50)), listOf(10), Feedback.OFF)
            CORRECT -> score(listOf(beat(TICK, .7), beat(CLICK, .9, 60)),
                listOf(pulse(10, 100), pulse(14, 160, 60)), listOf(12, 60, 12), Feedback.CONFIRM)
            WRONG -> score(listOf(beat(LOW_TICK, .5), beat(LOW_TICK, .3, 90)),
                listOf(pulse(10, 50), pulse(10, 35, 90)), listOf())
            HINT -> score(listOf(beat(TICK, .4)),
                listOf(pulse(8, 50)), listOf(), Feedback.CONTEXT)
            ZONE_CHANGE -> score(listOf(beat(CLICK, .7), beat(LOW_TICK, .5, 80)),
                listOf(pulse(12, 120), pulse(10, 70, 80)), listOf(12, 80, 12), Feedback.ZONE)
            COUNTDOWN_GO -> score(listOf(beat(CLICK, .8)),
                listOf(pulse(14, 130)), listOf(14), Feedback.CONFIRM)
            PURCHASE -> score(listOf(beat(TICK, .6), beat(THUD, .6, 70)),
                listOf(pulse(10, 90), pulse(16, 130, 70)), listOf(12, 70, 14), Feedback.CONFIRM)
            EQUIP -> score(listOf(beat(SPIN, .5), beat(CLICK, .6, 50)),
                listOf(pulse(10, 80), pulse(12, 110, 50)), listOf(12), Feedback.CONTEXT)
            BRUSHING_DONE -> score(listOf(beat(CLICK, .8), beat(CLICK, .8, 100), beat(QUICK_RISE, .5, 60), beat(CLICK, 1.0, 40)),
                listOf(pulse(12, 110), pulse(12, 110, 100), pulse(16, 160, 60)), listOf(12, 100, 12, 100, 16), Feedback.CONFIRM, Feedback.CONFIRM)
            STREAK -> score(listOf(beat(LOW_TICK, .3), beat(LOW_TICK, .45, 90), beat(LOW_TICK, .6, 90), beat(LOW_TICK, .75, 90), beat(CLICK, 1.0, 80)),
                listOf(pulse(12, 40), pulse(12, 70, 90), pulse(12, 100, 90), pulse(12, 130, 90), pulse(16, 170, 80)), listOf(12, 90, 12, 90, 16), Feedback.CONFIRM, Feedback.CONFIRM)
            JOURNEY_STOP, QUIZ_LEVEL_DONE, DAILY_QUIZ -> score(listOf(beat(TICK, .6), beat(SLOW_RISE, .5, 60), beat(CLICK, 1.0, 40)),
                listOf(pulse(10, 100), pulse(16, 150, 60)), listOf(12, 90, 16), Feedback.CONFIRM, Feedback.LONG)
            LEVEL_UP -> score(listOf(beat(QUICK_RISE, .75), beat(CLICK, .9, 40), beat(THUD, 1.0, 120), beat(SPIN, .5, 80)),
                listOf(pulse(12, 100), pulse(12, 140, 80), pulse(12, 180, 80)), listOf(12, 80, 12, 80, 12), Feedback.CONFIRM, Feedback.LONG)
            DIPLOMA -> score(listOf(beat(SLOW_RISE, .6), beat(THUD, 1.0, 100), beat(CLICK, .8, 150), beat(CLICK, .8, 110), beat(QUICK_RISE, .7, 80), beat(CLICK, 1.0, 40)),
                listOf(pulse(12, 100), pulse(12, 140, 80), pulse(12, 180, 80), pulse(12, 140, 110), pulse(14, 180, 80)), listOf(12, 80, 12, 80, 12), Feedback.CONFIRM, Feedback.CONFIRM, Feedback.CONFIRM)
            COUNT_TICK -> score(listOf(Beat(LOW_TICK, 0.25f + 0.5f * p)),
                listOf(pulse(6, (30 + 90 * p).toInt())), emptyList(), Feedback.SEGMENT)
            COUNT_DONE -> score(
                if (bar) listOf(beat(QUICK_RISE, 0.4), beat(CLICK, 0.8, 40)) else listOf(beat(CLICK, 0.8)),
                listOf(pulse(14, 140)), emptyList(), Feedback.CONFIRM)
            COUNTDOWN_TICK -> score(
                listOf(Beat(LOW_TICK, if (p == 0f) 0.35f else if (p < 1f) 0.5f else 0.7f)),
                listOf(pulse(8, (50 + 60 * p).toInt())), emptyList(), Feedback.TICK)
        }.copy(presets = steps) }
    }

    private fun presets(pattern: HapticPattern): List<Step> {
        fun s(vararg steps: Pair<Preset, Int>) = steps.map { (preset, gap) -> Step(preset, gap) }
        return when (pattern) {
            KEY_DOWN, TAB, HINT, COUNT_TICK -> s(Preset.TEXTURE to 0)
            KEY_UP -> emptyList()
            TOGGLE_ON, TOGGLE_OFF, COUNT_DONE, COUNTDOWN_TICK -> s(Preset.TICK to 0)
            CORRECT -> s(Preset.DOUBLE to 0)
            WRONG -> s(Preset.TEXTURE to 0, Preset.TEXTURE to 120)
            ZONE_CHANGE -> s(Preset.HEAVY to 0)
            COUNTDOWN_GO -> s(Preset.CLICK to 0)
            PURCHASE -> s(Preset.TICK to 0, Preset.HEAVY to 90)
            EQUIP -> s(Preset.TICK to 0, Preset.CLICK to 80)
            BRUSHING_DONE -> s(Preset.DOUBLE to 0, Preset.HEAVY to 220)
            STREAK -> s(Preset.TICK to 0, Preset.TICK to 110, Preset.TICK to 110, Preset.HEAVY to 120)
            JOURNEY_STOP, QUIZ_LEVEL_DONE, DAILY_QUIZ -> s(Preset.CLICK to 0, Preset.HEAVY to 200)
            LEVEL_UP -> s(Preset.CLICK to 0, Preset.CLICK to 140, Preset.HEAVY to 180, Preset.DOUBLE to 200)
            DIPLOMA -> s(Preset.TICK to 0, Preset.CLICK to 140, Preset.CLICK to 140, Preset.HEAVY to 180, Preset.DOUBLE to 220)
        }
    }
}

internal fun RewardEvent.toPattern() = when (this) {
    RewardEvent.CORRECT_ANSWER -> HapticPattern.CORRECT
    RewardEvent.PURCHASE -> HapticPattern.PURCHASE
    RewardEvent.EQUIP -> HapticPattern.EQUIP
    RewardEvent.FINISHED_BRUSHING -> HapticPattern.BRUSHING_DONE
    RewardEvent.STREAK -> HapticPattern.STREAK
    RewardEvent.JOURNEY_STOP -> HapticPattern.JOURNEY_STOP
    RewardEvent.DAILY_QUIZ -> HapticPattern.DAILY_QUIZ
    RewardEvent.QUIZ_LEVEL -> HapticPattern.QUIZ_LEVEL_DONE
    RewardEvent.LEVEL_UP -> HapticPattern.LEVEL_UP
    RewardEvent.DIPLOMA -> HapticPattern.DIPLOMA
}

internal fun PatternSpec.evening(pattern: HapticPattern): PatternSpec {
    val interaction = pattern in setOf(KEY_DOWN, KEY_UP, TAB, TOGGLE_ON, TOGGLE_OFF)
    val quietBeats = beats.map {
        val primitive = when (it.primitive) {
            LOW_TICK, TICK, CLICK -> it.primitive
            else -> LOW_TICK
        }
        it.copy(primitive = primitive, scale = (it.scale * 0.6f).coerceAtLeast(0.25f))
    }
    return copy(
        beats = quietBeats.firstAndLast(),
        pulses = pulses.firstAndLast().map { it.copy(amplitude = (it.amplitude * 0.6f).toInt()) },
        onOff = if (interaction) onOff else onOff.take(1),
        presets = presets.firstAndLast().map {
            it.copy(preset = when (it.preset) {
                Preset.HEAVY, Preset.DOUBLE -> Preset.CLICK
                Preset.CLICK -> Preset.TICK
                else -> it.preset
            })
        },
        feedback = if (interaction) feedback else feedback.take(1),
    )
}

internal fun PatternSpec.reduced(): PatternSpec = copy(
    beats = beats.takeLast(1).map { it.copy(primitive = if (it.primitive == SPIN) CLICK else it.primitive, gap = 0) },
    pulses = pulses.takeLast(1).map { it.copy(gap = 0) },
    onOff = onOff.takeLast(1),
    feedback = feedback.takeLast(1),
    presets = presets.takeLast(1).map { it.copy(gap = 0) },
)

private fun <T> List<T>.firstAndLast() = if (size > 2) listOf(first(), last()) else this
