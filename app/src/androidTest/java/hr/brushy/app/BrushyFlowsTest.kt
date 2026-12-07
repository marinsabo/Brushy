package hr.brushy.app

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.content.QuizLevel
import hr.brushy.app.domain.activity.ActivityResult
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.timer.TimerResult
import hr.brushy.app.navigation.BrushyNavHost
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import java.time.LocalDate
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
        val name = compose.onNodeWithContentDescription(string(R.string.cd_name_field), useUnmergedTree = true)
        name.performScrollTo().performTextInput(CHILD_NAME)
        name.assert(hasText(CHILD_NAME))
        compose.onNodeWithContentDescription(string(R.string.cd_year_field)).performScrollTo().performClick()
        enterDigits(BIRTH_YEAR.toString())
        description(R.string.cd_year_field).assert(hasText(BIRTH_YEAR.toString()))
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText(string(R.string.add_child_save)).assertIsNotEnabled()
        textNode(R.string.add_child_consent_documents).performScrollTo().performClick()
        awaitText(R.string.terms_document_title)
        textNode(R.string.terms_h_dental).performScrollTo().assertIsDisplayed()
        textNode(R.string.privacy_title).performScrollTo().assertIsDisplayed()
        textNode(R.string.privacy_h_summary).performScrollTo().assertIsDisplayed()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        awaitText(R.string.add_child_title)
        description(R.string.cd_year_field).assert(hasText(BIRTH_YEAR.toString()))
        textNode(R.string.add_child_save).assertIsNotEnabled()
        compose.onNode(isToggleable()).performScrollTo().performClick().assertIsOn()
        textNode(R.string.add_child_save).performScrollTo().assertIsEnabled().performClick()

        awaitText(R.string.notifications_title)
        val next = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) R.string.notifications_skip else R.string.notifications_continue
        compose.onNodeWithText(string(next)).performScrollTo().performClick()
        awaitText(R.string.onboarding_handoff_title)
        click(R.string.onboarding_handoff_ready, CHILD_NAME)
        awaitText(R.string.tutorial_gift_title)
        click(R.string.tutorial_gift_blue)
        awaitText(R.string.tutorial_named_body, CHILD_NAME)
        click(R.string.tutorial_next)
        for (body in listOf(
            R.string.tutorial_today_body,
            R.string.tutorial_2_body,
            R.string.tutorial_3_body,
            R.string.tutorial_4_body,
        )) {
            awaitText(body)
            click(R.string.tutorial_next)
        }
        awaitText(R.string.tutorial_brush_body)
        click(R.string.dashboard_brush_now)
        awaitReadyTimer()
        assertTrue(runBlocking { "cape_plavi" in container.shopRepository.owned.first() })
        compose.waitUntil(5_000) { runBlocking { container.settingsRepository.current().tutorialDone } }
        val profile = runBlocking { container.profileRepository.get() }
        assertEquals(CHILD_NAME, profile?.name)
        assertEquals(BIRTH_YEAR, profile?.birthYear)
    }

    @Test
    fun brushingCompletesFourQuadrantsAndCreditsBalance() {
        launch()
        compose.onNodeWithContentDescription(string(R.string.cd_nav_timer)).performClick()
        startReadyTimer()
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
        compose.onNodeWithContentDescription(string(R.string.cd_streak_earned, 100)).performScrollTo().assertIsDisplayed()
        assertEquals(100, runBlocking { container.economyRepository.balance() })
        // The fixture starts at 08:00 in Zagreb.
        textNode(R.string.streak_continue).performScrollTo().performClick()
        awaitText(R.string.dashboard_today)
    }

    @Test
    fun shopPurchaseDebitsBalanceAndLetsChildEquipItem() {
        val item = container.shopRepository.catalog.single { it.id == "fx_iskrice" }
        val startingBalance = item.price + 150
        runBlocking { container.economyRepository.post(startingBalance, LedgerReason.BRUSHING, "test-shop-seed") }
        launch()

        compose.onNodeWithContentDescription(string(R.string.cd_zubici)).performClick()
        awaitText(R.string.shop_section_capes)
        awaitNode(hasText(startingBalance.toString()), unmerged = true)
        compose.onNodeWithText(item.name).performScrollTo().performClick()
        val buy = hasContentDescription(plural(R.plurals.cd_shop_buy, item.price, item.price)) and hasClickAction()
        awaitNode(buy)
        compose.onNode(buy).performClick()

        // The shop only sells; the sheet sends the child to the wardrobe in Moj Brushy.
        awaitText(R.string.shop_open_brushy)
        awaitNode(hasText((startingBalance - item.price).toString()), unmerged = true)
        click(R.string.shop_open_brushy)
        val wear = hasContentDescription(string(R.string.cd_brushy_wear, item.name))
        compose.waitUntil(5_000) { compose.onAllNodes(wear).fetchSemanticsNodes().size == 1 }
        compose.onNode(wear).performScrollTo().performClick()
        awaitNode(hasContentDescription(string(R.string.cd_brushy_take_off, item.name)))

        openTab(R.string.nav_home)
        awaitText(R.string.dashboard_week_title)
        compose.onNodeWithContentDescription(string(R.string.cd_mascot_outfit, string(R.string.cd_avatar), item.name)).performClick()
        compose.onNodeWithContentDescription(string(R.string.cd_brushy_take_off, item.name))
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun parentGateLocksAfterFiveWrongPinsAndAcceptsCorrectPinAfterExpiry() {
        launch()
        openParentGate()
        repeat(5) { attempt ->
            enterDigits("0000")
            if (attempt < 4) awaitText(R.string.parent_pin_wrong, 4 - attempt)
        }
        awaitText(R.string.parent_pin_locked, 30)
        enterDigits(PIN)
        awaitText(R.string.parent_pin_locked, 30)
        compose.onNodeWithText(string(R.string.parent_panel_title)).assertDoesNotExist()

        advance(31.seconds)
        val locked = hasText(string(R.string.parent_pin_locked, 30))
        compose.waitUntil(5_000) { compose.onAllNodes(locked).fetchSemanticsNodes().isEmpty() }
        enterDigits(PIN)
        awaitText(R.string.parent_panel_title)
    }

    @Test
    fun childFinishesQuizWithCorrectAndIncorrectAnswersAndReceivesCoins() {
        launch()
        val level = runBlocking {
            container.quizRepository.level(container.quizRepository.levelOrder().first())!!
        }
        openTab(R.string.cd_nav_quiz)
        awaitNode(hasContentDescription(string(R.string.cd_quiz_level_current)))
        description(R.string.cd_quiz_level_current).performClick()
        awaitText(R.string.quiz_start, 35)
        click(R.string.quiz_start, 35)

        answerQuiz(level, wrongAt = 1)
        awaitText(R.string.quiz_end_bravo)
        awaitText(R.string.quiz_end_great)
        awaitNode(hasContentDescription(string(R.string.cd_quiz_end_score, 4, 5)))
        awaitNode(hasContentDescription(string(R.string.cd_streak_earned, 20)))
        assertEquals(20, runBlocking { container.economyRepository.balance() })
        openCompletedQuizPreview()
        awaitText(R.string.quiz_start, 15)
        click(R.string.quiz_start, 15)

        answerQuiz(level)
        awaitNode(hasContentDescription(string(R.string.cd_quiz_end_score, 5, 5)))
        awaitNode(hasContentDescription(string(R.string.cd_streak_earned, 15)))
        assertEquals(35, runBlocking { container.economyRepository.balance() })
        openCompletedQuizPreview()
        awaitText(R.string.quiz_replay)
    }

    private fun answerQuiz(level: QuizLevel, wrongAt: Int? = null) {
        level.questions.forEachIndexed { index, question ->
            awaitNode(hasText(question.text))
            val correct = index != wrongAt
            val answer = question.answers.first { (it.id == question.correct) == correct }
            val answerButton = hasText(answer.label) and hasClickAction()
            compose.onNode(answerButton).assertIsDisplayed().performClick()
            if (!correct) {
                awaitText(R.string.quiz_wrong_title)
                awaitNode(hasText(question.explanationFor(answer)))
                click(R.string.quiz_next)
            }
        }
    }

    private fun openCompletedQuizPreview() {
        textNode(R.string.quiz_continue).performScrollTo().performClick()
        awaitNode(hasContentDescription(string(R.string.cd_quiz_level_done)))
        description(R.string.cd_quiz_level_done).performClick()
    }

    @Test
    fun childSearchesTheLabByTypingAndByPictureCategories() {
        launch()
        openTab(R.string.cd_nav_lab)
        val fieldLabel = string(R.string.cd_lab_food_field)
        val field = compose.onNodeWithContentDescription(fieldLabel, useUnmergedTree = true)
        fun awaitField() {
            compose.waitUntil(5_000) {
                compose.onAllNodes(hasContentDescription(fieldLabel), useUnmergedTree = true).fetchSemanticsNodes().size == 1
            }
        }
        awaitField()
        // Results appear while typing; the keyboard's search key opens an exact match.
        field.performScrollTo().performTextInput("cokolada")
        compose.onNodeWithText("Čokoladni namaz").assertExists()
        field.performImeAction()
        awaitFood("Čokolada", 4)
        description(R.string.cd_lab_back).performClick()

        awaitField()
        field.assert(hasText("cokolada"))
        // Clearing the text brings the picture categories back.
        field.performTextClearance()

        for ((category, result, score) in listOf(
            Triple(R.string.lab_fruit, "Jabuka", 8),
            Triple(R.string.lab_drinks, "Sok", 1),
            Triple(R.string.lab_sweets, "Čokolada", 4),
        )) {
            textNode(category).performScrollTo().performClick()
            compose.onNodeWithText(result).performScrollTo().performClick()
            awaitFood(result, score)
            description(R.string.cd_lab_back).performClick()
            textNode(R.string.lab_back_categories).performScrollTo().performClick()
        }

        field.performScrollTo().performTextReplacement("jabka")
        textNode(R.string.lab_maybe).assertIsDisplayed()
        compose.onNodeWithText("Jabuka").assertIsDisplayed()
        field.performTextReplacement("nepoznatanamirnica")
        textNode(R.string.lab_not_found).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun parentGuidesRequirePinAndForgotPinOnlyShowsResetInfo() {
        launch()
        openParentGate()
        compose.onNodeWithText(string(R.string.parent_emergency)).assertDoesNotExist()
        click(R.string.parent_forgot_pin)
        awaitText(R.string.parent_forgot_body)
        click(R.string.parent_close)
        awaitText(R.string.parent_gate_title)
        enterDigits(PIN)
        awaitText(R.string.parent_panel_title)
        textNode(R.string.parent_help).performScrollTo().performClick()
        awaitText(R.string.parent_help_evening)
        textNode(R.string.parent_help_paste).performScrollTo().assertIsDisplayed()
        click(R.string.back_label)
        textNode(R.string.parent_emergency).performScrollTo().performClick()
        awaitText(R.string.parent_emergency_tooth)
    }

    @Test
    fun parentOpensTermsFromPrivacyTab() {
        launch()
        openParent()
        click(R.string.parent_privacy_tab)
        textNode(R.string.terms_title).performScrollTo().performClick()
        awaitText(R.string.terms_document_title)
        textNode(R.string.terms_h_contact).performScrollTo().assertIsDisplayed()
        textNode(R.string.privacy_title).assertDoesNotExist()
    }

    @Test
    fun parentChangesPinAndUsesNewPinAtTheGate() {
        launch()
        openParent()
        click(R.string.parent_controls)
        textNode(R.string.parent_change_pin).performScrollTo().performClick()
        awaitText(R.string.change_pin_old)
        enterDigits(PIN)
        awaitText(R.string.change_pin_new)
        enterDigits("2468")
        awaitText(R.string.change_pin_confirm)
        enterDigits("2468")
        val panel = hasText(string(R.string.parent_panel_title))
        compose.waitUntil(5_000) { compose.onAllNodes(panel).fetchSemanticsNodes().size == 1 }
        click(R.string.back_label)

        openParentGate()
        enterDigits(PIN)
        awaitText(R.string.parent_pin_wrong, 4)
        enterDigits("2468")
        awaitText(R.string.parent_panel_title)
    }

    @Test
    fun parentSetsThreeMinutesAndChildGetsFortyFiveSecondQuadrants() {
        launch()
        openParent()
        click(R.string.parent_controls)
        textNode(R.string.parent_duration_3).performScrollTo().performClick()
        compose.waitUntil(5_000) { runBlocking { container.settingsRepository.current().durationMin == 3 } }
        click(R.string.back_label)

        openTab(R.string.cd_nav_timer)
        startReadyTimer()
        awaitNode(hasText("3:00"))
        advance(44.seconds)
        awaitNode(hasText("2:16"))
        awaitText(R.string.timer_upper_right)
        advance(1.seconds)
        awaitNode(hasText("2:15"))
        awaitText(R.string.timer_upper_left)
    }

    @Test
    fun parentConfirmsWipeTwiceAndReturnsToWelcome() {
        launch()
        openParent()
        click(R.string.parent_privacy_tab)
        textNode(R.string.parent_delete).performScrollTo().performClick()
        awaitText(R.string.parent_delete_confirm_title)
        assertEquals(CHILD_NAME, runBlocking { container.profileRepository.get()?.name })
        click(R.string.parent_delete_continue)
        awaitText(R.string.parent_delete_pin_title)
        assertEquals(CHILD_NAME, runBlocking { container.profileRepository.get()?.name })
        enterDigits(PIN)
        awaitText(R.string.welcome_title)
        assertNull(runBlocking { container.profileRepository.get() })
    }

    @Test
    fun reminderRequestOpensTheTimer() {
        launch()
        // MainActivity receives a notification intent on the UI thread.
        compose.runOnIdle { assertTrue(openTimer.trySend(Unit).isSuccess) }
        awaitReadyTimer()
    }

    @Test
    fun reminderRequestQueuedBeforeNavHostOpensTheTimer() {
        compose.runOnUiThread { assertTrue(openTimer.trySend(Unit).isSuccess) }
        launch(waitForDashboard = false)
        awaitReadyTimer()
    }

    @Test
    fun childCanBuyBackExactlyOneMissedStreakDay() {
        runBlocking {
            val earlier = container.clock.now().minusSeconds(2 * 24 * 60 * 60L)
            val brushing = TimerResult(earlier, earlier.plusSeconds(120), 120, 4, true)
            assertTrue(container.brushingActivity.execute(brushing) is ActivityResult.Done)
            container.economyRepository.post(100, LedgerReason.QUIZ, "test-repair-seed")
        }
        launch(waitForDashboard = false)
        awaitText(R.string.dashboard_streak_fresh_start)
        click(R.string.dashboard_repair, "utorak", 200)
        awaitText(R.string.repair_confirm_yes)
        click(R.string.repair_confirm_yes)
        compose.waitUntil(5_000) { runBlocking { container.brushingRepository.repairs().isNotEmpty() } }
        assertEquals(0, runBlocking { container.economyRepository.balance() })
        assertEquals(2, runBlocking { container.brushingRepository.streak.first().current })
        assertEquals(LocalDate.parse("2026-12-01"), runBlocking { container.brushingRepository.repairs().single().date })
    }

    @Test
    fun childSeesHowManyCoinsAreMissingInTheStore() {
        launch()
        description(R.string.cd_zubici).performClick()
        awaitText(R.string.shop_section_capes)
        val item = container.shopRepository.catalog.single { it.id == "fx_iskrice" }
        compose.onNodeWithText(item.name).performScrollTo().performClick()
        awaitText(R.string.shop_need_more, item.price)
        compose.onNodeWithContentDescription(plural(R.plurals.cd_shop_buy, item.price, item.price)).assertIsNotEnabled()
        assertTrue(runBlocking { container.shopRepository.owned.first().isEmpty() })
    }

    private val openTimer = Channel<Unit>(Channel.CONFLATED)
    private val openTimerRequests = openTimer.receiveAsFlow()

    private fun awaitReadyTimer() {
        val start = hasText(string(R.string.timer_ready_start))
        compose.waitUntil(5_000) { compose.onAllNodes(start).fetchSemanticsNodes().size == 1 }
        textNode(R.string.timer_ready_start).performScrollTo().assertIsDisplayed()
    }

    private fun startReadyTimer() {
        awaitReadyTimer()
        click(R.string.timer_ready_brush)
        click(R.string.timer_ready_paste)
        click(R.string.timer_ready_start)
    }

    private fun openTab(@StringRes res: Int) = description(res).performClick()

    private fun openParentGate() {
        textNode(R.string.dashboard_for_parents).performScrollTo().performClick()
        awaitText(R.string.parent_gate_title)
    }

    private fun openParent() {
        openParentGate()
        enterDigits(PIN)
        awaitText(R.string.parent_panel_title)
    }

    private fun description(@StringRes res: Int) = compose.onNodeWithContentDescription(string(res))

    private fun textNode(@StringRes res: Int, vararg args: Any) = compose.onNodeWithText(string(res, *args))

    private fun click(@StringRes res: Int, vararg args: Any) = textNode(res, *args).performClick()

    private fun awaitFood(name: String, score: Int) {
        awaitNode(hasText(name.uppercase()) and hasContentDescription(string(R.string.cd_lab_back)))
        awaitText(R.string.lab_score_value, score)
    }

    private fun launch(onboarded: Boolean = true, waitForDashboard: Boolean = onboarded) {
        if (onboarded) runBlocking {
            container.profileRepository.save(CHILD_NAME, BIRTH_YEAR)
            container.settingsRepository.setPin(PIN)
            container.settingsRepository.setOnboardingDone()
            container.settingsRepository.setTutorialDone()
        }
        compose.setContent {
            BrushyTheme {
                val look by container.mascotRepository.look.collectAsStateWithLifecycle(initialValue = null)
                CompositionLocalProvider(LocalAppContainer provides container, LocalMascotLook provides look) {
                    BrushyNavHost(container, onboardingDone = onboarded, openTimerRequests = openTimerRequests)
                }
            }
        }
        if (waitForDashboard) awaitText(R.string.dashboard_week_title)
    }

    private fun enterDigits(digits: String) {
        digits.forEach { compose.onNode(hasText(it.toString()) and hasClickAction()).performClick() }
    }

    private fun advance(duration: Duration) {
        compose.runOnIdle { fixture.advance(duration) }
    }

    private fun string(@StringRes res: Int, vararg args: Any) = compose.activity.getString(res, *args)
    private fun plural(@PluralsRes res: Int, count: Int, vararg args: Any) = compose.activity.resources.getQuantityString(res, count, *args)

    private fun awaitText(@StringRes res: Int, vararg args: Any) {
        awaitNode(hasText(string(res, *args)))
    }

    private fun awaitNode(matcher: SemanticsMatcher, unmerged: Boolean = false) {
        compose.waitUntil(matcher.description, 5_000) {
            compose.onAllNodes(matcher, useUnmergedTree = unmerged).fetchSemanticsNodes().size == 1
        }
        compose.onNode(matcher, useUnmergedTree = unmerged).assertIsDisplayed()
    }

    private companion object {
        const val PIN = "1234"
        const val CHILD_NAME = "Mia"
        const val BIRTH_YEAR = 2017
    }
}
