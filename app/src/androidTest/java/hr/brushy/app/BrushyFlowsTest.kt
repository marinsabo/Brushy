package hr.brushy.app

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.navigation.BrushyNavHost
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@RunWith(AndroidJUnit4::class)
class BrushyFlowsTest {
    private val fixture = BrushyTestFixture()
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(fixture).around(compose)

    private val container get() = fixture.container

    @Test
    fun parentOnboardingShowsDashboardTutorial() {
        launch(onboarded = false)
        awaitText(R.string.welcome_title)
        compose.onNodeWithText(string(R.string.welcome_parent)).performClick()
        awaitText(R.string.pin_setup_title)
        enterDigits(PIN)
        awaitText(R.string.pin_confirm_title)
        enterDigits(PIN)

        awaitText(R.string.add_child_title)
        compose.onNodeWithContentDescription(string(R.string.cd_name_field), useUnmergedTree = true)
            .performScrollTo().performTextInput(CHILD_NAME)
        compose.onNodeWithContentDescription(string(R.string.cd_year_field)).performScrollTo().performClick()
        enterDigits(BIRTH_YEAR.toString())
        compose.onNodeWithText(string(R.string.add_child_save)).assertIsNotEnabled()
        compose.onNode(isToggleable()).performScrollTo().performClick()
        compose.onNodeWithText(string(R.string.add_child_save)).performScrollTo().performClick()

        awaitText(R.string.notifications_title)
        val next = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) R.string.notifications_skip else R.string.notifications_continue
        compose.onNodeWithText(string(next)).performScrollTo().performClick()
        awaitText(R.string.dashboard_week_title)
        awaitText(R.string.tutorial_1_body)
        val profile = runBlocking { container.profileRepository.get() }
        assertEquals(CHILD_NAME, profile?.name)
        assertEquals(BIRTH_YEAR, profile?.birthYear)
    }

    @Test
    fun brushingCompletesFourQuadrantsAndCreditsBalance() {
        launch()
        compose.onNodeWithContentDescription(string(R.string.cd_nav_timer)).performClick()
        awaitText(R.string.timer_upper_right)
        val nextQuadrants = listOf(R.string.timer_upper_left, R.string.timer_lower_right, R.string.timer_lower_left)
        nextQuadrants.forEachIndexed { index, quadrant ->
            advance(30.seconds)
            awaitText(quadrant)
            awaitNode(hasText("+${(index + 1) * 25}"), unmerged = true)
            assertEquals(0, runBlocking { container.economyRepository.balance() })
        }

        advance(30.seconds)
        awaitNode(hasText(string(R.string.timer_bravo)), unmerged = true)
        awaitNode(hasText("+100"), unmerged = true)
        assertEquals(100, runBlocking { container.economyRepository.balance() })
        awaitText(R.string.streak_extended_title)
    }

    @Test
    fun shopPurchaseDebitsBalanceAndLetsChildEquipItem() {
        val item = container.shopRepository.catalog.single { it.id == "fx_iskrice" }
        val startingBalance = item.price + 150
        runBlocking { container.economyRepository.post(startingBalance, LedgerReason.BRUSHING, "test-shop-seed") }
        launch()

        compose.onNodeWithContentDescription(string(R.string.cd_nav_shop)).performClick()
        awaitText(R.string.shop_section_effects)
        awaitNode(hasText(startingBalance.toString()), unmerged = true)
        compose.onNodeWithText(item.name).performClick()
        val buy = hasText(string(R.string.shop_buy, item.price)) and hasClickAction()
        awaitNode(buy)
        compose.onNode(buy).performClick()

        awaitText(R.string.shop_equip)
        compose.onNodeWithContentDescription(string(R.string.cd_shop_sheet_handle)).performClick()
        awaitNode(hasText(item.name) and hasContentDescription(string(R.string.shop_owned)))
        awaitNode(hasText((startingBalance - item.price).toString()), unmerged = true)
        compose.onNodeWithText(item.name).performClick()
        compose.onNodeWithText(string(R.string.shop_equip)).performClick()
        awaitText(R.string.shop_unequip)
        compose.onNodeWithContentDescription(string(R.string.cd_shop_sheet_handle)).performClick()
        awaitNode(hasText(item.name) and hasContentDescription(string(R.string.shop_equipped)))
    }

    @Test
    fun parentGateLocksAfterFiveWrongPinsAndAcceptsCorrectPinAfterExpiry() {
        launch()
        compose.onNodeWithContentDescription(string(R.string.cd_nav_parent)).performClick()
        awaitText(R.string.parent_gate_title)
        repeat(5) { attempt ->
            enterDigits("0000")
            if (attempt < 4) awaitText(R.string.parent_pin_wrong, 4 - attempt)
        }
        awaitText(R.string.parent_pin_locked, 30)
        enterDigits(PIN)
        awaitText(R.string.parent_pin_locked, 30)
        compose.onNodeWithText(string(R.string.parent_analytics)).assertDoesNotExist()

        advance(31.seconds)
        val locked = hasText(string(R.string.parent_pin_locked, 30))
        compose.waitUntil(5_000) { compose.onAllNodes(locked).fetchSemanticsNodes().isEmpty() }
        enterDigits(PIN)
        awaitText(R.string.parent_analytics)
    }

    private fun launch(onboarded: Boolean = true) {
        if (onboarded) runBlocking {
            container.profileRepository.save(CHILD_NAME, BIRTH_YEAR)
            container.settingsRepository.setPin(PIN)
            container.settingsRepository.setOnboardingDone()
            container.settingsRepository.setTutorialDone()
        }
        compose.setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalAppContainer provides container) {
                    BrushyNavHost(container, onboardingDone = onboarded)
                }
            }
        }
        if (onboarded) awaitText(R.string.dashboard_week_title)
    }

    private fun enterDigits(digits: String) {
        digits.forEach { compose.onNode(hasText(it.toString()) and hasClickAction()).performClick() }
    }

    private fun advance(duration: Duration) {
        compose.runOnIdle { fixture.advance(duration) }
    }

    private fun string(@StringRes res: Int, vararg args: Any) = compose.activity.getString(res, *args)

    private fun awaitText(@StringRes res: Int, vararg args: Any) {
        awaitNode(hasText(string(res, *args)))
    }

    private fun awaitNode(matcher: SemanticsMatcher, unmerged: Boolean = false) {
        compose.waitUntil(5_000) { compose.onAllNodes(matcher, useUnmergedTree = unmerged).fetchSemanticsNodes().size == 1 }
        compose.onNode(matcher, useUnmergedTree = unmerged).assertIsDisplayed()
    }

    private companion object {
        const val PIN = "1234"
        const val CHILD_NAME = "Mia"
        const val BIRTH_YEAR = 2017
    }
}
