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
