package hr.brushy.app.feature.timer

import androidx.compose.runtime.Composable
import hr.brushy.app.navigation.PlaceholderScreen

/**
 * Placeholder for the brushing timer (DESIGN_SPEC §3.6). Use `container.timerEngine(viewModelScope)`
 * and hand the result to `container.brushingActivity.execute(...)`; then call [onFinished] with
 * the outcome's reward and `firstCompletedToday`. [onAbandoned] after "Prekini" was recorded.
 */
@Composable
fun TimerScreen(onFinished: (coinsEarned: Int, firstCompletedToday: Boolean) -> Unit, onAbandoned: () -> Unit) =
    PlaceholderScreen("GORNJI DESNI", "Završi (+100)" to { onFinished(100, true) }, "Prekini" to onAbandoned)

/** Placeholder for "BRAVO!!!" (DESIGN_SPEC §3.7); auto-advance or tap → [onContinue]. */
@Composable
fun TimerEndScreen(coinsEarned: Int, onContinue: () -> Unit) =
    PlaceholderScreen("BRAVO!!! +$coinsEarned", "Dalje" to onContinue)
