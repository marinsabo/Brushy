package hr.brushy.app.core.haptics

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.R
import hr.brushy.app.core.haptics.HapticPattern.*
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.core.ui.theme.rememberCountUp
import hr.brushy.app.core.ui.theme.rememberProgressFill
import hr.brushy.app.feature.parent.ParentSwitch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class HapticControlsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val recorder = RecordingHaptics()

    @Test fun pressReleaseDisabledAndCancelledUseSharedControlFeedback() {
        compose.setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalHaptics provides recorder) {
                    Column {
                        BrushyButton("Kreni", {})
                        BrushyButton("Zaključano", {}, enabled = false)
                    }
                }
            }
        }
        compose.onNodeWithText("Kreni").performTouchInput { down(center) }
        compose.runOnIdle { assertEquals(listOf(KEY_DOWN), recorder.patterns) }
        compose.onNodeWithText("Kreni").performTouchInput { up() }
        compose.runOnIdle { assertEquals(listOf(KEY_DOWN, KEY_UP), recorder.patterns) }

        compose.onNodeWithText("Zaključano").performTouchInput { down(center); up() }
        compose.runOnIdle { assertEquals(listOf(KEY_DOWN, KEY_UP), recorder.patterns) }

        compose.onNodeWithText("Kreni").performTouchInput {
            down(center)
            moveTo(Offset(-100f, -100f))
            up()
        }
        compose.runOnIdle { assertEquals(listOf(KEY_DOWN, KEY_UP, KEY_DOWN), recorder.patterns) }
    }

    @Test fun labelledParentSwitchSupportsAccessibilityActivation() {
        compose.setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalHaptics provides recorder) {
                    var enabled by remember { mutableStateOf(true) }
                    ParentSwitch(R.string.parent_haptics, enabled, { enabled = it })
                }
            }
        }
        val switch = compose.onNodeWithText(compose.activity.getString(R.string.parent_haptics))
        switch.assertIsOn()
        switch.performSemanticsAction(SemanticsActions.OnClick)
        switch.assertIsOff()
        switch.performSemanticsAction(SemanticsActions.OnClick)
        switch.assertIsOn()
        compose.runOnIdle { assertEquals(listOf(TOGGLE_OFF, TOGGLE_ON), recorder.patterns) }
    }

    @Test fun countUpUsesIncreasingValuesAndFinishesOnce() = checkFill(bar = false)

    @Test fun barFillUsesIncreasingValuesAndFinishesOnce() = checkFill(bar = true)

    @Test fun barOpensAtItsValueWithoutHaptics() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalHaptics provides recorder) { Text(rememberProgressFill(0.6f).toString()) }
        }
        compose.mainClock.advanceTimeBy(1_200)
        compose.onNodeWithText("0.6").assertExists()
        compose.runOnIdle { assertEquals(emptyList<Any>(), recorder.patterns) }
    }

    private fun checkFill(bar: Boolean) {
        compose.mainClock.autoAdvance = false
        var target by mutableStateOf(0f)
        compose.setContent {
            CompositionLocalProvider(LocalHaptics provides recorder) {
                if (bar) Text(rememberProgressFill(target).toString())
                else Text(rememberCountUp(40, delayMillis = 0).toString())
            }
        }
        compose.mainClock.advanceTimeBy(100)
        // A bar only fills (and ticks) when its value grows on screen.
        compose.runOnIdle { target = 0.9f }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_200)
        compose.runOnIdle {
            val ticks = recorder.plays.filter { it.pattern == COUNT_TICK }
            assertTrue(ticks.size in 2..12)
            assertTrue(ticks.zipWithNext().all { (first, next) -> first.value < next.value })
            assertEquals(1, recorder.patterns.count { it == COUNT_DONE })
            assertEquals(COUNT_DONE, recorder.patterns.last())
            assertEquals(bar, recorder.plays.last().bar)
        }
    }
}
