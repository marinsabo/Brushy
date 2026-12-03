package hr.brushy.app.domain.tasks

import hr.brushy.app.core.time.DayRules
import hr.brushy.app.core.time.Slot
import hr.brushy.app.domain.model.BrushingRecord
import hr.brushy.app.domain.model.QuizAttemptRecord
import java.time.Instant
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * The 7-task pool (PRODUCT_SPEC §6). [name] is the stable id used in `WeeklyTaskClaim.taskId` and
 * refKeys; names/descriptions shown to the child live in string resources.
 */
enum class WeeklyTaskType(val target: Int) {
    MAJSTOR_KVIZOVA(2),
    SVEZNALICA(1),
    ISTRAZIVAC(5),
    CETKAC(10),
    RANORANILAC(5),
    NOCNA_STRAZA(5),
    SAVRSEN_DAN(3),
}

enum class TaskStatus { IN_PROGRESS, COMPLETED, CLAIMED }

data class WeeklyTaskState(val type: WeeklyTaskType, val progress: Int, val status: TaskStatus) {
    val target: Int get() = type.target
}

data class WeeklyTasksState(val weekId: String, val tasks: List<WeeklyTaskState>) {
    /** Ring %: mean of min(progress/target, 1) over the 3 tasks, rounded (0..100). */
    val ringPercent: Int
        get() = if (tasks.isEmpty()) 0
        else (tasks.sumOf { minOf(it.progress.toDouble() / it.target, 1.0) } / tasks.size * 100).roundToInt()
}

/** Everything the child did in one ISO week that weekly tasks count. */
data class WeekActivity(
    /** Sessions whose slot date falls in the week. */
    val sessions: List<BrushingRecord>,
    val quizAttempts: List<QuizAttemptRecord>,
    /** Distinct food ids looked up in the week. */
    val foodsViewed: Set<String>,
)

/** Persistence for weekly tasks (implemented by `WeeklyTaskRepository`). */
interface TaskHistory {
    suspend fun weekActivity(weekStart: LocalDate): WeekActivity
    suspend fun claimedTasks(weekId: String): Set<WeeklyTaskType>
    /** Inserts the claim; false if already claimed. */
    suspend fun recordClaim(weekId: String, task: WeeklyTaskType, at: Instant): Boolean
    suspend fun recordFoodLookup(foodId: String, date: LocalDate, at: Instant)
}

/** Deterministic weekly task selection and progress derived from history (PRODUCT_SPEC §6). */
object WeeklyTaskGenerator {
    const val TASKS_PER_WEEK = 3

    private val BRUSHING = listOf(WeeklyTaskType.CETKAC, WeeklyTaskType.RANORANILAC, WeeklyTaskType.NOCNA_STRAZA, WeeklyTaskType.SAVRSEN_DAN)
    private val LEARNING = listOf(WeeklyTaskType.MAJSTOR_KVIZOVA, WeeklyTaskType.SVEZNALICA, WeeklyTaskType.ISTRAZIVAC)
    /** The 6 pairs of brushing tasks. */
    private val PAIRS = BRUSHING.flatMapIndexed { i, first -> BRUSHING.drop(i + 1).map { listOf(first, it) } }

    /**
     * 2 brushing tasks + 1 learning task for the ISO week containing [date] (PRODUCT_SPEC §6). Pairs
     * cycle every 6 weeks and the learning task shifts by one each cycle, so all 18 combinations
     * come round; same week → same tasks on every device/run.
     */
    fun tasksFor(date: LocalDate): List<WeeklyTaskType> {
        val week = Math.floorDiv(DayRules.weekStart(date).toEpochDay(), 7L)
        val pair = PAIRS[Math.floorMod(week, PAIRS.size.toLong()).toInt()]
        val learning = LEARNING[Math.floorMod(week + Math.floorDiv(week, PAIRS.size.toLong()), LEARNING.size.toLong()).toInt()]
        return pair + learning
    }

    /** Raw progress of [type] (uncapped). Brushing counts distinct slot instances, so re-brushing can't farm. */
    fun progress(type: WeeklyTaskType, week: WeekActivity): Int {
        val slots = week.sessions.filter { it.completed }.map { it.slotDate to it.slot }.toSet()
        fun daysWith(slot: Slot) = slots.filter { it.second == slot }.map { it.first }.toSet()
        return when (type) {
            WeeklyTaskType.MAJSTOR_KVIZOVA -> week.quizAttempts.map { it.levelId }.distinct().size
            WeeklyTaskType.SVEZNALICA -> week.quizAttempts.count { it.perfect }
            WeeklyTaskType.ISTRAZIVAC -> week.foodsViewed.size
            WeeklyTaskType.CETKAC -> slots.size
            WeeklyTaskType.RANORANILAC -> daysWith(Slot.MORNING).size
            WeeklyTaskType.NOCNA_STRAZA -> daysWith(Slot.EVENING).size
            WeeklyTaskType.SAVRSEN_DAN -> daysWith(Slot.MORNING).intersect(daysWith(Slot.EVENING)).size
        }
    }

    fun state(date: LocalDate, week: WeekActivity, claimed: Set<WeeklyTaskType>): WeeklyTasksState =
        WeeklyTasksState(
            weekId = DayRules.weekId(date),
            tasks = tasksFor(date).map { type ->
                val p = progress(type, week)
                val status = when {
                    type in claimed -> TaskStatus.CLAIMED
                    p >= type.target -> TaskStatus.COMPLETED
                    else -> TaskStatus.IN_PROGRESS
                }
                WeeklyTaskState(type, p.coerceAtMost(type.target), status)
            },
        )
}
