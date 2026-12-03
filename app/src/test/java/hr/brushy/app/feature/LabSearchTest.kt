package hr.brushy.app.feature

import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.content.FoodCategory
import hr.brushy.app.data.repo.FoodRepository
import hr.brushy.app.data.repo.FoodSearchResult
import hr.brushy.app.domain.events.ActivityEvent
import hr.brushy.app.domain.events.ActivityEventBus
import hr.brushy.app.feature.lab.LabOutcome
import hr.brushy.app.feature.lab.LabViewModel
import hr.brushy.app.testing.FakeClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.random.Random

/** Laboratorij search over the real bundled foods (PRODUCT_SPEC §8). */
@OptIn(ExperimentalCoroutinesApi::class)
class LabSearchTest {
    private val content = ContentLoader({ File("src/main/assets/content/$it").takeIf(File::exists)?.inputStream() })
    private val foods = FoodRepository(content, Random(1))
    private val clock = FakeClock.at(LocalDateTime.parse("2026-12-01T17:00"))
    private val bus = ActivityEventBus()
    private val events = mutableListOf<ActivityEvent>()

    @Before fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        bus.subscribe { events += it }
    }

    @After fun tearDown() = Dispatchers.resetMain()

    private fun found(q: String) = (foods.search(q) as FoodSearchResult.Found).food.id

    @Test fun diacriticsAndCaseAreIgnored() {
        assertEquals("chocolate", found("cokolada"))
        assertEquals("chocolate", found("ČOKOLADA "))
        assertEquals("chocolate", found("Čokolada"))
    }

    @Test fun aliasesMatch() {
        assertEquals("apple", found("jabuku"))
        assertEquals("soda", found("cola"))
        assertEquals("cheese", found("sira"))
    }

    @Test fun newFoodsMatchByNameAndDiacriticFreeAlias() {
        assertEquals("burek_cheese", found("Burek sa sirom"))
        assertEquals("burek_cheese", found("sirnica"))
        assertEquals("plain_kifla", found("Kifla od bijelog brašna"))
        assertEquals("plain_kifla", found("kifla od bijelog brasna"))
        assertEquals("pate_sandwich", found("Sendvič s pilećom paštetom"))
        assertEquals("pate_sandwich", found("pasteta na kruhu"))
    }

    @Test fun exactNameWinsOverLongerNames() {
        // "Sok" is also part of "Sok od naranče" and "Gazirani sok".
        assertEquals("juice", found("sok"))
    }

    @Test fun partialQueryWithSeveralMatchesGivesChoices() {
        val choices = foods.search("cokol") as FoodSearchResult.Choices
        assertTrue(choices.foods.size > 1)
        assertTrue(choices.foods.all { FoodRepository.normalize(it.name + it.aliases).contains("cokol") })
    }

    @Test fun unknownAndBlankAreNotFound() {
        assertEquals(FoodSearchResult.NotFound, foods.search("kamen"))
        assertEquals(FoodSearchResult.NotFound, foods.search("  "))
    }

    @Test fun viewModelShowsResultAndPublishesFoodViewed() {
        val vm = LabViewModel(foods, bus, clock)
        vm.onQueryChange("Jabuke")
        vm.search()
        assertEquals("apple", vm.state.value.result?.id)
        val event = events.single() as ActivityEvent.FoodViewed
        assertEquals("apple", event.foodId)
        assertEquals(LocalDate.parse("2026-12-01"), event.localDate)

        vm.backToSearch()
        assertNull(vm.state.value.result)
        assertEquals("", vm.state.value.query)
    }

    @Test fun viewModelChoicesThenChoose() {
        val vm = LabViewModel(foods, bus, clock)
        vm.onQueryChange("cokol")
        vm.search()
        val choices = vm.state.value.outcome as LabOutcome.Choices
        assertTrue(events.isEmpty())
        vm.choose(choices.foods.first())
        assertEquals(choices.foods.first(), vm.state.value.result)
        assertEquals(1, events.size)
    }

    @Test fun viewModelNotFound() {
        val vm = LabViewModel(foods, bus, clock)
        vm.onQueryChange("kamen")
        vm.search()
        assertEquals(LabOutcome.NotFound, vm.state.value.outcome)
    }

    @Test fun browsingAPictureCategoryOpensItsFoodsAndBackReturnsToTheGrid() {
        val vm = LabViewModel(foods, bus, clock)
        vm.browse(FoodCategory.DRINKS)
        val drinks = vm.state.value.categoryFoods
        assertTrue(drinks.isNotEmpty())
        assertTrue(drinks.all { it.category == FoodCategory.DRINKS })
        val juice = drinks.first { it.id == "juice" }
        vm.choose(juice)
        assertEquals(juice, vm.state.value.result)
        assertEquals(1, events.size)
        vm.backToSearch()
        assertEquals(FoodCategory.DRINKS, vm.state.value.category)
        vm.closeCategory()
        assertEquals(null, vm.state.value.category)
        assertTrue(vm.state.value.categoryFoods.isEmpty())
    }

    @Test fun everyBundledFoodHasAPictureCategoryAndEveryCategoryHasFoods() {
        val all = foods.foods
        FoodCategory.entries.forEach { c -> assertTrue(c.name, all.any { it.category == c }) }
        assertEquals(FoodCategory.FRUIT, all.first { it.id == "apple" }.category)
        assertEquals(FoodCategory.MEALS, all.first { it.id == "pizza" }.category)
    }

    @Test fun factIsPickedOnEntryAndChangesOnTap() {
        val vm = LabViewModel(foods, bus, clock)
        val first = vm.state.value.fact
        assertNotNull(first)
        vm.nextFact()
        assertNotEquals(first, vm.state.value.fact)
    }
}
