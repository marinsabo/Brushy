package hr.brushy.app.feature.streak

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.brushy.app.data.repo.StreakInfo
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.RepairOption
import hr.brushy.app.domain.streak.RepairResult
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
    val streak: Int = 0,
    val week: List<DayMark> = emptyList(),
    val option: RepairOption = RepairOption.Hidden,
    val busy: Boolean = false,
)

/** "NIZ JE PUKAO!": paid repair (exactly one missed day, 200 Zubići) or start over (PRODUCT_SPEC §4). */
class StreakBrokenViewModel(private val repair: StreakRepairService, streak: Flow<StreakInfo>) : ViewModel() {
    private val _ui = MutableStateFlow(StreakBrokenUi())
    val ui: StateFlow<StreakBrokenUi> = _ui.asStateFlow()

    private val _done = Channel<Unit>(Channel.CONFLATED)
    /** Emits when the screen should close (repaired or dismissed). */
    val done: Flow<Unit> = _done.receiveAsFlow()

    init {
        viewModelScope.launch { _ui.value = _ui.value.copy(option = repair.paidRepairOption()) }
        viewModelScope.launch { streak.collect { _ui.value = _ui.value.copy(streak = it.current, week = it.week) } }
    }

    /** "POPRAVI NIZ! (200 🦷)". */
    fun repair() = act {
        when (repair.repairPaid()) {
            is RepairResult.Repaired -> _done.send(Unit)
            // Balance changed or the break is no longer repairable: show the current option.
            else -> _ui.value = _ui.value.copy(option = repair.paidRepairOption())
        }
    }

    /** "Ne hvala, kreni ispočetka". */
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
