package hr.brushy.app.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.content.StoryInteraction
import hr.brushy.app.data.content.StoryPanel
import hr.brushy.app.feature.quiz.QuizSessionContent
import hr.brushy.app.feature.quiz.QuizSessionUiState
import hr.brushy.app.feature.quiz.QuizSessionViewModel
import hr.brushy.app.feature.quiz.StoryMoment
import hr.brushy.app.feature.quiz.loadStoryImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.FileNotFoundException

/**
 * Proof sheet of every quiz story panel (PRODUCT_SPEC §7.1), for the writer and the owner to check
 * layout, bubble placement and text length without playing through the quiz. Run
 * `./gradlew :app:testDebugUnitTest --tests '*StoryProofScreenshotTest*'`; pictures land in
 * `app/build/outputs/roborazzi/stories/<chapter>_<level>_<nn>_<beat>.png`. A choice panel is shot twice
 * (before and after a wrong pick), a find panel too (before and with the targets glowing).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h844dp-xhdpi")
class StoryProofScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val content = ContentLoader({
        try {
            context.assets.open("content/$it")
        } catch (_: FileNotFoundException) {
            null
        }
    })

    private data class Shot(val name: String, val folder: String, val panel: StoryPanel, val moment: StoryMoment = StoryMoment())

    @Test fun everyStoryPanel() {
        val shots = content.quiz.chapters.flatMap { chapter ->
            val story = content.story(chapter.id) ?: return@flatMap emptyList()
            val folder = "stories/${chapter.id}"
            story.levels.flatMap { level ->
                val beats = listOf("intro" to level.intro) +
                    level.beforeQuestion.toSortedMap(compareBy { it.toIntOrNull() ?: 99 }).map { (n, panels) -> "q$n" to panels } +
                    listOf("ending" to level.ending)
                var n = 0
                beats.flatMap { (beat, panels) ->
                    panels.flatMap { panel ->
                        val name = "${level.level}_${"%02d".format(++n)}_$beat"
                        val i = panel.interaction
                        listOfNotNull(
                            Shot(name, folder, panel),
                            when (i?.type) {
                                StoryInteraction.TYPE_CHOICE -> i.options.indexOfFirst { !it.right }.takeIf { it >= 0 }
                                    ?.let { Shot("${name}_wrong_pick", folder, panel, StoryMoment(wrongPicks = setOf(it), lastPick = it)) }
                                StoryInteraction.TYPE_FIND -> Shot("${name}_help", folder, panel, StoryMoment(misses = QuizSessionViewModel.FIND_HELP_AFTER_MISSES))
                                else -> null
                            },
                        )
                    }
                }
            }
        }
        if (shots.isEmpty()) return
        val question = content.quiz.chapters.first().levels.first().questions
        var shot by mutableStateOf(shots.first())
        compose.setContent {
            BrushyTheme {
                QuizSessionContent(
                    state = QuizSessionUiState(questions = question, panel = shot.panel, moment = shot.moment),
                    streak = 3, balance = 120,
                    onAnswer = {}, onNext = {}, onPause = {}, onResume = {}, onQuit = {},
                    storyFolder = shot.folder, cast = content.cast,
                    // Panels with a recording show the ear that plays it again.
                    onReplay = {},
                )
            }
        }
        shots.forEach { s ->
            // Pictures decode on a background thread in the app; here they are cached first so the shot has them.
            (listOf(s.panel.background) + s.panel.interaction?.targets.orEmpty().map { it.image }).filter { it.isNotBlank() && !it.startsWith("#") }
                .forEach { loadStoryImage(context, "${s.folder}/$it") }
            s.panel.characters.mapNotNull { content.cast.character(it.who)?.poses?.get(it.pose) }.filterNot { it.startsWith("res:") }
                .forEach { loadStoryImage(context, "stories/cast/$it") }
            compose.runOnUiThread { shot = s }
            compose.waitForIdle()
            compose.onRoot().captureRoboImage("build/outputs/roborazzi/stories/${s.name}.png")
        }
    }

    /** A panel with a recording gets the ear next to DALJE (no chapter has recordings yet). */
    @Test fun recordedPanelShowsListenButton() {
        val chapter = content.quiz.chapters.firstOrNull { content.story(it.id) != null } ?: return
        val panel = content.story(chapter.id)!!.levels.first().intro.first().copy(audio = "proof.ogg")
        val question = chapter.levels.first().questions
        compose.setContent {
            BrushyTheme {
                QuizSessionContent(
                    state = QuizSessionUiState(questions = question, panel = panel),
                    streak = 3, balance = 120,
                    onAnswer = {}, onNext = {}, onPause = {}, onResume = {}, onQuit = {},
                    storyFolder = "stories/${chapter.id}", cast = content.cast, onReplay = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/stories/listen_button.png")
    }
}
