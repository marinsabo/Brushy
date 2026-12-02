package hr.brushy.app.feature.dashboard

import java.time.DayOfWeek
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.today
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.data.repo.StreakInfo
import hr.brushy.app.domain.activity.WeeklyTaskActivity
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.StreakCalculator
import hr.brushy.app.domain.tasks.TaskStatus
import hr.brushy.app.domain.tasks.WeekActivity
import hr.brushy.app.domain.tasks.WeeklyTaskGenerator
import hr.brushy.app.domain.tasks.WeeklyTaskState
import hr.brushy.app.domain.tasks.WeeklyTaskType
import hr.brushy.app.domain.tasks.WeeklyTasksState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate

/** Everything the dashboard draws (DESIGN_SPEC §3.4). */
data class DashboardUiState(
    val streak: Int,
    val balance: Int,
    /** Mon..Sun. */
    val week: List<DayMark>,
    val avatar: MascotForm,
    val tasks: List<WeeklyTaskState>,
    val ringPercent: Int,
    val today: DayOfWeek? = null,
) {
    companion object {
        /** Before the first emission: today's tasks at zero progress (the tasks card always renders). */
        fun initial(today: LocalDate): DashboardUiState = from(
            StreakInfo(0, StreakCalculator(emptySet()).weekStrip(today)),
            balance = 0,
            look = null,
            tasks = WeeklyTaskGenerator.state(today, WeekActivity(emptyList(), emptyList(), emptySet()), emptySet()),
        ).copy(today = today.dayOfWeek)

        fun from(streak: StreakInfo, balance: Int, look: MascotLook?, tasks: WeeklyTasksState) = DashboardUiState(
            streak = streak.current,
            balance = balance,
            week = streak.week,
            avatar = look?.form ?: MascotForm.Level(1),
            tasks = tasks.tasks,
            ringPercent = tasks.ringPercent,
        )
    }
}

/**
 * Dashboard state from the repositories. "Today"-dependent flows (streak strip, weekly tasks) read
 * the clock when collected, so [onResume] restarts collection — a midnight or week change while the
 * app was in the background is picked up on return.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    streak: Flow<StreakInfo>,
    balance: Flow<Int>,
    look: Flow<MascotLook>,
    tasks: Flow<WeeklyTasksState>,
    private val weeklyTaskActivity: WeeklyTaskActivity,
    private val clock: Clock,
) : ViewModel() {
    private val resumes = MutableStateFlow(0)
    private var midnightRefresh: Job? = null

    val state: StateFlow<DashboardUiState> = resumes
        .flatMapLatest { combine(streak, balance, look, tasks) { s, b, l, t -> DashboardUiState.from(s, b, l, t).copy(today = clock.today().dayOfWeek) } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, DashboardUiState.initial(clock.today()))

    fun onResume() {
        resumes.value++
        midnightRefresh?.cancel()
        midnightRefresh = viewModelScope.launch {
            while (true) {
                val now = clock.now()
                val zone = clock.zone()
                val midnight = now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant()
                delay(Duration.between(now, midnight).toMillis().coerceAtLeast(1))
                resumes.value++
            }
        }
    }

    fun onPause() {
        midnightRefresh?.cancel()
    }

    /** "Preuzmi": credits +40 through the Template Method activity (refused unless completed & unclaimed). */
    fun claim(task: WeeklyTaskType) {
        if (state.value.tasks.none { it.type == task && it.status == TaskStatus.COMPLETED }) return
        viewModelScope.launch { weeklyTaskActivity.execute(task) }
    }
}
