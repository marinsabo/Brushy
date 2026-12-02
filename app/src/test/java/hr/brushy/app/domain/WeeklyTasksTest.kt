package hr.brushy.app.domain

import hr.brushy.app.core.time.DayRules
import hr.brushy.app.domain.activity.ActivityResult
import hr.brushy.app.domain.activity.QuizInput
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.events.ActivityEvent
import hr.brushy.app.domain.tasks.TaskStatus
import hr.brushy.app.domain.tasks.WeekActivity
import hr.brushy.app.domain.tasks.WeeklyTaskGenerator
import hr.brushy.app.domain.tasks.WeeklyTaskType
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.FakeWorld
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class WeeklyTasksTest {
    private val monday = LocalDate.of(2026, 11, 30)
    private val world = FakeWorld(FakeClock.at(monday.atTime(9, 0)))

    private suspend fun state() = WeeklyTaskGenerator.state(
        world.clock.instant.atZone(world.clock.zoneId).toLocalDate(),
        world.weekActivity(DayRules.weekStart(world.clock.instant.atZone(world.clock.zoneId).toLocalDate())),
        world.claimedTasks(DayRules.weekId(world.clock.instant.atZone(world.clock.zoneId).toLocalDate())),
    )

    @Test fun deterministicDistinctAndStableWithinWeek() {
        val week = WeeklyTaskGenerator.tasksFor(monday)
        assertEquals(3, week.toSet().size)
        (0L..6L).forEach { assertEquals(week, WeeklyTaskGenerator.tasksFor(monday.plusDays(it))) }
        // Resets Monday 00:00: next week shares no task with this one.
        val next = WeeklyTaskGenerator.tasksFor(monday.plusDays(7))
        assertTrue(week.intersect(next.toSet()).isEmpty())
    }

    @Test fun yearBoundaryWeekIsOneWeek() {
        // 2026-W53 spans Mon 2026-12-28 .. Sun 2027-01-03.
        val tasks = WeeklyTaskGenerator.tasksFor(LocalDate.of(2026, 12, 28))
        assertEquals(tasks, WeeklyTaskGenerator.tasksFor(LocalDate.of(2027, 1, 3)))
        assertEquals(3, WeeklyTaskGenerator.tasksFor(LocalDate.of(2027, 1, 4)).toSet().size)
    }

    @Test fun everyTaskEventuallyAppears() {
        val seen = (0L until 7L).flatMap { WeeklyTaskGenerator.tasksFor(monday.plusWeeks(it)) }.toSet()
        assertEquals(WeeklyTaskType.entries.toSet(), seen)
    }

    @Test fun progressDerivedFromHistory() = runTest {
        world.brush(LocalDateTime.parse("2026-11-30T08:00"))
        world.brush(LocalDateTime.parse("2026-11-30T08:05")) // same slot: counts for task progress
        world.brush(LocalDateTime.parse("2026-11-30T20:00"))
        world.brush(LocalDateTime.parse("2026-12-01T08:00"))
        world.brush(LocalDateTime.parse("2026-12-02T01:00")) // Dec 2 calendar day
        world.brush(LocalDateTime.parse("2026-12-02T09:00"), completed = false)
        world.levelOrder = listOf("a", "b")
        world.quiz.execute(QuizInput("a", 5, 5))
        world.quiz.execute(QuizInput("a", 3, 5))
        world.quiz.execute(QuizInput("b", 2, 5))
        listOf("apple", "apple", "milk").forEach {
            world.bus.publish(ActivityEvent.FoodViewed(it, world.clock.now(), LocalDate.of(2026, 12, 1)))
        }
        val week = world.weekActivity(monday)
        fun p(t: WeeklyTaskType) = WeeklyTaskGenerator.progress(t, week)
        assertEquals(5, p(WeeklyTaskType.CETKAC))
        assertEquals(3, p(WeeklyTaskType.RANORANILAC))
        assertEquals(2, p(WeeklyTaskType.NOCNA_STRAZA))
        assertEquals(1, p(WeeklyTaskType.SAVRSEN_DAN))
        assertEquals(2, p(WeeklyTaskType.MAJSTOR_KVIZOVA))
        assertEquals(1, p(WeeklyTaskType.SVEZNALICA))
        assertEquals(2, p(WeeklyTaskType.ISTRAZIVAC))
    }

    @Test fun ringPercentIsMeanOfCappedRatios() {
        val s = WeeklyTaskGenerator.state(monday, WeekActivity(emptyList(), emptyList(), setOf("a", "b", "c", "d", "e", "f", "g")), emptySet())
        val expected = s.tasks.sumOf { minOf(it.progress.toDouble() / it.target, 1.0) } / 3 * 100
        assertEquals(Math.round(expected).toInt(), s.ringPercent)
        assertEquals(0, WeeklyTaskGenerator.state(monday, WeekActivity(emptyList(), emptyList(), emptySet()), emptySet()).ringPercent)
    }

    @Test fun claimIsIdempotentAndRequiresCompletion() = runTest {
        val task = WeeklyTaskGenerator.tasksFor(monday).first { it == WeeklyTaskType.ISTRAZIVAC || it.target <= 5 }
        assertTrue(world.weeklyTasks.execute(task) is ActivityResult.Refused) // not completed
        completeTask(task)
        assertEquals(TaskStatus.COMPLETED, state().tasks.first { it.type == task }.status)
        assertEquals(ActivityResult.Done(40), world.weeklyTasks.execute(task))
        assertTrue(world.weeklyTasks.execute(task) is ActivityResult.Refused)
        assertEquals(40, world.total(LedgerReason.WEEKLY_TASK))
        assertEquals(TaskStatus.CLAIMED, state().tasks.first { it.type == task }.status)
        // Duplicate claim event (e.g. double tap race) is still paid once thanks to the refKey.
        world.bus.publish(ActivityEvent.WeeklyTaskClaimed(DayRules.weekId(monday), task.name, 40))
        assertEquals(40, world.total(LedgerReason.WEEKLY_TASK))
    }

    @Test fun otherWeeksTaskIsRefused() = runTest {
        val notThisWeek = WeeklyTaskType.entries.first { it !in WeeklyTaskGenerator.tasksFor(monday) }
        assertTrue(world.weeklyTasks.execute(notThisWeek) is ActivityResult.Refused)
    }

    private suspend fun completeTask(task: WeeklyTaskType) {
        when (task) {
            WeeklyTaskType.ISTRAZIVAC -> repeat(5) { world.recordFoodLookup("f$it", monday, world.clock.now()) }
            WeeklyTaskType.MAJSTOR_KVIZOVA -> { world.levelOrder = listOf("a", "b"); world.quiz.execute(QuizInput("a", 1, 5)); world.quiz.execute(QuizInput("b", 1, 5)) }
            WeeklyTaskType.SVEZNALICA -> { world.levelOrder = listOf("a"); world.quiz.execute(QuizInput("a", 5, 5)) }
            else -> (0L..6L).forEach { d ->
                world.brush(monday.plusDays(d).atTime(8, 0))
                world.brush(monday.plusDays(d).atTime(20, 0))
            }
        }
        world.clock.setLocal(monday.atTime(9, 0))
    }
}
