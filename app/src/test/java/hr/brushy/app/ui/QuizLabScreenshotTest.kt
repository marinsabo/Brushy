package hr.brushy.app.ui

import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.components.BottomNavBar
import hr.brushy.app.core.ui.components.BottomTab
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.repo.FoodRepository
import hr.brushy.app.domain.quiz.ChapterNode
import hr.brushy.app.domain.quiz.LevelNode
import hr.brushy.app.domain.quiz.LevelResult
import hr.brushy.app.domain.quiz.QuizTree
import hr.brushy.app.feature.lab.LabResultContent
import hr.brushy.app.feature.lab.LabSearchContent
import hr.brushy.app.feature.lab.LabUiState
import hr.brushy.app.feature.quiz.AnswerPhase
import hr.brushy.app.feature.quiz.QuizEndContent
import hr.brushy.app.feature.quiz.QuizMapContent
import hr.brushy.app.feature.quiz.QuizSessionContent
import hr.brushy.app.feature.quiz.QuizSessionUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant

/**
 * Quiz and Laboratorij screens next to their design images (DESIGN_SPEC §3.10–3.17). Record with
 * `./gradlew :app:recordRoborazziDebug --tests '*QuizLabScreenshotTest*'`.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h844dp-xhdpi")
class QuizLabScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val content = ApplicationProvider.getApplicationContext<android.content.Context>().let { ctx ->
        ContentLoader({ ctx.assets.open("content/$it") })
    }
    private val foods = FoodRepository(content)
    private val level1 = content.quiz.chapters.first().levels.first()

    /** Chapter 1 with levels 1–2 done (as in Quiz.webp), the rest open. */
    private val tree: QuizTree = QuizTree(
        content.quiz.chapters.map { c ->
            ChapterNode(c.id, c.title, c.icon, c.young, c.levels.map { l ->
                val done = l.id == "ch1_l1" || l.id == "ch1_l2"
                LevelNode.of(l.id, l.title, l.questions.map { it.id }, if (done) LevelResult(l.id, 5, true, Instant.EPOCH) else null)
            })
        },
    )

    private fun shot(settle: Boolean = false, body: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { body() } }
        if (settle) compose.mainClock.advanceTimeBy(600)
        compose.onRoot().captureRoboImage()
    }

    @Composable
    private fun WithNav(tab: BottomTab, body: @Composable () -> Unit) {
        Box(Modifier.fillMaxSize()) {
            body()
            BottomNavBar(tab, {}, Modifier.align(Alignment.BottomCenter))
        }
    }

    @Composable
    private fun Map(preview: String? = null, picker: Boolean = false) = WithNav(BottomTab.Quiz) {
        QuizMapContent(tree, tree.chapters.first(), preview, picker, { DashboardHeader(3, 350) }, {}, {}, {}, {}, {}, {})
    }

    @Test fun quizMap() = shot { Map() }

    @Test fun quizMapPreview() = shot { Map(preview = "ch1_l3") }

    @Test fun quizMapChapterPicker() = shot { Map(picker = true) }

    private fun session(phase: AnswerPhase, chosen: String?, paused: Boolean = false) = shot(settle = phase == AnswerPhase.CORRECT) {
        QuizSessionContent(
            QuizSessionUiState(level1.questions, 0, phase, chosen, if (phase == AnswerPhase.CORRECT) 1 else 0, phase == AnswerPhase.CORRECT, paused),
            streak = 3, balance = 350, onAnswer = {}, onNext = {}, onPause = {}, onResume = {}, onQuit = {},
        )
    }

    @Test fun quizQuestion() = session(AnswerPhase.ANSWERING, null)

    @Test fun quizCorrect() = session(AnswerPhase.CORRECT, level1.questions.first().correct)

    @Test fun quizIncorrect() = session(AnswerPhase.WRONG, "d")

    @Test fun quizPaused() = session(AnswerPhase.ANSWERING, null, paused = true)

    @Test fun quizEnd() = shot { QuizEndContent(5, 5, 35, streak = 3, balance = 360, onContinue = {}, animate = false) }

    @Test fun quizEndTryAgain() = shot { QuizEndContent(2, 5, 0, streak = 3, balance = 360, onContinue = {}, animate = false) }

    private fun lab(state: LabUiState, focused: Boolean = false) = shot {
        WithNav(BottomTab.Lab) { LabSearchContent(state, { DashboardHeader(3, 360) }, {}, {}, {}, {}, {}, initiallyFocused = focused) }
    }

    private fun typed(query: String) = LabUiState(query = query, results = foods.suggest(query))

    @Test fun labSearch() = lab(LabUiState(fact = foods.facts.first { it.text.startsWith("Sir ") }))

    /** Tapped into the field: recent foods and words to try, above the categories. */
    @Test fun labSearchFocused() = lab(
        LabUiState(
            fact = foods.facts.first(),
            recent = listOf("chips", "apple", "juice").mapNotNull(foods::food),
            examples = listOf("apple", "juice", "chips").mapNotNull(foods::food),
        ),
        focused = true,
    )

    @Test fun labChoices() = lab(typed("cokol"))

    @Test fun labMisspelt() = lab(typed("jabka"))

    @Test fun labNotFound() = lab(typed("xqzw"))

    /** Brushy's empty-state line on the owner's phone at large text. */
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    @Test fun labNotFoundLargeText() = shot {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.35f)) {
            WithNav(BottomTab.Lab) { LabSearchContent(typed("xqzw"), { DashboardHeader(3, 360) }, {}, {}, {}, {}, {}) }
        }
    }

    @Test fun labResultApple() = shot { WithNav(BottomTab.Lab) { LabResultContent(foods.food("apple")!!, { DashboardHeader(3, 360) }, {}, animate = false) } }

    @Test fun labResultChocolate() = shot { WithNav(BottomTab.Lab) { LabResultContent(foods.food("chocolate")!!, { DashboardHeader(3, 360) }, {}, animate = false) } }

    /** The lab scan: doctor Brushy's magnifier over the food before the score lands. */
    @Test fun labResultScanning() = shot { WithNav(BottomTab.Lab) { LabResultContent(foods.food("chocolate")!!, { DashboardHeader(3, 360) }, {}, animate = true) } }
}
