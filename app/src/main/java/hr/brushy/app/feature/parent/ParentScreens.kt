package hr.brushy.app.feature.parent

import androidx.compose.runtime.Composable
import hr.brushy.app.navigation.PlaceholderScreen

// Placeholders owned by the Parent department (PRODUCT_SPEC §11, DESIGN_SPEC §3.20–3.21).
// Everything goes through `container.parentSettings` (the PIN Proxy). The nav host ends the
// proxy session and (un)subscribes `parentAnalytics` when the panel is left/entered.

/** "Unesite PIN": `parentSettings.unlock(pin)` → [onUnlocked] on `GateResult.Granted`. */
@Composable
fun ParentPinGateScreen(onUnlocked: () -> Unit, onBack: () -> Unit) =
    PlaceholderScreen("Unesite PIN", "Otključaj" to onUnlocked, "Nazad" to onBack)

@Composable
fun ParentPanelScreen(
    onBack: () -> Unit,
    onChangePin: () -> Unit,
    onStoredData: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    onDataDeleted: () -> Unit,
) = PlaceholderScreen(
    "Roditeljski panel",
    "Promijeni PIN" to onChangePin,
    "Spremljeni podaci" to onStoredData,
    "Politika privatnosti" to onPrivacyPolicy,
    "Nazad" to onBack,
)

@Composable
fun ChangePinScreen(onDone: () -> Unit) = PlaceholderScreen("Promijeni PIN", "Gotovo" to onDone)

@Composable
fun StoredDataScreen(onBack: () -> Unit) = PlaceholderScreen("Spremljeni podaci", "Nazad" to onBack)

/** Also opened from the terms checkbox during onboarding (no PIN needed). */
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) = PlaceholderScreen("Politika privatnosti", "Nazad" to onBack)
