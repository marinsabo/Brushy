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
 * Foods shown while the child types: [foods] match what was typed, best first; when nothing does,
 * [close] is true and [foods] are the nearest spellings ("jabka" → Jabuka).
 */
data class FoodSuggestions(val foods: List<Food>, val close: Boolean = false)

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

    /**
     * Live results for [query]: exact name or alias first, then names starting with it, then names
     * with a word starting with it, then any other match. With no match, the foods whose name, alias or
     * one of their words is within a typo or two of it (kids misspell), nearest first.
     */
    fun suggest(query: String, limit: Int = 12): FoodSuggestions {
        val q = normalize(query)
        if (q.isEmpty()) return FoodSuggestions(emptyList())
        fun Food.keys() = (listOf(name) + aliases).map(::normalize)
        fun Food.rank(): Int? {
            val keys = keys()
            val name = keys.first()
            return when {
                keys.any { it == q } -> 0
                name.startsWith(q) -> 1
                name.split(' ').any { it.startsWith(q) } -> 2
                keys.any { key -> key.split(' ').any { it.startsWith(q) } } -> 3
                keys.any { it.contains(q) } -> 4
                else -> null
            }
        }
        // Within a rank the shortest name first: "cokol" shows Čokolada before Čokoladni namaz.
        val matches = foods.mapNotNull { f -> f.rank()?.let { f to it } }
            .sortedWith(compareBy({ it.second }, { it.first.name.length })).map { it.first }
        if (matches.isNotEmpty()) return FoodSuggestions(matches.take(limit))
        // A few letters typed are too few to guess from.
        if (q.length < 3) return FoodSuggestions(emptyList(), close = true)
        val allowed = if (q.length <= 5) 1 else 2
        val near = foods.mapNotNull { f ->
            // Score each word of the name and of the aliases: a whole word that close beats a word that
            // only starts like it, and the name beats an alias ("cokolda": Čokolada before Kakao).
            val best = f.keys().withIndex().flatMap { (i, key) ->
                (key.split(' ') + key).filter { it.length >= 3 }.map { word ->
                    val whole = editDistance(q, word)
                    val start = editDistance(q, word.take(q.length))
                    Triple(minOf(whole, start), minOf(whole * 2, start * 2 + 1), if (i == 0) 0 else 1)
                }
            }.minWithOrNull(compareBy({ it.second }, { it.third })) ?: return@mapNotNull null
            (f to best).takeIf { best.first <= allowed }
        }.sortedWith(compareBy({ it.second.second }, { it.second.third })).map { it.first }
        return FoodSuggestions(near.take(6), close = true)
    }

    companion object {
        /** Optimal string alignment distance: insertions, deletions, substitutions and swapped neighbours. */
        fun editDistance(a: String, b: String): Int {
            val d = Array(a.length + 1) { i -> IntArray(b.length + 1) { j -> if (i == 0) j else if (j == 0) i else 0 } }
            for (i in 1..a.length) for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                d[i][j] = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + cost)
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) d[i][j] = minOf(d[i][j], d[i - 2][j - 2] + 1)
            }
            return d[a.length][b.length]
        }

        private val MARKS = Regex("\\p{Mn}+")

        /** "Čokolada " → "cokolada"; đ → d (not decomposed by NFD). */
        fun normalize(s: String): String =
            Normalizer.normalize(s.trim().lowercase(), Normalizer.Form.NFD).replace(MARKS, "").replace('đ', 'd')
    }
}
