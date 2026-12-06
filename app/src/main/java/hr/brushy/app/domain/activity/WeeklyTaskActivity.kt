package hr.brushy.app.domain.activity

import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.core.time.today
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.events.ActivityEvent
import hr.brushy.app.domain.events.ActivityEventBus
import hr.brushy.app.domain.tasks.TaskHistory
import hr.brushy.app.domain.tasks.TaskStatus
import hr.brushy.app.domain.tasks.WeeklyTaskGenerator
import hr.brushy.app.domain.tasks.WeeklyTaskType

data class TaskClaim(val weekId: String, val task: WeeklyTaskType)

/** Template Method steps for "Preuzmi" on a completed weekly task. Claiming twice is refused. */
class WeeklyTaskActivity(
    private val history: TaskHistory,
    private val clock: Clock,
    bus: ActivityEventBus,
    transactor: Transactor = Transactor.Direct,
) : RewardableActivity<WeeklyTaskType, TaskClaim, TaskClaim, Int>(bus, transactor) {

    override suspend fun canStart(input: WeeklyTaskType): String? {
        val today = clock.today()
        val state = WeeklyTaskGenerator.state(
            today,
            history.weekActivity(DayRules.weekStart(today)),
            history.claimedTasks(DayRules.weekId(today)),
        ).tasks.firstOrNull { it.type == input } ?: return "not this week's task"
        return when (state.status) {
            TaskStatus.COMPLETED -> null
            TaskStatus.CLAIMED -> "already claimed"
            TaskStatus.IN_PROGRESS -> "not completed"
        }
    }

    override suspend fun perform(input: WeeklyTaskType) = TaskClaim(DayRules.weekId(clock.today()), input)

    override suspend fun evaluate(performed: TaskClaim) = performed

    override fun computeReward(evaluation: TaskClaim) = RewardRules.WEEKLY_TASK

    override suspend fun record(performed: TaskClaim, evaluation: TaskClaim, reward: Int): Pair<Int, ActivityEvent> {
        val inserted = history.recordClaim(performed.weekId, performed.task, clock.now())
        val paid = if (inserted) reward else 0
        return paid to ActivityEvent.WeeklyTaskClaimed(performed.weekId, performed.task.name, paid)
    }
}
