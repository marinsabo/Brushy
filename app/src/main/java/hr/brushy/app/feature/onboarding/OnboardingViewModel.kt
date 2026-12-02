package hr.brushy.app.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.today
import hr.brushy.app.data.repo.ProfileRepository
import hr.brushy.app.data.repo.SettingsRepository
import hr.brushy.app.domain.model.ProfileRules
import hr.brushy.app.domain.parent.PinRules
import hr.brushy.app.navigation.Route
import hr.brushy.app.reminders.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** PIN setup + confirmation (DESIGN_SPEC §3.2). [mismatches] counts failed confirmations (drives the shake). */
data class PinUiState(
    val first: String = "",
    val confirm: String = "",
    val mismatches: Int = 0,
    val saved: Boolean = false,
) {
    val firstComplete: Boolean get() = first.length == PinRules.LENGTH
    val showMismatch: Boolean get() = mismatches > 0 && confirm.isEmpty()
}

/** Add-child form (DESIGN_SPEC §3.3, PRODUCT_SPEC §2.3). */
data class ChildFormState(
    val name: String = "",
    val birthYear: String = "",
    val termsAccepted: Boolean = false,
    /** Birth-year field active → custom keypad shown (the design shows it by default). */
    val yearActive: Boolean = true,
    val saved: Boolean = false,
    val currentYear: Int = 2026,
    val saving: Boolean = false,
) {
    val normalizedName: String? get() = ProfileRules.normalizeName(name)
    val yearValid: Boolean get() = ProfileRules.isValidBirthYear(birthYear, currentYear)
    val canSave: Boolean get() = normalizedName != null && yearValid && termsAccepted && !saving
    /** Shown only once the parent typed something that can't be valid. */
    val nameError: Boolean get() = name.isNotBlank() && normalizedName == null
    val yearError: Boolean get() = birthYear.length == 4 && !yearValid
}

/**
 * Shared by every onboarding step (scoped to the `Route.Onboarding` graph entry, see
 * [onboardingViewModel]): the first PIN must survive into the confirmation screen.
 */
class OnboardingViewModel(
    private val settings: SettingsRepository,
    private val profile: ProfileRepository,
    private val reminders: ReminderScheduler,
    private val clock: Clock,
) : ViewModel() {
    private val _pin = MutableStateFlow(PinUiState())
    val pin: StateFlow<PinUiState> = _pin.asStateFlow()

    private val _child = MutableStateFlow(ChildFormState(currentYear = clock.today().year))
    val child: StateFlow<ChildFormState> = _child.asStateFlow()

    /** Entering (or returning to) PIN setup starts over. */
    fun startPinSetup() = _pin.update { PinUiState() }

    /** Entering the confirmation step clears a previous confirmation attempt. */
    fun startPinConfirm() = _pin.update { it.copy(confirm = "", mismatches = 0, saved = false) }

    fun pinDigit(c: Char) = _pin.update { if (it.first.length < PinRules.LENGTH) it.copy(first = it.first + c) else it }

    fun pinBackspace() = _pin.update { it.copy(first = it.first.dropLast(1)) }

    fun confirmDigit(c: Char) {
        val s = _pin.value
        if (s.saved || s.confirm.length >= PinRules.LENGTH) return
        val confirm = s.confirm + c
        if (confirm.length < PinRules.LENGTH) {
            _pin.value = s.copy(confirm = confirm)
        } else if (confirm == s.first) {
            _pin.value = s.copy(confirm = confirm)
            viewModelScope.launch {
                settings.setPin(confirm)
                _pin.update { it.copy(saved = true) }
            }
        } else {
            _pin.value = s.copy(confirm = "", mismatches = s.mismatches + 1)
        }
    }

    fun confirmBackspace() = _pin.update { if (it.saved) it else it.copy(confirm = it.confirm.dropLast(1)) }

    fun setName(raw: String) = _child.update { it.copy(name = raw) }

    /** The keypad closes after the 4th digit so the save button is in view. */
    fun yearDigit(c: Char) = _child.update {
        if (it.birthYear.length < 4) {
            val year = it.birthYear + c
            it.copy(birthYear = year, yearActive = year.length < 4)
        } else it
    }

    fun yearBackspace() = _child.update { it.copy(birthYear = it.birthYear.dropLast(1)) }

    fun setYearActive(active: Boolean) = _child.update { it.copy(yearActive = active) }

    fun setTermsAccepted(accepted: Boolean) = _child.update { it.copy(termsAccepted = accepted) }

    /** Saves the profile if the form is valid; [ChildFormState.saved] flips when done. */
    fun saveChild() {
        val s = _child.value
        val name = s.normalizedName ?: return
        if (!s.canSave) return
        _child.update { it.copy(saving = true) }
        viewModelScope.launch {
            profile.save(name, s.birthYear.toInt())
            _child.update { it.copy(saving = false, saved = true) }
        }
    }

    /** After the notification step (granted or not): schedule the default/current reminders. */
    suspend fun scheduleReminders() {
        val current = settings.current()
        reminders.schedule(current.morningReminder, current.eveningReminder)
    }
}

/** The [OnboardingViewModel] shared by all steps of the `Route.Onboarding` graph. */
@Composable
fun onboardingViewModel(navController: NavHostController, entry: NavBackStackEntry): OnboardingViewModel {
    val graphEntry = remember(entry) { navController.getBackStackEntry(Route.Onboarding) }
    val container = LocalAppContainer.current
    return viewModel(graphEntry, factory = container.vmFactory { OnboardingViewModel(settingsRepository, profileRepository, reminderScheduler, clock) })
}
