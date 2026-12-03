package hr.brushy.app.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.R
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.feature.onboarding.WelcomeScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The first screen, role buttons included, fits a 360 × 806 dp phone without scrolling. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h806dp-xhdpi")
class WelcomeLayoutTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test fun ownerFontScaleFitsWithoutScrolling() = assertFits(1.15f)

    @Test fun largeFontScaleFitsWithoutScrolling() = assertFits(1.35f)

    private fun assertFits(fontScale: Float) {
        compose.activityRule.scenario.onActivity { it.enableEdgeToEdge() }
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                BrushyTheme {
                    // Reserve deterministic status and three-button navigation areas on the 806 dp display.
                    Box(Modifier.fillMaxSize().consumeWindowInsets(WindowInsets.systemBars).padding(top = 24.dp, bottom = 48.dp)) {
                        WelcomeScreen(onParent = {}, onChild = {})
                    }
                }
            }
        }
        val viewport = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
        val bounds = viewport.getUnclippedBoundsInRoot()
        val scroll = viewport.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertEquals("Scroll range at font scale $fontScale", 0f, scroll.maxValue(), 0f)
        listOf(R.string.welcome_title, R.string.welcome_who, R.string.welcome_parent, R.string.welcome_child).forEach { id ->
            val label = context.getString(id)
            compose.onNode(hasText(label), useUnmergedTree = true).assertIsDisplayed()
        }
        listOf(R.string.welcome_parent, R.string.welcome_child).forEach { id ->
            val label = context.getString(id)
            val buttons = compose.onAllNodes(hasText(label) and hasClickAction()).fetchSemanticsNodes()
            assertTrue("No button for $label", buttons.isNotEmpty())
            buttons.forEach { node ->
                val button = node.boundsInRoot
                with(compose.density) {
                    assertTrue("Touch target for $label", button.height.toDp() >= 48.dp)
                    assertTrue(
                        "$label ends at ${button.bottom.toDp()}, below the viewport at ${bounds.bottom}",
                        button.top.toDp() >= bounds.top && button.bottom.toDp() <= bounds.bottom,
                    )
                }
            }
        }
    }
}
