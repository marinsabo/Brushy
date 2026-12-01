package hr.brushy.app.feature.tutorial

import androidx.compose.runtime.Composable

/**
 * Placeholder for the 6-step tutorial overlay (DESIGN_SPEC §3.5), drawn over the dashboard while
 * `AppSettings.tutorialDone` is false. Call [onFinish] after "Završi" (the nav host persists it).
 */
@Composable
fun TutorialOverlay(onFinish: () -> Unit) = Unit
