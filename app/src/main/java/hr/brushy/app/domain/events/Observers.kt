package hr.brushy.app.domain.events

import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.today
import hr.brushy.app.domain.economy.Ledger
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.economy.RefKeys
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.mascot.LevelRules
import hr.brushy.app.domain.streak.StreakCalculator
import hr.brushy.app.domain.streak.StreakHistory
import hr.brushy.app.domain.tasks.TaskHistory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Observer: credits activity rewards to the ledger (idempotent via refKeys). */
class WalletObserver(private val ledger: Ledger) : ActivityObserver {
    override suspend fun onEvent(event: ActivityEvent) {
        when (event) {
            is ActivityEvent.BrushingCompleted -> if (event.reward > 0) {
                ledger.post(event.reward, LedgerReason.BRUSHING, RefKeys.brushing(event.session.id))
            }
            is ActivityEvent.QuizCompleted -> {
                if (event.correctReward > 0) ledger.post(event.correctReward, LedgerReason.QUIZ, RefKeys.quiz(event.levelId, event.newBest))
                if (event.perfectReward > 0) ledger.post(event.perfectReward, LedgerReason.QUIZ_PERFECT, RefKeys.quizPerfect(event.levelId))
            }
            is ActivityEvent.WeeklyTaskClaimed -> if (event.reward > 0) {
                ledger.post(event.reward, LedgerReason.WEEKLY_TASK, RefKeys.task(event.weekId, event.taskId))
            }
            else -> Unit
        }
    }
}

/**
 * Observer: pays milestones in the run containing a newly completed or repaired day.
 * A repair can extend or join historical runs, and the ledger pays each date at most once.
 */
class StreakObserver(
    private val history: StreakHistory,
    private val ledger: Ledger,
) : ActivityObserver {
    override suspend fun onEvent(event: ActivityEvent) {
        val day = when (event) {
            is ActivityEvent.BrushingCompleted -> event.session.localDate
            is ActivityEvent.StreakRepaired -> event.date
            else -> return
        }
        val days = history.streakDays()
        var end = day
        while (end.plusDays(1) in days) end = end.plusDays(1)
        StreakCalculator(days).currentRun(end).forEachIndexed { i, date ->
            val bonus = RewardRules.streakBonus(i + 1)
            if (bonus > 0) ledger.post(bonus, LedgerReason.STREAK_BONUS, RefKeys.streakBonus(date))
        }
    }
}

/** Observer: grants the wardrobe items earned by brushed days (§10) after a completed brushing. */
class EarnedRewardsObserver(private val grant: suspend () -> Unit) : ActivityObserver {
    override suspend fun onEvent(event: ActivityEvent) {
        if (event is ActivityEvent.BrushingCompleted) grant()
    }
}

/**
 * Observer: feeds weekly tasks. Progress itself is derived from history (sessions, quiz attempts,
 * food lookups), so the only thing to record here is the food lookup that has no other history.
 */
class WeeklyTasksObserver(private val history: TaskHistory) : ActivityObserver {
    override suspend fun onEvent(event: ActivityEvent) {
        if (event is ActivityEvent.FoodViewed) history.recordFoodLookup(event.foodId, event.localDate, event.at)
    }
}

/** Progression persistence (implemented by `SettingsRepository`). */
interface ProgressionStore {
    suspend fun celebratedLevel(): Int
    suspend fun setCelebratedLevel(level: Int)
    suspend fun goldenUnlocked(): Boolean
    suspend fun unlockGolden()
}

/**
 * Observer: mascot level from lifetime Zubići and the permanent golden unlock at a 66-day streak.
 * Must be subscribed after [WalletObserver] and [StreakObserver]. A level the child has not yet
 * seen celebrated is exposed in [pendingLevelUp] until [acknowledgeLevelUp].
 */
class ProgressionObserver(
    private val ledger: Ledger,
    private val streak: StreakHistory,
    private val store: ProgressionStore,
    private val clock: Clock,
) : ActivityObserver {
    private val _pendingLevelUp = MutableStateFlow<Int?>(null)
    val pendingLevelUp: StateFlow<Int?> = _pendingLevelUp.asStateFlow()

    override suspend fun onEvent(event: ActivityEvent) = refresh()

    /** Also call on app start so a level reached before a crash is still celebrated. */
    suspend fun refresh() {
        if (!store.goldenUnlocked() && StreakCalculator(streak.streakDays()).current(clock.today()) >= LevelRules.GOLDEN_STREAK) {
            store.unlockGolden()
        }
        val level = LevelRules.levelFor(ledger.lifetimeEarned())
        _pendingLevelUp.value = level.takeIf { it > store.celebratedLevel() }
    }

    suspend fun acknowledgeLevelUp() {
        _pendingLevelUp.value?.let { store.setCelebratedLevel(it) }
        _pendingLevelUp.value = null
    }
}

/**
 * Observer: parent analytics. Subscribed only while the parent panel is open (thesis 8.2); bumps
 * [revision] so the panel reloads its calendar.
 */
class ParentAnalyticsObserver : ActivityObserver {
    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision.asStateFlow()

    override suspend fun onEvent(event: ActivityEvent) {
        when (event) {
            is ActivityEvent.BrushingCompleted, is ActivityEvent.BrushingAbandoned, is ActivityEvent.StreakRepaired -> _revision.value++
            else -> Unit
        }
    }
}
