package hr.brushy.app.feature.dashboard

import androidx.compose.runtime.Composable
import hr.brushy.app.navigation.PlaceholderScreen

/**
 * Placeholder for the dashboard (DESIGN_SPEC §3.4). The bottom nav is drawn by the nav host
 * around this screen; leave `bottomBarContentPadding` at the bottom of scrolling content.
 */
@Composable
fun DashboardScreen(onOpenShop: () -> Unit) =
    PlaceholderScreen("Dashboard", "Trgovina" to onOpenShop)
