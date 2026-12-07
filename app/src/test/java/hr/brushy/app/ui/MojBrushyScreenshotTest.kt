package hr.brushy.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertTrue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureScreenRoboImage
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.domain.economy.SavingsGoal
import hr.brushy.app.domain.journey.Journey
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.ShopCatalog
import hr.brushy.app.feature.mojbrushy.DiplomaContent
import hr.brushy.app.feature.mojbrushy.MojBrushyContent
import hr.brushy.app.feature.mojbrushy.MojBrushyUiState
import hr.brushy.app.feature.quiz.DailyQuestionCard
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Moj Brushy, the 66-day trip, the diploma and Pitanje dana at 360 dp and font scale 1.35. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h806dp-xhdpi")
class MojBrushyScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val cape = ShopCatalog.item("cape_plavi")!!
    private val state = MojBrushyUiState(
        look = MascotLook(3, MascotForm.Level(3), Loadout().equip(cape)),
        lifetimeEarned = 2_100,
        streak = 9,
        goal = SavingsGoal(ShopCatalog.item("cape_galakticki")!!, 620),
        owned = listOf(cape, ShopCatalog.item("crown_cvijece")!!),
        journey = Journey.progress(52),
    )

    private fun shoot(name: String, content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.35f)) { content() }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        captureScreenRoboImage("build/outputs/roborazzi/mojbrushy_$name.png")
    }

    @Test fun mojBrushyWardrobeTogglesOwnedItems() {
        var toggled: String? = null
        shoot("main") {
            MojBrushyContent(state, header = { DashboardHeader(9, 620) }, onOpenShop = {}, onOpenDiploma = {}, onToggle = { toggled = it.id }, animateEffects = false)
        }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText("Razina 3").assertIsDisplayed()
        compose.onNodeWithText("Put od 66 dana").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Plavi, obučeno. Dodirni da skineš.").performScrollTo().performClick()
        assertEquals(cape.id, toggled)
    }

    /** A full wardrobe shows one category at a time; the tabs switch it and the shop stays in reach. */
    @Test fun fullWardrobeShowsOneCategoryAtATime() {
        var shop = false
        shoot("full_wardrobe") {
            MojBrushyContent(
                state.copy(owned = ShopCatalog.items), header = {}, onOpenShop = { shop = true }, onOpenDiploma = {}, onToggle = {},
                animateEffects = false,
            )
        }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithContentDescription("Plavi, obučeno. Dodirni da skineš.").performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithContentDescription("Klasična kruna", substring = true).assertCountEquals(0)
        compose.onNodeWithText("Krune i kape").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Klasična kruna", substring = true).performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithContentDescription("Plavi,", substring = true).assertCountEquals(0)
        compose.onNodeWithText("TRGOVINA").performClick()
        assertTrue(shop)
    }

    /** The whole scroll: Brushy, wardrobe with goal and shop button, streak dots, the trip. */
    @Config(qualifiers = "w360dp-h2400dp-xhdpi")
    @Test fun wholeScreen() = shoot("full") {
        MojBrushyContent(state, header = { DashboardHeader(9, 620) }, onOpenShop = {}, onOpenDiploma = {}, onToggle = {}, animateEffects = false)
    }

    /** Tapping a reached postcard opens its message; the "?" opens the rule. */
    @Config(qualifiers = "w360dp-h2400dp-xhdpi")
    @Test fun postcardAndRuleOpenOnTap() {
        shoot("postcard_open") {
            MojBrushyContent(state, header = {}, onOpenShop = {}, onOpenDiploma = {}, onToggle = {}, animateEffects = false)
        }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithContentDescription("Razglednica: Vukovar").performScrollTo().performClick()
        compose.onNodeWithText(Journey.stops.first().postcard).assertIsDisplayed()
        compose.onAllNodesWithContentDescription("Kako to radi?")[1].performScrollTo().performClick()
        compose.onNodeWithText("Ako propustiš dan, ništa ne gubiš", substring = true).assertIsDisplayed()
        captureScreenRoboImage("build/outputs/roborazzi/mojbrushy_postcard_open.png")
    }

    /** Before day 28 the first postcard counts down; no goal and no clothes yet. */
    @Config(qualifiers = "w360dp-h2400dp-xhdpi")
    @Test fun beforeTheTrip() = shoot("before_trip") {
        MojBrushyContent(state.copy(journey = Journey.progress(23), goal = null, owned = emptyList(), streak = 3), header = {}, onOpenShop = {}, onOpenDiploma = {}, onToggle = {}, animateEffects = false)
    }

    @Test fun beforeTheTripAndAfterTheDiploma() {
        shoot("diploma_earned") {
            MojBrushyContent(state.copy(journey = Journey.progress(90), goal = null, owned = emptyList()), header = {}, onOpenShop = {}, onOpenDiploma = {}, onToggle = {}, animateEffects = false)
        }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText("POGLEDAJ DIPLOMU").performScrollTo().assertIsDisplayed()
    }

    @Test fun diploma() = shoot("diploma") { DiplomaContent("Mia", onContinue = {}, animate = false) }

    @Test fun dailyQuestion() = shoot("daily") { DailyQuestionCard(unlocked = true, played = false, onStart = {}) }
}
