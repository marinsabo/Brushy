package hr.brushy.app.data.repo

import androidx.room.withTransaction
import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.today
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.content.QuizLevel
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.db.QuizAttemptEntity
import hr.brushy.app.data.db.QuizLevelResultEntity
import hr.brushy.app.domain.activity.QuizProgressStore
import hr.brushy.app.domain.model.ProfileRules
import hr.brushy.app.domain.model.QuizAttemptRecord
import hr.brushy.app.domain.quiz.ChapterNode
import hr.brushy.app.domain.quiz.LevelNode
import hr.brushy.app.domain.quiz.LevelResult
import hr.brushy.app.domain.quiz.QuizTree
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.LocalDate
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.economy.RewardRules

/**
 * Quiz content (bundled JSON) + progress. [tree] is the Composite the quiz map renders;
 * [level] gives the questions of one level for a session. Finish a level via `QuizActivity`.
 */
class QuizRepository(
    private val db: BrushyDatabase,
    private val content: ContentLoader,
    private val profile: ProfileRepository,
    private val clock: Clock,
) : QuizProgressStore {
    private val dao = db.quizDao()

    val tree: Flow<QuizTree> = combine(dao.observeResults(), profile.profile) { results, child ->
        val byId = results.associate { it.levelId to it.toModel() }
        val young = child?.let { ProfileRules.isYoung(it.birthYear, clock.today()) } ?: false
        QuizTree.ordered(
            content.quiz.chapters.map { c ->
                ChapterNode(c.id, c.title, c.icon, c.young, c.levels.map { l -> LevelNode.of(l.id, l.title, l.questions.map { it.id }, byId[l.id]) })
            },
            young,
        )
    }

    /** Questions of [levelId] for a session, or null if unknown. */
    fun level(levelId: String): QuizLevel? = content.quiz.chapters.flatMap { it.levels }.firstOrNull { it.id == levelId }

    /** "Pitanje dana" (PRODUCT_SPEC §7): played once [day] has its ledger row (even at +0). */
    fun dailyPlayed(day: LocalDate): Flow<Boolean> = db.ledgerDao().observeRefKey(dailyId(day))

    /** 3 questions from completed levels, fixed for [day]; no hints from age 9. Null if played or too few. */
    suspend fun dailyLevel(day: LocalDate): QuizLevel? {
        if (day != clock.today() || db.ledgerDao().hasRefKey(dailyId(day))) return null
        val questions = tree.first().levels.filter { it.completed }.flatMap { level(it.id)?.questions.orEmpty() }
        if (questions.size < DAILY_QUESTIONS) return null
        val selected = questions.sortedBy { it.id }.shuffled(kotlin.random.Random(day.toEpochDay())).take(DAILY_QUESTIONS)
        val young = profile.profile.first()?.let { ProfileRules.isYoung(it.birthYear, day) } ?: false
        return QuizLevel(dailyId(day), "", if (young) selected else selected.map { it.copy(hint = "") })
    }

    /** +5 per correct answer, once per day (the refKey makes it idempotent). Returns the Zubići paid. */
    suspend fun finishDaily(day: LocalDate, correct: Int, economy: EconomyRepository): Int {
        // A quiz started just before midnight still pays for the day it was started; the ref key pays each day once.
        val today = clock.today()
        if (day != today && day != today.minusDays(1)) return 0
        val coins = correct.coerceIn(0, DAILY_QUESTIONS) * RewardRules.DAILY_QUESTION
        return if (economy.post(coins, LedgerReason.DAILY_QUIZ, dailyId(day))) coins else 0
    }

    companion object {
        const val DAILY_QUESTIONS = 3
        const val DAILY_PREFIX = "daily-quiz:"
        fun dailyId(day: LocalDate) = "$DAILY_PREFIX$day"
    }

    override suspend fun result(levelId: String): LevelResult? = dao.result(levelId)?.toModel()

    override suspend fun levelOrder(): List<String> = tree.first().levels.map { it.id }

    override suspend fun saveAttempt(attempt: QuizAttemptRecord, newBest: Int, perfectAwarded: Boolean) = db.withTransaction {
        dao.upsertResult(QuizLevelResultEntity(attempt.levelId, newBest, perfectAwarded, attempt.completedAt.toEpochMilli()))
        dao.insertAttempt(
            QuizAttemptEntity(
                levelId = attempt.levelId, correct = attempt.correct, total = attempt.total,
                completedAt = attempt.completedAt.toEpochMilli(), localDate = attempt.localDate.toString(),
            ),
        )
    }

    private fun QuizLevelResultEntity.toModel() = LevelResult(levelId, bestCorrect, perfectAwarded, Instant.ofEpochMilli(completedAt))
}
