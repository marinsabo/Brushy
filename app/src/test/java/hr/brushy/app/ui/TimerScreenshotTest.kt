package hr.brushy.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.timer.BrushingSurface
import hr.brushy.app.domain.timer.Quadrant
import hr.brushy.app.feature.timer.BedtimeContent
import hr.brushy.app.feature.timer.TimerReadyContent
import hr.brushy.app.feature.timer.TimerRunningContent
import hr.brushy.app.feature.timer.TimerUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Timer states vs `Timer-ongoing.webp` / `Timer-end.webp` (390 dp wide, same aspect as the exports). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h847dp-xhdpi")
class TimerScreenshotTest {
    @get:Rule val compose = createComposeRule()

    /** As in the export: 1:30 left, first quadrant brushed (+25, sparkling), title still on it. */
    @Test fun timerRunningQuadrant1() {
        compose.mainClock.autoAdvance = false
        val ui = TimerUiState(
            quadrant = Quadrant.UPPER_RIGHT, completedQuadrants = 1, quadrantProgress = 1f,
            remainingSec = 90, progress = 0.25f, pendingZubici = 25,
        )
        compose.setContent { BrushyTheme { TimerRunningContent(ui, onQuit = {}, onTogglePause = {}, animate = false) } }
        compose.onRoot().captureRoboImage()
    }

    /** A 360×640 hand-me-down phone: the circle shrinks to fit and stays round. */
    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun timerRunningSmallPhone() {
        compose.mainClock.autoAdvance = false
        val ui = TimerUiState(
            quadrant = Quadrant.UPPER_LEFT, completedQuadrants = 1, quadrantProgress = 0.4f,
            remainingSec = 78, progress = 0.35f, pendingZubici = 25,
        )
        compose.setContent { BrushyTheme { TimerRunningContent(ui, onQuit = {}, onTogglePause = {}, animate = false) } }
        compose.onRoot().captureRoboImage()
    }

    /** A second brushing in the same slot: a tick instead of coins that would never be paid. */
    /** Pro pranje: the outline marks only the inner side of the lower-left teeth; the rest of the mouth is dimmed. */
    @Test fun proInnerLowerLeft() {
        compose.mainClock.autoAdvance = false
        val ui = TimerUiState(
            quadrant = Quadrant.LOWER_LEFT, completedQuadrants = 3, quadrantProgress = 0.6f,
            remainingSec = 22, progress = 0.82f, pendingZubici = 75, surface = BrushingSurface.INNER,
        )
        compose.setContent { BrushyTheme { TimerRunningContent(ui, onQuit = {}, onTogglePause = {}, animate = false) } }
        compose.onRoot().captureRoboImage()
    }

    /** Pro pranje's last 10 s: every bite edge is outlined and nothing is dimmed. */
    @Test fun proFinish() {
        compose.mainClock.autoAdvance = false
        val ui = TimerUiState(
            quadrant = Quadrant.LOWER_LEFT, completedQuadrants = 4, quadrantProgress = 1f,
            remainingSec = 6, progress = 0.95f, pendingZubici = 100, surface = BrushingSurface.FINISH,
        )
        compose.setContent { BrushyTheme { TimerRunningContent(ui, onQuit = {}, onTogglePause = {}, animate = false) } }
        compose.onRoot().captureRoboImage()
    }

    @Test fun timerRunningRewardAlreadyTaken() {
        compose.mainClock.autoAdvance = false
        val ui = TimerUiState(
            quadrant = Quadrant.UPPER_LEFT, completedQuadrants = 1, quadrantProgress = 0.4f,
            remainingSec = 78, progress = 0.35f, rewardTaken = true,
        )
        compose.setContent { BrushyTheme { TimerRunningContent(ui, onQuit = {}, onTogglePause = {}, animate = false) } }
        compose.onRoot().captureRoboImage()
    }

    @Test fun readyChecklist() {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { TimerReadyContent(countdown = null, look = null, onStart = {}, onQuit = {}) } }
        compose.onNodeWithText("Četkica").performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.onRoot().captureRoboImage()
    }

    /** The 3–2–1: the number sits where KRENI! was and nothing else moves. */
    @Test fun readyCountdown() {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { TimerReadyContent(countdown = 2, look = null, onStart = {}, onQuit = {}) } }
        compose.onRoot().captureRoboImage()
    }

    /** A 360×640 phone: everything still fits without scrolling. */
    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun readyChecklistSmallPhone() {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { TimerReadyContent(countdown = null, look = null, onStart = {}, onQuit = {}) } }
        compose.onRoot().captureRoboImage()
    }

    @Test fun timerRunningPausedMidQuadrant3() {
        compose.mainClock.autoAdvance = false
        val ui = TimerUiState(
            quadrant = Quadrant.LOWER_RIGHT, completedQuadrants = 2, quadrantProgress = 0.5f,
            remainingSec = 45, progress = 0.625f, pendingZubici = 50, paused = true,
        )
        compose.setContent { BrushyTheme { TimerRunningContent(ui, onQuit = {}, onTogglePause = {}, animate = false) } }
        compose.onRoot().captureRoboImage()
    }

    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun timerRightSideHintFontScale135() = rightSideHint(1.35f)

    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun timerRightSideHintFontScale200() = rightSideHint(2f)

    private fun rightSideHint(fontScale: Float) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                BrushyTheme {
                    TimerRunningContent(TimerUiState(showSideHint = true), onQuit = {}, onTogglePause = {}, animate = false)
                }
            }
        }
        compose.onNodeWithText("Tvoja desna strana →").assertIsDisplayed()
        compose.onRoot().captureRoboImage()
    }

    @Test fun bedtime() {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { BedtimeContent("Mia", onClose = {}) } }
        compose.onRoot().captureRoboImage()
    }
}
