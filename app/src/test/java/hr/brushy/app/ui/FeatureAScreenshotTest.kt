package hr.brushy.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.R
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.time.Slot
import hr.brushy.app.data.repo.BrushingSlots
import hr.brushy.app.core.ui.components.BottomTab
import hr.brushy.app.core.ui.components.BottomNavBar
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.tasks.TaskStatus
import hr.brushy.app.domain.tasks.WeeklyTaskState
import hr.brushy.app.domain.tasks.WeeklyTaskType
import hr.brushy.app.feature.dashboard.DashboardContent
import hr.brushy.app.feature.dashboard.DayPart
import hr.brushy.app.feature.dashboard.DashboardUiState
import hr.brushy.app.feature.onboarding.AddChildContent
import hr.brushy.app.feature.onboarding.AskParentScreen
import hr.brushy.app.feature.onboarding.ChildFormState
import hr.brushy.app.feature.onboarding.NotificationPermissionContent
import hr.brushy.app.feature.onboarding.PinStep
import hr.brushy.app.feature.onboarding.WelcomeScreen
import hr.brushy.app.feature.parent.TermsOfUseScreen
import hr.brushy.app.feature.tutorial.TutorialAnchor
import hr.brushy.app.feature.tutorial.TutorialAnchors
import hr.brushy.app.feature.tutorial.tutorialAnchor
import hr.brushy.app.feature.tutorial.TutorialOverlay
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Screens of Feature Team A (onboarding, dashboard, tutorial) at the design frame size
 * (390×845 dp, xhdpi → 780×1690 px, same scale as the 780 px-wide renders of `/images`).
 * Record with `./gradlew :app:recordRoborazziDebug --tests '*FeatureAScreenshotTest*'`.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h845dp-xhdpi")
class FeatureAScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private fun shot(content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { content() } }
        compose.mainClock.advanceTimeBy(100)
        compose.onRoot().captureRoboImage()
    }

    // Onboarding

    @Test fun welcome() = shot { WelcomeScreen({}, {}) }

    @Test fun askParent() = shot { AskParentScreen({}, {}) }

    @Test fun pinSetup() = shot { PinStep("Postavite roditeljski PIN", 0, null, 0, {}, {}, {}) }

    @Test fun pinSetupTwoDigits() = shot { PinStep("Postavite roditeljski PIN", 2, null, 0, {}, {}, {}) }

    @Test fun pinConfirmMismatch() = shot { PinStep("Ponovite PIN", 0, "PIN-ovi se ne podudaraju", 0, {}, {}, {}) }

    @Test fun addChildEmpty() = shot { AddChild(ChildFormState(currentYear = 2026)) }

    @Test fun addChildFilled() = shot { AddChild(ChildFormState(name = "Ana", birthYear = "2018", termsAccepted = true, currentYear = 2026)) }

    @Test fun addChildInvalid() = shot { AddChild(ChildFormState(name = "Ana3", birthYear = "2005", currentYear = 2026)) }

    @Test fun consentDocuments() = shot { TermsOfUseScreen(onBack = {}, includePrivacyPolicy = true) }

    @Test fun notificationPermission() = shot { NotificationPermissionContent(needsRequest = true, onAllow = {}, onSkip = {}) }

    // Dashboard

    @Test fun dashboard() = shot { DashboardWithNav() }

    @Test fun dashboardLevelOne() = shot {
        DashboardWithNav(state = SAMPLE.copy(avatar = MascotForm.Level(1)))
    }

    @Test fun dashboardTaskDescription() = shot { DashboardWithNav(expanded = WeeklyTaskType.SVEZNALICA) }

    @Test fun dashboardBrushingTaskDescription() = shot {
        val tasks = SAMPLE.tasks.toMutableList()
        tasks[0] = WeeklyTaskState(WeeklyTaskType.CETKAC, 1, TaskStatus.IN_PROGRESS)
        DashboardWithNav(expanded = WeeklyTaskType.CETKAC, state = SAMPLE.copy(tasks = tasks))
    }

    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun dashboardNavFontScale135() = shot {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.35f)) {
            DashboardWithNav()
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun dashboardNavFontScale200() {
        shot {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                DashboardWithNav()
            }
        }
        val task = compose.onNodeWithText("Sveznalica", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val claim = compose.onNodeWithText("PREUZMI", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(task.right < claim.left)
    }

    /** Dom by time of day with a long name, on the owner's phone at normal and large text. */
    @Composable
    private fun DomAt(dayPart: DayPart, greeting: Int, fontScale: Float) {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
            Box(Modifier.fillMaxSize()) {
                DashboardContent(SAMPLE, onOpenShop = {}, onClaim = {}, greeting = context.getString(greeting, "Magdalena"), dayPart = dayPart)
                BottomNavBar(selected = BottomTab.Home, onSelect = {}, modifier = Modifier.align(Alignment.BottomCenter))
            }
        }
    }

    @Test @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun domMorning() = shot { DomAt(DayPart.MORNING, R.string.dashboard_hello_morning, 1f) }

    @Test @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun domMorningLargeText() = shot { DomAt(DayPart.MORNING, R.string.dashboard_hello_morning, 1.35f) }

    @Test @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun domEveningLargeText() = shot { DomAt(DayPart.EVENING, R.string.dashboard_hello_evening, 1.35f) }

    @Test @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun domNight() = shot { DomAt(DayPart.NIGHT, R.string.dashboard_hello_goodnight, 1f) }

    // Tutorial (Dashboard_instruction-1…6)

    @Test fun tutorialStep1() = shot { DashboardWithNav(tutorialStep = 0) }
    @Test fun tutorialStep2() = shot { DashboardWithNav(tutorialStep = 1) }
    @Test fun tutorialStep3() = shot { DashboardWithNav(tutorialStep = 2) }
    @Test fun tutorialStep4() = shot { DashboardWithNav(tutorialStep = 3) }
    @Test fun tutorialStep5() = shot { DashboardWithNav(tutorialStep = 4) }
    @Test fun tutorialStep6() = shot { DashboardWithNav(tutorialStep = 5) }

    /** The owner's phone (360×806 dp): every bubble stays on screen, flipping to the side with room. */
    @Test @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun tutorialStep2SmallPhone() = shot { DashboardWithNav(tutorialStep = 1) }

    @Test @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun tutorialStep3SmallPhone() = shot { DashboardWithNav(tutorialStep = 2) }

    @Test @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun tutorialStep4SmallPhone() = shot { DashboardWithNav(tutorialStep = 3) }

    @Composable
    private fun AddChild(state: ChildFormState) =
        AddChildContent(state, {}, {}, {}, {}, {}, {}, {}, onOpenConsentDocuments = {})

    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun tutorialEndsAboveTheToothbrushAtLargeText() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                    DashboardWithNav(tutorialStep = 0)
                }
            }
        }
        compose.mainClock.advanceTimeBy(100)
        repeat(5) {
            compose.onNodeWithText(context.getString(R.string.tutorial_next)).assertIsDisplayed().performClick()
            compose.mainClock.advanceTimeBy(100)
        }
        compose.onNodeWithText(context.getString(R.string.tutorial_brush_body)).assertIsDisplayed()
        val finish = compose.onNodeWithText(context.getString(R.string.tutorial_finish)).assertIsDisplayed()
        val toothbrush = compose.onNodeWithContentDescription(context.getString(R.string.cd_nav_timer), useUnmergedTree = true)
        assertTrue(finish.getUnclippedBoundsInRoot().bottom < toothbrush.getUnclippedBoundsInRoot().top)
        compose.onRoot().captureRoboImage()
    }

    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun tutorialOffersAQuizWhenTheCurrentSlotIsDone() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        var opened = false
        compose.setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.35f)) {
                    TutorialOverlay(
                        remember { TutorialAnchors() }, onFinish = {}, initialStep = 5,
                        canBrushNow = false, slot = Slot.EVENING, onFirstAction = { opened = true },
                    )
                }
            }
        }
        compose.onNodeWithText(context.getString(R.string.tutorial_quiz_morning)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.tutorial_open_quiz)).assertIsDisplayed().performClick()
        assertTrue(opened)
    }

    /** The dashboard as the nav host draws it: content + bottom nav (+ tutorial overlay). */
    @Composable
    private fun DashboardWithNav(
        expanded: WeeklyTaskType? = null,
        tutorialStep: Int? = null,
        state: DashboardUiState = SAMPLE,
    ) {
        val anchors = remember { TutorialAnchors() }
        Box(Modifier.fillMaxSize()) {
            DashboardContent(state, onOpenShop = {}, onClaim = {}, anchors = anchors, initiallyExpanded = expanded)
            BottomNavBar(
                selected = BottomTab.Home,
                onSelect = {},
                modifier = Modifier.align(Alignment.BottomCenter),
                timerButtonModifier = Modifier.tutorialAnchor(anchors, TutorialAnchor.TIMER_BUTTON),
            )
            if (tutorialStep != null) TutorialOverlay(anchors, onFinish = {}, initialStep = tutorialStep)
        }
    }

    companion object {
        /** Matches `Dashboard.webp`: streak 3, 350 Zubići, P✓ U✓ S— Č✓ P✓ S✓ N🧰, ring 70 %. */
        val SAMPLE = DashboardUiState(
            today = java.time.DayOfWeek.TUESDAY,
            streak = 3,
            balance = 350,
            week = listOf(DayMark.DONE, DayMark.DONE, DayMark.MISSED, DayMark.DONE, DayMark.DONE, DayMark.DONE, DayMark.CHEST),
            slots = BrushingSlots(
                Slot.EVENING,
                mapOf(Slot.MORNING to 100),
                listOf(setOf(Slot.MORNING, Slot.EVENING), setOf(Slot.MORNING)) + List(5) { emptySet() },
            ),
            avatar = MascotForm.Level(3),
            tasks = listOf(
                WeeklyTaskState(WeeklyTaskType.MAJSTOR_KVIZOVA, 1, TaskStatus.IN_PROGRESS),
                WeeklyTaskState(WeeklyTaskType.SVEZNALICA, 1, TaskStatus.COMPLETED),
                WeeklyTaskState(WeeklyTaskType.ISTRAZIVAC, 5, TaskStatus.CLAIMED),
            ),
            ringPercent = 70,
        )
    }
}
