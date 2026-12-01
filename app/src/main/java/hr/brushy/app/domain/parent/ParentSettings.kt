package hr.brushy.app.domain.parent

import hr.brushy.app.core.time.Clock
import hr.brushy.app.domain.streak.RepairResult
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

enum class DayRing { GREEN, YELLOW, RED, NONE }

data class CalendarDay(val date: LocalDate, val completedSessions: Int, val ring: DayRing, val repaired: Boolean)

/** Monthly brushing calendar of the parent panel (PRODUCT_SPEC §11). */
object ParentCalendar {
    /**
     * Ring: green ≥ 2 completed sessions, yellow 1, red 0 for past days; repaired days keep the red
     * ring and get a ✓ ([CalendarDay.repaired]). Today counts once it has sessions; future days and
     * days before [firstDay] have no ring.
     */
    fun month(
        month: YearMonth,
        today: LocalDate,
        completedPerDay: Map<LocalDate, Int>,
        repaired: Set<LocalDate>,
        firstDay: LocalDate?,
    ): List<CalendarDay> = (1..month.lengthOfMonth()).map { d ->
        val date = month.atDay(d)
        val count = completedPerDay[date] ?: 0
        val ring = when {
            date > today || (firstDay != null && date < firstDay) -> DayRing.NONE
            count >= 2 -> DayRing.GREEN
            count == 1 -> DayRing.YELLOW
            date == today -> DayRing.NONE
            else -> DayRing.RED
        }
        CalendarDay(date, count, ring, date in repaired && ring == DayRing.RED)
    }

    /** Earliest month the chevrons may go back to. */
    fun firstMonth(firstDay: LocalDate?, today: LocalDate): YearMonth = YearMonth.from(firstDay ?: today)
}

object PinRules {
    const val LENGTH = 4
    const val MAX_ATTEMPTS = 5
    val LOCKOUT: Duration = Duration.ofSeconds(30)

    fun isWellFormed(pin: String) = pin.length == LENGTH && pin.all(Char::isDigit)
}

/** Verifies a PIN against the stored salted hash (implemented by `SettingsRepository`). */
fun interface PinVerifier {
    suspend fun verify(pin: String): Boolean
}

/** Proxy subject (thesis 8.6): everything the parent panel can change. */
interface ParentSettings {
    suspend fun setBrushingDuration(minutes: Int)
    suspend fun setMorningReminder(time: LocalTime)
    suspend fun setEveningReminder(time: LocalTime)
    /** False if [oldPin] is wrong or [newPin] malformed. */
    suspend fun changePin(oldPin: String, newPin: String): Boolean
    /** "Popravi niz" on a selected red day. */
    suspend fun approveMissedDay(date: LocalDate): RepairResult
    suspend fun calendar(month: YearMonth): List<CalendarDay>
    /** GDPR wipe: Room + DataStore + alarms. */
    suspend fun deleteAllData()
}

class ParentAccessDeniedException : IllegalStateException("Parent panel is locked")

sealed interface GateResult {
    data object Granted : GateResult
    data class Wrong(val attemptsLeft: Int) : GateResult
    data class LockedOut(val secondsLeft: Long) : GateResult
}

/**
 * Proxy (thesis 8.6): same interface as the real settings, but every call first checks that the
 * current panel session was unlocked with the PIN. 5 wrong attempts → 30 s lockout. The session
 * ends when the panel is left ([endSession]); the next visit asks for the PIN again.
 */
class ParentSettingsProxy(
    private val real: ParentSettings,
    private val verifier: PinVerifier,
    private val clock: Clock,
) : ParentSettings {
    private var authorized = false
    private var failures = 0
    private var lockedUntil: Instant? = null

    val isAuthorized: Boolean get() = authorized

    /** Seconds left in the lockout, 0 if none. For the countdown text. */
    fun lockoutSecondsLeft(): Long {
        val until = lockedUntil ?: return 0
        val left = Duration.between(clock.now(), until)
        return if (left.isNegative || left.isZero) 0 else (left.toMillis() + 999) / 1000
    }

    suspend fun unlock(pin: String): GateResult {
        lockoutSecondsLeft().let { if (it > 0) return GateResult.LockedOut(it) }
        if (verifier.verify(pin)) {
            authorized = true
            failures = 0
            lockedUntil = null
            return GateResult.Granted
        }
        failures++
        if (failures >= PinRules.MAX_ATTEMPTS) {
            failures = 0
            lockedUntil = clock.now().plus(PinRules.LOCKOUT)
            return GateResult.LockedOut(PinRules.LOCKOUT.seconds)
        }
        return GateResult.Wrong(PinRules.MAX_ATTEMPTS - failures)
    }

    fun endSession() {
        authorized = false
    }

    private fun check() {
        if (!authorized) throw ParentAccessDeniedException()
    }

    override suspend fun setBrushingDuration(minutes: Int) { check(); real.setBrushingDuration(minutes) }
    override suspend fun setMorningReminder(time: LocalTime) { check(); real.setMorningReminder(time) }
    override suspend fun setEveningReminder(time: LocalTime) { check(); real.setEveningReminder(time) }
    override suspend fun changePin(oldPin: String, newPin: String): Boolean { check(); return real.changePin(oldPin, newPin) }
    override suspend fun approveMissedDay(date: LocalDate): RepairResult { check(); return real.approveMissedDay(date) }
    override suspend fun calendar(month: YearMonth): List<CalendarDay> { check(); return real.calendar(month) }
    override suspend fun deleteAllData() {
        check()
        real.deleteAllData()
        endSession()
    }
}
