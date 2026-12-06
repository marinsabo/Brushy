package hr.brushy.app.feature.timer

import android.util.Log
import androidx.annotation.Keep

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.brushy.app.core.audio.UiSound
import hr.brushy.app.core.audio.zoneChime
import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.core.time.Slot
import hr.brushy.app.domain.activity.ActivityResult
import hr.brushy.app.domain.activity.BrushingOutcome
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.activity.BrushingActivity
import hr.brushy.app.domain.timer.BrushingSurface
import hr.brushy.app.domain.timer.Quadrant
import hr.brushy.app.domain.timer.TimerEngine
import hr.brushy.app.domain.timer.TimerResult
import hr.brushy.app.domain.timer.TimerState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val COUNTDOWN = listOf(3 to UiSound.COUNTDOWN_3, 2 to UiSound.COUNTDOWN_2, 1 to UiSound.COUNTDOWN_1)

/** What the running timer screen draws (DESIGN_SPEC §3.6). */
data class TimerUiState(
    /** Quadrant named in the title and highlighted on the teeth. */
    val quadrant: Quadrant = Quadrant.UPPER_RIGHT,
    val completedQuadrants: Int = 0,
    /** 0..1 cleaning progress of [quadrant]. */
    val quadrantProgress: Float = 0f,
    val remainingSec: Int = 120,
    /** 0..1 elapsed fraction of the whole session (countdown ring). */
    val progress: Float = 0f,
    val pendingZubici: Int = 0,
    /** This slot's Zubići were already earned, so the chip shows a tick instead of counting coins. */
    val rewardTaken: Boolean = false,
    val paused: Boolean = false,
    val confirmQuit: Boolean = false,
    val showSideHint: Boolean = false,
    val ready: Boolean = true,
    val countdown: Int? = null,
    val surface: BrushingSurface? = null,
)

/** What BRAVO names as the next step (PRODUCT_SPEC §3): tonight, tomorrow morning, or sleep. */
@Keep
enum class BrushingEnding {
    MORNING, AFTERNOON, BEDTIME;

    companion object {
        fun of(time: LocalTime): BrushingEnding = when {
            DayRules.slot(time) == Slot.MORNING -> MORNING
            DayRules.isBedtime(time) -> BEDTIME
            else -> AFTERNOON
        }
    }
}

/** One-shot navigation outcomes of a session. */
sealed interface TimerOutcome {
    data class Finished(
        val coinsEarned: Int,
        val firstCompletedToday: Boolean,
        val newStreak: Boolean = false,
        val ending: BrushingEnding = BrushingEnding.MORNING,
        val rewardEvent: RewardEvent = RewardEvent.FINISHED_BRUSHING,
    ) : TimerOutcome
    data object Abandoned : TimerOutcome
}

/**
 * Drives one brushing session: starts the [TimerEngine] with the parent's duration, credits the
 * finished session only through [brushingActivity] (exactly once), records "Prekini" as abandoned,
 * auto-pauses in the background and survives process death via [saved] (restored paused).
 */
class TimerViewModel(
    private val saved: SavedStateHandle,
    engineFactory: (CoroutineScope) -> TimerEngine,
    private val brushingActivity: BrushingActivity,
    private val durationMin: suspend () -> Int,
    private val clock: Clock,
    private val claimSideHint: suspend () -> Boolean,
    private val playAudio: suspend (TimerAudio) -> Unit = {},
    private val restartedStreakOn: suspend (LocalDate) -> Boolean = { false },
    private val proBrushing: suspend () -> Boolean = { false },
    private val rewardEventFor: suspend (LocalDate) -> RewardEvent = { RewardEvent.FINISHED_BRUSHING },
    private val rewardAvailable: suspend (Instant, ZoneId) -> Boolean = { _, _ -> true },
) : ViewModel() {
    private val engine = engineFactory(viewModelScope)

    private val _ui = MutableStateFlow(TimerUiState())
    val ui: StateFlow<TimerUiState> = _ui.asStateFlow()

    private val _outcome = Channel<TimerOutcome>(Channel.BUFFERED)
    val outcome: Flow<TimerOutcome> = _outcome.receiveAsFlow()

    /** Emits once per finished segment for haptic feedback. */
    val zoneTicks = engine.events

    private var audioJob: Job? = null
    private var startCuePending = false
    private var previousActive: TimerState.Active? = null
    private var backgrounded = false
    private var finishing = false
    private var restartAfterAbandon = false
    private var wasRunningBeforeDialog = false

    private var countdownJob: Job? = null

    init {
        val minutes = saved.get<Int>(KEY_MINUTES)
        val elapsedMs = saved.get<Long>(KEY_ELAPSED_MS)
        val startedAt = saved.get<Long>(KEY_STARTED_AT)
        if (minutes != null && elapsedMs != null && startedAt != null) {
            val zone = saved.get<String>(KEY_ZONE)?.let(ZoneId::of) ?: clock.zone()
            saved[KEY_ZONE] = zone.id
            engine.restore(minutes, elapsedMs.milliseconds, Instant.ofEpochMilli(startedAt), zone, saved[KEY_PRO] ?: false)
            _ui.value = _ui.value.copy(ready = false, rewardTaken = saved[KEY_REWARD_TAKEN] ?: false)
        }
        viewModelScope.launch { engine.state.collect(::onState) }
    }

    fun startCountdown() {
        if (!_ui.value.ready || countdownJob != null || backgrounded) return
        countdownJob = viewModelScope.launch {
            for (second in 3 downTo 1) {
                _ui.value = _ui.value.copy(countdown = second)
                delay(1_000)
            }
            val minutes = durationMin()
            val pro = proBrushing()
            val showHint = claimSideHint()
            val rewardTaken = !rewardAvailable(clock.now(), clock.zone())
            saved[KEY_REWARD_TAKEN] = rewardTaken
            saved[KEY_PRO] = pro
            saved[KEY_SIDE_HINT] = showHint
            saved[KEY_MINUTES] = minutes
            saved[KEY_STARTED_AT] = clock.now().toEpochMilli()
            saved[KEY_ZONE] = clock.zone().id
            saved[KEY_ELAPSED_MS] = 0L
            _ui.value = _ui.value.copy(
                ready = false, countdown = null, remainingSec = minutes * 60, showSideHint = showHint, rewardTaken = rewardTaken,
            )
            startCuePending = true
            engine.start(minutes, paused = backgrounded, pro = pro)
            countdownJob = null
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        _ui.value = _ui.value.copy(countdown = null)
    }

    fun togglePause() {
        if (_ui.value.confirmQuit) return
        if (engine.state.value is TimerState.Running) audioJob?.cancel()
        if (engine.state.value is TimerState.Paused) resume() else engine.pause()
    }

    /** App to background / screen off (PRODUCT_SPEC §3). Resuming is left to the child. */
    fun onBackground() {
        audioJob?.cancel()
        backgrounded = true
        if (_ui.value.ready) cancelCountdown()
        wasRunningBeforeDialog = false
        engine.pause()
    }

    fun onForeground() {
        backgrounded = false
    }

    /** X or system back: pause and ask "Sigurno želiš prestati?". */
    fun requestQuit() {
        if (engine.state.value !is TimerState.Active || _ui.value.confirmQuit) return
        audioJob?.cancel()
        wasRunningBeforeDialog = engine.state.value is TimerState.Running
        engine.pause()
        _ui.value = _ui.value.copy(confirmQuit = true)
    }

    /** "Nastavi pranje". */
    fun dismissQuit() {
        _ui.value = _ui.value.copy(confirmQuit = false)
        if (wasRunningBeforeDialog) resume()
    }

    /**
     * A session left paused for long, or into another reward slot (last night's brush resumed in the
     * morning), would be credited to the wrong time: it is recorded as abandoned and the child starts
     * a fresh one from the ready screen instead.
     */
    private fun resume() {
        val now = clock.now()
        val pausedAt = saved.get<Long>(KEY_PAUSED_AT)?.let(Instant::ofEpochMilli)
        val startedAt = saved.get<Long>(KEY_STARTED_AT)?.let(Instant::ofEpochMilli)
        val zone = saved.get<String>(KEY_ZONE)?.let(ZoneId::of) ?: clock.zone()
        val stale = (pausedAt != null && Duration.between(pausedAt, now) > MAX_PAUSE) ||
            // Both in the session's zone, so travelling across zones mid-brush is not "another slot".
            (startedAt != null && (DayRules.slotDate(startedAt, zone) != DayRules.slotDate(now, zone) ||
                DayRules.slot(startedAt, zone) != DayRules.slot(now, zone)))
        if (!stale) {
            engine.resume()
            return
        }
        restartAfterAbandon = true
        engine.abandon()
    }

    /** "Prekini": recorded as abandoned (no rewards, no streak). */
    fun confirmQuit() {
        _ui.value = _ui.value.copy(confirmQuit = false)
        engine.abandon()
    }

    private suspend fun onState(state: TimerState) {
        when (state) {
            is TimerState.Active -> {
                if (state is TimerState.Paused) {
                    if (saved.get<Long>(KEY_PAUSED_AT) == null) saved[KEY_PAUSED_AT] = clock.now().toEpochMilli()
                } else saved.remove<Long>(KEY_PAUSED_AT)
                updateAudio(state)
                saved[KEY_ELAPSED_MS] = (state.total - state.remaining).inWholeMilliseconds
                _ui.value = _ui.value.copy(
                    quadrant = state.quadrant,
                    surface = state.surface,
                    completedQuadrants = state.completedQuadrants,
                    quadrantProgress = state.quadrantProgress,
                    remainingSec = state.remaining.inWholeMilliseconds.let { ((it + 999) / 1000).toInt() },
                    progress = state.progress,
                    pendingZubici = if (_ui.value.rewardTaken) 0 else state.pendingZubici,
                    paused = state is TimerState.Paused,
                    showSideHint = saved.get<Boolean>(KEY_SIDE_HINT) == true && state.quadrant == Quadrant.UPPER_RIGHT,
                )
            }
            is TimerState.Completed -> finish(state.result) {
                val newStreak = it.firstCompletedToday && restartedStreakOn(it.session.localDate)
                val ending = BrushingEnding.of(clock.now().atZone(clock.zone()).toLocalTime())
                val rewardEvent = if (it.firstCompletedToday) rewardEventFor(it.session.localDate) else RewardEvent.FINISHED_BRUSHING
                TimerOutcome.Finished(it.reward, it.firstCompletedToday, newStreak, ending, rewardEvent)
            }
            is TimerState.Abandoned -> finish(state.result) { TimerOutcome.Abandoned }
            TimerState.Idle -> Unit
        }
    }

    private fun updateAudio(state: TimerState.Active) {
        val previous = previousActive
        if (state !is TimerState.Running || backgrounded) {
            if (previous == null) previousActive = state
            return
        }
        previousActive = state

        var sound: UiSound? = null
        val cues = buildList {
            if (startCuePending) {
                startCuePending = false
                sound = zoneChime(state.zoneIndex, state.pro)
                add(AudioCue.START)
            } else if (previous != null && previous.zoneIndex != state.zoneIndex) {
                sound = zoneChime(state.zoneIndex, state.pro)
                // Pro mode: an outer zone opens a new quadrant, so it reuses that quadrant's line.
                add(when (state.surface) {
                    BrushingSurface.INNER -> AudioCue.PRO_INNER
                    BrushingSurface.FINISH -> AudioCue.PRO_FINISH
                    BrushingSurface.OUTER, null -> when (state.quadrant) {
                        Quadrant.UPPER_RIGHT -> AudioCue.START
                        Quadrant.UPPER_LEFT -> AudioCue.UPPER_LEFT
                        Quadrant.LOWER_RIGHT -> AudioCue.LOWER_RIGHT
                        Quadrant.LOWER_LEFT -> AudioCue.LOWER_LEFT
                    }
                })
            }
            if (previous != null) {
                if (previous.remaining > state.total / 2 && state.remaining <= state.total / 2) add(AudioCue.HALFWAY)
                if (!state.pro && previous.remaining > 10.seconds && state.remaining <= 10.seconds) add(AudioCue.LAST_TEN)
                // The last three seconds tick up to the finish.
                COUNTDOWN.forEach { (left, tick) ->
                    if (previous.remaining > left.seconds && state.remaining <= left.seconds) sound = sound ?: tick
                }
            }
        }
        if (sound == null && cues.isEmpty()) return
        audioJob?.cancel()
        val audio = TimerAudio(sound, cues)
        audioJob = viewModelScope.launch { playAudio(audio) }
    }

    private suspend fun finish(result: TimerResult, outcome: suspend (BrushingOutcome) -> TimerOutcome) {
        if (finishing) return
        finishing = true
        audioJob?.cancel()
        // Cleared only once the session is stored, so a crash before that restores it instead of losing it.
        val r = try {
            brushingActivity.execute(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Could not store the brushing session", e)
            ActivityResult.Refused("storage failed")
        }
        clearSaved()
        if (restartAfterAbandon) {
            restartAfterAbandon = false
            finishing = false
            previousActive = null
            engine.reset()
            _ui.value = TimerUiState()
            return
        }
        when (r) {
            is ActivityResult.Done -> _outcome.send(outcome(r.outcome))
            is ActivityResult.Refused -> _outcome.send(if (result.completed) TimerOutcome.Finished(0, false) else TimerOutcome.Abandoned)
        }
    }

    private fun clearSaved() {
        saved.remove<Boolean>(KEY_PRO)
        saved.remove<Int>(KEY_MINUTES)
        saved.remove<Long>(KEY_ELAPSED_MS)
        saved.remove<Long>(KEY_STARTED_AT)
        saved.remove<String>(KEY_ZONE)
        saved.remove<Boolean>(KEY_SIDE_HINT)
        saved.remove<Boolean>(KEY_REWARD_TAKEN)
        saved.remove<Long>(KEY_PAUSED_AT)
    }

    private companion object {
        const val TAG = "TimerViewModel"
        val MAX_PAUSE: Duration = Duration.ofMinutes(10)
        const val KEY_REWARD_TAKEN = "timer_reward_taken"
        const val KEY_PAUSED_AT = "timer_paused_at"
        const val KEY_SIDE_HINT = "timer_side_hint"
        const val KEY_ZONE = "timer_zone"
        const val KEY_PRO = "timer_pro"
        const val KEY_MINUTES = "timer_minutes"
        const val KEY_ELAPSED_MS = "timer_elapsed_ms"
        const val KEY_STARTED_AT = "timer_started_at"
    }
}
