package hr.brushy.app.domain.quiz

import hr.brushy.app.domain.economy.RewardRules

data class QuizScore(
    val correct: Int,
    val total: Int,
    val newBest: Int,
    val correctReward: Int,
    val perfectReward: Int,
    val perfectAwarded: Boolean,
) {
    val reward: Int get() = correctReward + perfectReward
}

enum class QuizVerdict { GENIUS, GREAT, TRY_AGAIN }

/** Quiz rewards pay only improvement over the best previous result; perfect bonus once per level. */
object QuizScoring {
    fun score(correct: Int, total: Int, previous: LevelResult?): QuizScore {
        val best = previous?.bestCorrect ?: 0
        val newBest = maxOf(best, correct)
        val perfectNow = total > 0 && correct == total && previous?.perfectAwarded != true
        return QuizScore(
            correct = correct,
            total = total,
            newBest = newBest,
            correctReward = (newBest - best) * RewardRules.QUIZ_PER_CORRECT,
            perfectReward = if (perfectNow) RewardRules.QUIZ_PERFECT else 0,
            perfectAwarded = previous?.perfectAwarded == true || perfectNow,
        )
    }

    /** Whether the answer at position [correctSoFar] (0-based count of correct answers so far) would pay "+5" now. */
    fun answerPays(correctSoFar: Int, previous: LevelResult?): Boolean = correctSoFar >= (previous?.bestCorrect ?: 0)

    /** End-screen header: 5 → "Genijalno!", 3–4 → "Odlično!", 0–2 → "Probaj opet!" (scaled for other sizes). */
    fun verdict(correct: Int, total: Int): QuizVerdict = when {
        total > 0 && correct == total -> QuizVerdict.GENIUS
        correct * 5 >= total * 3 -> QuizVerdict.GREAT
        else -> QuizVerdict.TRY_AGAIN
    }

    /** Title "BRAVO!!!" for ≥ 3 of 5, else "DOBAR POKUŠAJ!". */
    fun isBravo(correct: Int, total: Int): Boolean = correct * 5 >= total * 3
}
