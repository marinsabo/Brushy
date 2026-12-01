package hr.brushy.app.domain.events

import hr.brushy.app.core.time.DayRules
import hr.brushy.app.domain.model.BrushingRecord
import hr.brushy.app.domain.streak.RepairKind
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CopyOnWriteArrayList

/** Something that happened in the gamification system; observers derive their own consequences. */
sealed interface ActivityEvent {
    data class BrushingCompleted(val session: BrushingRecord, val reward: Int) : ActivityEvent
    data class BrushingAbandoned(val session: BrushingRecord) : ActivityEvent
    data class QuizCompleted(
        val levelId: String,
        val correct: Int,
        val total: Int,
        val newBest: Int,
        val correctReward: Int,
        val perfectReward: Int,
    ) : ActivityEvent
    data class WeeklyTaskClaimed(val weekId: String, val taskId: String, val reward: Int) : ActivityEvent
    data class FoodViewed(val foodId: String, val at: Instant, val localDate: LocalDate) : ActivityEvent
    data class StreakRepaired(val date: LocalDate, val kind: RepairKind) : ActivityEvent
}

fun interface ActivityObserver {
    suspend fun onEvent(event: ActivityEvent)
}

/**
 * Observer pattern (thesis 8.2): the subject. Observers are notified sequentially in subscription
 * order (Wallet before Progression, so levels see the new balance).
 */
class ActivityEventBus {
    private val observers = CopyOnWriteArrayList<ActivityObserver>()

    fun subscribe(observer: ActivityObserver) {
        observers.addIfAbsent(observer)
    }

    fun unsubscribe(observer: ActivityObserver) {
        observers.remove(observer)
    }

    suspend fun publish(event: ActivityEvent) {
        observers.forEach { it.onEvent(event) }
    }
}

/** Convenience used by features: food lookups feed the "Istraživač" weekly task. */
fun foodViewed(foodId: String, at: Instant, zone: java.time.ZoneId) =
    ActivityEvent.FoodViewed(foodId, at, DayRules.localDate(at, zone))
