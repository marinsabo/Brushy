package hr.brushy.app.data.repo

import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.content.Fact
import hr.brushy.app.data.content.Food
import java.text.Normalizer
import kotlin.random.Random

sealed interface FoodSearchResult {
    data class Found(val food: Food) : FoodSearchResult
    /** Several candidates → show pills to choose from. */
    data class Choices(val foods: List<Food>) : FoodSearchResult
    data object NotFound : FoodSearchResult
}

/**
 * Laboratorij content. Viewing a food must also publish `ActivityEvent.FoodViewed` (see
 * `foodViewed(...)` in the events package) so the "Istraživač" weekly task counts it.
 */
class FoodRepository(private val content: ContentLoader, private val random: Random = Random.Default) {
    val foods: List<Food> get() = content.foods.foods
    val facts: List<Fact> get() = content.facts.facts

    fun food(id: String): Food? = foods.firstOrNull { it.id == id }

    /** A random fact different from [current] when possible (PRODUCT_SPEC §8). */
    fun randomFact(current: Fact? = null): Fact? =
        (facts.filter { it != current }.ifEmpty { facts }).randomOrNull(random)

    /**
     * Case- and diacritic-insensitive search over names and aliases: an exact name/alias match wins;
     * otherwise substring matches (one → found, several → choices).
     */
    fun search(query: String): FoodSearchResult {
        val q = normalize(query)
        if (q.isEmpty()) return FoodSearchResult.NotFound
        fun Food.keys() = (aliases + name).map(::normalize)
        foods.firstOrNull { f -> f.keys().any { it == q } }?.let { return FoodSearchResult.Found(it) }
        val matches = foods.filter { f -> f.keys().any { it.contains(q) } }
        return when (matches.size) {
            0 -> FoodSearchResult.NotFound
            1 -> FoodSearchResult.Found(matches.single())
            else -> FoodSearchResult.Choices(matches)
        }
    }

    companion object {
        private val MARKS = Regex("\\p{Mn}+")

        /** "Čokolada " → "cokolada"; đ → d (not decomposed by NFD). */
        fun normalize(s: String): String =
            Normalizer.normalize(s.trim().lowercase(), Normalizer.Form.NFD).replace(MARKS, "").replace('đ', 'd')
    }
}
