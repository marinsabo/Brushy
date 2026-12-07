package hr.brushy.app.data

import hr.brushy.app.data.content.ChapterStory
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.content.LevelStory
import hr.brushy.app.data.content.QuizChapter
import hr.brushy.app.data.content.QuizContent
import hr.brushy.app.data.content.QuizLevel
import hr.brushy.app.data.content.QuizQuestion
import hr.brushy.app.data.content.StoryBubble
import hr.brushy.app.data.content.StoryCast
import hr.brushy.app.data.content.StoryCharacter
import hr.brushy.app.data.content.StoryInteraction
import hr.brushy.app.data.content.StoryOption
import hr.brushy.app.data.content.StoryPanel
import hr.brushy.app.data.content.StoryPlacement
import hr.brushy.app.data.content.StoryRules
import hr.brushy.app.data.content.StoryTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The quiz stories in `assets/content/stories/` (PRODUCT_SPEC §7.1). When a writer's file breaks a
 * rule, the failure lists every problem with chapter, level and panel, as in docs/stories/AUTHORING_GUIDE.md.
 */
class StoryContentTest {
    private fun loader(root: String) = ContentLoader({ File("$root/$it").takeIf(File::exists)?.inputStream() })
    private val main = loader(MAIN)

    private fun storiesIn(root: String): List<ChapterStory> {
        val l = loader(root)
        return File("$root/stories").listFiles().orEmpty().filter { File(it, "story.json").exists() }.map { dir ->
            assertNotNull("${dir.name}/story.json does not parse, or its \"chapter\" is not \"${dir.name}\"", l.story(dir.name))
            l.story(dir.name)!!
        }
    }

    private fun exists(root: String): (String) -> Boolean = { File("$MAIN/$it").exists() || File("$root/$it").exists() }

    @Test fun castHasBrushyAndValidColours() {
        val report = StoryRules.check(main.quiz, main.cast, emptyList()) { true }
        assertEquals(emptyList<String>(), report.problems)
        assertEquals(listOf("brushy", "vila", "flosi", "dr_zubic", "kario"), main.cast.characters.map { it.id })
    }

    @Test fun shippedStoriesFollowTheRules() {
        val report = StoryRules.check(main.quiz, main.cast, storiesIn(MAIN), exists(MAIN))
        assertEquals("Story problems:\n" + report.problems.joinToString("\n"), emptyList<String>(), report.problems)
    }

    /** The release gate: every background, cut-out and recording a shipped story uses is in the app. */
    @Test fun everyShippedPictureAndRecordingExists() {
        val report = StoryRules.check(main.quiz, main.cast, storiesIn(MAIN), exists(MAIN))
        assertEquals("Missing story files:\n" + report.missingFiles.joinToString("\n"), emptyList<String>(), report.missingFiles)
    }

    /** The debug-only demo chapter plays with stand-ins, so only its rules are checked, not its art. */
    @Test fun demoStoryFollowsTheRules() {
        val stories = storiesIn(DEBUG)
        assertTrue(stories.isNotEmpty())
        val report = StoryRules.check(main.quiz, main.cast, stories, exists(DEBUG))
        assertEquals("Story problems:\n" + report.problems.joinToString("\n"), emptyList<String>(), report.problems)
    }

    @Test fun aChapterWithoutStoryFileHasNoStory() {
        assertNull(main.levelStory("no_such_chapter", "x"))
        assertNotNull(loader(DEBUG).levelStory("ch1", "ch1_l1"))
    }

    // --- the rules themselves, on small hand-made content ---

    private val quiz = QuizContent(
        listOf(QuizChapter("ch1", "Poglavlje", levels = listOf(QuizLevel("ch1_l1", "Razina", List(5) { QuizQuestion("q$it", "?", correct = "a") })))),
    )
    private val cast = StoryCast(listOf(StoryCharacter("brushy", "Brushy", poses = mapOf("stand" to "res:mascot_standing", "happy" to "brushy/happy.webp"))))

    private fun check(vararg panels: StoryPanel, beforeKey: String = "1") =
        StoryRules.check(quiz, cast, listOf(ChapterStory("ch1", levels = listOf(LevelStory("ch1_l1", beforeQuestion = mapOf(beforeKey to panels.toList()))))), exists = { false })

    private fun brushySays(text: String) = StoryPanel(characters = listOf(StoryPlacement("brushy", "stand")), bubbles = listOf(StoryBubble("brushy", text)))

    @Test fun aGoodPanelPasses() {
        val report = check(brushySays("Bok! Ja sam Brushy!"))
        assertEquals(emptyList<String>(), report.problems)
        assertEquals(emptyList<String>(), report.missingFiles)
    }

    @Test fun reportsUnknownCharactersPosesAndLongBubbles() {
        val report = check(
            StoryPanel(characters = listOf(StoryPlacement("vila", "stand"), StoryPlacement("brushy", "dance"))),
            brushySays("Ovo je jedan jako dugačak oblačić s previše riječi za čitanje"),
        )
        assertEquals(3, report.problems.size)
        assertTrue(report.problems[0], report.problems[0].contains("\"vila\" is not in cast.json"))
        assertTrue(report.problems[1], report.problems[1].contains("no pose \"dance\""))
        assertTrue(report.problems[2], report.problems[2].contains("at most ${StoryRules.MAX_BUBBLE_WORDS}"))
    }

    @Test fun reportsQuestionNumbersOutsideTheLevel() {
        assertTrue(check(brushySays("Bok!"), beforeKey = "6").problems.single().contains("must be a question number 1–5"))
    }

    @Test fun choiceNeedsTwoOptionsAndAReplyForTheWrongOne() {
        val panel = brushySays("Što sad?").copy(
            interaction = StoryInteraction(StoryInteraction.TYPE_CHOICE, options = listOf(StoryOption("Bombon", right = false))),
        )
        val problems = check(panel).problems
        assertEquals(3, problems.size)
        assertTrue(problems.any { "exactly 2 options" in it })
        assertTrue(problems.any { "at least one option must be right" in it })
        assertTrue(problems.any { "needs a reply" in it })
    }

    @Test fun findTargetsStayInsideThePanelAndListMissingArt() {
        val panel = StoryPanel(
            background = "soba.webp",
            characters = listOf(StoryPlacement("brushy", "happy")),
            interaction = StoryInteraction(StoryInteraction.TYPE_FIND, targets = listOf(StoryTarget(1.2f, 0.5f, image = "kario.webp"))),
        )
        val report = check(panel)
        assertTrue(report.problems.single().contains("outside the panel"))
        assertEquals(
            listOf("stories/ch1/soba.webp", "stories/cast/brushy/happy.webp (brushy happy)", "stories/ch1/kario.webp"),
            report.missingFiles,
        )
    }

    @Test fun countsWordsNotPunctuation() {
        assertEquals(4, StoryRules.words("Hi-hi! Volim šećer — jako!"))
    }

    private companion object {
        const val MAIN = "src/main/assets/content"
        const val DEBUG = "src/debug/assets/content"
    }
}
