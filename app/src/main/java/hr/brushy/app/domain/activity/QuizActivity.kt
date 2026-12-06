package hr.brushy.app.domain.activity

import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.today
import hr.brushy.app.domain.events.ActivityEvent
import hr.brushy.app.domain.events.ActivityEventBus
import hr.brushy.app.domain.model.QuizAttemptRecord
import hr.brushy.app.domain.quiz.LevelResult
import hr.brushy.app.domain.quiz.QuizScore
import hr.brushy.app.domain.quiz.QuizScoring

/** Quiz progress persistence (implemented by `QuizRepository`). */
interface QuizProgressStore {
    suspend fun result(levelId: String): LevelResult?
    /** Level ids in unlock order (respecting the child's age ordering). */
    suspend fun levelOrder(): List<String>
    /** Upserts the best result and appends the attempt, in one transaction. */
    suspend fun saveAttempt(attempt: QuizAttemptRecord, newBest: Int, perfectAwarded: Boolean)
}

data class QuizInput(val levelId: String, val correct: Int, val total: Int)

/** Template Method steps for a finished quiz level (QuizEnd). Quitting with X never calls this. */
class QuizActivity(
    private val store: QuizProgressStore,
    private val clock: Clock,
    bus: ActivityEventBus,
    transactor: Transactor = Transactor.Direct,
) : RewardableActivity<QuizInput, QuizAttemptRecord, QuizScore, QuizScore>(bus, transactor) {

    override suspend fun canStart(input: QuizInput): String? {
        if (input.total <= 0 || input.correct !in 0..input.total) return "invalid score"
        val order = store.levelOrder()
        val index = order.indexOf(input.levelId)
        if (index < 0) return "unknown level"
        return if (order.take(index).all { store.result(it) != null }) null else "level locked"
    }

    override suspend fun perform(input: QuizInput) =
        QuizAttemptRecord(input.levelId, input.correct, input.total, clock.now(), clock.today())

    override suspend fun evaluate(performed: QuizAttemptRecord): QuizScore =
        QuizScoring.score(performed.correct, performed.total, store.result(performed.levelId))

    override fun computeReward(evaluation: QuizScore) = evaluation.reward

    override suspend fun record(performed: QuizAttemptRecord, evaluation: QuizScore, reward: Int): Pair<QuizScore, ActivityEvent> {
        store.saveAttempt(performed, evaluation.newBest, evaluation.perfectAwarded)
        return evaluation to ActivityEvent.QuizCompleted(
            levelId = performed.levelId,
            correct = performed.correct,
            total = performed.total,
            newBest = evaluation.newBest,
            correctReward = evaluation.correctReward,
            perfectReward = evaluation.perfectReward,
        )
    }
}
