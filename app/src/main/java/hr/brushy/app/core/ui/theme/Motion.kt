package hr.brushy.app.core.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/** Shared animation specs: gentle, quick, consistent. Compose already honours the system "remove animations" scale. */
object BrushyMotion {
    const val ScreenMillis = 260
    fun <T> screen() = tween<T>(ScreenMillis)
    /** Press-down / release of tappable things. */
    fun <T> press() = spring<T>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    /** Rewards and correct answers: a little overshoot. */
    fun <T> pop() = spring<T>(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMediumLow)
}

/** Light tick for key taps and rewards (not for every pixel of progress). */
fun HapticFeedback.tick() = performHapticFeedback(HapticFeedbackType.TextHandleMove)

/** Slight squash while [interaction] is pressed. */
@Composable
fun Modifier.pressScale(interaction: InteractionSource, pressedScale: Float = 0.96f): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) pressedScale else 1f, BrushyMotion.press(), label = "press")
    return graphicsLayer { scaleX = scale; scaleY = scale }
}
