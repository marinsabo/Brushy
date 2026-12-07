package hr.brushy.app.feature

import hr.brushy.app.data.content.QuizAnswer
import hr.brushy.app.data.content.QuizLevel
import hr.brushy.app.data.content.QuizQuestion
import hr.brushy.app.data.content.LevelStory
import hr.brushy.app.data.content.StoryBubble
import hr.brushy.app.data.content.StoryInteraction
import hr.brushy.app.data.content.StoryOption
import hr.brushy.app.data.content.StoryPanel
import hr.brushy.app.data.content.StoryTarget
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

    // --- quiz stories (PRODUCT_SPEC §7.1) ---

    private fun says(text: String) = StoryPanel(bubbles = listOf(StoryBubble("brushy", text)))

    private val choice = StoryPanel(
        interaction = StoryInteraction(
            StoryInteraction.TYPE_CHOICE,
            options = listOf(StoryOption("Bombon", right = false, reply = "Ne!"), StoryOption("Četkica", reply = "Da!")),
        ),
    )
    private val find = StoryPanel(interaction = StoryInteraction(StoryInteraction.TYPE_FIND, targets = listOf(StoryTarget(0.5f, 0.5f), StoryTarget(0.2f, 0.2f))))
    private val story = LevelStory(
        "l1",
        intro = listOf(says("Bok!"), choice),
        beforeQuestion = mapOf("3" to listOf(find)),
        ending = listOf(says("Kraj!")),
    )

    private fun storyVm() = QuizSessionViewModel("l1", level, world, world.quiz, story = story)

    /** Closes every panel on screen (picking right, finding everything) until a question or the end shows. */
    private fun TestScope.closePanels(vm: QuizSessionViewModel): List<String> {
        val seen = mutableListOf<String>()
        while (true) {
            runCurrent()
            val panel = vm.state.value.panel ?: return seen
            seen += panel.bubbles.firstOrNull()?.text ?: panel.interaction!!.type
            when (panel.interaction?.type) {
                StoryInteraction.TYPE_CHOICE -> vm.pick(panel.interaction!!.options.indexOfFirst { it.right })
                StoryInteraction.TYPE_FIND -> panel.interaction!!.targets.indices.forEach(vm::find)
            }
            vm.nextPanel()
        }
    }

    @Test fun storyPlaysIntroBeatsAndEndingAroundTheQuestionsWithoutChangingTheScore() = runTest(dispatcher) {
        val vm = storyVm()
        runCurrent()
        assertEquals("Bok!", vm.state.value.panel?.bubbles?.single()?.text)
        vm.answer("a") // no answering while a panel is on screen
        assertEquals(AnswerPhase.ANSWERING, vm.state.value.phase)
        assertEquals(listOf("Bok!", "choice"), closePanels(vm))

        val beats = mutableListOf<List<String>>()
        repeat(5) { i ->
            vm.answer("a")
            advanceTimeBy(QuizSessionViewModel.AUTO_ADVANCE_MS + 1)
            runCurrent()
            beats += closePanels(vm)
            if (i < 4) assertNull(vm.state.value.finished)
        }
        assertEquals(listOf(emptyList(), listOf("find"), emptyList(), emptyList(), listOf("Kraj!")), beats)
        advanceUntilIdle()
        assertEquals(QuizFinished(5, 5, 35), vm.state.value.finished)
    }

    @Test fun theLevelFinishesOnlyAfterTheEnding() = runTest(dispatcher) {
        val vm = QuizSessionViewModel("l1", level, world, world.quiz, story = LevelStory("l1", ending = listOf(says("Kraj!"))))
        runCurrent()
        repeat(5) { vm.answer("b"); vm.continueAfterWrong(); runCurrent() }
        advanceUntilIdle()
        assertEquals("Kraj!", vm.state.value.panel?.bubbles?.single()?.text)
        assertNull(vm.state.value.finished)
        vm.nextPanel()
        advanceUntilIdle()
        assertEquals(QuizFinished(0, 5, 0), vm.state.value.finished)
    }

    @Test fun aWrongPickFadesAndShowsItsReplyThenTheRightOneLetsTheStoryGoOn() = runTest(dispatcher) {
        val vm = storyVm()
        runCurrent()
        vm.nextPanel()
        assertEquals(choice, vm.state.value.panel)
        vm.nextPanel() // nothing picked yet
        assertEquals(choice, vm.state.value.panel)
        vm.pick(0)
        assertEquals(setOf(0), vm.state.value.moment.wrongPicks)
        assertEquals(0, vm.state.value.moment.lastPick)
        vm.nextPanel() // a wrong pick doesn't settle it
        assertEquals(choice, vm.state.value.panel)
        vm.pick(1)
        assertEquals(1, vm.state.value.moment.picked)
        vm.pick(0) // nothing changes after the right pick
        assertEquals(1, vm.state.value.moment.lastPick)
        vm.nextPanel()
        assertNull(vm.state.value.panel)
        assertEquals(0, vm.state.value.index)
    }

    @Test fun findNeedsEveryTargetAndCountsMisses() = runTest(dispatcher) {
        val vm = QuizSessionViewModel("l1", level, world, world.quiz, story = LevelStory("l1", intro = listOf(find)))
        runCurrent()
        vm.miss()
        vm.miss()
        assertEquals(QuizSessionViewModel.FIND_HELP_AFTER_MISSES, vm.state.value.moment.misses)
        vm.find(0)
        vm.find(0)
        vm.nextPanel()
        assertEquals(find, vm.state.value.panel)
        vm.find(1)
        vm.nextPanel()
        assertNull(vm.state.value.panel)
    }

    @Test fun onlyAReplayCanSkipTheStory() = runTest(dispatcher) {
        val first = storyVm()
        runCurrent()
        assertFalse(first.state.value.canSkipStory)
        first.skipStory()
        assertEquals("Bok!", first.state.value.panel?.bubbles?.single()?.text)

        world.results["l1"] = LevelResult("l1", 3, false, Instant.EPOCH)
        val replay = storyVm()
        runCurrent()
        assertTrue(replay.state.value.canSkipStory)
        replay.skipStory()
        assertNull(replay.state.value.panel)
        val done = play(replay, List(5) { true }) // no later beat or ending comes back
        assertEquals(QuizFinished(5, 5, 20), done)
    }

    @Test fun aLevelWithoutStoryHasNoPanels() = runTest(dispatcher) {
        val vm = vm()
        runCurrent()
        assertNull(vm.state.value.panel)
        assertFalse(vm.state.value.canSkipStory)
    }
}
