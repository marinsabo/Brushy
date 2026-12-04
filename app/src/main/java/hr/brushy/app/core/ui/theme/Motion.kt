package hr.brushy.app.core.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.animation.core.Animatable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import hr.brushy.app.core.audio.LocalUiSounds
import hr.brushy.app.core.audio.UiSound
import hr.brushy.app.core.haptics.HapticMood
import hr.brushy.app.core.haptics.HapticPattern
import hr.brushy.app.core.haptics.LocalHaptics
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Shared animation specs: gentle, quick, consistent. Compose already honours the system "remove animations" scale. */
object BrushyMotion {
    const val ScreenMillis = 260
    fun <T> screen() = tween<T>(ScreenMillis)
    /** Press-down / release of tappable things. */
    fun <T> press() = spring<T>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    /** Rewards and correct answers: a little overshoot. */
    fun <T> pop() = spring<T>(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMediumLow)
}

/** Slight squash while [interaction] is pressed. */
@Composable
fun Modifier.pressScale(interaction: InteractionSource, pressedScale: Float = 0.96f): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) pressedScale else 1f, BrushyMotion.press(), label = "press")
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * Counts Zubići up from zero on reward screens. With [sound], a coin tick climbs the scale and a clink
 * lands; without it (a screen whose jingle already fills the moment) only the vibration counts.
 */
@Composable
fun rememberCountUp(
    target: Int,
    animate: Boolean = true,
    durationMillis: Int = 800,
    delayMillis: Int = 250,
    mood: HapticMood? = null,
    sound: Boolean = true,
): Int {
    if (!animate || target <= 0) return target
    return rememberHapticFill(target.toFloat(), durationMillis, delayMillis, mood, bar = false, sound = sound).roundToInt()
}

/**
 * Coins earned on a reward screen land in the Zubići chip of the next screen: the chip shows the old
 * balance, then pops and counts up to the new one with the coin ticks and clink. [arriving] holds the
 * amount still to land and is cleared only once it has landed: a header that is recomposed elsewhere
 * mid-count (the quiz map moves it when its content loads) starts the count again instead of losing it. Returns the balance to show and the chip's scale.
 */
@Composable
fun rememberCoinArrival(balance: Int, arriving: MutableStateFlow<Int>): Pair<Int, Float> {
    val haptics = LocalHaptics.current
    val sounds = LocalUiSounds.current
    val pending by arriving.collectAsState()
    val currentBalance by rememberUpdatedState(balance)
    var shown by remember { mutableStateOf<Int?>(null) }
    val scale = remember { Animatable(1f) }
    LaunchedEffect(arriving) {
        val amount = arriving.value
        if (amount <= 0) return@LaunchedEffect
        // The balance flow starts at 0 until it loads; wait for the credited value.
        val to = snapshotFlow { currentBalance }.first { it >= amount }
        val from = to - amount
        shown = from
        try {
            delay(450) // let the screen settle first
            launch { scale.animateTo(1.18f, tween(120)); scale.animateTo(1f, BrushyMotion.pop()) }
            val ticks = amount.coerceAtMost(12)
            for (i in 1..ticks) {
                val progress = i / ticks.toFloat()
                shown = from + (amount * progress).roundToInt()
                haptics.play(HapticPattern.COUNT_TICK, progress)
                if (i < ticks) sounds.play(UiSound.COIN_TICK, pitch = coinPitch(progress))
                delay(65)
            }
            haptics.play(HapticPattern.COUNT_DONE)
            sounds.play(UiSound.COIN_DONE)
            arriving.value = 0
        } finally {
            shown = null
        }
    }
    val displayed = shown ?: if (pending > 0 && balance >= pending) balance - pending else balance
    return displayed to scale.value
}

@Composable
fun rememberProgressFill(target: Float, mood: HapticMood? = null): Float =
    rememberHapticFill(target.coerceIn(0f, 1f), 400, 0, mood, bar = true)

@Composable
private fun rememberHapticFill(target: Float, durationMillis: Int, delayMillis: Int, mood: HapticMood?, bar: Boolean, sound: Boolean = false): Float {
    val haptics = LocalHaptics.current
    val sounds = LocalUiSounds.current
    // A bar shows where it already is when a screen opens (and after coming back to it); it only fills,
    // with ticks, when the value grows while the child watches. Count-ups always start from zero.
    var fill by rememberSaveable { mutableStateOf(if (bar) target else 0f) }
    LaunchedEffect(target, mood, haptics, sounds) {
        val start = fill
        if (target <= start) {
            fill = target
            return@LaunchedEffect
        }
        delay(delayMillis.toLong())
        val steps = ((target - start) * if (bar) 100 else 1).roundToInt()
        var lastStep = 0
        var ticks = 0
        var lastTick: Long? = null
        var lastFrame = 0L
        AnimationState(start).animateTo(target, tween(durationMillis, easing = FastOutSlowInEasing)) {
            fill = value
            lastFrame = (lastFrameTimeNanos - startTimeNanos) / 1_000_000
            val step = ((value - start) * if (bar) 100 else 1).roundToInt()
            val interval = if (steps > 12) 80 else 60
            if (durationMillis >= 300 && step > lastStep && step < steps && ticks < 12 && lastTick?.let { lastFrame - it >= interval } != false) {
                ticks++
                lastTick = lastFrame
                haptics.play(HapticPattern.COUNT_TICK, (value - start) / (target - start), mood)
                // Ticks are silent at bedtime, like their vibration.
                if (sound && mood != HapticMood.EVENING) sounds.play(UiSound.COIN_TICK, pitch = coinPitch((value - start) / (target - start)))
            }
            lastStep = step
        }
        lastTick?.let { delay((60 - (lastFrame - it)).coerceAtLeast(0)) }
        haptics.play(HapticPattern.COUNT_DONE, mood = mood, bar = bar)
        if (sound) sounds.play(UiSound.COIN_DONE, bedtime = mood == HapticMood.EVENING)
    }
    return fill
}

/** C D E G A C: the coin tick climbs the pentatonic scale over the count, so it fits any app sound. */
private val coinScale = floatArrayOf(1f, 1.1225f, 1.2599f, 1.4983f, 1.6818f, 2f)
private fun coinPitch(progress: Float) = coinScale[(progress.coerceIn(0f, 1f) * (coinScale.size - 1)).roundToInt()]

/** 0 → 1 with a bouncy overshoot once, for reward entrances; stays 1 when [animate] is false. */
@Composable
fun rememberPopIn(animate: Boolean = true): Float {
    if (!animate) return 1f
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val value by animateFloatAsState(if (started) 1f else 0f, BrushyMotion.pop(), label = "pop-in")
    return value
}
