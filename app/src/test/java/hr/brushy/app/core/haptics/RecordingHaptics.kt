package hr.brushy.app.core.haptics

internal class RecordingHaptics : Haptics {
    data class Play(val pattern: HapticPattern, val value: Float, val mood: HapticMood?, val bar: Boolean, val withCountUp: Boolean = false)

    val plays = mutableListOf<Play>()
    val patterns get() = plays.map { it.pattern }
    var cancellations = 0
        private set

    override fun play(pattern: HapticPattern, value: Float, mood: HapticMood?, bar: Boolean, withCountUp: Boolean) {
        plays += Play(pattern, value, mood, bar, withCountUp)
    }

    override fun cancel() { cancellations++ }
}
