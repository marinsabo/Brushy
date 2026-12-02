package hr.brushy.app.domain

import hr.brushy.app.domain.activity.ActivityResult
import hr.brushy.app.domain.activity.QuizInput
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.quiz.ChapterNode
import hr.brushy.app.domain.quiz.LevelNode
import hr.brushy.app.domain.quiz.LevelResult
import hr.brushy.app.domain.quiz.QuizScore
import hr.brushy.app.domain.quiz.QuizScoring
import hr.brushy.app.domain.quiz.QuizTree
import hr.brushy.app.domain.quiz.QuizVerdict
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.FakeWorld
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime

class QuizTest {
    private val world = FakeWorld(FakeClock.at(LocalDateTime.parse("2026-12-01T17:00"))).apply {
        levelOrder = listOf("ch1_l1", "ch1_l2", "ch2_l1")
    }

    private suspend fun play(level: String, correct: Int, total: Int = 5) = world.quiz.execute(QuizInput(level, correct, total))
    private suspend fun reward(level: String, correct: Int) = ((play(level, correct) as ActivityResult.Done).outcome as QuizScore).reward

    @Test fun onlyImprovementPaysAndReplayIsNotDoublePaid() = runTest {
        assertEquals(15, reward("ch1_l1", 3))
        assertEquals(0, reward("ch1_l1", 3))
        assertEquals(0, reward("ch1_l1", 2))
        assertEquals(20, reward("ch1_l1", 5)) // +2 correct (10) + perfect (10)
        assertEquals(0, reward("ch1_l1", 5))
        assertEquals(25, world.total(LedgerReason.QUIZ))
        assertEquals(10, world.total(LedgerReason.QUIZ_PERFECT))
        assertEquals(35, world.balance())
        assertEquals(5, world.results["ch1_l1"]!!.bestCorrect)
    }

    @Test fun previewReportsOnlyCoinsStillObtainableAndZeroForReplay() = runTest {
        suspend fun obtainable() = LevelNode.of(
            "ch1_l1", "Level", (1..5).map { "q$it" }, world.result("ch1_l1"),
        ).zubiciObtainable

        assertEquals(35, obtainable())
        play("ch1_l1", 3)
        assertEquals(20, obtainable())
        play("ch1_l1", 2)
        assertEquals(20, obtainable())
        play("ch1_l1", 5)
        assertEquals(0, obtainable())
    }

    @Test fun firstPerfectPays35() = runTest {
        assertEquals(35, reward("ch1_l1", 5))
    }

    @Test fun lockedLevelIsRefused() = runTest {
        assertTrue(play("ch1_l2", 5) is ActivityResult.Refused)
        assertTrue(play("ch2_l1", 5) is ActivityResult.Refused)
        assertTrue(play("unknown", 5) is ActivityResult.Refused)
        play("ch1_l1", 0) // completing with 0 still unlocks the next level
        assertTrue(play("ch1_l2", 1) is ActivityResult.Done)
        assertEquals(0, world.total(LedgerReason.QUIZ_PERFECT))
    }

    @Test fun answerPaysOnlyBeyondPreviousBest() {
        val prev = LevelResult("l", 3, false, Instant.EPOCH)
        assertFalse(QuizScoring.answerPays(2, prev))
        assertTrue(QuizScoring.answerPays(3, prev))
        assertTrue(QuizScoring.answerPays(0, null))
    }

    @Test fun verdicts() {
        assertEquals(QuizVerdict.GENIUS, QuizScoring.verdict(5, 5))
        assertEquals(QuizVerdict.GREAT, QuizScoring.verdict(4, 5))
        assertEquals(QuizVerdict.GREAT, QuizScoring.verdict(3, 5))
        assertEquals(QuizVerdict.TRY_AGAIN, QuizScoring.verdict(2, 5))
        assertTrue(QuizScoring.isBravo(3, 5))
        assertFalse(QuizScoring.isBravo(2, 5))
    }

    private fun tree(results: Map<String, LevelResult>) = QuizTree(
        listOf(
            ChapterNode("ch1", "Napad Šećerne Vile", "ice_cream", false, listOf(
                LevelNode.of("ch1_l1", "A", List(5) { "q$it" }, results["ch1_l1"]),
                LevelNode.of("ch1_l2", "B", List(5) { "q$it" }, results["ch1_l2"]),
            )),
            ChapterNode("ch2", "Druga", "apple", true, listOf(LevelNode.of("ch2_l1", "C", List(5) { "q$it" }, results["ch2_l1"]))),
        ),
    )

    @Test fun compositeAnswersProgressAndZubiciOnAnyNode() {
        val t = tree(mapOf("ch1_l1" to LevelResult("ch1_l1", 5, true, Instant.EPOCH), "ch1_l2" to LevelResult("ch1_l2", 3, false, Instant.EPOCH)))
        val l1 = t.level("ch1_l1")!!
        assertEquals(1f, l1.progress)
        assertEquals(35, l1.zubiciEarned)
        assertEquals(0, l1.zubiciObtainable)
        assertEquals(15, t.level("ch1_l2")!!.zubiciEarned)
        assertEquals(20, t.level("ch1_l2")!!.zubiciObtainable)
        assertEquals(35, t.level("ch2_l1")!!.zubiciObtainable)
        assertEquals(0.8f, t.chapters[0].progress, 0.001f)
        assertEquals(50, t.chapters[0].zubiciEarned)
        assertEquals(105, t.zubiciMax)
        assertEquals(8f / 15f, t.progress, 0.001f)
    }

    @Test fun unlockStrictlyInOrderAcrossChapters() {
        val none = tree(emptyMap())
        assertTrue(none.isUnlocked("ch1_l1"))
        assertFalse(none.isUnlocked("ch1_l2"))
        assertFalse(none.isUnlocked(none.chapters[1]))
        assertEquals("ch1_l1", none.currentLevel?.id)
        val chapterDone = tree(mapOf("ch1_l1" to LevelResult("ch1_l1", 1, false, Instant.EPOCH), "ch1_l2" to LevelResult("ch1_l2", 2, false, Instant.EPOCH)))
        assertTrue(chapterDone.isUnlocked(chapterDone.chapters[1]))
        assertTrue(chapterDone.chapters[0].completed)
        assertEquals("ch2_l1", chapterDone.currentLevel?.id)
        assertNull(tree(mapOf("ch1_l1" to LevelResult("ch1_l1", 1, false, Instant.EPOCH), "ch1_l2" to LevelResult("ch1_l2", 2, false, Instant.EPOCH), "ch2_l1" to LevelResult("ch2_l1", 2, false, Instant.EPOCH))).currentLevel)
    }

    @Test fun ageEightIsYoungAndAgeNineUsesNormalOrder() {
        val today = java.time.LocalDate.of(2026, 12, 1)
        assertTrue(hr.brushy.app.domain.model.ProfileRules.isYoung(2018, today))
        assertFalse(hr.brushy.app.domain.model.ProfileRules.isYoung(2017, today))
    }

    @Test fun youngChaptersFirst() {
        val t = tree(emptyMap())
        assertEquals(listOf("ch2", "ch1"), QuizTree.ordered(t.chapters, young = true).chapters.map { it.id })
        assertEquals(listOf("ch1", "ch2"), QuizTree.ordered(t.chapters, young = false).chapters.map { it.id })
    }
}
