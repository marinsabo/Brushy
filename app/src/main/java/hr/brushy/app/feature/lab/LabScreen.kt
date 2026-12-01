package hr.brushy.app.feature.lab

import androidx.compose.runtime.Composable
import hr.brushy.app.navigation.PlaceholderScreen

/**
 * Placeholder for Laboratorij search + result (DESIGN_SPEC §3.10–3.11). Data: `foodRepository`;
 * publish `foodViewed(...)` on the event bus for every food shown. Top bar: `ChildTopBar`.
 */
@Composable
fun LabScreen(onClose: () -> Unit) = PlaceholderScreen("Laboratorij", "X" to onClose)
