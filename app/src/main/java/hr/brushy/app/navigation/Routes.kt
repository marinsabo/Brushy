package hr.brushy.app.navigation

import hr.brushy.app.feature.timer.BrushingEnding
import kotlinx.serialization.Serializable
import hr.brushy.app.domain.reward.RewardEvent

/**
 * Every destination of PRODUCT_SPEC §1, defined once (type-safe Navigation routes).
 * Arguments are only what a screen cannot read from repositories.
 */
sealed interface Route {
    /** Nested graph holding the onboarding steps, so they can share a graph-scoped ViewModel. */
    @Serializable data object Onboarding : Route
    @Serializable data object Welcome : Route
    @Serializable data object AskParent : Route
    @Serializable data object PinSetup : Route
    @Serializable data object PinConfirm : Route
    @Serializable data object AddChild : Route
    @Serializable data object NotificationPermission : Route

    /** Hosts the 6-step tutorial overlay until `tutorialDone`. */
    @Serializable data object Dashboard : Route
    @Serializable data object DentistStory : Route
    @Serializable data class StreakExtended(val coinsEarned: Int) : Route
    /** Calm sleep screen after evening brushing; the next tap closes the app. */
    @Serializable data object Bedtime : Route
    /**
     * [toQuizMap]: return to the quiz map instead of the dashboard afterwards. [golden]: 66-day golden-Brushy unlock.
     * [bedtime]: continue to [Bedtime].
     */
    @Serializable data class LevelUp(val level: Int, val toQuizMap: Boolean = false, val golden: Boolean = false, val bedtime: Boolean = false, val calm: Boolean = bedtime) : Route

    @Serializable data object Timer : Route
    @Serializable data class TimerEnd(
        val coinsEarned: Int,
        val firstCompletedToday: Boolean,
        val newStreak: Boolean = false,
        val ending: BrushingEnding = BrushingEnding.MORNING,
        val rewardEvent: RewardEvent = RewardEvent.FINISHED_BRUSHING,
    ) : Route

    @Serializable data object Lab : Route
    @Serializable data class LabFood(val foodId: String) : Route
    @Serializable data object QuizMap : Route
    @Serializable data class QuizSession(val levelId: String) : Route
    @Serializable data class QuizEnd(val levelId: String, val correct: Int, val total: Int, val coinsEarned: Int) : Route
    @Serializable data object MojBrushy : Route
    /** 66 brushed days (§9a). [replay]: opened from Moj Brushy, so it just goes back. */
    @Serializable data class Diploma(val golden: Boolean = false, val bedtime: Boolean = false, val replay: Boolean = false, val calm: Boolean = bedtime) : Route
    @Serializable data object Shop : Route

    @Serializable data object ParentPinGate : Route
    @Serializable data object ParentPanel : Route
    @Serializable data object ChangePin : Route
    @Serializable data object StoredData : Route
    @Serializable data object ConsentDocuments : Route
    @Serializable data object TermsOfUse : Route
    @Serializable data object PrivacyPolicy : Route

    companion object {
        /** Intent extra (value [OPEN_TIMER]) used by reminder notifications: tap → Timer. */
        const val EXTRA_OPEN = "hr.brushy.app.OPEN"
        const val OPEN_TIMER = "timer"
    }
}
