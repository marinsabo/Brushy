package hr.brushy.app.feature

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.AppContainer
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.data.repo.StreakInfo
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.tasks.TaskStatus
import hr.brushy.app.domain.tasks.WeeklyTaskGenerator
import hr.brushy.app.domain.tasks.WeeklyTaskState
import hr.brushy.app.domain.tasks.WeeklyTaskType
import hr.brushy.app.domain.tasks.WeeklyTasksState
import hr.brushy.app.feature.dashboard.DashboardUiState
import hr.brushy.app.feature.dashboard.DashboardViewModel
import hr.brushy.app.testing.FakeClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class DashboardViewModelTest {
    @get:Rule val tmp = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    /** A Wednesday whose ISO week includes the Istraživač task (found below, deterministic). */
    private val day: LocalDate = generateSequence(LocalDate.parse("2026-12-02")) { it.plusWeeks(1) }
        .first { WeeklyTaskType.ISTRAZIVAC in WeeklyTaskGenerator.tasksFor(it) }
    private val clock = FakeClock.at(day.atTime(18, 0))
    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var db: BrushyDatabase
    private lateinit var c: AppContainer

    @Before fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = BrushyDatabase.inMemory(context)
        val store = PreferenceDataStoreFactory.create(scope = storeScope) { tmp.newFile("settings.preferences_pb") }
        c = AppContainer(context, clock, db, store)
        // Finish Room initialization before an eager query can race teardown.
        runBlocking { c.economyRepository.balance() }
    }

    @After fun tearDown() {
        // Stop the view models' eager collection before the database closes (avoids a close/query deadlock).
        viewModels.clear()
        runBlocking { dashboardJob?.join() }
        db.close()
        storeScope.cancel()
        Dispatchers.resetMain()
    }

    private val viewModels = ViewModelStore()
    private var dashboardJob: Job? = null

    private fun vm(): DashboardViewModel = ViewModelProvider(
        viewModels,
        viewModelFactory {
            initializer {
                DashboardViewModel(
                    c.brushingRepository.streak, c.economyRepository.balance, c.mascotRepository.look, c.weeklyTaskRepository.state,
                    c.weeklyTaskActivity, c.clock,
                )
            }
        },
    )[DashboardViewModel::class.java].also { dashboardJob = it.viewModelScope.coroutineContext[Job] }

    @Test fun mapsRepositoryStateToUi() {
        val week = listOf(DayMark.DONE, DayMark.DONE, DayMark.MISSED, DayMark.DONE, DayMark.DONE, DayMark.DONE, DayMark.CHEST)
        val tasks = WeeklyTasksState(
            "2026-W49",
            listOf(
                WeeklyTaskState(WeeklyTaskType.MAJSTOR_KVIZOVA, 1, TaskStatus.IN_PROGRESS),
                WeeklyTaskState(WeeklyTaskType.SVEZNALICA, 1, TaskStatus.COMPLETED),
                WeeklyTaskState(WeeklyTaskType.ISTRAZIVAC, 5, TaskStatus.CLAIMED),
            ),
        )
        val ui = DashboardUiState.from(StreakInfo(3, week), 350, MascotLook(3, MascotForm.Level(3), Loadout()), tasks)
        assertEquals(3, ui.streak)
        assertEquals(350, ui.balance)
        assertEquals(week, ui.week)
        assertEquals(MascotForm.Level(3), ui.avatar)
        assertEquals(listOf(TaskStatus.IN_PROGRESS, TaskStatus.COMPLETED, TaskStatus.CLAIMED), ui.tasks.map { it.status })
        assertEquals(83, ui.ringPercent) // (0.5 + 1 + 1) / 3
    }

    @Test fun goldenFormIsShownAsAvatar() {
        val ui = DashboardUiState.from(StreakInfo(66, List(7) { DayMark.DONE }), 0, MascotLook(8, MascotForm.Golden, Loadout()), WeeklyTasksState("w", emptyList()))
        assertEquals(MascotForm.Golden, ui.avatar)
        assertEquals(0, ui.ringPercent)
    }

    @Test fun initialStateAlwaysHasThreeTasks() {
        val ui = DashboardUiState.initial(day)
        assertEquals(3, ui.tasks.size)
        assertTrue(ui.tasks.all { it.status == TaskStatus.IN_PROGRESS && it.progress == 0 })
        assertEquals(DayMark.CHEST, ui.week.last())
        assertEquals(MascotForm.Level(1), ui.avatar)
    }

    @Test fun emptyDatabaseRendersDayOne() = runBlocking {
        val vm = vm()
        val s = withTimeout(5_000) { vm.state.first { it.tasks.isNotEmpty() } }
        assertEquals(0, s.streak)
        assertEquals(0, s.balance)
        assertEquals(WeeklyTaskGenerator.tasksFor(day), s.tasks.map { it.type })
        assertEquals(0, s.ringPercent)
    }

    @Test fun claimCreditsFortyOnceThroughTheEngine() = runBlocking {
        repeat(5) { c.weeklyTaskRepository.recordFoodLookup("food$it", day, clock.now()) }
        val vm = vm()
        withTimeout(5_000) { vm.state.first { s -> s.tasks.any { it.type == WeeklyTaskType.ISTRAZIVAC && it.status == TaskStatus.COMPLETED } } }

        vm.claim(WeeklyTaskType.ISTRAZIVAC)
        val after = withTimeout(5_000) {
            vm.state.first { s -> s.balance == 40 && s.tasks.any { it.type == WeeklyTaskType.ISTRAZIVAC && it.status == TaskStatus.CLAIMED } }
        }
        assertEquals(40, after.balance)

        vm.claim(WeeklyTaskType.ISTRAZIVAC) // already claimed → refused
        assertEquals(40, c.economyRepository.balance())
    }

    @Test fun claimingAnUnfinishedTaskDoesNothing() = runBlocking {
        val vm = vm()
        withTimeout(5_000) { vm.state.first { it.tasks.isNotEmpty() } }
        vm.claim(WeeklyTaskType.ISTRAZIVAC)
        assertEquals(0, c.economyRepository.balance())
    }

    @Test fun resumeAfterWeekChangeReloadsTodayDependentState() = runBlocking {
        repeat(5) { c.weeklyTaskRepository.recordFoodLookup("food$it", day, clock.now()) }
        val vm = vm()
        withTimeout(5_000) { vm.state.first { s -> s.tasks.any { it.status == TaskStatus.COMPLETED } } }

        // The app sat in the background over the weekend: next Monday's tasks start fresh.
        val monday = DayRules.weekStart(day).plusWeeks(1)
        clock.setLocal(LocalDateTime.of(monday, java.time.LocalTime.of(7, 0)))
        vm.onResume()
        val s = withTimeout(5_000) { vm.state.first { it.tasks.map { t -> t.type } == WeeklyTaskGenerator.tasksFor(monday) } }
        assertTrue(s.tasks.all { it.status == TaskStatus.IN_PROGRESS && it.progress == 0 })
        assertEquals(List(6) { DayMark.EMPTY } + DayMark.CHEST, s.week)
    }
}
