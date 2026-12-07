package hr.brushy.app.data.repo

import androidx.room.withTransaction
import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.core.time.Slot
import hr.brushy.app.core.time.today
import hr.brushy.app.data.db.BrushingSessionEntity
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.db.RepairedDayEntity
import hr.brushy.app.data.db.StreakBreakAckEntity
import hr.brushy.app.domain.activity.BrushingLog
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.economy.RefKeys
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.model.BrushingRecord
import hr.brushy.app.domain.parent.CalendarDay
import hr.brushy.app.domain.parent.ParentCalendar
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.Repair
import hr.brushy.app.domain.streak.RepairKind
import hr.brushy.app.domain.streak.StreakCalculator
import hr.brushy.app.domain.streak.StreakHistory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** Current streak + this week's strip, recomputed whenever history changes. */
data class StreakInfo(val current: Int, val week: List<DayMark>)

/** A slot is present when completed, with the amount earned (including zero). */
data class BrushingSlots(
    val current: Slot,
    val today: Map<Slot, Int>,
    val week: List<Set<Slot>>,
    val overnight: Boolean = false,
) {
    val canBrushNow: Boolean get() = current !in today
}

/**
 * Brushing sessions and streak history (sessions + repaired days + dismissed breaks).
 * "Today" is read from the clock when a flow emits; collectors should re-collect on resume so a
 * midnight passing while the app is open is picked up.
 */
class BrushingRepository(
    private val db: BrushyDatabase,
    private val economy: EconomyRepository,
    private val profile: ProfileRepository,
    private val clock: Clock,
) : BrushingLog, StreakHistory {
    private val dao = db.brushingDao()

    val streakDaysFlow: Flow<Set<LocalDate>> =
        combine(dao.observeCompletedDates(), dao.observeRepairs()) { done, repaired ->
            (done + repaired.map { it.localDate }).mapTo(HashSet(), LocalDate::parse)
        }

    val streak: Flow<StreakInfo> = streakDaysFlow.map { days ->
        val calc = StreakCalculator(days)
        val today = clock.today()
        StreakInfo(calc.current(today), calc.weekStrip(today, profile.createdOn()))
    }

    val completedSessionCount: Flow<Int> = dao.observeCompletedCount()

    /** Days with at least one completed brushing, in total (Put od 66 dana; repairs don't count). */
    val brushedDays: Flow<Int> = dao.observeCompletedDates().map { it.size }

    /** [brushedDays] now; safe inside a transaction. */
    suspend fun brushedDayCount(): Int = dao.completedDates().size

    fun observeSlots(): Flow<BrushingSlots> {
        val now = clock.now()
        val zone = clock.zone()
        val date = DayRules.localDate(now, zone)
        val slotDate = DayRules.slotDate(now, zone)
        val week = DayRules.weekDays(date)
        return dao.observeBetween(minOf(week.first(), slotDate).toString(), week.last().plusDays(1).toString())
            .map { rows ->
                val byDay = rows.filter { it.completed }.map { it.toRecord() }.groupBy { it.slotDate }
                BrushingSlots(
                    current = DayRules.slot(now, zone),
                    today = buildMap {
                        Slot.entries.forEach { slot ->
                            val day = if (slot == Slot.MORNING) date else slotDate
                            val sessions = byDay[day].orEmpty().filter { it.slot == slot }
                            if (sessions.isNotEmpty()) put(slot, if (sessions.any { it.rewarded }) RewardRules.PER_SESSION else 0)
                        }
                    },
                    overnight = slotDate < date,
                    week = week.map { day -> byDay[day].orEmpty().mapTo(mutableSetOf()) { it.slot } },
                )
            }
    }

    override suspend fun sessionsBetween(from: LocalDate, to: LocalDate): List<BrushingRecord> =
        dao.between(from.toString(), to.toString()).map { it.toRecord() }

    override suspend fun record(session: BrushingRecord): Long = dao.insert(session.toEntity())

    override suspend fun streakDays(): Set<LocalDate> =
        (dao.completedDates() + dao.repairs().map { it.localDate }).mapTo(HashSet(), LocalDate::parse)

    override suspend fun repairs(): List<Repair> = dao.repairs().map {
        Repair(LocalDate.parse(it.localDate), RepairKind.valueOf(it.kind), Instant.ofEpochMilli(it.createdAt))
    }

    override suspend fun acknowledgedBreaks(): Set<LocalDate> = dao.acks().mapTo(HashSet(), LocalDate::parse)

    override suspend fun acknowledgeBreak(firstMissedDay: LocalDate) = dao.insertAck(StreakBreakAckEntity(firstMissedDay.toString()))

    override suspend fun recordPaidRepair(date: LocalDate, cost: Int, at: Instant): Boolean = try {
        db.withTransaction {
            if (dao.insertRepair(RepairedDayEntity(date.toString(), RepairKind.PAID.name, at.toEpochMilli())) == -1L) {
                throw RepairRefused()
            }
            // Throwing rolls back the repaired-day row when the debit is refused (balance or refKey).
            if (!economy.postInTransaction(-cost, LedgerReason.STREAK_REPAIR, RefKeys.streakRepair(date))) throw RepairRefused()
        }
        true
    } catch (_: RepairRefused) {
        false
    }

    override suspend fun recordParentRepair(date: LocalDate, at: Instant): Boolean =
        dao.insertRepair(RepairedDayEntity(date.toString(), RepairKind.PARENT.name, at.toEpochMilli())) != -1L

    override suspend fun firstDay(): LocalDate? = profile.createdOn()

    /** Parent panel calendar for [month]. */
    suspend fun calendar(month: YearMonth): List<CalendarDay> {
        val counts = dao.completedPerDay(month.atDay(1).toString(), month.atEndOfMonth().toString())
            .associate { LocalDate.parse(it.date) to it.count }
        val repaired = dao.repairs().mapTo(HashSet()) { LocalDate.parse(it.localDate) }
        return ParentCalendar.month(month, clock.today(), counts, repaired, firstDay())
    }

    private class RepairRefused : RuntimeException()

    private fun BrushingSessionEntity.toRecord() = BrushingRecord(
        id = id,
        startedAt = Instant.ofEpochMilli(startedAt),
        endedAt = Instant.ofEpochMilli(endedAt),
        zoneId = ZoneId.of(zoneId),
        localDate = LocalDate.parse(localDate),
        slot = Slot.valueOf(slot),
        durationSec = durationSec,
        completedQuadrants = completedQuadrants,
        completed = completed,
        rewarded = rewarded,
    )

    private fun BrushingRecord.toEntity() = BrushingSessionEntity(
        id = id,
        startedAt = startedAt.toEpochMilli(),
        endedAt = endedAt.toEpochMilli(),
        zoneId = zoneId.id,
        localDate = localDate.toString(),
        slot = slot.name,
        durationSec = durationSec,
        completedQuadrants = completedQuadrants,
        completed = completed,
        rewarded = rewarded,
    )
}
