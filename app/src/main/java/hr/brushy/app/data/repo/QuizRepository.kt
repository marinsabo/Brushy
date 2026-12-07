package hr.brushy.app.data.repo

import androidx.room.withTransaction
import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.today
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.content.Food
import hr.brushy.app.data.content.QuizLevel
import hr.brushy.app.data.content.LevelStory
import hr.brushy.app.data.content.StoryCast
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

    /** The chapter that holds [levelId]; its story files live in `content/stories/<chapterId>/`. */
    fun chapterId(levelId: String): String? = content.quiz.chapters.firstOrNull { c -> c.levels.any { it.id == levelId } }?.id

    /** The story around [levelId] (PRODUCT_SPEC §7.1), or null: the level then plays as a plain quiz. */
    fun story(levelId: String): LevelStory? = chapterId(levelId)?.let { content.levelStory(it, levelId) }

    val cast: StoryCast get() = content.cast

    /** "Pitanje dana" (PRODUCT_SPEC §7): played once [day] has its ledger row (even at +0). */
    fun dailyPlayed(day: LocalDate): Flow<Boolean> = db.ledgerDao().observeRefKey(dailyId(day))

    /**
     * Today's "Prijatelj ili neprijatelj?" cards: [DAILY_CARDS] Laboratorij foods, clearly good (score ≥ 7)
     * or clearly bad (≤ 3), at least two of each, fixed for [day]. Null if played, not today, or no level is solved yet.
     */
    suspend fun dailySwipe(day: LocalDate): List<Food>? {
        if (day != clock.today() || db.ledgerDao().hasRefKey(dailyId(day))) return null
        if (tree.first().levels.none { it.completed }) return null
        val random = kotlin.random.Random(day.toEpochDay())
        val foods = content.foods.foods.sortedBy { it.id }
        val good = foods.filter { it.score >= 7 }.shuffled(random)
        val bad = foods.filter { it.score <= 3 }.shuffled(random)
        val goodCount = random.nextInt(2, DAILY_CARDS - 1)
        return (good.take(goodCount) + bad.take(DAILY_CARDS - goodCount)).shuffled(random)
    }

    /** Pays [points] (capped at [RewardRules.DAILY_MAX]) once per day (the refKey makes it idempotent). Returns the Zubići paid. */
    suspend fun finishDaily(day: LocalDate, points: Int, economy: EconomyRepository): Int {
        // A challenge started just before midnight still pays for the day it was started; the ref key pays each day once.
        val today = clock.today()
        if (day != today && day != today.minusDays(1)) return 0
        val coins = points.coerceIn(0, RewardRules.DAILY_MAX)
        return if (economy.post(coins, LedgerReason.DAILY_QUIZ, dailyId(day))) coins else 0
    }

    companion object {
        const val DAILY_CARDS = 5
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
