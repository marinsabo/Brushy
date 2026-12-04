package hr.brushy.app.ui

import android.content.Context
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.R
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.content.QuizQuestion
import hr.brushy.app.feature.quiz.AnswerPhase
import hr.brushy.app.feature.quiz.QUIZ_BRUSHY_HINT_DELAY_MS
import hr.brushy.app.feature.quiz.QUIZ_BRUSHY_REACTION_MS
import hr.brushy.app.feature.quiz.QuizSessionContent
import hr.brushy.app.feature.quiz.QuizSessionUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h806dp-xhdpi")
class QuizQuestionLayoutTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val questions = ContentLoader({ context.assets.open("content/$it") })
        .quiz.chapters.flatMap { it.levels }.flatMap { it.questions }
    private val longestQuestion = questions.maxBy { it.text.length }.let { question ->
        val longestAnswers = questions.flatMap { it.answers }.sortedByDescending { it.label.length }.take(4)
        question.copy(answers = longestAnswers.mapIndexed { index, answer -> answer.copy(id = question.answers[index].id) })
    }

    @Test fun longestQuestionAndAnswersFitAtLargeFontScale() {
        showQuestion(mutableStateOf(longestQuestion), fontScale = 1.35f)
        assertFits(longestQuestion)
    }

    @Test fun bundledQuestionsFitAtLargeFontScale() {
        val question = mutableStateOf(questions.first())
        showQuestion(question, fontScale = 1.35f)
        val exceptions = mutableListOf<String>()
        questions.forEach {
            compose.runOnIdle { question.value = it }
            try {
                assertFits(it)
            } catch (error: AssertionError) {
                exceptions += "${it.id}: ${error.message}"
            }
        }
        assertTrue("Quiz layout exceptions:\n${exceptions.joinToString("\n")}", exceptions.isEmpty())
    }

    @Test fun ownerPhoneFitsAndHintDoesNotMoveAnswers() {
        val question = mutableStateOf(longestQuestion)
        showQuestion(question, fontScale = 1.15f)
        assertFits(longestQuestion)
        val answer = compose.onNode(hasText(longestQuestion.answers.first().label) and hasClickAction())
        val originalBounds = answer.getUnclippedBoundsInRoot()
        val hintButton = compose.onNode(hasText(context.getString(R.string.quiz_hint)) and hasClickAction())
        compose.onNodeWithText(longestQuestion.hint).assertDoesNotExist()
        val hintBounds = hintButton.getUnclippedBoundsInRoot()
        assertTrue(hintBounds.bottom - hintBounds.top >= 48.dp)
        hintButton.performClick()
        compose.onNodeWithText(longestQuestion.hint).assertIsDisplayed()
        assertEquals(originalBounds, answer.getUnclippedBoundsInRoot())
        compose.onNodeWithText(context.getString(R.string.quiz_hint_close)).performClick()
        compose.onNodeWithText(longestQuestion.hint).assertDoesNotExist()
        assertFits(longestQuestion)

        hintButton.performClick()
        compose.runOnIdle { question.value = questions.first() }
        compose.onNodeWithText(longestQuestion.hint).assertDoesNotExist()
        compose.onNodeWithText(questions.first().hint).assertDoesNotExist()
        assertFits(questions.first())
    }

    @Test fun idleHintIsPoliteAndLeavesTheLongestQuestionAndAnswersInPlace() {
        compose.mainClock.autoAdvance = false
        showQuestion(mutableStateOf(longestQuestion), fontScale = 1.35f)
        val answer = compose.onNode(hasText(longestQuestion.answers.first().label) and hasClickAction())
        val bounds = answer.getUnclippedBoundsInRoot()
        val nudge = compose.onNodeWithText(context.getString(R.string.quiz_brushy_hint))
        nudge.assertDoesNotExist()
        compose.mainClock.advanceTimeBy(QUIZ_BRUSHY_HINT_DELAY_MS + 100)
        nudge.assertIsDisplayed().assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        assertEquals(bounds, answer.getUnclippedBoundsInRoot())
        assertFits(longestQuestion)
        compose.mainClock.advanceTimeBy(QUIZ_BRUSHY_REACTION_MS)
        nudge.assertDoesNotExist()
    }

    @Test fun correctAnswerShowsABriefCheerAndMovesBrushy() {
        compose.mainClock.autoAdvance = false
        showSession { QuizSessionUiState(questions = listOf(longestQuestion), phase = AnswerPhase.CORRECT, correctCount = 1) }
        compose.onNodeWithText(context.getString(R.string.quiz_brushy_correct)).assertIsDisplayed()
        val mascot = compose.onNodeWithTag("quizBrushy", useUnmergedTree = true)
        val restingBounds = mascot.getUnclippedBoundsInRoot()
        compose.mainClock.advanceTimeBy(250)
        assertNotEquals(restingBounds, mascot.getUnclippedBoundsInRoot())
        compose.mainClock.advanceTimeBy(QUIZ_BRUSHY_REACTION_MS - 150)
        compose.onNodeWithText(context.getString(R.string.quiz_brushy_correct)).assertDoesNotExist()
    }

    @Test fun wrongAnswerShowsEncouragement() {
        compose.mainClock.autoAdvance = false
        showSession { QuizSessionUiState(questions = listOf(longestQuestion), phase = AnswerPhase.WRONG) }
        compose.onNodeWithText(context.getString(R.string.quiz_brushy_wrong)).assertIsDisplayed()
    }

    @Test fun thirdConsecutiveCorrectAnswerNamesTheStreak() {
        compose.mainClock.autoAdvance = false
        showSession {
            QuizSessionUiState(
                questions = listOf(longestQuestion),
                phase = AnswerPhase.CORRECT,
                correctCount = 3,
                consecutiveCorrect = 3,
            )
        }
        compose.onNodeWithText(compose.activity.resources.getQuantityString(R.plurals.quiz_brushy_streak, 3, 3))
            .assertIsDisplayed()
    }

    @Test fun reducedMotionKeepsBrushyStillAndShowsTheCheerBubble() {
        val scale = Settings.Global.ANIMATOR_DURATION_SCALE
        val resolver = context.contentResolver
        val previous = Settings.Global.getFloat(resolver, scale, 1f)
        try {
            Settings.Global.putFloat(resolver, scale, 0f)
            compose.mainClock.autoAdvance = false
            showSession { QuizSessionUiState(questions = listOf(longestQuestion), phase = AnswerPhase.CORRECT, correctCount = 1) }
            val mascot = compose.onNodeWithTag("quizBrushy", useUnmergedTree = true)
            val bounds = mascot.getUnclippedBoundsInRoot()
            compose.mainClock.advanceTimeBy(250)
            assertEquals(bounds, mascot.getUnclippedBoundsInRoot())
            compose.onNodeWithText(context.getString(R.string.quiz_brushy_correct)).assertIsDisplayed()
        } finally {
            Settings.Global.putFloat(resolver, scale, previous)
        }
    }

    private fun showQuestion(question: State<QuizQuestion>, fontScale: Float) =
        showSession(fontScale) { QuizSessionUiState(questions = listOf(question.value)) }

    private fun showSession(fontScale: Float = 1.35f, state: () -> QuizSessionUiState) {
        compose.activityRule.scenario.onActivity { it.enableEdgeToEdge() }
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                BrushyTheme {
                    // Reserve deterministic status and three-button navigation areas on the 806 dp display.
                    Box(Modifier.fillMaxSize().consumeWindowInsets(WindowInsets.systemBars).padding(top = 24.dp, bottom = 48.dp)) {
                        QuizSessionContent(
                            state(),
                            streak = 3, balance = 350,
                            onAnswer = {}, onNext = {}, onPause = {}, onResume = {}, onQuit = {},
                        )
                    }
                }
            }
        }
    }

    private fun assertFits(question: QuizQuestion) {
        val viewport = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
        val bounds = viewport.getUnclippedBoundsInRoot()
        assertEquals(360.dp, bounds.right - bounds.left)
        val scroll = viewport.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertEquals("Scroll range for ${question.id}", 0f, scroll.maxValue(), 0f)
        val labels = listOf(question.text) + question.answers.map { it.label }
        labels.forEach { label ->
            val text = compose.onNodeWithText(label, useUnmergedTree = true)
            text.assertIsDisplayed()
            val layouts = mutableListOf<TextLayoutResult>()
            text.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
            assertTrue("Text overflow for ${question.id}: $label", !layouts.single().hasVisualOverflow)
        }
        question.answers.forEach { answer ->
            val card = compose.onNode(hasText(answer.label) and hasClickAction())
            card.assertIsDisplayed()
            val cardBounds = card.getUnclippedBoundsInRoot()
            assertTrue("Touch target for ${question.id}: ${answer.label}", cardBounds.bottom - cardBounds.top >= 48.dp &&
                cardBounds.right - cardBounds.left >= 48.dp)
            assertTrue("Clipped card for ${question.id}: ${answer.label}", cardBounds.top >= bounds.top &&
                cardBounds.bottom <= bounds.bottom && cardBounds.left >= bounds.left && cardBounds.right <= bounds.right)
        }
    }
}
