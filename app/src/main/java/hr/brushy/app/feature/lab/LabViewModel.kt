package hr.brushy.app.feature.lab

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.brushy.app.core.time.Clock
import hr.brushy.app.data.content.Fact
import hr.brushy.app.data.content.Food
import hr.brushy.app.data.content.FoodCategory
import hr.brushy.app.data.repo.FoodRepository
import hr.brushy.app.data.repo.FoodSearchResult
import hr.brushy.app.data.repo.FoodSuggestions
import hr.brushy.app.domain.events.ActivityEventBus
import hr.brushy.app.domain.events.foodViewed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LabUiState(
    val query: String = "",
    val category: FoodCategory? = null,
    val categoryFoods: List<Food> = emptyList(),
    val fact: Fact? = null,
    /** Live results for [query]; null while nothing is typed. */
    val results: FoodSuggestions? = null,
    /** Foods looked up lately, offered before typing. */
    val recent: List<Food> = emptyList(),
    /** "Probaj upisati:" words offered before typing. */
    val examples: List<Food> = emptyList(),
)

/**
 * Laboratorij (PRODUCT_SPEC §8): results appear while typing, nearest spellings when nothing
 * matches. Every food shown publishes `FoodViewed` (Istraživač weekly task). A new fact is picked
 * on entry (a new ViewModel per visit) and on tap.
 */
class LabViewModel(
    private val foods: FoodRepository,
    private val bus: ActivityEventBus,
    private val clock: Clock,
    private val saved: SavedStateHandle,
    recentFoods: Flow<List<String>> = emptyFlow(),
) : ViewModel() {
    private val query = saved.get<String>("query").orEmpty()
    private val category = saved.get<String>("category")?.let(FoodCategory::valueOf)
    private val _state = MutableStateFlow(
        LabUiState(
            query = query,
            category = category,
            categoryFoods = category?.let(::categoryFoods).orEmpty(),
            fact = saved.get<Int>("factIndex")?.let(foods.facts::getOrNull) ?: pickFact(),
            results = foods.suggest(query).takeIf { query.isNotBlank() },
            examples = EXAMPLE_FOODS.mapNotNull(foods::food),
        ),
    )
    val state: StateFlow<LabUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            recentFoods.collect { ids -> _state.update { it.copy(recent = ids.mapNotNull(foods::food)) } }
        }
    }

    var scrollOffset: Int
        get() = saved["scrollOffset"] ?: 0
        set(value) { saved["scrollOffset"] = value }

    fun onQueryChange(query: String) {
        saved["query"] = query
        _state.update { it.copy(query = query, results = foods.suggest(query).takeIf { query.isNotBlank() }) }
    }

    /** The keyboard's search key: the food to open when the text names exactly one. */
    fun submit(): Food? = (foods.search(_state.value.query) as? FoodSearchResult.Found)?.food

    fun browse(category: FoodCategory) {
        saved["category"] = category.name
        scrollOffset = 0
        _state.update { it.copy(category = category, categoryFoods = categoryFoods(category)) }
    }

    fun closeCategory() {
        saved["category"] = null
        scrollOffset = 0
        _state.update { it.copy(category = null, categoryFoods = emptyList()) }
    }

    fun recordView(food: Food) {
        viewModelScope.launch { bus.publish(foodViewed(food.id, clock.now(), clock.zone())) }
    }

    fun nextFact() {
        val fact = pickFact(_state.value.fact)
        _state.update { it.copy(fact = fact) }
    }

    private fun pickFact(current: Fact? = null): Fact? {
        val fact = foods.randomFact(current)
        saved["factIndex"] = fact?.let { foods.facts.indexOf(it) }
        return fact
    }

    private companion object {
        /** A fruit, a drink and a snack. */
        val EXAMPLE_FOODS = listOf("apple", "juice", "chips")
    }

    private fun categoryFoods(category: FoodCategory) = foods.foods.filter { it.category == category }
}
