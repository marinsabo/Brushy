package hr.brushy.app.domain.parent

import hr.brushy.app.core.time.Clock
import hr.brushy.app.domain.streak.RepairResult
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Duration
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

    /**
     * The first lockout is the spec's 30 s; repeated lockouts without a correct PIN grow (5 min,
     * then 30 min) so a child can't try all 10 000 PINs.
     */
    fun lockoutFor(lockouts: Int): Duration = when {
        lockouts <= 1 -> LOCKOUT
        lockouts == 2 -> Duration.ofMinutes(5)
        else -> Duration.ofMinutes(30)
    }
}

/**
 * Wrong-PIN state, persisted so force-stopping the app doesn't reset the lockout. The lock is
 * measured on [ElapsedClock] (immune to changing the wall clock); [boot] tells whether
 * [lockedUntilElapsedMs] still refers to the current boot.
 */
data class PinAttempts(
    val failures: Int = 0,
    val lockouts: Int = 0,
    val lockedUntilElapsedMs: Long = 0,
    val boot: Int = 0,
)

interface PinAttemptStore {
    suspend fun load(): PinAttempts
    suspend fun save(attempts: PinAttempts)
}

/** Time since boot, which the user can't change in settings. */
interface ElapsedClock {
    fun elapsedMillis(): Long
    /** Changes on every reboot (elapsed time restarts at 0). */
    fun bootCount(): Int
}

class InMemoryPinAttemptStore : PinAttemptStore {
    private var attempts = PinAttempts()
    override suspend fun load() = attempts
    override suspend fun save(attempts: PinAttempts) { this.attempts = attempts }
}

/** [ElapsedClock] backed by a wall clock — for tests only. */
class WallElapsedClock(private val clock: Clock) : ElapsedClock {
    override fun elapsedMillis() = clock.now().toEpochMilli()
    override fun bootCount() = 0
}

/** Verifies a PIN against the stored salted hash (implemented by `SettingsRepository`). */
fun interface PinVerifier {
    suspend fun verify(pin: String): Boolean
}

/** Proxy subject (thesis 8.6): everything the parent panel can change. */
interface ParentSettings {
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setBrushingSound(enabled: Boolean)
    suspend fun setProBrushing(enabled: Boolean)
    suspend fun setBedtimeEnding(enabled: Boolean)
    suspend fun setMaintenanceMode(enabled: Boolean)
    suspend fun setBrushingVoice(enabled: Boolean)
    suspend fun setBrushingDuration(minutes: Int)
    suspend fun setMorningReminder(time: LocalTime)
    suspend fun setEveningReminder(time: LocalTime)
    suspend fun setMorningReminderEnabled(enabled: Boolean)
    suspend fun setEveningReminderEnabled(enabled: Boolean)
    suspend fun setDentistDate(date: LocalDate?)
    suspend fun setDentistReminderEnabled(enabled: Boolean)
    suspend fun confirmDentistVisit(date: LocalDate): DentistConfirmation
    /** False if [oldPin] is wrong or [newPin] malformed. */
    suspend fun changePin(oldPin: String, newPin: String): Boolean
    /** "Popravi niz" on a selected red day. */
    suspend fun approveMissedDay(date: LocalDate): RepairResult
    suspend fun calendar(month: YearMonth): List<CalendarDay>
    /** GDPR wipe: Room + DataStore + alarms. */
    suspend fun deleteAllData()
}

enum class DentistConfirmation { REWARDED, CONFIRMED, UNAVAILABLE }

class ParentAccessDeniedException : IllegalStateException("Parent panel is locked")

sealed interface GateResult {
    data object Granted : GateResult
    data class Wrong(val attemptsLeft: Int) : GateResult
    data class LockedOut(val secondsLeft: Long) : GateResult
}

/**
 * Proxy (thesis 8.6): same interface as the real settings, but every call first checks that the
 * current panel session was unlocked with the PIN. 5 wrong attempts → lockout (30 s, growing on
 * repeats, see [PinRules.lockoutFor]); the attempts survive app restarts via [attemptStore]. The
 * session ends when the panel is left or the app goes to the background ([endSession]).
 */
class ParentSettingsProxy(
    private val real: ParentSettings,
    private val verifier: PinVerifier,
    clock: Clock,
    private val attemptStore: PinAttemptStore = InMemoryPinAttemptStore(),
    private val elapsed: ElapsedClock = WallElapsedClock(clock),
) : ParentSettings {
    @Volatile private var authorized = false
    @Volatile private var attempts: PinAttempts? = null
    private val gate = Mutex()
    private val scheduledVisitsAndReminders = Mutex()

    val isAuthorized: Boolean get() = authorized

    /** Loads the persisted attempts (call once at startup so the gate shows a running lockout at once). */
    suspend fun restore() = gate.withLock { loaded() }

    /** Seconds left in the lockout, 0 if none. For the countdown text. */
    fun lockoutSecondsLeft(): Long {
        val a = attempts ?: return 0
        if (a.lockedUntilElapsedMs == 0L) return 0
        // After a reboot the elapsed clock restarted: the whole lockout applies again (re-armed in [loaded]).
        if (a.boot != elapsed.bootCount()) return PinRules.lockoutFor(a.lockouts).seconds
        val left = a.lockedUntilElapsedMs - elapsed.elapsedMillis()
        return if (left <= 0) 0 else (left + 999) / 1000
    }

    suspend fun unlock(pin: String): GateResult = gate.withLock {
        val current = loaded()
        lockoutSecondsLeft().let { if (it > 0) return GateResult.LockedOut(it) }
        if (verifier.verify(pin)) {
            authorized = true
            update(PinAttempts(boot = elapsed.bootCount()))
            return GateResult.Granted
        }
        val failures = current.failures + 1
        if (failures >= PinRules.MAX_ATTEMPTS) {
            val lockouts = current.lockouts + 1
            val lock = PinRules.lockoutFor(lockouts)
            update(PinAttempts(0, lockouts, elapsed.elapsedMillis() + lock.toMillis(), elapsed.bootCount()))
            return GateResult.LockedOut(lock.seconds)
        }
        update(current.copy(failures = failures))
        return GateResult.Wrong(PinRules.MAX_ATTEMPTS - failures)
    }

    private suspend fun loaded(): PinAttempts {
        attempts?.let { return it }
        var a = attemptStore.load()
        if (a.lockedUntilElapsedMs != 0L && a.boot != elapsed.bootCount()) {
            a = a.copy(lockedUntilElapsedMs = elapsed.elapsedMillis() + PinRules.lockoutFor(a.lockouts).toMillis(), boot = elapsed.bootCount())
            attemptStore.save(a)
        }
        attempts = a
        return a
    }

    private suspend fun update(a: PinAttempts) {
        attempts = a
        attemptStore.save(a)
    }

    fun endSession() {
        authorized = false
    }

    /** Clear persisted attempts and invalidate the live cache while PIN checks are blocked. */
    internal suspend fun clearForWipe(clearSettings: suspend () -> Unit) = gate.withLock {
        endSession()
        clearSettings()
        attempts = null
    }

    private fun check() {
        if (!authorized) throw ParentAccessDeniedException()
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) { check(); real.setHapticsEnabled(enabled) }
    override suspend fun setBrushingSound(enabled: Boolean) { check(); real.setBrushingSound(enabled) }
    override suspend fun setProBrushing(enabled: Boolean) { check(); real.setProBrushing(enabled) }
    override suspend fun setBedtimeEnding(enabled: Boolean) { check(); real.setBedtimeEnding(enabled) }
    override suspend fun setMaintenanceMode(enabled: Boolean) = withReminderAccess { real.setMaintenanceMode(enabled) }
    override suspend fun setBrushingVoice(enabled: Boolean) { check(); real.setBrushingVoice(enabled) }
    override suspend fun setBrushingDuration(minutes: Int) { check(); real.setBrushingDuration(minutes) }
    private suspend fun <T> withReminderAccess(change: suspend () -> T): T = scheduledVisitsAndReminders.withLock {
        check()
        change()
    }

    override suspend fun setMorningReminder(time: LocalTime) = withReminderAccess { real.setMorningReminder(time) }
    override suspend fun setEveningReminder(time: LocalTime) = withReminderAccess { real.setEveningReminder(time) }
    override suspend fun setMorningReminderEnabled(enabled: Boolean) = withReminderAccess { real.setMorningReminderEnabled(enabled) }
    override suspend fun setEveningReminderEnabled(enabled: Boolean) = withReminderAccess { real.setEveningReminderEnabled(enabled) }
    override suspend fun setDentistDate(date: LocalDate?) = withReminderAccess { real.setDentistDate(date) }
    override suspend fun setDentistReminderEnabled(enabled: Boolean) = withReminderAccess { real.setDentistReminderEnabled(enabled) }
    override suspend fun confirmDentistVisit(date: LocalDate) = withReminderAccess { real.confirmDentistVisit(date) }
    override suspend fun changePin(oldPin: String, newPin: String): Boolean { check(); return real.changePin(oldPin, newPin) }
    override suspend fun approveMissedDay(date: LocalDate): RepairResult { check(); return real.approveMissedDay(date) }
    override suspend fun calendar(month: YearMonth): List<CalendarDay> { check(); return real.calendar(month) }
    override suspend fun deleteAllData() = withReminderAccess {
        real.deleteAllData()
        endSession()
    }
}
