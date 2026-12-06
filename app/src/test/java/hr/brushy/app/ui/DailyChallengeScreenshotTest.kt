package hr.brushy.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.content.Food
import hr.brushy.app.feature.daily.DailySwipeContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Pitanje dana "Prijatelj ili neprijatelj?" on the owner's phone size (360×806 dp). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h806dp-xhdpi")
class DailyChallengeScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val cards = listOf(
        Food("apple", "Jabuka", score = 8, icon = "apple", comment = "Hrskava jabuka tjera slinu, a nakon nje popij vodu, jer je malo kisela."),
        Food("honey", "Med", score = 1, icon = "u1f36f", comment = "Med je ljepljiv i pun šećera, pa poslije njega popij vodu."),
    )

    private fun shot(chosen: Boolean?, fontScale: Float = 1f, onChoose: (Boolean) -> Unit = {}) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                BrushyTheme { DailySwipeContent(cards, 0, chosen, onChoose, {}, {}, animate = false) }
            }
        }
        compose.mainClock.advanceTimeBy(100)
        compose.onRoot().captureRoboImage()
    }

    @Test fun swipeStart() {
        var picked: Boolean? = null
        shot(null) { picked = it }
        compose.onNodeWithText("PRIJATELJ").performClick()
        assertEquals(true, picked)
    }

    @Test fun swipeRight() {
        shot(true)
        compose.onNodeWithText("Točno!  To je prijatelj zubima.").assertIsDisplayed()
    }

    @Test fun swipeWrongLargeText() = shot(false, fontScale = 1.3f)
}
