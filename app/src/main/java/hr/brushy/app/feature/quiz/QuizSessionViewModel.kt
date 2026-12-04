package hr.brushy.app.feature.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.brushy.app.data.content.QuizAnswer
import hr.brushy.app.data.content.QuizLevel
import hr.brushy.app.data.content.QuizQuestion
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
) {
    val question: QuizQuestion? get() = questions.getOrNull(index)
    val total: Int get() = questions.size
    /** Progress bar: answered questions (the current one counts once answered). */
    val progress: Float get() = if (total == 0) 0f else (index + if (phase == AnswerPhase.ANSWERING) 0 else 1).toFloat() / total
    val chosenAnswer: QuizAnswer? get() = question?.answers?.firstOrNull { it.id == chosen }
}

/**
 * One quiz level (PRODUCT_SPEC §7): answer → correct (auto-advance after [autoAdvanceMs]) or wrong
 * (explanation sheet, "DALJE"). After the last question the attempt is credited through
 * [activity]; quitting never touches it, so nothing is saved.
 */
class QuizSessionViewModel(
    private val levelId: String,
    level: QuizLevel?,
    private val store: QuizProgressStore,
    private val activity: QuizActivity,
    private val autoAdvanceMs: Long = AUTO_ADVANCE_MS,
    private val finishDaily: (suspend (Int) -> Int)? = null,
) : ViewModel() {
    private val _state = MutableStateFlow(QuizSessionUiState(questions = level?.questions.orEmpty()))
    val state: StateFlow<QuizSessionUiState> = _state.asStateFlow()

    private var previous: LevelResult? = null
    private val loaded = viewModelScope.launch { previous = store.result(levelId) }
    private var advanceJob: Job? = null
    private var finishing = false

    fun answer(answerId: String) {
        val s = _state.value
        val q = s.question ?: return
        if (s.phase != AnswerPhase.ANSWERING || s.paused || s.finished != null) return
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

    private fun next() {
        val s = _state.value
        if (s.index + 1 < s.total) {
            _state.update { it.copy(index = it.index + 1, phase = AnswerPhase.ANSWERING, chosen = null, rewardPill = false) }
        } else {
            if (finishing) return
            finishing = true
            viewModelScope.launch { finish(s.correctCount, s.total) }
        }
    }

    private suspend fun finish(correct: Int, total: Int) {
        loaded.join()
        val coins = finishDaily?.invoke(correct) ?: when (val r = activity.execute(QuizInput(levelId, correct, total))) {
            is ActivityResult.Done -> r.outcome.reward
            is ActivityResult.Refused -> 0
        }
        _state.update { it.copy(finished = QuizFinished(correct, total, coins)) }
    }

    companion object {
        const val AUTO_ADVANCE_MS = 1_500L
    }
}
