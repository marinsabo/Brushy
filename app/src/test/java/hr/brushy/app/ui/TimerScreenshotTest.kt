package hr.brushy.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.timer.Quadrant
import hr.brushy.app.feature.timer.TimerEndContent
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

    @Test fun timerEnd100() {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { TimerEndContent(100, onTap = {}, animate = false) } }
        compose.onRoot().captureRoboImage()
    }

    @Test fun timerEndAlreadyEarned() {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { TimerEndContent(0, onTap = {}, animate = false) } }
        compose.onRoot().captureRoboImage()
    }
}
