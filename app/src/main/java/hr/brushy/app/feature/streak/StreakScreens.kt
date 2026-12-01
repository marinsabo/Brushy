package hr.brushy.app.feature.streak

import androidx.compose.runtime.Composable
import hr.brushy.app.navigation.PlaceholderScreen
import hr.brushy.app.AppContainer

/** Placeholder for "BLISTAVO!" (DESIGN_SPEC §3.8). */
@Composable
fun StreakExtendedScreen(coinsEarned: Int, onContinue: () -> Unit) =
    PlaceholderScreen("BLISTAVO! +$coinsEarned", "NASTAVI" to onContinue)

/**
 * Placeholder for "NIZ JE PUKAO!" (DESIGN_SPEC §3.9). Use `container.streakRepair`
 * (`paidRepairOption()`, `repairPaid()`, `dismissBreak()`), then [onDone].
 */
@Composable
fun StreakBrokenScreen(onDone: () -> Unit) =
    PlaceholderScreen("NIZ JE PUKAO!", "Ne hvala, kreni ispočetka" to onDone)

/**
 * Start/resume hook: the nav host calls this whenever the dashboard resumes and shows
 * StreakBroken when it returns true. Owned by the Streak feature.
 */
object StreakBreakCheck {
    suspend fun shouldShow(container: AppContainer): Boolean = container.streakRepair.pendingBreak() != null
}
