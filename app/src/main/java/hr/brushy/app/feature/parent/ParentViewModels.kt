package hr.brushy.app.feature.parent

import hr.brushy.app.domain.journey.Journey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.today
import hr.brushy.app.data.repo.BrushingRepository
import hr.brushy.app.data.repo.ChildProfile
import hr.brushy.app.data.repo.EconomyRepository
import hr.brushy.app.data.repo.ProfileRepository
import hr.brushy.app.data.repo.SettingsRepository
import hr.brushy.app.data.repo.ShopRepository
import hr.brushy.app.domain.model.BrushingRecord
import hr.brushy.app.domain.model.ProfileRules
import hr.brushy.app.domain.parent.CalendarDay
import hr.brushy.app.domain.parent.DayRing
import hr.brushy.app.domain.parent.DentistConfirmation
import hr.brushy.app.domain.parent.DentistSummary
import hr.brushy.app.domain.parent.GateResult
import hr.brushy.app.domain.parent.ParentAccessDeniedException
import hr.brushy.app.domain.parent.ParentCalendar
import hr.brushy.app.domain.parent.ParentSettingsProxy
import hr.brushy.app.domain.parent.PinRules
import hr.brushy.app.domain.streak.RepairResult
import hr.brushy.app.domain.streak.StreakCalculator
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** A 4-digit entry with the gate's feedback (wrong PIN → attempts left, lockout → countdown). */
data class PinEntryState(val digits: String = "", val attemptsLeft: Int? = null, val lockSeconds: Long = 0) {
    val locked: Boolean get() = lockSeconds > 0
}

/**
 * PIN entry checked through the Proxy (`ParentSettingsProxy.unlock`), so every PIN prompt in the
 * panel shares the 5-attempt / 30 s lockout. [onGranted] runs with the correct PIN.
 */
class PinEntry(private val scope: CoroutineScope, private val proxy: ParentSettingsProxy, private val onGranted: suspend (String) -> Unit) {
    private val _state = MutableStateFlow(PinEntryState(lockSeconds = proxy.lockoutSecondsLeft()))
    val state: StateFlow<PinEntryState> = _state.asStateFlow()
    private var countdown: Job? = null

    init {
        if (_state.value.locked) startCountdown()
    }

    fun digit(c: Char) {
        val s = _state.value
        if (s.locked || s.digits.length >= PinRules.LENGTH) return
        val pin = s.digits + c
        _state.value = s.copy(digits = pin)
        if (pin.length == PinRules.LENGTH) scope.launch { check(pin) }
    }

    fun backspace() = _state.update { if (it.locked) it else it.copy(digits = it.digits.dropLast(1)) }

    fun reset() = _state.update { it.copy(digits = "", attemptsLeft = null) }

    private suspend fun check(pin: String) {
        when (val r = proxy.unlock(pin)) {
            GateResult.Granted -> {
                _state.value = PinEntryState()
                onGranted(pin)
            }
            is GateResult.Wrong -> _state.value = PinEntryState(attemptsLeft = r.attemptsLeft)
            is GateResult.LockedOut -> {
                _state.value = PinEntryState(lockSeconds = r.secondsLeft)
                startCountdown()
            }
        }
    }

    private fun startCountdown() {
        countdown?.cancel()
        countdown = scope.launch {
            while (true) {
                val left = proxy.lockoutSecondsLeft()
                _state.update { it.copy(lockSeconds = left) }
                if (left <= 0) break
                delay(1_000)
            }
        }
    }
}

/** "Unesite PIN" in front of the panel. */
class ParentGateViewModel(proxy: ParentSettingsProxy) : ViewModel() {
    private val _granted = MutableStateFlow(false)
    val granted: StateFlow<Boolean> = _granted.asStateFlow()
    val pin = PinEntry(viewModelScope, proxy) { _granted.value = true }
}

/** Feedback under "Popravi niz". */
sealed interface RepairMessage {
    data object PickADay : RepairMessage
    data class Repaired(val date: LocalDate) : RepairMessage
    data object WeeklyLimit : RepairMessage
    data object NotAllowed : RepairMessage
}

enum class DeleteStep { NONE, CONFIRM, PIN }

data class ParentPanelState(
    val month: YearMonth,
    val firstMonth: YearMonth,
    val lastMonth: YearMonth,
    val days: List<CalendarDay> = emptyList(),
    val selected: LocalDate? = null,
    val message: RepairMessage? = null,
    val durationMin: Int = 2,
    val morning: LocalTime = LocalTime.of(8, 0),
    val evening: LocalTime = LocalTime.of(20, 0),
    val child: ChildProfile? = null,
    val today: LocalDate = month.atEndOfMonth(),
    val week: ParentWeek? = null,
    /** Current streak in days, repairs included (§4). */
    val streak: Int = 0,
    val detail: DayDetail? = null,
    val deleteStep: DeleteStep = DeleteStep.NONE,
    val brushingSound: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val proBrushing: Boolean = false,
    val brushyLevel: Int = 1,
    val bedtimeEnding: Boolean = true,
    val brushingVoice: Boolean = true,
    val morningEnabled: Boolean = true,
    val eveningEnabled: Boolean = true,
    val dentistDate: LocalDate? = null,
    val dentistReminderEnabled: Boolean = true,
    val dentistConfirmation: DentistConfirmation? = null,
    val dentistSummary: DentistSummary? = null,
    /** The child has the 66-day diploma, so "Čuvar osmijeha" can be switched on (§9a). */
    val diplomaEarned: Boolean = false,
    val maintenanceMode: Boolean = false,
) {
    val canGoBack: Boolean get() = month > firstMonth
    val canGoForward: Boolean get() = month < lastMonth

    companion object {
        /** A red past day the parent may select for "Popravi niz". */
        fun selectable(day: CalendarDay) = day.ring == DayRing.RED && !day.repaired
    }
}

/**
 * Parent panel (PRODUCT_SPEC §11). If the PIN session is closed, [denied] leaves the panel.
 */
class ParentPanelViewModel(
    private val proxy: ParentSettingsProxy,
    settings: SettingsRepository,
    private val profile: ProfileRepository,
    private val clock: Clock,
    private val brushing: BrushingRepository,
    level: kotlinx.coroutines.flow.Flow<Int>,
) : ViewModel() {
    private val today = clock.today()
    private val current = YearMonth.from(today)
    private val _state = MutableStateFlow(ParentPanelState(current, current, current, today = today))
    private var detailLoad: Job? = null
    val state: StateFlow<ParentPanelState> = _state.asStateFlow()
    private val _denied = MutableStateFlow(false)
    val denied: StateFlow<Boolean> = _denied.asStateFlow()
    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    /** Second confirmation of the wipe: the PIN again. */
    val deletePin = PinEntry(viewModelScope, proxy) { guarded { proxy.deleteAllData(); _deleted.value = true } }

    init {
        guarded {
            val first = ParentCalendar.firstMonth(profile.createdOn(), clock.today())
            _state.update { it.copy(firstMonth = minOf(first, current)) }
            load(current)
        }
        guarded {
            val records = brushing.sessionsBetween(weekStart(today).minusWeeks(1), today)
            _state.update { it.copy(week = ParentWeek.from(today, records)) }
        }
        guarded { profile.profile.collect { child -> _state.update { it.copy(child = child) } } }
        guarded { brushing.streakDaysFlow.collect { days -> _state.update { it.copy(streak = StreakCalculator(days).current(today)) } } }
        guarded { level.collect { level -> _state.update { it.copy(brushyLevel = level) } } }
        viewModelScope.launch {
            brushing.brushedDays.collect { days -> _state.update { it.copy(diplomaEarned = Journey.progress(days).diplomaEarned) } }
        }
        viewModelScope.launch {
            settings.settings.collect { s ->
                _state.update {
                    it.copy(
                        durationMin = s.durationMin,
                        morning = s.morningReminder,
                        evening = s.eveningReminder,
                        hapticsEnabled = s.hapticsEnabled,
                        brushingSound = s.brushingSound,
                        proBrushing = s.proBrushing,
                        bedtimeEnding = s.bedtimeEnding,
                        brushingVoice = s.brushingVoice,
                        morningEnabled = s.morningReminderEnabled,
                        eveningEnabled = s.eveningReminderEnabled,
                        dentistDate = s.dentistDate,
                        dentistReminderEnabled = s.dentistReminderEnabled,
                        maintenanceMode = s.maintenanceMode,
                    )
                }
            }
        }
    }

    fun previousMonth() = _state.value.let { if (it.canGoBack) launchLoad(it.month.minusMonths(1)) }
    fun nextMonth() = _state.value.let { if (it.canGoForward) launchLoad(it.month.plusMonths(1)) }

    fun select(day: CalendarDay) {
        if (day.date > today || !proxy.isAuthorized) return
        _state.update {
            it.copy(selected = day.date.takeIf { ParentPanelState.selectable(day) }, message = null)
        }
        detailLoad?.cancel()
        detailLoad = guarded {
            val sessions = brushing.sessionsBetween(day.date, day.date).sortedBy { it.startedAt }
            _state.update { it.copy(detail = DayDetail(day.date, sessions)) }
        }
    }

    fun closeDetail() {
        detailLoad?.cancel()
        _state.update { it.copy(detail = null) }
    }

    /** "Popravi niz": parent repair of the selected red day (free, max one per ISO week). */
    fun repair() {
        val date = _state.value.selected ?: run { _state.update { it.copy(message = RepairMessage.PickADay) }; return }
        guarded {
            val message = when (val r = proxy.approveMissedDay(date)) {
                is RepairResult.Repaired -> RepairMessage.Repaired(date)
                is RepairResult.NotAllowed -> if (r.reason == RepairResult.Reason.WEEKLY_LIMIT) RepairMessage.WeeklyLimit else RepairMessage.NotAllowed
                is RepairResult.InsufficientBalance -> RepairMessage.NotAllowed
            }
            _state.update { it.copy(selected = null, message = message) }
            load(_state.value.month)
        }
    }

    fun editChild(name: String, year: String) = guarded {
        val normalized = ProfileRules.normalizeName(name) ?: return@guarded
        if (!ProfileRules.isValidBirthYear(year, clock.today().year) || profile.get() == null) return@guarded
        if (!proxy.isAuthorized) throw ParentAccessDeniedException()
        profile.save(normalized, year.toInt())
    }

    fun setHapticsEnabled(enabled: Boolean) = guarded { proxy.setHapticsEnabled(enabled) }
    fun setBrushingSound(enabled: Boolean) = guarded { proxy.setBrushingSound(enabled) }
    fun setProBrushing(enabled: Boolean) = guarded { proxy.setProBrushing(enabled) }
    fun setBedtimeEnding(enabled: Boolean) = guarded { proxy.setBedtimeEnding(enabled) }
    fun setMaintenanceMode(enabled: Boolean) = guarded { proxy.setMaintenanceMode(enabled) }
    fun setBrushingVoice(enabled: Boolean) = guarded { proxy.setBrushingVoice(enabled) }
    fun setDuration(minutes: Int) = guarded { proxy.setBrushingDuration(minutes) }
    fun setMorning(time: LocalTime) = guarded { proxy.setMorningReminder(time) }
    fun setEvening(time: LocalTime) = guarded { proxy.setEveningReminder(time) }

    fun setMorningEnabled(enabled: Boolean) = guarded { proxy.setMorningReminderEnabled(enabled) }
    fun setEveningEnabled(enabled: Boolean) = guarded { proxy.setEveningReminderEnabled(enabled) }

    fun setDentistDate(date: LocalDate?) = guarded {
        proxy.setDentistDate(date)
        _state.update { it.copy(dentistConfirmation = null) }
    }

    fun setDentistReminder(enabled: Boolean) = guarded { proxy.setDentistReminderEnabled(enabled) }

    fun confirmDentistVisit(date: LocalDate) = guarded {
        val result = proxy.confirmDentistVisit(date)
        if (result != DentistConfirmation.UNAVAILABLE) _state.update { it.copy(dentistConfirmation = result) }
    }

    fun loadDentistSummary() = guarded {
        val today = clock.today()
        val from = today.minusDays(DentistSummary.DAYS - 1)
        val summary = DentistSummary.from(brushing.sessionsBetween(from, today))
        _state.update { it.copy(dentistSummary = summary) }
    }

    fun startDelete() = _state.update { it.copy(deleteStep = DeleteStep.CONFIRM) }
    fun confirmDelete() {
        deletePin.reset()
        _state.update { it.copy(deleteStep = DeleteStep.PIN) }
    }
    fun cancelDelete() = _state.update { it.copy(deleteStep = DeleteStep.NONE) }

    private fun launchLoad(month: YearMonth) = guarded { load(month) }

    private suspend fun load(month: YearMonth) {
        try {
            val days = proxy.calendar(month)
            _state.update { it.copy(month = month, days = days, selected = it.selected?.takeIf { d -> YearMonth.from(d) == month }) }
        } catch (_: ParentAccessDeniedException) {
            _denied.value = true
        }
    }

    private fun guarded(block: suspend () -> Unit): Job =
        viewModelScope.launch {
            try {
                if (!proxy.isAuthorized) throw ParentAccessDeniedException()
                block()
            } catch (_: ParentAccessDeniedException) {
                _denied.value = true
            }
        }
}

enum class ChangePinStep { OLD, NEW, CONFIRM, DONE }

data class ChangePinState(val step: ChangePinStep = ChangePinStep.OLD, val digits: String = "", val mismatch: Boolean = false)

/** "Promijeni PIN": old PIN (checked by the Proxy, with lockout) → new PIN → confirm. */
class ChangePinViewModel(private val proxy: ParentSettingsProxy) : ViewModel() {
    private var oldPin = ""
    private var newPin = ""
    private val _state = MutableStateFlow(ChangePinState())
    val state: StateFlow<ChangePinState> = _state.asStateFlow()

    /** The OLD step's entry (wrong attempts / lockout feedback). */
    val oldEntry = PinEntry(viewModelScope, proxy) { pin ->
        oldPin = pin
        _state.value = ChangePinState(ChangePinStep.NEW)
    }

    fun digit(c: Char) {
        val s = _state.value
        when (s.step) {
            ChangePinStep.OLD -> oldEntry.digit(c)
            ChangePinStep.NEW, ChangePinStep.CONFIRM -> {
                if (s.digits.length >= PinRules.LENGTH) return
                val pin = s.digits + c
                _state.value = s.copy(digits = pin, mismatch = false)
                if (pin.length == PinRules.LENGTH) complete(s.step, pin)
            }
            ChangePinStep.DONE -> Unit
        }
    }

    fun backspace() {
        if (_state.value.step == ChangePinStep.OLD) oldEntry.backspace() else _state.update { it.copy(digits = it.digits.dropLast(1)) }
    }

    private fun complete(step: ChangePinStep, pin: String) {
        if (step == ChangePinStep.NEW) {
            newPin = pin
            _state.value = ChangePinState(ChangePinStep.CONFIRM)
            return
        }
        if (pin != newPin) {
            _state.value = ChangePinState(ChangePinStep.NEW, mismatch = true)
            return
        }
        viewModelScope.launch {
            val ok = try {
                proxy.changePin(oldPin, newPin)
            } catch (_: ParentAccessDeniedException) {
                false
            }
            _state.value = if (ok) ChangePinState(ChangePinStep.DONE) else ChangePinState(ChangePinStep.OLD)
        }
    }
}

/** Live values for "Spremljeni podaci". */
data class StoredDataState(
    val childName: String? = null,
    val birthYear: Int? = null,
    val sessions: Int = 0,
    val balance: Int = 0,
    val ownedItems: Int = 0,
)

class StoredDataViewModel(profile: ProfileRepository, sessions: Flow<Int>, economy: EconomyRepository, shop: ShopRepository) : ViewModel() {
    val state: StateFlow<StoredDataState> = combine(profile.profile, sessions, economy.balance, shop.owned) { p, n, b, owned ->
        StoredDataState(p?.name, p?.birthYear, n, b, owned.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StoredDataState())
}
