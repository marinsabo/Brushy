package hr.brushy.app.core.haptics

import androidx.compose.runtime.staticCompositionLocalOf

interface Haptics {
    fun play(pattern: HapticPattern, value: Float = 0f, mood: HapticMood? = null, bar: Boolean = false, withCountUp: Boolean = false)
    fun cancel()
}

val LocalHaptics = staticCompositionLocalOf<Haptics> { NoHaptics }

object NoHaptics : Haptics {
    override fun play(pattern: HapticPattern, value: Float, mood: HapticMood?, bar: Boolean, withCountUp: Boolean) = Unit
    override fun cancel() = Unit
}

fun Haptics.pressDown() = play(HapticPattern.KEY_DOWN)
fun Haptics.pressUp() = play(HapticPattern.KEY_UP)
