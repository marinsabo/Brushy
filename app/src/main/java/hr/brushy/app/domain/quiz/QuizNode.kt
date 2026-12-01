package hr.brushy.app.domain.quiz

import hr.brushy.app.domain.economy.RewardRules
import java.time.Instant

/** Best result stored per level (`QuizLevelResult`). */
data class LevelResult(val levelId: String, val bestCorrect: Int, val perfectAwarded: Boolean, val completedAt: Instant)

/**
 * Composite (thesis 8.4): questions, levels and chapters answer the same two queries — progress
 * and Zubići earned — so the map, the preview and the parent panel never check node types.
 */
sealed interface QuizNode {
    val id: String
    /** 0..1 share of questions answered correctly at best. */
    val progress: Float
    val zubiciEarned: Int
    val zubiciMax: Int
}

/** Leaf. Per-question history isn't stored, so a level marks its first `bestCorrect` leaves earned. */
data class QuestionNode(override val id: String, val earned: Boolean) : QuizNode {
    override val progress get() = if (earned) 1f else 0f
    override val zubiciEarned get() = if (earned) RewardRules.QUIZ_PER_CORRECT else 0
    override val zubiciMax get() = RewardRules.QUIZ_PER_CORRECT
}

data class LevelNode(
    override val id: String,
    val title: String,
    val questions: List<QuestionNode>,
    val result: LevelResult?,
) : QuizNode {
    val completed: Boolean get() = result != null
    val perfectAwarded: Boolean get() = result?.perfectAwarded == true
    override val progress get() = if (questions.isEmpty()) 0f else questions.sumOf { it.progress.toDouble() }.toFloat() / questions.size
    override val zubiciEarned get() = questions.sumOf { it.zubiciEarned } + if (perfectAwarded) RewardRules.QUIZ_PERFECT else 0
    override val zubiciMax get() = questions.sumOf { it.zubiciMax } + RewardRules.QUIZ_PERFECT
    /** "POČNI +N"; 0 → "PONOVI". */
    val zubiciObtainable: Int get() = zubiciMax - zubiciEarned

    companion object {
        fun of(id: String, title: String, questionIds: List<String>, result: LevelResult?) = LevelNode(
            id, title,
            questionIds.mapIndexed { i, q -> QuestionNode(q, i < (result?.bestCorrect ?: 0)) },
            result,
        )
    }
}

data class ChapterNode(
    override val id: String,
    val title: String,
    val icon: String,
    val young: Boolean,
    val levels: List<LevelNode>,
) : QuizNode {
    val completed: Boolean get() = levels.isNotEmpty() && levels.all { it.completed }
    override val progress get() = levels.flatMap { it.questions }.let { qs -> if (qs.isEmpty()) 0f else qs.count { it.earned }.toFloat() / qs.size }
    override val zubiciEarned get() = levels.sumOf { it.zubiciEarned }
    override val zubiciMax get() = levels.sumOf { it.zubiciMax }
}

/** Root composite; also owns the strict unlock order (PRODUCT_SPEC §7). */
data class QuizTree(val chapters: List<ChapterNode>) : QuizNode {
    override val id get() = "root"
    override val progress get() = chapters.flatMap { c -> c.levels.flatMap { it.questions } }.let { qs -> if (qs.isEmpty()) 0f else qs.count { it.earned }.toFloat() / qs.size }
    override val zubiciEarned get() = chapters.sumOf { it.zubiciEarned }
    override val zubiciMax get() = chapters.sumOf { it.zubiciMax }

    val levels: List<LevelNode> get() = chapters.flatMap { it.levels }

    fun level(id: String): LevelNode? = levels.firstOrNull { it.id == id }

    /** A level unlocks when every level before it (in chapter order) is completed. */
    fun isUnlocked(levelId: String): Boolean {
        val all = levels
        val index = all.indexOfFirst { it.id == levelId }
        return index >= 0 && all.take(index).all { it.completed }
    }

    /** Chapter N+1 unlocks when chapter N is fully completed. */
    fun isUnlocked(chapter: ChapterNode): Boolean = chapter.levels.firstOrNull()?.let { isUnlocked(it.id) } ?: false

    /** The node to highlight on the map (first not completed level), or null when all are done. */
    val currentLevel: LevelNode? get() = levels.firstOrNull { !it.completed }

    companion object {
        /** Age ≤ 8 → chapters flagged `young` first (stable order otherwise). */
        fun ordered(chapters: List<ChapterNode>, young: Boolean) =
            QuizTree(if (young) chapters.sortedByDescending { it.young } else chapters)
    }
}
