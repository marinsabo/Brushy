package hr.brushy.app.domain.reward

import androidx.annotation.Keep

enum class RewardIntensity { LIGHT, BRUSHING, MILESTONE }

@Keep
enum class RewardEvent(val intensity: RewardIntensity) {
    CORRECT_ANSWER(RewardIntensity.LIGHT),
    PURCHASE(RewardIntensity.LIGHT),
    EQUIP(RewardIntensity.LIGHT),
    FINISHED_BRUSHING(RewardIntensity.BRUSHING),
    STREAK(RewardIntensity.MILESTONE),
    JOURNEY_STOP(RewardIntensity.MILESTONE),
    LEVEL_UP(RewardIntensity.MILESTONE),
    DIPLOMA(RewardIntensity.MILESTONE),
    DAILY_QUIZ(RewardIntensity.MILESTONE),
    QUIZ_LEVEL(RewardIntensity.MILESTONE),
}

data class RewardFeedback(val event: RewardEvent, val bedtime: Boolean = false) {
    val durationMillis: Int get() = when (event.intensity) {
        RewardIntensity.LIGHT -> 450
        RewardIntensity.BRUSHING -> if (bedtime) 750 else 1400
        RewardIntensity.MILESTONE -> if (bedtime) 1000 else 2400
    }
    val particles: Int get() = when (event.intensity) {
        RewardIntensity.LIGHT -> 4
        RewardIntensity.BRUSHING -> if (bedtime) 10 else 22
        RewardIntensity.MILESTONE -> if (bedtime) 16 else 36
    }
    val volume: Float get() = when {
        event.intensity == RewardIntensity.LIGHT -> 0f
        bedtime -> 0.14f
        event.intensity == RewardIntensity.MILESTONE -> 0.48f
        else -> 0.4f
    }

    fun animate(removeAnimations: Boolean) = !removeAnimations
}
