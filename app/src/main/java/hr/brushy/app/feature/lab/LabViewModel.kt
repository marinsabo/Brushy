package hr.brushy.app.feature.lab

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
    /** Non-null → the result screen. */
    val result: Food? = null,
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
) : ViewModel() {
    private val _state = MutableStateFlow(LabUiState(fact = foods.randomFact()))
    val state: StateFlow<LabUiState> = _state.asStateFlow()

    fun onQueryChange(query: String) = _state.update { it.copy(query = query, outcome = LabOutcome.None) }

    fun search() = searchFor(_state.value.query)

    fun browse(category: FoodCategory) = _state.update {
        it.copy(category = category, categoryFoods = foods.foods.filter { food -> food.category == category })
    }

    fun closeCategory() = _state.update { it.copy(category = null, categoryFoods = emptyList()) }

    fun choose(food: Food) = show(food)

    /** Name pill on the result: back to the search screen. */
    fun backToSearch() = _state.update { it.copy(query = "", result = null, outcome = LabOutcome.None) }

    fun nextFact() = _state.update { it.copy(fact = foods.randomFact(it.fact)) }

    private fun searchFor(query: String) {
        if (query.isBlank()) return
        when (val r = foods.search(query)) {
            is FoodSearchResult.Found -> show(r.food)
            is FoodSearchResult.Choices -> _state.update { it.copy(outcome = LabOutcome.Choices(r.foods)) }
            FoodSearchResult.NotFound -> _state.update { it.copy(outcome = LabOutcome.NotFound) }
        }
    }

    private fun show(food: Food) {
        _state.update { it.copy(result = food, outcome = LabOutcome.None) }
        viewModelScope.launch { bus.publish(foodViewed(food.id, clock.now(), clock.zone())) }
    }
}
