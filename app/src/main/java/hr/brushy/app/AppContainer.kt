package hr.brushy.app

import android.content.Context
import android.util.Log
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.withTransaction
import hr.brushy.app.core.audio.SoundPoolUiSounds
import hr.brushy.app.core.audio.UiSounds
import hr.brushy.app.core.haptics.AndroidHaptics
import hr.brushy.app.core.haptics.HapticMood
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.core.time.AndroidElapsedClock
import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.SystemClock
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.prefs.settingsDataStore
import hr.brushy.app.data.repo.BrushingRepository
import hr.brushy.app.data.repo.EconomyRepository
import hr.brushy.app.data.repo.FoodRepository
import hr.brushy.app.data.repo.KeystorePinHasher
import hr.brushy.app.data.repo.LocalParentSettings
import hr.brushy.app.data.repo.MascotRepository
import hr.brushy.app.data.repo.ProfileRepository
import hr.brushy.app.data.repo.QuizRepository
import hr.brushy.app.data.repo.SettingsRepository
import hr.brushy.app.data.repo.ShopRepository
import hr.brushy.app.data.repo.WeeklyTaskRepository
import hr.brushy.app.domain.activity.BrushingActivity
import hr.brushy.app.domain.activity.QuizActivity
import hr.brushy.app.domain.activity.Transactor
import hr.brushy.app.domain.activity.WeeklyTaskActivity
import hr.brushy.app.domain.events.ActivityEventBus
import hr.brushy.app.domain.events.EarnedRewardsObserver
import hr.brushy.app.domain.events.ParentAnalyticsObserver
import hr.brushy.app.domain.events.ProgressionObserver
import hr.brushy.app.domain.events.StreakObserver
import hr.brushy.app.domain.events.WalletObserver
import hr.brushy.app.domain.events.WeeklyTasksObserver
import hr.brushy.app.domain.parent.ElapsedClock
import hr.brushy.app.domain.parent.ParentSettingsProxy
import hr.brushy.app.domain.streak.StreakRepairService
import hr.brushy.app.domain.timer.TimerEngine
import hr.brushy.app.reminders.AlarmReminderScheduler
import hr.brushy.app.reminders.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.FileNotFoundException
import kotlin.time.TimeSource

/**
 * Manual DI: builds every long-lived object once. Features get dependencies through
 * [vmFactory] inside a composable:
 * ```
 * val container = LocalAppContainer.current
 * val vm: StreakBrokenViewModel = viewModel(factory = container.vmFactory { StreakBrokenViewModel(streakRepair, brushingRepository.streak) })
 * ```
 */
class AppContainer(
    context: Context,
    val clock: Clock = SystemClock,
    val database: BrushyDatabase = BrushyDatabase.create(context),
    dataStore: DataStore<Preferences> = context.applicationContext.settingsDataStore,
    val reminderScheduler: ReminderScheduler = AlarmReminderScheduler(context.applicationContext, clock),
    private val timerTimeSource: TimeSource.WithComparableMarks = TimeSource.Monotonic,
    elapsedClock: ElapsedClock = AndroidElapsedClock(context.applicationContext),
) {
    /** Process-wide scope for fire-and-forget work (e.g. startup refreshes). */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val content = ContentLoader(
        open = { name ->
            try {
                context.assets.open("content/$name")
            } catch (_: FileNotFoundException) {
                null
            }
        },
        onError = { name, e -> Log.w("Brushy", "Content $name could not be loaded", e) },
    )

    // Repositories (Flows for UI; ViewModels never see DAOs)
    val settingsRepository = SettingsRepository(dataStore, KeystorePinHasher())
    internal val haptics = AndroidHaptics(context.applicationContext, defaultMood = {
        if (DayRules.isBedtime(clock.now().atZone(clock.zone()).toLocalTime())) HapticMood.EVENING
        else HapticMood.NORMAL
    })
    internal val uiSounds: UiSounds = SoundPoolUiSounds(context.applicationContext, settingsRepository) {
        DayRules.isBedtime(clock.now().atZone(clock.zone()).toLocalTime())
    }
    /** Zubići already credited on a reward screen that the next screen's Zubići chip still counts in (quiz end). */
    val arrivingCoins = MutableStateFlow(0)
    val profileRepository = ProfileRepository(database.profileDao(), clock)
    val economyRepository = EconomyRepository(database, clock)
    val brushingRepository = BrushingRepository(database, economyRepository, profileRepository, clock)
    val quizRepository = QuizRepository(database, content, clock)
    val foodRepository = FoodRepository(content)
    val shopRepository = ShopRepository(database, economyRepository, clock)
    val weeklyTaskRepository = WeeklyTaskRepository(database, brushingRepository, clock)
    val mascotRepository = MascotRepository(economyRepository, settingsRepository, shopRepository)

    // Gamification engine: Observer subject + observers (order matters: wallet → streak → tasks → progression)
    val eventBus = ActivityEventBus()
    val progression = ProgressionObserver(economyRepository, brushingRepository, settingsRepository, clock)
    /** Subscribe while the parent panel is open; unsubscribe when it closes. */
    val parentAnalytics = ParentAnalyticsObserver()

    init {
        eventBus.subscribe(WalletObserver(economyRepository))
        eventBus.subscribe(StreakObserver(brushingRepository, economyRepository))
        eventBus.subscribe(WeeklyTasksObserver(weeklyTaskRepository))
        eventBus.subscribe(EarnedRewardsObserver(::grantEarnedRewards))
        eventBus.subscribe(progression)
    }

    // Template Method activities for brushing, quizzes and weekly tasks.
    private val transactor = object : Transactor {
        override suspend fun <T> run(block: suspend () -> T): T = database.withTransaction { block() }
    }
    val brushingActivity = BrushingActivity(brushingRepository, clock, eventBus, transactor)
    val quizActivity = QuizActivity(quizRepository, clock, eventBus, transactor)
    val weeklyTaskActivity = WeeklyTaskActivity(weeklyTaskRepository, clock, eventBus, transactor)
    val streakRepair = StreakRepairService(brushingRepository, economyRepository, eventBus, clock)

    /** PIN-guarded parent settings (Proxy). Call `unlock(pin)` on the gate, `endSession()` on leaving. */
    val parentSettings = ParentSettingsProxy(
        LocalParentSettings(
            settingsRepository, brushingRepository, streakRepair, reminderScheduler, economyRepository, clock, ::clearAllData,
            // The reward can cross a level threshold; the next reward screen celebrates it.
            onRewarded = progression::refresh,
        ),
        settingsRepository,
        clock,
        attemptStore = settingsRepository,
        elapsed = elapsedClock,
    )

    /** A timer engine bound to [scope] (normally `viewModelScope`). */
    fun timerEngine(scope: CoroutineScope) = TimerEngine(scope, clock, timeSource = timerTimeSource)

    /** Grants the brushed-day rewards (§10); call after a completed brushing and on app start. */
    suspend fun grantEarnedRewards() = shopRepository.grantEarnedRewards(brushingRepository.brushedDayCount())

    /** GDPR wipe: Room + DataStore + alarms. The app then restarts at Welcome. */
    suspend fun clearAllData() {
        withContext(Dispatchers.IO) { database.clearAllTables() }
        parentSettings.clearForWipe { settingsRepository.clear() }
        progression.refresh()
        reminderScheduler.cancelAll()
    }

    /** ViewModel factory for `viewModel(factory = container.vmFactory { ... })`. */
    inline fun <reified VM : ViewModel> vmFactory(crossinline create: AppContainer.() -> VM): ViewModelProvider.Factory =
        viewModelFactory { initializer { create() } }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> { error("AppContainer not provided") }
