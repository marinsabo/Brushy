package hr.brushy.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.components.BottomNavBar
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.tasks.TaskStatus
import hr.brushy.app.domain.tasks.WeeklyTaskState
import hr.brushy.app.domain.tasks.WeeklyTaskType
import hr.brushy.app.feature.dashboard.DashboardContent
import hr.brushy.app.feature.dashboard.DashboardUiState
import hr.brushy.app.feature.onboarding.AddChildContent
import hr.brushy.app.feature.onboarding.AskParentScreen
import hr.brushy.app.feature.onboarding.ChildFormState
import hr.brushy.app.feature.onboarding.NotificationPermissionContent
import hr.brushy.app.feature.onboarding.PinStep
import hr.brushy.app.feature.onboarding.PrivacyPolicyCard
import hr.brushy.app.feature.onboarding.WelcomeScreen
import hr.brushy.app.feature.tutorial.TutorialAnchors
import hr.brushy.app.feature.tutorial.TutorialOverlay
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

    @Test fun privacyPolicy() = shot { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { PrivacyPolicyCard({}) } }

    @Test fun notificationPermission() = shot { NotificationPermissionContent(needsRequest = true, onAllow = {}, onSkip = {}) }

    // Dashboard

    @Test fun dashboard() = shot { DashboardWithNav() }

    @Test fun dashboardTaskDescription() = shot { DashboardWithNav(expanded = WeeklyTaskType.SVEZNALICA) }

    // Tutorial (Dashboard_instruction-1…6)

    @Test fun tutorialStep1() = shot { DashboardWithNav(tutorialStep = 0) }
    @Test fun tutorialStep2() = shot { DashboardWithNav(tutorialStep = 1) }
    @Test fun tutorialStep3() = shot { DashboardWithNav(tutorialStep = 2) }
    @Test fun tutorialStep4() = shot { DashboardWithNav(tutorialStep = 3) }
    @Test fun tutorialStep5() = shot { DashboardWithNav(tutorialStep = 4) }
    @Test fun tutorialStep6() = shot { DashboardWithNav(tutorialStep = 5) }

    @Composable
    private fun AddChild(state: ChildFormState) =
        AddChildContent(state, {}, {}, {}, {}, {}, {}, {})

    /** The dashboard as the nav host draws it: content + bottom nav (+ tutorial overlay). */
    @Composable
    private fun DashboardWithNav(expanded: WeeklyTaskType? = null, tutorialStep: Int? = null) {
        val anchors = remember { TutorialAnchors() }
        Box(Modifier.fillMaxSize()) {
            DashboardContent(SAMPLE, onOpenShop = {}, onClaim = {}, anchors = anchors, initiallyExpanded = expanded)
            BottomNavBar(selected = null, onSelect = {}, modifier = Modifier.align(Alignment.BottomCenter))
            if (tutorialStep != null) TutorialOverlay(anchors, onFinish = {}, initialStep = tutorialStep)
        }
    }

    companion object {
        /** Matches `Dashboard.webp`: streak 3, 350 Zubići, P✓ U✓ S— Č✓ P✓ S✓ N🧰, ring 70 %. */
        val SAMPLE = DashboardUiState(
            streak = 3,
            balance = 350,
            week = listOf(DayMark.DONE, DayMark.DONE, DayMark.MISSED, DayMark.DONE, DayMark.DONE, DayMark.DONE, DayMark.CHEST),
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
