package hr.brushy.app.data.content

import hr.brushy.app.BrushyLocale
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Mirrors ARCHITECTURE §4 exactly; optional fields default so partial content still loads.

@Serializable
data class QuizContent(val chapters: List<QuizChapter> = emptyList())

@Serializable
data class QuizChapter(
    val id: String,
    val title: String,
    val icon: String = "",
    /** Optional: chapters for children aged ≤ 8 come first (PRODUCT_SPEC §2.3). */
    val young: Boolean = false,
    val levels: List<QuizLevel> = emptyList(),
)

@Serializable
data class QuizLevel(val id: String, val title: String, val questions: List<QuizQuestion> = emptyList())

@Serializable
data class QuizQuestion(
    val id: String,
    val text: String,
    val hint: String = "",
    val answers: List<QuizAnswer> = emptyList(),
    val correct: String,
    /** May contain `{chosen}` → use [explanationFor]. */
    val explanation: String = "",
    val source: String = "",
) {
    /** Replaces `{chosen}` with the chosen label (already accusative), first letter lower-cased for mid-sentence use. */
    fun explanationFor(chosen: QuizAnswer): String =
        explanation.replace("{chosen}", chosen.label.replaceFirstChar { it.lowercase(BrushyLocale) })
}

@Serializable
data class QuizAnswer(val id: String, val label: String, val icon: String = "")

@Serializable
data class FoodsContent(val foods: List<Food> = emptyList())

@Serializable
enum class FoodCategory {
    @SerialName("fruit") FRUIT,
    @SerialName("vegetables") VEGETABLES,
    @SerialName("sweets") SWEETS,
    @SerialName("drinks") DRINKS,
    @SerialName("dairy") DAIRY,
    @SerialName("snacks") SNACKS,
    @SerialName("meals") MEALS,
}

@Serializable
data class Food(
    val id: String,
    val name: String,
    val aliases: List<String> = emptyList(),
    val score: Int,
    val icon: String = "",
    val properties: List<FoodProperty> = emptyList(),
    val comment: String = "",
    val source: String = "",
    val category: FoodCategory = FoodCategory.SNACKS,
) {
    /** Score colour rule (PRODUCT_SPEC §8): ≥ 5 good (green, thumbs-up), ≤ 4 bad (red). */
    val isGood: Boolean get() = score >= 5
}

@Serializable
data class FoodProperty(val text: String, val good: Boolean)

@Serializable
data class FactsContent(val facts: List<Fact> = emptyList())

@Serializable
data class Fact(val text: String, val source: String = "")
