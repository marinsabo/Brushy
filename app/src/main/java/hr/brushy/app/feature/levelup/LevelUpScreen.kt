package hr.brushy.app.feature.levelup

import androidx.compose.runtime.Composable
import hr.brushy.app.navigation.PlaceholderScreen

/** Placeholder for "NOVA RAZINA!" (PRODUCT_SPEC §9; streak-screen layout). */
@Composable
fun LevelUpScreen(level: Int, onContinue: () -> Unit) =
    PlaceholderScreen("NOVA RAZINA! Razina $level", "NASTAVI" to onContinue)
