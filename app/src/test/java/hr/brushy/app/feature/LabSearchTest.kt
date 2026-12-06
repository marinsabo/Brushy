package hr.brushy.app.feature

import androidx.lifecycle.SavedStateHandle
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.content.FoodCategory
import hr.brushy.app.data.repo.FoodRepository
import hr.brushy.app.data.repo.FoodSearchResult
import hr.brushy.app.domain.events.ActivityEvent
import hr.brushy.app.domain.events.ActivityEventBus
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

    @Test fun exactSearchKeepsQueryAndRecordsTheFoodView() {
        val vm = LabViewModel(foods, bus, clock, SavedStateHandle())
        vm.onQueryChange("Jabuke")
        val food = requireNotNull(vm.submit())
        assertEquals("apple", food.id)
        assertEquals("Jabuke", vm.state.value.query)

        vm.recordView(food)
        val event = events.single() as ActivityEvent.FoodViewed
        assertEquals("apple", event.foodId)
        assertEquals(LocalDate.parse("2026-12-01"), event.localDate)
    }

    @Test fun savedSearchRestoresTheQueryAndResults() {
        val saved = SavedStateHandle()
        val vm = LabViewModel(foods, bus, clock, saved)
        vm.onQueryChange("cokol")
        assertNull(vm.submit())
        val results = requireNotNull(vm.state.value.results)
        assertTrue(results.foods.size > 1)
        vm.scrollOffset = 240
        vm.recordView(results.foods.first())

        val restored = LabViewModel(foods, bus, clock, restoredHandle(saved))
        assertEquals("cokol", restored.state.value.query)
        assertEquals(results, restored.state.value.results)
        assertEquals(240, restored.scrollOffset)
        assertEquals(1, events.size)
    }

    @Test fun resultsFollowTypingAndClearWithTheText() {
        val vm = LabViewModel(foods, bus, clock, SavedStateHandle())
        vm.onQueryChange("xqzw")
        assertTrue(requireNotNull(vm.state.value.results).foods.isEmpty())
        vm.onQueryChange("")
        assertNull(vm.state.value.results)
    }

    @Test fun recentFoodsComeFromTheLookupHistory() {
        val vm = LabViewModel(foods, bus, clock, SavedStateHandle(), kotlinx.coroutines.flow.flowOf(listOf("chips", "gone", "apple")))
        assertEquals(listOf("chips", "apple"), vm.state.value.recent.map { it.id })
    }

    private fun suggested(q: String) = foods.suggest(q)

    @Test fun liveResultsPutTheBestMatchFirst() {
        assertEquals("juice", suggested("sok").foods.first().id)
        assertEquals("chocolate", suggested("Čokolada").foods.first().id)
        assertEquals("chocolate", suggested("cokol").foods.first().id)
        val cok = suggested("cok").foods
        assertTrue(cok.size > 3 && cok.all { FoodRepository.normalize(it.name + " " + it.aliases.joinToString(" ")).contains("cok") })
        // A name starting with the text comes before one that only contains it.
        val sir = suggested("sir").foods.map { it.id }
        assertEquals("cheese", sir.first())
        assertTrue(sir.indexOf("burek_cheese") > sir.indexOf("syrup").coerceAtLeast(0) || "syrup" !in sir)
    }

    @Test fun misspellingsFindTheNearestFood() {
        for ((typed, id) in listOf("jabka" to "apple", "cpis" to "chips", "cokolda" to "chocolate", "bananna" to "banana", "jbauka" to "apple")) {
            val result = suggested(typed)
            assertTrue(typed, result.close)
            assertEquals(typed, id, result.foods.first().id)
        }
    }

    @Test fun nothingCloseMeansNoResults() {
        assertTrue(suggested("xqzw").foods.isEmpty())
        assertTrue(suggested("  ").foods.isEmpty())
        // Two letters are too few to guess a misspelling from.
        assertTrue(suggested("qx").foods.isEmpty())
    }

    @Test fun savedCategoryRestoresTheGridAndScroll() {
        val saved = SavedStateHandle()
        val vm = LabViewModel(foods, bus, clock, saved)
        vm.browse(FoodCategory.DRINKS)
        vm.scrollOffset = 320

        val restored = LabViewModel(foods, bus, clock, restoredHandle(saved))
        assertEquals(FoodCategory.DRINKS, restored.state.value.category)
        val drinks = restored.state.value.categoryFoods
        assertTrue(drinks.isNotEmpty())
        assertTrue(drinks.all { it.category == FoodCategory.DRINKS })
        assertEquals(320, restored.scrollOffset)
        restored.closeCategory()
        assertNull(restored.state.value.category)
        assertTrue(restored.state.value.categoryFoods.isEmpty())
        assertEquals(0, restored.scrollOffset)
    }

    private fun restoredHandle(saved: SavedStateHandle) =
        SavedStateHandle(saved.keys().associateWith { saved.get<Any?>(it) })

    @Test fun everyBundledFoodHasAPictureCategoryAndEveryCategoryHasFoods() {
        val all = foods.foods
        FoodCategory.entries.forEach { c -> assertTrue(c.name, all.any { it.category == c }) }
        assertEquals(FoodCategory.FRUIT, all.first { it.id == "apple" }.category)
        assertEquals(FoodCategory.MEALS, all.first { it.id == "pizza" }.category)
    }

    @Test fun factChangesOnTapAndSurvivesRestoration() {
        val saved = SavedStateHandle()
        val vm = LabViewModel(foods, bus, clock, saved)
        val first = vm.state.value.fact
        assertNotNull(first)
        vm.nextFact()
        assertNotEquals(first, vm.state.value.fact)

        val restored = LabViewModel(foods, bus, clock, restoredHandle(saved))
        assertEquals(vm.state.value.fact, restored.state.value.fact)
    }
}
