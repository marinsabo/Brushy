package hr.brushy.app.data.repo

import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.core.time.today
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.db.FoodLookupEntity
import hr.brushy.app.data.db.WeeklyTaskClaimEntity
import hr.brushy.app.domain.activity.BrushingLog
import hr.brushy.app.domain.model.QuizAttemptRecord
import hr.brushy.app.domain.tasks.TaskHistory
import hr.brushy.app.domain.tasks.WeekActivity
import hr.brushy.app.domain.tasks.WeeklyTaskGenerator
import hr.brushy.app.domain.tasks.WeeklyTaskType
import hr.brushy.app.domain.tasks.WeeklyTasksState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import java.time.Instant
import java.time.LocalDate

/**
 * Weekly tasks: claims and food lookups in Room; progress derived from history. Claim via
 * `WeeklyTaskActivity`. [state] is for the week containing "today" at collection time.
 */
class WeeklyTaskRepository(
    private val db: BrushyDatabase,
    private val brushing: BrushingLog,
    private val clock: Clock,
) : TaskHistory {
    private val dao = db.taskDao()
    private val quizDao = db.quizDao()

    val state: Flow<WeeklyTasksState> = flow {
        val today = clock.today()
        val start = DayRules.weekStart(today)
        val (from, to) = start.toString() to start.plusDays(7).toString()
        emitAll(
            combine(
                db.brushingDao().observeBetween(from, to),
                quizDao.observeAttemptsBetween(from, start.plusDays(6).toString()),
                dao.observeFoodsBetween(from, start.plusDays(6).toString()),
                dao.observeClaimed(DayRules.weekId(today)),
            ) { _, _, _, claimed ->
                WeeklyTaskGenerator.state(today, weekActivity(start), claimed.mapNotNull(::taskOf).toSet())
            },
        )
    }

    override suspend fun weekActivity(weekStart: LocalDate): WeekActivity {
        val end = weekStart.plusDays(6)
        val week = weekStart..end
        return WeekActivity(
            // A session on Monday 01:00 of the next week still belongs to this Sunday's evening.
            sessions = brushing.sessionsBetween(weekStart, end.plusDays(1)).filter { it.slotDate in week },
            quizAttempts = quizDao.attemptsBetween(weekStart.toString(), end.toString()).map {
                QuizAttemptRecord(it.levelId, it.correct, it.total, Instant.ofEpochMilli(it.completedAt), LocalDate.parse(it.localDate))
            },
            foodsViewed = dao.foodsBetween(weekStart.toString(), end.toString()).toSet(),
        )
    }

    override suspend fun claimedTasks(weekId: String): Set<WeeklyTaskType> = dao.claimed(weekId).mapNotNull(::taskOf).toSet()

    override suspend fun recordClaim(weekId: String, task: WeeklyTaskType, at: Instant): Boolean =
        dao.insertClaim(WeeklyTaskClaimEntity(weekId, task.name, at.toEpochMilli())) != -1L

    /** Ids of the foods the child looked up in the Laboratorij, most recent first. */
    fun recentFoods(limit: Int): Flow<List<String>> = dao.observeRecentFoods(limit)

    override suspend fun recordFoodLookup(foodId: String, date: LocalDate, at: Instant) =
        dao.insertFoodLookup(FoodLookupEntity(foodId, date.toString(), at.toEpochMilli()))

    private fun taskOf(id: String) = WeeklyTaskType.entries.firstOrNull { it.name == id }
}
