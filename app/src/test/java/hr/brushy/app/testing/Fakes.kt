package hr.brushy.app.testing

import hr.brushy.app.core.time.Clock
import hr.brushy.app.domain.activity.BrushingActivity
import hr.brushy.app.domain.activity.BrushingLog
import hr.brushy.app.domain.activity.QuizActivity
import hr.brushy.app.domain.activity.QuizProgressStore
import hr.brushy.app.domain.activity.WeeklyTaskActivity
import hr.brushy.app.domain.economy.Ledger
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.economy.RefKeys
import hr.brushy.app.domain.events.ActivityEventBus
import hr.brushy.app.domain.events.ProgressionObserver
import hr.brushy.app.domain.events.ProgressionStore
import hr.brushy.app.domain.events.StreakObserver
import hr.brushy.app.domain.events.WalletObserver
import hr.brushy.app.domain.events.WeeklyTasksObserver
import hr.brushy.app.domain.model.BrushingRecord
import hr.brushy.app.domain.model.QuizAttemptRecord
import hr.brushy.app.domain.quiz.LevelResult
import hr.brushy.app.domain.streak.Repair
import hr.brushy.app.domain.streak.RepairKind
import hr.brushy.app.domain.streak.StreakHistory
import hr.brushy.app.domain.streak.StreakRepairService
import hr.brushy.app.domain.tasks.TaskHistory
import hr.brushy.app.domain.tasks.WeekActivity
import hr.brushy.app.domain.tasks.WeeklyTaskType
import hr.brushy.app.domain.timer.TimerResult
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

val ZAGREB: ZoneId = ZoneId.of("Europe/Zagreb")

/** Mutable wall clock for tests. */
class FakeClock(var instant: Instant, var zoneId: ZoneId = ZAGREB) : Clock {
    override fun now(): Instant = instant
    override fun zone(): ZoneId = zoneId

    fun setLocal(dateTime: LocalDateTime) { instant = dateTime.atZone(zoneId).toInstant() }
    fun setLocal(date: LocalDate, time: LocalTime = LocalTime.NOON) = setLocal(date.atTime(time))
    fun advance(d: Duration) { instant = instant.plus(d) }

    companion object {
        fun at(dateTime: LocalDateTime, zone: ZoneId = ZAGREB) = FakeClock(dateTime.atZone(zone).toInstant(), zone)
    }
}

/**
 * In-memory implementation of every domain port, sharing one history, plus the fully wired
 * domain (bus + observers + activities) exactly as `AppContainer` wires it.
 */
class FakeWorld(val clock: FakeClock, var profileCreated: LocalDate? = null) :
    Ledger, BrushingLog, StreakHistory, QuizProgressStore, TaskHistory, ProgressionStore {

    data class Entry(val amount: Int, val reason: LedgerReason, val refKey: String)

    val entries = mutableListOf<Entry>()
    val sessions = mutableListOf<BrushingRecord>()
    val repaired = mutableListOf<Repair>()
    val acks = mutableSetOf<LocalDate>()
    val results = mutableMapOf<String, LevelResult>()
    val attempts = mutableListOf<QuizAttemptRecord>()
    var levelOrder = listOf<String>()
    val claims = mutableSetOf<Pair<String, WeeklyTaskType>>()
    val foodLookups = mutableSetOf<Pair<String, LocalDate>>()
    var celebrated = 1
    var golden = false

    // Ledger
    override suspend fun post(amount: Int, reason: LedgerReason, refKey: String): Boolean {
        if (entries.any { it.refKey == refKey }) return false
        if (amount < 0 && balance() + amount < 0) return false
        entries += Entry(amount, reason, refKey)
        return true
    }
    override suspend fun balance() = entries.sumOf { it.amount }
    override suspend fun lifetimeEarned() = entries.filter { it.amount > 0 }.sumOf { it.amount }
    fun total(reason: LedgerReason) = entries.filter { it.reason == reason }.sumOf { it.amount }

    // BrushingLog
    override suspend fun sessionsBetween(from: LocalDate, to: LocalDate) = sessions.filter { it.localDate in from..to }
    override suspend fun record(session: BrushingRecord): Long {
        val id = sessions.size + 1L
        sessions += session.copy(id = id)
        return id
    }

    // StreakHistory
    override suspend fun streakDays() =
        sessions.filter { it.completed }.map { it.localDate }.toSet() + repaired.map { it.date }
    override suspend fun repairs() = repaired.toList()
    override suspend fun acknowledgedBreaks() = acks.toSet()
    override suspend fun acknowledgeBreak(firstMissedDay: LocalDate) { acks += firstMissedDay }
    override suspend fun recordPaidRepair(date: LocalDate, cost: Int, at: Instant): Boolean {
        if (repaired.any { it.date == date }) return false
        if (!post(-cost, LedgerReason.STREAK_REPAIR, RefKeys.streakRepair(date))) return false
        repaired += Repair(date, RepairKind.PAID, at)
        return true
    }
    override suspend fun recordParentRepair(date: LocalDate, at: Instant): Boolean {
        if (repaired.any { it.date == date }) return false
        repaired += Repair(date, RepairKind.PARENT, at)
        return true
    }
    override suspend fun firstDay() = profileCreated

    // QuizProgressStore
    override suspend fun result(levelId: String) = results[levelId]
    override suspend fun levelOrder() = levelOrder
    override suspend fun saveAttempt(attempt: QuizAttemptRecord, newBest: Int, perfectAwarded: Boolean) {
        attempts += attempt
        results[attempt.levelId] = LevelResult(attempt.levelId, newBest, perfectAwarded, attempt.completedAt)
    }

    // TaskHistory
    override suspend fun weekActivity(weekStart: LocalDate): WeekActivity {
        val week = weekStart..weekStart.plusDays(6)
        return WeekActivity(
            sessions = sessions.filter { it.slotDate in week },
            quizAttempts = attempts.filter { it.localDate in week },
            foodsViewed = foodLookups.filter { it.second in week }.map { it.first }.toSet(),
        )
    }
    override suspend fun claimedTasks(weekId: String) = claims.filter { it.first == weekId }.map { it.second }.toSet()
    override suspend fun recordClaim(weekId: String, task: WeeklyTaskType, at: Instant) = claims.add(weekId to task)
    override suspend fun recordFoodLookup(foodId: String, date: LocalDate, at: Instant) { foodLookups += foodId to date }

    // ProgressionStore
    override suspend fun celebratedLevel() = celebrated
    override suspend fun setCelebratedLevel(level: Int) { celebrated = level }
    override suspend fun goldenUnlocked() = golden
    override suspend fun unlockGolden() { golden = true }

    // Wiring identical to AppContainer
    val bus = ActivityEventBus()
    val progression = ProgressionObserver(this, this, this, clock)
    init {
        bus.subscribe(WalletObserver(this))
        bus.subscribe(StreakObserver(this, this, clock))
        bus.subscribe(WeeklyTasksObserver(this))
        bus.subscribe(progression)
    }
    val brushing = BrushingActivity(this, clock, bus)
    val quiz = QuizActivity(this, clock, bus)
    val weeklyTasks = WeeklyTaskActivity(this, clock, bus)
    val repairs = StreakRepairService(this, this, bus, clock)

    /** Brush a full session starting at local [at] (clock is moved there). */
    suspend fun brush(at: LocalDateTime, completed: Boolean = true, minutes: Long = 2) =
        brushing.execute(timerResult(at, completed, minutes))

    fun timerResult(at: LocalDateTime, completed: Boolean = true, minutes: Long = 2): TimerResult {
        clock.setLocal(at)
        val start = clock.now()
        val brushed = if (completed) minutes * 60 else 40
        return TimerResult(start, start.plusSeconds(brushed), brushed.toInt(), if (completed) 4 else 1, completed)
    }

    /** Puts a completed session on each date (morning, not rewarded) without going through the activity. */
    fun seedStreakDays(dates: Iterable<LocalDate>) {
        dates.forEach { d ->
            val start = d.atTime(8, 0).atZone(clock.zoneId).toInstant()
            sessions += BrushingRecord.create(start, start.plusSeconds(120), clock.zoneId, 120, 4, completed = true)
                .copy(id = sessions.size + 1L)
        }
    }
}

fun LocalDate.daysUntil(endInclusive: LocalDate): List<LocalDate> =
    generateSequence(this) { it.plusDays(1) }.takeWhile { it <= endInclusive }.toList()
