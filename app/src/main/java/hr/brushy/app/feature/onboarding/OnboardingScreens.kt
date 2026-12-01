package hr.brushy.app.feature.onboarding

import androidx.compose.runtime.Composable
import hr.brushy.app.navigation.PlaceholderScreen

// Placeholders owned by the Onboarding department (PRODUCT_SPEC §2, DESIGN_SPEC §3.1–3.3).
// The steps live in the nested `Route.Onboarding` graph; share state (e.g. the first PIN) with a
// ViewModel scoped to that graph's back-stack entry. `onboardingDone` is set by the nav host.

@Composable
fun WelcomeScreen(onParent: () -> Unit, onChild: () -> Unit) =
    PlaceholderScreen("Bok! Moje ime je Brushy", "Ja sam roditelj" to onParent, "Ja sam dijete" to onChild)

@Composable
fun AskParentScreen(onParentHere: () -> Unit, onBack: () -> Unit) =
    PlaceholderScreen("Pozovi roditelja! 👋", "Roditelj je tu" to onParentHere, "Nazad" to onBack)

@Composable
fun PinSetupScreen(onNext: () -> Unit, onBack: () -> Unit) =
    PlaceholderScreen("Postavite roditeljski PIN", "Dalje" to onNext, "Nazad" to onBack)

@Composable
fun PinConfirmScreen(onConfirmed: () -> Unit, onBack: () -> Unit) =
    PlaceholderScreen("Ponovite PIN", "Potvrdi" to onConfirmed, "Nazad" to onBack)

@Composable
fun AddChildScreen(onSaved: () -> Unit, onBack: () -> Unit, onOpenPrivacy: () -> Unit) =
    PlaceholderScreen("Dodajmo Vaše dijete!", "Spremi profil" to onSaved, "Politika privatnosti" to onOpenPrivacy, "Nazad" to onBack)

/** Explains and requests POST_NOTIFICATIONS (Android 13+), then schedules reminders. */
@Composable
fun NotificationPermissionScreen(onDone: () -> Unit) =
    PlaceholderScreen("Podsjetnici", "Dalje" to onDone)
