package hr.brushy.app.domain.timer

import hr.brushy.app.core.time.Clock
import hr.brushy.app.domain.economy.RewardRules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import kotlin.time.ComparableTimeMark
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/** Research order (PRODUCT_SPEC §3). "Desni" = right side of the mirrored teeth image. */
enum class Quadrant { UPPER_RIGHT, UPPER_LEFT, LOWER_RIGHT, LOWER_LEFT }

enum class BrushingSurface { OUTER, INNER, FINISH }

private fun zoneLength(total: Duration, pro: Boolean, zone: Int): Duration = when {
    !pro -> total / RewardRules.QUADRANTS
    zone == 8 -> 10.seconds
    else -> (total - 10.seconds) / 8
}

sealed interface TimerState {
    data object Idle : TimerState

    /** Shared by [Running] and [Paused]. */
    sealed interface Active : TimerState {
        val quadrant: Quadrant
        val completedQuadrants: Int
        val zoneIndex: Int
        val pro: Boolean
        val surface: BrushingSurface? get() = when {
            !pro -> null
            zoneIndex == 8 -> BrushingSurface.FINISH
            zoneIndex % 2 == 0 -> BrushingSurface.OUTER
            else -> BrushingSurface.INNER
        }
        /** Time left in the whole session. */
        val remaining: Duration
        val total: Duration
        /** Zubići shown in the top chip while brushing (credited only on completion). */
        val pendingZubici: Int get() = if (pro) RewardRules.PER_SESSION * zoneIndex / 8
            else completedQuadrants * RewardRules.PER_QUADRANT
        /** 0..1 progress of the whole session (for the countdown ring). */
        val progress: Float get() = 1f - (remaining / total).toFloat()
        /** 0..1 progress of the current quadrant (for progressive cleaning). */
        val quadrantProgress: Float get() {
            val zoneStart = zoneLength(total, pro, 0) * zoneIndex
            val elapsedInZone = total - remaining - zoneStart
            return (elapsedInZone / zoneLength(total, pro, zoneIndex)).toFloat().coerceIn(0f, 1f)
        }
    }

    data class Running(
        override val quadrant: Quadrant,
        override val completedQuadrants: Int,
        override val remaining: Duration,
        override val total: Duration,
        override val zoneIndex: Int = completedQuadrants,
        override val pro: Boolean = false,
    ) : Active

    data class Paused(
        override val quadrant: Quadrant,
        override val completedQuadrants: Int,
        override val remaining: Duration,
        override val total: Duration,
        override val zoneIndex: Int = completedQuadrants,
        override val pro: Boolean = false,
    ) : Active

    data class Completed(val result: TimerResult) : TimerState
    data class Abandoned(val result: TimerResult) : TimerState
}

/** What the engine hands to `BrushingActivity` when a session ends either way. */
data class TimerResult(
    val startedAt: Instant,
    val endedAt: Instant,
    val brushedSec: Int,
    val completedQuadrants: Int,
    val completed: Boolean,
    val zoneId: ZoneId? = null,
)

sealed interface TimerEvent {
    /** A segment just finished: update pending rewards and give a haptic tick. */
    data class QuadrantFinished(val quadrant: Quadrant, val completedQuadrants: Int) : TimerEvent
    data class ProZoneFinished(val zoneIndex: Int) : TimerEvent
}

/**
 * Brushing timer state machine Idle → Running(q) ⇄ Paused → Completed | Abandoned (PRODUCT_SPEC §3).
 *
 * Elapsed time is measured with [timeSource] (monotonic, so wall-clock/DST/zone changes don't
 * affect a running session) and sampled every [tick]. Tests pass `testScheduler.timeSource` and
 * `backgroundScope` to run a 2-minute session in virtual time. Wall-clock [Clock] is only used to
 * stamp start/end instants. The engine is single-use per session; call [start] again to reuse.
 */
class TimerEngine(
    private val scope: CoroutineScope,
    private val clock: Clock,
    private val timeSource: TimeSource.WithComparableMarks = TimeSource.Monotonic,
    private val tick: Duration = 100.milliseconds,
) {
    private val _state = MutableStateFlow<TimerState>(TimerState.Idle)
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<TimerEvent>(extraBufferCapacity = 9)
    val events: SharedFlow<TimerEvent> = _events.asSharedFlow()

    private var pro = false
    private var total: Duration = Duration.ZERO
    private var elapsedBeforeResume: Duration = Duration.ZERO
    private var resumedAt: ComparableTimeMark? = null
    private var startedAt: Instant = Instant.EPOCH
    private var zoneId: ZoneId? = null
    private var job: Job? = null

    /** Starts a new session of [minutes] (2 or 3). Ignored while a session is active. */
    fun start(minutes: Int, paused: Boolean = false, pro: Boolean = false) {
        if (_state.value is TimerState.Active) return
        this.pro = pro
        total = minutes.minutes
        elapsedBeforeResume = Duration.ZERO
        startedAt = clock.now()
        zoneId = clock.zone()
        if (paused) _state.value = snapshot(paused = true) else resume(force = true)
    }

    /**
     * Recreates a session after process death, paused at [elapsed] (the child resumes it with play).
     * Ignored while a session is active.
     */
    fun restore(
        minutes: Int, elapsed: Duration, startedAt: Instant, zoneId: ZoneId = clock.zone(), pro: Boolean = false,
    ) {
        if (_state.value is TimerState.Active) return
        job?.cancel()
        this.pro = pro
        total = minutes.minutes
        elapsedBeforeResume = elapsed.coerceIn(Duration.ZERO, total - tick)
        resumedAt = null
        this.startedAt = startedAt
        this.zoneId = zoneId
        _state.value = snapshot(paused = true)
    }

    fun pause() {
        if (_state.value !is TimerState.Running) return
        job?.cancel()
        elapsedBeforeResume = elapsed()
        resumedAt = null
        _state.value = snapshot(paused = true)
    }

    fun resume() = resume(force = false)

    fun togglePause() = if (_state.value is TimerState.Paused) resume() else pause()

    /** X → "Prekini": records nothing here; the caller passes the result to `BrushingActivity`. */
    fun abandon() {
        if (_state.value !is TimerState.Active) return
        job?.cancel()
        elapsedBeforeResume = elapsed()
        resumedAt = null
        _state.value = TimerState.Abandoned(result(completed = false))
    }

    /** Back to Idle (e.g. when the screen is left after Completed/Abandoned). */
    fun reset() {
        job?.cancel()
        resumedAt = null
        _state.value = TimerState.Idle
    }

    private fun resume(force: Boolean) {
        if (!force && _state.value !is TimerState.Paused) return
        resumedAt = timeSource.markNow()
        _state.value = snapshot(paused = false)
        job?.cancel()
        job = scope.launch {
            while (true) {
                delay(tick)
                if (!advance()) break
            }
        }
    }

    /** Samples elapsed time; returns false once completed. */
    private fun advance(): Boolean {
        val before = (_state.value as? TimerState.Active)?.zoneIndex ?: 0
        val now = elapsed()
        val done = zonesDone(now)
        for (zone in before until done) {
            _events.tryEmit(if (pro) TimerEvent.ProZoneFinished(zone)
                else TimerEvent.QuadrantFinished(Quadrant.entries[zone], zone + 1))
        }
        if (now >= total) {
            elapsedBeforeResume = total
            resumedAt = null
            _state.value = TimerState.Completed(result(completed = true))
            return false
        }
        _state.value = snapshot(paused = false)
        return true
    }

    private fun elapsed(): Duration =
        (elapsedBeforeResume + (resumedAt?.elapsedNow() ?: Duration.ZERO)).coerceAtMost(total)

    private fun zonesDone(elapsed: Duration): Int {
        if (pro && elapsed >= total - 10.seconds) return if (elapsed >= total) 9 else 8
        return (elapsed / zoneLength(total, pro, 0)).toInt()
    }

    private fun quadrantsDone(zones: Int): Int = if (pro) zones / 2 else zones

    private fun snapshot(paused: Boolean): TimerState.Active {
        val e = elapsed()
        val zone = zonesDone(e).coerceAtMost(if (pro) 8 else RewardRules.QUADRANTS - 1)
        val done = quadrantsDone(zone)
        val q = Quadrant.entries[done.coerceAtMost(RewardRules.QUADRANTS - 1)]
        return if (paused) TimerState.Paused(q, done, total - e, total, zone, pro)
        else TimerState.Running(q, done, total - e, total, zone, pro)
    }

    private fun result(completed: Boolean) = TimerResult(
        startedAt = startedAt,
        endedAt = maxOf(clock.now(), startedAt),
        brushedSec = elapsed().inWholeSeconds.toInt(),
        completedQuadrants = if (completed) RewardRules.QUADRANTS else quadrantsDone(zonesDone(elapsed())),
        completed = completed,
        zoneId = zoneId,
    )
}
