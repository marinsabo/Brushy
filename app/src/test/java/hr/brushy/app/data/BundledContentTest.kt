package hr.brushy.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetCatalog
import hr.brushy.app.data.content.ContentLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BundledContentTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val assets = AssetCatalog(context.resources, context.packageName)
    private val content = ContentLoader(
        open = { context.assets.open("content/$it") },
        onError = { name, error -> throw AssertionError("Could not load $name", error) },
    )

    @Test fun quizLevelsContainFiveValidPictureQuestions() {
        val chapters = content.quiz.chapters
        assertTrue(chapters.isNotEmpty())
        assertUnique(chapters.map { it.id })
        val levels = chapters.flatMap { chapter ->
            assertIcon(chapter.icon)
            assertTrue(chapter.id, chapter.levels.isNotEmpty())
            chapter.levels
        }
        assertUnique(levels.map { it.id })
        assertUnique(levels.flatMap { it.questions }.map { it.id })
        levels.forEach { level ->
            assertEquals(level.id, 5, level.questions.size)
            level.questions.forEach { question ->
                assertEquals(question.id, 4, question.answers.size)
                assertUnique(question.answers.map { it.id })
                assertEquals(question.id, 1, question.answers.count { it.id == question.correct })
                assertTrue(question.id, question.hint.isNotBlank())
                assertTrue(question.id, question.explanation.isNotBlank())
                question.answers.forEach { assertIcon(it.icon) }
            }
        }
    }

    @Test fun firstQuizOpensWithTwoShortQuestions() {
        val questions = content.quiz.chapters.first().levels.first().questions
        assertEquals(listOf("ch1_l1_q4", "ch1_l1_q5"), questions.take(2).map { it.id })
        assertEquals("Što Brushy koristi za pranje zuba?", questions.single { it.id == "ch1_l1_q1" }.text)
    }

    @Test fun quizExplanationsThatContrastAnswersUseTheChosenLabel() {
        val contrast = Regex("""\ba ne\b""")
        val questions = content.quiz.chapters.flatMap { it.levels }.flatMap { it.questions }
        questions.filter { contrast.containsMatchIn(it.explanation) }.forEach { question ->
            assertTrue(question.id, "{chosen}" in question.explanation)
        }

        val first = questions.single { it.id == "ch1_l1_q1" }
        val sweet = first.answers.single { it.label == "Slatkiš" }
        assertEquals("Za pranje zuba trebamo četkicu, a ne slatkiš!", first.explanationFor(sweet))
    }

    @Test fun labContentHasEnoughDistinctFoodsAndFacts() {
        assertTrue(content.foods.foods.size >= 80)
        assertUnique(content.foods.foods.map { it.id })
        content.foods.foods.forEach { food ->
            assertTrue(food.id, food.score in 0..10)
            assertTrue(food.id, food.name.isNotBlank() && food.comment.isNotBlank())
            assertTrue(food.id, food.properties.isNotEmpty())
            assertIcon(food.icon)
        }
        assertTrue(content.facts.facts.size >= 30)
        assertUnique(content.facts.facts.map { it.text })
    }

    private fun assertUnique(values: List<String>) {
        assertTrue(values.none { it.isBlank() })
        assertEquals(values.size, values.toSet().size)
    }

    private fun assertIcon(key: String) {
        assertNotEquals("Unmapped content icon '$key'", R.drawable.fallback_unknown, assets.icon(key))
    }
}
