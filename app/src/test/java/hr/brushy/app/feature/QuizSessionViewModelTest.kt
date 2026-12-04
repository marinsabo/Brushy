package hr.brushy.app.feature

import hr.brushy.app.data.content.QuizAnswer
import hr.brushy.app.data.content.QuizLevel
import hr.brushy.app.data.content.QuizQuestion
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.quiz.LevelResult
import hr.brushy.app.feature.quiz.AnswerPhase
import hr.brushy.app.feature.quiz.QuizFinished
import hr.brushy.app.feature.quiz.QuizSessionViewModel
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.FakeWorld
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class QuizSessionViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val world = FakeWorld(FakeClock.at(LocalDateTime.parse("2026-12-01T17:00"))).apply { levelOrder = listOf("l1", "l2") }

    /** 5 questions; the correct answer is always "a". */
    private val level = QuizLevel(
        "l1", "Upoznaj neprijatelja",
        List(5) { i ->
            QuizQuestion(
                id = "q$i", text = "Pitanje $i", hint = "Hint",
                answers = listOf("a", "b", "c", "d").map { QuizAnswer(it, it.uppercase()) },
                correct = "a", explanation = "Objašnjenje",
            )
        },
    )

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    private fun vm() = QuizSessionViewModel("l1", level, world, world.quiz)

    /** Answers every question: true → correct ("a"), false → wrong ("b") + DALJE. */
    private fun TestScope.play(vm: QuizSessionViewModel, answers: List<Boolean>): QuizFinished {
        runCurrent()
        answers.forEach { right ->
            if (right) {
                vm.answer("a")
                advanceTimeBy(QuizSessionViewModel.AUTO_ADVANCE_MS + 1)
            } else {
                vm.answer("b")
                vm.continueAfterWrong()
            }
            runCurrent()
        }
        advanceUntilIdle()
        return vm.state.value.finished!!
    }

    @Test fun correctAnswerShowsPillAndAutoAdvancesAfterOneAndAHalfSeconds() = runTest(dispatcher) {
        val vm = vm()
        runCurrent()
        vm.answer("a")
        assertEquals(AnswerPhase.CORRECT, vm.state.value.phase)
        assertTrue(vm.state.value.rewardPill)
        assertEquals(0.2f, vm.state.value.progress)
        advanceTimeBy(1_400)
        assertEquals(0, vm.state.value.index)
        advanceTimeBy(101)
        runCurrent()
        assertEquals(1, vm.state.value.index)
        assertEquals(AnswerPhase.ANSWERING, vm.state.value.phase)
    }

    @Test fun wrongAnswerWaitsForDalje() = runTest(dispatcher) {
        val vm = vm()
        runCurrent()
        vm.answer("c")
        assertEquals(AnswerPhase.WRONG, vm.state.value.phase)
        assertEquals("c", vm.state.value.chosen)
        advanceTimeBy(10_000)
        assertEquals(0, vm.state.value.index)
        vm.answer("a") // ignored while the sheet is open
        assertEquals(0, vm.state.value.correctCount)
        vm.continueAfterWrong()
        assertEquals(1, vm.state.value.index)
    }

    @Test fun pauseHoldsAutoAdvance() = runTest(dispatcher) {
        val vm = vm()
        runCurrent()
        vm.answer("a")
        vm.pause()
        advanceTimeBy(5_000)
        assertEquals(0, vm.state.value.index)
        vm.resume()
        runCurrent()
        assertEquals(1, vm.state.value.index)
    }

    @Test fun consecutiveCorrectAnswersResetOnWrongAnswerAndCarryAcrossQuestions() = runTest(dispatcher) {
        val vm = vm()
        runCurrent()
        vm.answer("a")
        assertEquals(1, vm.state.value.consecutiveCorrect)
        advanceTimeBy(1_501)
        vm.answer("b")
        assertEquals(0, vm.state.value.consecutiveCorrect)
        vm.continueAfterWrong()
        repeat(3) { index ->
            vm.answer("a")
            assertEquals(index + 1, vm.state.value.consecutiveCorrect)
            advanceTimeBy(1_501)
        }
    }

    @Test fun perfectFirstRunPaysThirtyFive() = runTest(dispatcher) {
        val done = play(vm(), List(5) { true })
        assertEquals(QuizFinished(5, 5, 35), done)
        assertEquals(25, world.total(LedgerReason.QUIZ))
        assertEquals(10, world.total(LedgerReason.QUIZ_PERFECT))
        assertEquals(5, world.results.getValue("l1").bestCorrect)
    }

    @Test fun replayPaysOnlyImprovementAndPerfectBonusOnce() = runTest(dispatcher) {
        world.results["l1"] = LevelResult("l1", 3, false, Instant.EPOCH)
        val vm = vm()
        runCurrent()
        // Pills: answers 1–3 repeat the old best → no "+5"; the 4th correct answer improves → "+5".
        val pills = mutableListOf<Boolean>()
        repeat(5) {
            vm.answer("a")
            pills += vm.state.value.rewardPill
            advanceTimeBy(QuizSessionViewModel.AUTO_ADVANCE_MS + 1)
            runCurrent()
        }
        advanceUntilIdle()
        assertEquals(listOf(false, false, false, true, true), pills)
        assertEquals(QuizFinished(5, 5, 20), vm.state.value.finished)

        val again = play(vm(), List(5) { true })
        assertEquals(0, again.coinsEarned)
        assertEquals(10, world.total(LedgerReason.QUIZ_PERFECT))
    }

    @Test fun worseReplayPaysNothingAndKeepsBest() = runTest(dispatcher) {
        world.results["l1"] = LevelResult("l1", 4, false, Instant.EPOCH)
        val done = play(vm(), listOf(true, false, true, false, false))
        assertEquals(QuizFinished(2, 5, 0), done)
        assertEquals(4, world.results.getValue("l1").bestCorrect)
        assertEquals(1, world.attempts.size)
    }

    @Test fun quitSavesNothing() = runTest(dispatcher) {
        val vm = vm()
        runCurrent()
        vm.answer("a")
        vm.quit()
        advanceUntilIdle()
        assertEquals(0, vm.state.value.index)
        assertNull(vm.state.value.finished)
        assertTrue(world.attempts.isEmpty())
        assertTrue(world.entries.isEmpty())
        assertFalse("l1" in world.results)
    }
}
