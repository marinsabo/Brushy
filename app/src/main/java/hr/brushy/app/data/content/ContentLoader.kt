package hr.brushy.app.data.content

import kotlinx.serialization.json.Json
import java.io.InputStream

/**
 * Loads the bundled JSON in `assets/content/` once, lazily. Unknown keys are ignored and a missing
 * or malformed file yields empty content (logged via [onError]) instead of a crash.
 *
 * @param open opens `content/<name>`; returns null if the file does not exist.
 */
class ContentLoader(
    private val open: (String) -> InputStream?,
    private val onError: (String, Throwable) -> Unit = { _, _ -> },
) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    val quiz: QuizContent by lazy { load("quiz.json", QuizContent()) }
    val foods: FoodsContent by lazy { load("foods.json", FoodsContent()) }
    val facts: FactsContent by lazy { load("facts.json", FactsContent()) }

    private inline fun <reified T> load(name: String, empty: T): T = try {
        open(name)?.bufferedReader(Charsets.UTF_8)?.use { json.decodeFromString<T>(it.readText()) } ?: empty
    } catch (e: Exception) {
        onError(name, e)
        empty
    }
}
