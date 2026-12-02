package hr.brushy.app.feature.streak

import java.time.LocalDate
import hr.brushy.app.core.time.DayRules
import kotlinx.coroutines.delay
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.brushy.app.data.repo.StreakInfo
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.RepairOption
import hr.brushy.app.domain.streak.RepairResult
import hr.brushy.app.domain.streak.StreakBreak
import hr.brushy.app.domain.streak.StreakRepairService
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** "BLISTAVO!": the streak just extended by today's first session. */
class StreakExtendedViewModel(streak: Flow<StreakInfo>) : ViewModel() {
    val streak: StateFlow<StreakInfo?> = streak.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

data class StreakBrokenUi(
    val streakBreak: StreakBreak? = null,
    val week: List<DayMark>? = null,
    val option: RepairOption = RepairOption.Hidden,
    val busy: Boolean = false,
    val repairSuccess: RepairSuccess? = null,
)

data class RepairSuccess(val current: Int, val week: List<DayMark>, val includesToday: Boolean)

/** Start over or optionally repair a single missed day (PRODUCT_SPEC §4). */
class StreakBrokenViewModel(private val repair: StreakRepairService, streak: Flow<StreakInfo>) : ViewModel() {
    private val _ui = MutableStateFlow(StreakBrokenUi())
    val ui: StateFlow<StreakBrokenUi> = _ui.asStateFlow()

    private val _done = Channel<Unit>(Channel.CONFLATED)
    /** Emits when the screen should close (repaired or dismissed). */
    val done: Flow<Unit> = _done.receiveAsFlow()

    init {
        viewModelScope.launch { refreshOffer() }
        viewModelScope.launch { streak.collect { _ui.value = _ui.value.copy(week = it.week) } }
    }

    private suspend fun refreshOffer() {
        val streakBreak = repair.pendingBreak()
        val option = repair.paidRepairOption(streakBreak)
        _ui.value = _ui.value.copy(streakBreak = streakBreak, option = option)
    }

    fun repair() {
        val missedDay = _ui.value.streakBreak?.firstMissedDay ?: return
        act { repairDay(missedDay) }
    }

    private suspend fun repairDay(missedDay: LocalDate) {
        when (val result = repair.repairPaid(missedDay)) {
            is RepairResult.Repaired -> {
                val date = result.restored.date
                val today = date.plusDays(1)
                val includesToday = DayRules.weekId(date) == DayRules.weekId(today)
                val calculator = repair.calculator()
                val success = RepairSuccess(
                    calculator.current(today),
                    calculator.weekStrip(if (includesToday) today else date),
                    includesToday,
                )
                _ui.value = _ui.value.copy(repairSuccess = success)
                delay(1_250)
                _done.send(Unit)
            }
            // Balance changed or the break is no longer repairable: show the current option.
            else -> refreshOffer()
        }
    }

    fun startOver() = act {
        repair.dismissBreak()
        _done.send(Unit)
    }

    private fun act(block: suspend () -> Unit) {
        if (_ui.value.busy) return
        _ui.value = _ui.value.copy(busy = true)
        viewModelScope.launch {
            try {
                block()
            } finally {
                _ui.value = _ui.value.copy(busy = false)
            }
        }
    }
}
