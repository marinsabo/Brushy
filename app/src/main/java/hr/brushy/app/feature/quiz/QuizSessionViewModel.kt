package hr.brushy.app.feature.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.brushy.app.data.content.QuizAnswer
import hr.brushy.app.data.content.QuizLevel
import hr.brushy.app.data.content.QuizQuestion
import hr.brushy.app.data.content.LevelStory
import hr.brushy.app.data.content.StoryInteraction
import hr.brushy.app.data.content.StoryPanel
import hr.brushy.app.domain.activity.ActivityResult
import hr.brushy.app.domain.activity.QuizActivity
import hr.brushy.app.domain.activity.QuizInput
import hr.brushy.app.domain.activity.QuizProgressStore
import hr.brushy.app.domain.quiz.LevelResult
import hr.brushy.app.domain.quiz.QuizScoring
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AnswerPhase { ANSWERING, CORRECT, WRONG }

/** End of a level, handed to the end screen. [coinsEarned] is what `QuizActivity` actually credited. */
data class QuizFinished(val correct: Int, val total: Int, val coinsEarned: Int)

data class QuizSessionUiState(
    val questions: List<QuizQuestion> = emptyList(),
    val index: Int = 0,
    val phase: AnswerPhase = AnswerPhase.ANSWERING,
    val chosen: String? = null,
    val correctCount: Int = 0,
    /** "+5" pill after a correct answer: only when it improves on the best result (`QuizScoring.answerPays`). */
    val rewardPill: Boolean = false,
    val paused: Boolean = false,
    val finished: QuizFinished? = null,
    val consecutiveCorrect: Int = 0,
    /** The story panel on screen, or null while a question is shown (PRODUCT_SPEC §7.1). */
    val panel: StoryPanel? = null,
    val moment: StoryMoment = StoryMoment(),
    /** "Preskoči priču": only on a replay of a level that has a story. */
    val canSkipStory: Boolean = false,
) {
    val question: QuizQuestion? get() = questions.getOrNull(index)
    val total: Int get() = questions.size
    /** Progress bar: answered questions (the current one counts once answered). */
    val progress: Float get() = if (total == 0) 0f else (index + if (phase == AnswerPhase.ANSWERING) 0 else 1).toFloat() / total
    val chosenAnswer: QuizAnswer? get() = question?.answers?.firstOrNull { it.id == chosen }
}

/**
 * What the child has done on the current panel's interaction: wrong picks fade, [picked] is the right
 * option chosen, [found] the targets tapped, [misses] taps beside them (targets glow after a few).
 */
data class StoryMoment(
    val wrongPicks: Set<Int> = emptySet(),
    val picked: Int? = null,
    val found: Set<Int> = emptySet(),
    val misses: Int = 0,
    /** The option whose reply shows: the right pick, else the last wrong one. */
    val lastPick: Int? = null,
) {
    fun complete(panel: StoryPanel): Boolean = when (panel.interaction?.type) {
        StoryInteraction.TYPE_CHOICE -> picked != null
        StoryInteraction.TYPE_FIND -> found.size >= panel.interaction.targets.size
        else -> true
    }
}

/**
 * One quiz level (PRODUCT_SPEC §7): answer → correct (auto-advance after [autoAdvanceMs]) or wrong
 * (explanation sheet, "DALJE"). After the last question the attempt is credited through
 * [activity]; quitting never touches it, so nothing is saved.
 *
 * With a [story] (PRODUCT_SPEC §7.1) its panels play before question 1 (intro), before the questions
 * they are keyed to, and after the last answer (ending, before the results). Panels never change the
 * score; a replay can skip them.
 */
class QuizSessionViewModel(
    private val levelId: String,
    level: QuizLevel?,
    private val store: QuizProgressStore,
    private val activity: QuizActivity,
    private val autoAdvanceMs: Long = AUTO_ADVANCE_MS,
    private val story: LevelStory? = null,
) : ViewModel() {
    private val _state = MutableStateFlow(QuizSessionUiState(questions = level?.questions.orEmpty()))
    val state: StateFlow<QuizSessionUiState> = _state.asStateFlow()

    private var previous: LevelResult? = null
    private val loaded = viewModelScope.launch {
        previous = store.result(levelId)
        if (previous != null && story != null) _state.update { it.copy(canSkipStory = true) }
    }
    private var advanceJob: Job? = null
    private var finishing = false
    private val panels = ArrayDeque<StoryPanel>()
    private var storySkipped = false
    /** The ending is playing: the level finishes when the last panel is closed. */
    private var finishAfterStory = false

    init {
        if (_state.value.total > 0) {
            queue(story?.intro.orEmpty() + story?.before(1).orEmpty())
            showNextPanel()
        }
    }

    fun answer(answerId: String) {
        val s = _state.value
        val q = s.question ?: return
        if (s.phase != AnswerPhase.ANSWERING || s.paused || s.finished != null || s.panel != null) return
        if (q.answers.none { it.id == answerId }) return
        if (answerId == q.correct) {
            // `previous` is loaded long before a child can tap; if not, assume no history (pill only).
            val pays = QuizScoring.answerPays(s.correctCount, previous)
            _state.update {
                it.copy(
                    phase = AnswerPhase.CORRECT,
                    chosen = answerId,
                    correctCount = it.correctCount + 1,
                    rewardPill = pays,
                    consecutiveCorrect = it.consecutiveCorrect + 1,
                )
            }
            advanceJob = viewModelScope.launch {
                delay(autoAdvanceMs)
                _state.first { !it.paused }
                next()
            }
        } else {
            _state.update { it.copy(phase = AnswerPhase.WRONG, chosen = answerId, rewardPill = false, consecutiveCorrect = 0) }
        }
    }

    /** "DALJE" on the wrong-answer sheet. */
    fun continueAfterWrong() {
        if (_state.value.phase == AnswerPhase.WRONG && !_state.value.paused) next()
    }

    fun pause() = _state.update { if (it.finished == null) it.copy(paused = true) else it }

    fun resume() = _state.update { it.copy(paused = false) }

    /** "Izađi": stops everything; the caller navigates away. Nothing is recorded. */
    fun quit() {
        advanceJob?.cancel()
    }

    /** "DALJE" on a story panel; waits until its choice is made or everything is found. */
    fun nextPanel() {
        val s = _state.value
        val panel = s.panel ?: return
        if (s.paused || !s.moment.complete(panel)) return
        showNextPanel()
    }

    /** A choice option: a right one settles the panel, a wrong one fades and shows its reply. */
    fun pick(option: Int) {
        val s = _state.value
        val choice = s.panel?.interaction?.takeIf { it.type == StoryInteraction.TYPE_CHOICE } ?: return
        val o = choice.options.getOrNull(option) ?: return
        if (s.paused || s.moment.picked != null || option in s.moment.wrongPicks) return
        _state.update {
            it.copy(
                moment = if (o.right) it.moment.copy(picked = option, lastPick = option)
                else it.moment.copy(wrongPicks = it.moment.wrongPicks + option, lastPick = option),
            )
        }
    }

    /** The child tapped find target [target] (the screen does the hit test). */
    fun find(target: Int) {
        val s = _state.value
        val find = s.panel?.interaction?.takeIf { it.type == StoryInteraction.TYPE_FIND } ?: return
        if (s.paused || target !in find.targets.indices) return
        _state.update { it.copy(moment = it.moment.copy(found = it.moment.found + target)) }
    }

    /** A tap beside every target; after [FIND_HELP_AFTER_MISSES] the targets glow. */
    fun miss() {
        val s = _state.value
        if (s.paused || s.panel?.interaction?.type != StoryInteraction.TYPE_FIND) return
        _state.update { it.copy(moment = it.moment.copy(misses = it.moment.misses + 1)) }
    }

    /** "Preskoči priču" on a replay: drops this and every later panel of the level. */
    fun skipStory() {
        if (!_state.value.canSkipStory || _state.value.paused) return
        storySkipped = true
        panels.clear()
        showNextPanel()
    }

    private fun queue(more: List<StoryPanel>) {
        if (!storySkipped) panels.addAll(more)
    }

    private fun showNextPanel() {
        val panel = panels.removeFirstOrNull()
        _state.update { it.copy(panel = panel, moment = StoryMoment()) }
        if (panel == null && finishAfterStory) finishLevel()
    }

    private fun next() {
        val s = _state.value
        if (s.index + 1 < s.total) {
            _state.update { it.copy(index = it.index + 1, phase = AnswerPhase.ANSWERING, chosen = null, rewardPill = false) }
            queue(story?.before(s.index + 2).orEmpty())
            if (panels.isNotEmpty()) showNextPanel()
        } else {
            finishAfterStory = true
            queue(story?.ending.orEmpty())
            showNextPanel()
        }
    }

    private fun finishLevel() {
        if (finishing) return
        finishing = true
        val s = _state.value
        viewModelScope.launch { finish(s.correctCount, s.total) }
    }

    private suspend fun finish(correct: Int, total: Int) {
        loaded.join()
        val coins = when (val r = activity.execute(QuizInput(levelId, correct, total))) {
            is ActivityResult.Done -> r.outcome.reward
            is ActivityResult.Refused -> 0
        }
        _state.update { it.copy(finished = QuizFinished(correct, total, coins)) }
    }

    companion object {
        const val AUTO_ADVANCE_MS = 1_500L
        const val FIND_HELP_AFTER_MISSES = 2
    }
}
