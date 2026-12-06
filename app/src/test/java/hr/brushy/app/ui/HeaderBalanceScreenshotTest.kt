package hr.brushy.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.theme.BrushyTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The Zubići number must show in full in the dashboard header (with the avatar and the taller chips
 * Dom uses) and in the plain header of the other tabs, at any balance and font scale (owner's phone: 360x806).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h806dp-xhdpi")
class HeaderBalanceScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val balances = listOf(2, 20, 200, 2000, 20000)

    /** Same arguments as DashboardScreen's header. */
    @Composable
    private fun DomHeader(balance: Int) = DashboardHeader(
        streak = 3, balance = balance,
        streakChipModifier = Modifier.height(52.dp).widthIn(min = 108.dp),
        balanceChipModifier = Modifier.height(52.dp).widthIn(min = 108.dp),
        bandHeight = 82.dp, avatarSize = 148.dp,
    ) { Box(Modifier) }

    @Composable
    private fun TabHeader(balance: Int) = DashboardHeader(3, balance)

    private fun shoot(fontScale: Float, header: @Composable (Int) -> Unit) {
        compose.setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                    Column { balances.forEach { header(it) } }
                }
            }
        }
    }

    /** Every balance gets all the width its digits need, on one line (the text is never cut off). */
    private fun assertAllShown() {
        balances.forEach { b ->
            val nodes = compose.onAllNodesWithText(b.toString()).fetchSemanticsNodes()
            assertTrue("$b not shown", nodes.isNotEmpty())
            nodes.forEach { node ->
                val layout = mutableListOf<TextLayoutResult>()
                node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layout)
                val result = layout.single()
                val needed = result.multiParagraph.maxIntrinsicWidth
                assertTrue("$b is cut: its chip gives it ${node.size.width}px of the $needed it needs", node.size.width >= needed)
                assertEquals(1, result.lineCount)
            }
        }
    }

    @Test fun dashboardHeaderShowsFullBalance() {
        shoot(1f) { DomHeader(it) }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/header-dashboard-1x.png")
        assertAllShown()
    }

    @Test fun dashboardHeaderShowsFullBalanceAtFontScale13() {
        shoot(1.3f) { DomHeader(it) }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/header-dashboard-1_3x.png")
        assertAllShown()
    }

    @Test fun tabHeaderShowsFullBalance() {
        shoot(1.3f) { TabHeader(it) }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/header-tab-1_3x.png")
        assertAllShown()
    }
}
