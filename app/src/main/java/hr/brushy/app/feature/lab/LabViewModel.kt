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
import hr.brushy.app.domain.events.ActivityEventBus
import hr.brushy.app.domain.events.foodViewed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the search screen shows under the field after a search. */
sealed interface LabOutcome {
    data object None : LabOutcome
    data class Choices(val foods: List<Food>) : LabOutcome
    data object NotFound : LabOutcome
}

data class LabUiState(
    val query: String = "",
    val category: FoodCategory? = null,
    val categoryFoods: List<Food> = emptyList(),
    val fact: Fact? = null,
    val outcome: LabOutcome = LabOutcome.None,
)

/**
 * Laboratorij (PRODUCT_SPEC §8): search → result, several matches → choices, none → not found.
 * Every food shown publishes `FoodViewed` (Istraživač weekly task). A new fact is picked on
 * entry (a new ViewModel per visit) and on tap.
 */
class LabViewModel(
    private val foods: FoodRepository,
    private val bus: ActivityEventBus,
    private val clock: Clock,
    private val saved: SavedStateHandle,
) : ViewModel() {
    private val query = saved.get<String>("query").orEmpty()
    private val category = saved.get<String>("category")?.let(FoodCategory::valueOf)
    private val _state = MutableStateFlow(
        LabUiState(
            query = query,
            category = category,
            categoryFoods = category?.let(::categoryFoods).orEmpty(),
            fact = saved.get<Int>("factIndex")?.let(foods.facts::getOrNull) ?: pickFact(),
            outcome = if (saved.get<Boolean>("searched") == true) foods.search(query).toOutcome() else LabOutcome.None,
        ),
    )
    val state: StateFlow<LabUiState> = _state.asStateFlow()

    var scrollOffset: Int
        get() = saved["scrollOffset"] ?: 0
        set(value) { saved["scrollOffset"] = value }

    fun onQueryChange(query: String) {
        saved["query"] = query
        saved["searched"] = false
        _state.update { it.copy(query = query, outcome = LabOutcome.None) }
    }

    fun search(): Food? {
        val query = _state.value.query
        if (query.isBlank()) return null
        val result = foods.search(query)
        val outcome = result.toOutcome()
        saved["searched"] = outcome != LabOutcome.None
        _state.update { it.copy(outcome = outcome) }
        return (result as? FoodSearchResult.Found)?.food
    }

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

    private fun categoryFoods(category: FoodCategory) = foods.foods.filter { it.category == category }

    private fun FoodSearchResult.toOutcome() = when (this) {
        is FoodSearchResult.Found -> LabOutcome.None
        is FoodSearchResult.Choices -> LabOutcome.Choices(foods)
        FoodSearchResult.NotFound -> LabOutcome.NotFound
    }
}
