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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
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

/** Counts up from zero on reward screens. */
@Composable
fun rememberCountUp(
    target: Int,
    animate: Boolean = true,
    durationMillis: Int = 800,
    delayMillis: Int = 250,
    mood: HapticMood? = null,
): Int {
    if (!animate || target <= 0) return target
    return rememberHapticFill(target.toFloat(), durationMillis, delayMillis, mood, bar = false).roundToInt()
}

@Composable
fun rememberProgressFill(target: Float, mood: HapticMood? = null): Float =
    rememberHapticFill(target.coerceIn(0f, 1f), 400, 0, mood, bar = true)

@Composable
private fun rememberHapticFill(target: Float, durationMillis: Int, delayMillis: Int, mood: HapticMood?, bar: Boolean): Float {
    val haptics = LocalHaptics.current
    // A bar shows where it already is when a screen opens (and after coming back to it); it only fills,
    // with ticks, when the value grows while the child watches. Count-ups always start from zero.
    var fill by rememberSaveable { mutableStateOf(if (bar) target else 0f) }
    LaunchedEffect(target, mood, haptics) {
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
            }
            lastStep = step
        }
        lastTick?.let { delay((60 - (lastFrame - it)).coerceAtLeast(0)) }
        haptics.play(HapticPattern.COUNT_DONE, mood = mood, bar = bar)
    }
    return fill
}

/** 0 → 1 with a bouncy overshoot once, for reward entrances; stays 1 when [animate] is false. */
@Composable
fun rememberPopIn(animate: Boolean = true): Float {
    if (!animate) return 1f
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val value by animateFloatAsState(if (started) 1f else 0f, BrushyMotion.pop(), label = "pop-in")
    return value
}
