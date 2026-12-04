package hr.brushy.app.navigation

import android.os.Looper
import hr.brushy.app.core.haptics.HapticMood
import hr.brushy.app.core.haptics.HapticPattern
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.core.haptics.RecordingHaptics
import org.junit.Assert.assertEquals
import hr.brushy.app.feature.timer.BrushingEnding
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.core.view.children
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.AppContainer
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.repo.StreakInfo
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.feature.streak.StreakBrokenViewModel
import hr.brushy.app.domain.timer.TimerResult
import hr.brushy.app.reminders.NoOpReminderScheduler
import hr.brushy.app.testing.FakeClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.robolectric.Shadows.shadowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalDateTime

@RunWith(AndroidJUnit4::class)
class BrushyNavigationTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val tmp = TemporaryFolder()

    private val haptics = RecordingHaptics()
    private val clock = FakeClock.at(LocalDateTime.parse("2026-12-01T08:00"))
    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val requests = Channel<Unit>(Channel.CONFLATED)
    private lateinit var container: AppContainer
    private lateinit var nav: NavHostController

    @Before fun setUp() {
        val context = compose.activity.applicationContext
        val file = tmp.root.resolve("settings.preferences_pb")
        container = AppContainer(
            context, clock, BrushyDatabase.inMemory(context),
            PreferenceDataStoreFactory.create(scope = storeScope) { file },
            NoOpReminderScheduler,
        )
        runBlocking {
            container.settingsRepository.setTutorialDone()
        }
    }

    @After fun tearDown() {
        compose.activityRule.scenario.moveToState(Lifecycle.State.DESTROYED)
        storeScope.cancel()
        container.database.close()
    }

    private fun launch(onboardingDone: Boolean = true) {
        if (onboardingDone) runBlocking { container.settingsRepository.setOnboardingDone() }
        val openTimer = requests.receiveAsFlow()
        compose.setContent {
            nav = rememberNavController()
            BrushyTheme {
                CompositionLocalProvider(LocalAppContainer provides container, LocalHaptics provides haptics) {
                    BrushyNavHost(container, onboardingDone, openTimer, nav)
                }
            }
        }
        compose.waitForIdle()
    }

    private fun brush() = runBlocking {
        val start = clock.now()
        container.brushingActivity.execute(TimerResult(start, start.plusSeconds(120), 120, 4, true))
        Unit
    }

    private inline fun <reified T : Route> awaitRoute() {
        compose.waitUntil(5_000) {
            compose.runOnIdle { nav.currentDestination?.hasRoute<T>() == true }
        }
    }

    @Test fun brushingEndPlaysBedtimePatternOnce() {
        launch()
        compose.runOnIdle { nav.navigate(Route.TimerEnd(0, false, ending = BrushingEnding.BEDTIME)) }
        awaitRoute<Route.TimerEnd>()
        // The spit card comes first and moves on by itself after 3 s.
        compose.waitUntil(6_000) { haptics.patterns.contains(HapticPattern.BRUSHING_DONE) }
        compose.runOnIdle {
            assertEquals(
                listOf(RecordingHaptics.Play(HapticPattern.BRUSHING_DONE, 0f, HapticMood.EVENING, false)),
                haptics.plays.filter { it.pattern == HapticPattern.BRUSHING_DONE },
            )
        }
    }

    @Test fun correctQuizAnswerPlaysCorrect() = assertQuizAnswerFeedback(correct = true)

    @Test fun wrongQuizAnswerPlaysWrongOnce() = assertQuizAnswerFeedback(correct = false)

    private fun assertQuizAnswerFeedback(correct: Boolean) {
        val level = container.content.quiz.chapters.first().levels.first()
        val question = level.questions.first()
        val answer = question.answers.first { (it.id == question.correct) == correct }
        val expected = if (correct) HapticPattern.CORRECT else HapticPattern.WRONG
        launch()
        compose.runOnIdle { nav.navigate(Route.QuizSession(level.id)) }
        compose.waitUntil(5_000) { compose.onAllNodesWithText(answer.label).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(answer.label).performClick()
        compose.runOnIdle {
            assertEquals(listOf(expected), haptics.patterns.filter { it == HapticPattern.CORRECT || it == HapticPattern.WRONG })
        }
    }

    @Test fun backFromAddChildAllowsSettingAndConfirmingPinAgain() {
        launch(onboardingDone = false)
        compose.runOnIdle { nav.navigate(Route.PinSetup) }
        fun enterPin() { "1234".forEach { compose.onNodeWithText(it.toString()).performClick() } }

        repeat(2) { attempt ->
            awaitRoute<Route.PinSetup>()
            enterPin()
            awaitRoute<Route.PinConfirm>()
            enterPin()
            awaitRoute<Route.AddChild>()
            if (attempt == 0) compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        }
    }

    @Test fun brokenStreakWaitsForItsFirstData() {
        val delayedStreak = Channel<StreakInfo>(Channel.CONFLATED)
        val vm = compose.runOnIdle { StreakBrokenViewModel(container.streakRepair, delayedStreak.receiveAsFlow()) }
        assertTrue(vm.ui.value.streakBreak == null && vm.ui.value.week == null)

        val week = List(7) { if (it == 1) DayMark.DONE else DayMark.EMPTY }
        runBlocking { delayedStreak.send(StreakInfo(1, week)) }
        compose.waitUntil(5_000) { vm.ui.value.week == week }
        delayedStreak.close()
    }

    @Test fun startShowsUndismissedBreak() {
        brush()
        clock.setLocal(LocalDateTime.parse("2026-12-03T08:00"))
        launch()
        awaitRoute<Route.Dashboard>()
        val previous = compose.activity.resources.getQuantityString(R.plurals.dashboard_streak_stopped, 1, 1)
        compose.waitUntil(5_000) { compose.onNodeWithText(previous).isDisplayed() }
    }

    @Test fun resumeFromLabStaysOnLabUntilChildReturnsHome() {
        brush()
        launch()
        compose.runOnIdle { nav.navigate(Route.Lab) }
        awaitRoute<Route.Lab>()
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        clock.setLocal(LocalDateTime.parse("2026-12-03T08:00"))
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        awaitRoute<Route.Lab>()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.nav_home)).performClick()
        awaitRoute<Route.Dashboard>()
        val previous = compose.activity.resources.getQuantityString(R.plurals.dashboard_streak_stopped, 1, 1)
        compose.waitUntil(5_000) { compose.onNodeWithText(previous).isDisplayed() }
    }

    @Test fun reminderOpensTimerAndBackStackReturnsToDashboard() {
        brush()
        clock.setLocal(LocalDateTime.parse("2026-12-03T08:00"))
        launch()
        compose.runOnIdle { nav.navigate(Route.Lab) }
        assertTrue(requests.trySend(Unit).isSuccess)
        awaitRoute<Route.Timer>()
        compose.onNodeWithText(compose.activity.getString(R.string.timer_ready_start)).performScrollTo().assertIsDisplayed()
        fun View.keepsDisplayOn(): Boolean =
            keepScreenOn || (this is ViewGroup && children.any { it.keepsDisplayOn() })
        compose.runOnIdle {
            assertTrue(compose.activity.window.decorView.keepsDisplayOn())
            nav.popBackStack()
        }
        awaitRoute<Route.Dashboard>()
    }
    @Test fun childTabsShowSelectionAndShareTheCoinAndStreakActions() {
        launch()
        fun control(id: Int) = compose.onNodeWithContentDescription(compose.activity.getString(id))
        control(R.string.nav_home).assertIsSelected()
        control(R.string.cd_nav_lab).performClick()
        awaitRoute<Route.Lab>()
        control(R.string.cd_nav_lab).assertIsSelected()
        compose.runOnIdle { assertEquals(listOf(HapticPattern.TAB), haptics.patterns) }
        control(R.string.nav_home).assertIsNotSelected()
        control(R.string.cd_close).assertDoesNotExist()
        control(R.string.cd_streak).performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.child_info_close)).performClick()
        control(R.string.cd_zubici).performClick()
        awaitRoute<Route.Shop>()
        control(R.string.brushy_title).assertIsSelected()
        control(R.string.cd_zubici).performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.shop_savings_title)).assertIsDisplayed()
    }

    @Test fun tappingTheDomAvatarOpensMojBrushyAndTheShopOnlySells() {
        launch()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.cd_avatar)).performClick()
        awaitRoute<Route.MojBrushy>()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.brushy_title)).assertIsSelected()
        // The shop tile ends the wardrobe row: scroll the page to the card below it, then the row.
        compose.onNodeWithText(compose.activity.getString(R.string.brushy_golden_title)).performScrollTo()
        compose.onNodeWithText(compose.activity.getString(R.string.brushy_shop)).performScrollTo().performClick()
        awaitRoute<Route.Shop>()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        awaitRoute<Route.MojBrushy>()
        runBlocking { assertTrue(container.settingsRepository.current().avatarHintShown) }
    }

    @Test fun eveningBrushingEndsOnTheSleepScreenUnlessTheParentTurnsItOff() {
        launch()
        clock.setLocal(LocalDateTime.parse("2026-12-01T20:30"))
        brush()
        compose.runOnIdle { nav.navigate(Route.TimerEnd(100, true, ending = BrushingEnding.BEDTIME)) }
        awaitRoute<Route.TimerEnd>()
        compose.onNodeWithText(compose.activity.getString(R.string.timer_spit_reminder)).performTouchInput { click() }
        compose.onNodeWithText(compose.activity.getString(R.string.timer_goodnight)).performScrollTo().performClick()
        awaitRoute<Route.Bedtime>()
        compose.onNodeWithText(compose.activity.getString(R.string.timer_morning_return)).assertIsDisplayed()

        runBlocking { container.settingsRepository.setBedtimeEnding(false) }
        compose.runOnIdle { nav.navigate(Route.TimerEnd(0, false, ending = BrushingEnding.BEDTIME)) }
        awaitRoute<Route.TimerEnd>()
        compose.onNodeWithText(compose.activity.getString(R.string.timer_spit_reminder)).performTouchInput { click() }
        compose.onNodeWithText(compose.activity.getString(R.string.timer_goodnight)).performScrollTo().performClick()
        awaitRoute<Route.Dashboard>()
    }

    @Test fun labResultSystemBackRestoresTheCategoryAndScroll() {
        launch()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.cd_nav_lab)).performClick()
        awaitRoute<Route.Lab>()
        compose.onNodeWithText(compose.activity.getString(R.string.lab_meals))
            .performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        val food = compose.onNodeWithText("Piletina s mlincima")
        val atTop = food.getUnclippedBoundsInRoot()
        food.performScrollTo()
        val before = food.getUnclippedBoundsInRoot()
        assertNotEquals(atTop.top, before.top)
        food.performSemanticsAction(SemanticsActions.OnClick)
        awaitRoute<Route.LabFood>()

        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        awaitRoute<Route.Lab>()
        compose.onNodeWithText(compose.activity.getString(R.string.lab_back_categories)).assertExists()
        compose.onNodeWithText(compose.activity.getString(R.string.lab_meals)).assertExists()
        food.assertIsDisplayed()
        assertEquals(before, food.getUnclippedBoundsInRoot())

        food.performSemanticsAction(SemanticsActions.OnClick)
        awaitRoute<Route.LabFood>()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.cd_lab_back)).performClick()
        awaitRoute<Route.Lab>()
        assertEquals(before, food.getUnclippedBoundsInRoot())

        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        awaitRoute<Route.Dashboard>()
    }

    @Test fun labResultSystemBackRestoresTheSearchQuery() {
        runBlocking { container.profileRepository.save("Ana", 2016) }
        launch()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.cd_nav_lab)).performClick()
        awaitRoute<Route.Lab>()
        val fieldLabel = compose.activity.getString(R.string.cd_lab_food_field)
        val field = compose.onNodeWithContentDescription(fieldLabel, useUnmergedTree = true)
        compose.waitUntil(5_000) {
            compose.onAllNodesWithContentDescription(fieldLabel, useUnmergedTree = true).fetchSemanticsNodes().size == 1
        }
        field.performScrollTo().performTextInput("cokolada")
        compose.onNodeWithText(compose.activity.getString(R.string.lab_search))
            .performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        awaitRoute<Route.LabFood>()

        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        awaitRoute<Route.Lab>()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithContentDescription(fieldLabel, useUnmergedTree = true).fetchSemanticsNodes().size == 1
        }
        field.assert(hasText("cokolada"))
    }

    @Test fun labTabOnAFoodReturnsToTheCategory() {
        launch()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.cd_nav_lab)).performClick()
        awaitRoute<Route.Lab>()
        compose.onNodeWithText(compose.activity.getString(R.string.lab_fruit)).performClick()
        compose.onNodeWithText("Jabuka").performClick()
        awaitRoute<Route.LabFood>()

        compose.onNodeWithContentDescription(compose.activity.getString(R.string.cd_nav_lab)).performClick()
        awaitRoute<Route.Lab>()
        compose.onNodeWithText(compose.activity.getString(R.string.lab_back_categories)).assertExists()
        compose.onNodeWithText("Jabuka").assertExists()
    }

    @Test fun labResultHomeReturnsToDashboard() {
        launch()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.cd_nav_lab)).performClick()
        awaitRoute<Route.Lab>()
        compose.onNodeWithText(compose.activity.getString(R.string.lab_fruit)).performClick()
        compose.onNodeWithText("Jabuka").performClick()
        awaitRoute<Route.LabFood>()

        compose.onNodeWithContentDescription(compose.activity.getString(R.string.nav_home)).performClick()
        awaitRoute<Route.Dashboard>()
    }

    @Test fun dentistStoryOpensFromDashboardAndReturnsAfterFivePages() {
        runBlocking { container.settingsRepository.setDentistDate(LocalDate.of(2026, 12, 8)) }
        launch()
        fun text(id: Int) = compose.onNodeWithText(compose.activity.getString(id))
        val card = text(R.string.dentist_story_title)
        compose.waitUntil(5_000) { compose.onAllNodesWithText(compose.activity.getString(R.string.dentist_story_title)).fetchSemanticsNodes().isNotEmpty() }
        // A scrolled-to card can end under the floating bottom bar, so click through semantics.
        card.performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        awaitRoute<Route.DentistStory>()
        repeat(4) { text(R.string.dentist_story_next).performScrollTo().performClick() }
        text(R.string.dentist_story_done).performScrollTo().performClick()
        awaitRoute<Route.Dashboard>()
    }

    @Test fun dentistSummaryUsesTheParentWindowProtection() {
        runBlocking {
            container.settingsRepository.setPin("1234")
            container.parentSettings.unlock("1234")
        }
        launch()
        compose.runOnIdle { nav.navigate(Route.ParentPanel) }
        awaitRoute<Route.ParentPanel>()
        val title = compose.activity.getString(R.string.dentist_summary_title)
        compose.onNodeWithText(title).performScrollTo().performClick()
        val period = compose.activity.getString(R.string.dentist_summary_period)
        compose.waitUntil(5_000) { compose.onNodeWithText(period).isDisplayed() }
        compose.runOnIdle {
            assertTrue(compose.activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
        }
    }

    @Test fun confirmedWipeRestartsAtWelcome() {
        runBlocking {
            container.settingsRepository.setPin("1234")
            container.parentSettings.unlock("1234")
        }
        launch()
        compose.runOnIdle { nav.navigate(Route.ParentPanel) }
        awaitRoute<Route.ParentPanel>()
        compose.onNodeWithText(compose.activity.getString(R.string.parent_privacy_tab)).performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.parent_delete)).performScrollTo().performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.parent_delete_continue)).performClick()
        "1234".forEach { compose.onNodeWithText(it.toString()).performClick() }
        awaitRoute<Route.Welcome>()
        assertTrue(runBlocking { !container.settingsRepository.current().onboardingDone })
    }

    @Test fun parentGateAndPanelReturnToDom() {
        runBlocking { container.settingsRepository.setPin("1234") }
        launch()
        fun text(id: Int) = compose.onNodeWithText(compose.activity.getString(id))
        fun openParentGate() {
            // Room can resize Dom while the link is being scrolled into view.
            text(R.string.dashboard_for_parents).performSemanticsAction(SemanticsActions.OnClick)
        }

        openParentGate()
        awaitRoute<Route.ParentPinGate>()
        text(R.string.parent_gate_home).performClick()
        awaitRoute<Route.Dashboard>()

        openParentGate()
        awaitRoute<Route.ParentPinGate>()
        "1234".forEach { compose.onNodeWithText(it.toString()).performClick() }
        awaitRoute<Route.ParentPanel>()
        text(R.string.parent_controls).performClick()
        text(R.string.parent_pro_brushing).performScrollTo().assertIsDisplayed()
        text(R.string.parent_brushing_sound).performScrollTo().assertIsDisplayed()
        text(R.string.parent_brushing_voice).performScrollTo().assertIsDisplayed()
        text(R.string.parent_haptics).performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        // The save starts on the main looper and finishes on DataStore's own thread, so wait in real time.
        compose.waitUntil(5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            runBlocking { !container.settingsRepository.current().hapticsEnabled }
        }
        compose.runOnIdle { assertEquals(HapticPattern.TOGGLE_OFF, haptics.patterns.last()) }
        text(R.string.back_label).performClick()
        awaitRoute<Route.Dashboard>()
    }

    @Test fun parentScreensWithoutAnOpenSessionGoToThePinGate() {
        runBlocking { container.settingsRepository.setPin("1234") }
        launch()
        // Reached without the gate (e.g. restored after process death): nothing is shown, the gate is.
        compose.runOnIdle { nav.navigate(Route.StoredData) }
        awaitRoute<Route.ParentPinGate>()
        compose.runOnIdle { nav.navigate(Route.ParentPanel) }
        awaitRoute<Route.ParentPinGate>()
    }

    @Test fun leavingTheAppLocksAnOpenParentPanel() {
        runBlocking {
            container.settingsRepository.setPin("1234")
            container.parentSettings.unlock("1234")
        }
        launch()
        compose.runOnIdle { nav.navigate(Route.ParentPanel) }
        awaitRoute<Route.ParentPanel>()
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        container.parentSettings.endSession() // what BrushyApp does when the process goes to the background
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        awaitRoute<Route.ParentPinGate>()
    }

    @Test fun parentAndPinScreensAreSecureWindows() {
        runBlocking { container.settingsRepository.setPin("1234") }
        launch()
        fun secure() = compose.runOnIdle {
            compose.activity.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE != 0
        }
        assertTrue(!secure())
        compose.runOnIdle { nav.navigate(Route.ParentPinGate) }
        awaitRoute<Route.ParentPinGate>()
        assertTrue(secure())
        compose.runOnIdle { nav.popBackStack() }
        awaitRoute<Route.Dashboard>()
        compose.waitUntil(5_000) { !secure() }
    }
}
