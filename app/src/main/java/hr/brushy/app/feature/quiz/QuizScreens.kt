package hr.brushy.app.feature.quiz

import androidx.compose.runtime.Composable
import hr.brushy.app.navigation.PlaceholderScreen

/** Placeholder for the quiz map + level preview (DESIGN_SPEC §3.12–3.13). Data: `quizRepository.tree`. */
@Composable
fun QuizMapScreen(onClose: () -> Unit, onStartLevel: (levelId: String) -> Unit, onOpenShop: () -> Unit) =
    PlaceholderScreen("Kvizovi", "POČNI" to { onStartLevel("ch1_l1") }, "X" to onClose)

/**
 * Placeholder for a quiz session (DESIGN_SPEC §3.14–3.16). On the last answer call
 * `container.quizActivity.execute(QuizInput(...))` and pass its reward to [onFinished].
 * [onQuit] = X / "Izađi" without saving.
 */
@Composable
fun QuizSessionScreen(levelId: String, onQuit: () -> Unit, onFinished: (correct: Int, total: Int, coinsEarned: Int) -> Unit) =
    PlaceholderScreen("Kviz $levelId", "5/5" to { onFinished(5, 5, 35) }, "X" to onQuit)

/** Placeholder for the quiz end screen (DESIGN_SPEC §3.17). */
@Composable
fun QuizEndScreen(levelId: String, correct: Int, total: Int, coinsEarned: Int, onContinue: () -> Unit) =
    PlaceholderScreen("BRAVO!!! $correct/$total +$coinsEarned", "NASTAVI" to onContinue)
