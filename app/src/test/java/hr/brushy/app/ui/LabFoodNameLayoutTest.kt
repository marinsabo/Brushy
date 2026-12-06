package hr.brushy.app.ui

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.BrushyLocale
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.content.Food
import hr.brushy.app.data.repo.FoodSuggestions
import hr.brushy.app.feature.lab.LabResultContent
import hr.brushy.app.feature.lab.LabSearchContent
import hr.brushy.app.feature.lab.LabUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class LabFoodNameLayoutTest {
    @get:Rule val compose = createComposeRule()

    private val longestNames = ApplicationProvider.getApplicationContext<Context>().let { context ->
        ContentLoader({ context.assets.open("content/$it") })
            .foods.foods.sortedByDescending { it.name.length }.take(10)
    }

    @Test fun resultNamesFitAtLargeFontScale() {
        val food = mutableStateOf(longestNames.first())
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.35f)) {
                BrushyTheme { LabResultContent(food.value, { DashboardHeader(3, 360) }, {}, animate = false) }
            }
        }

        assertEquals(360.dp, compose.onRoot().getUnclippedBoundsInRoot().right)
        longestNames.forEach {
            compose.runOnIdle { food.value = it }
            assertNameFits(it)
        }
    }

    @Test fun resultTilesFitAtLargeFontScale() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.35f)) {
                BrushyTheme {
                    LabSearchContent(
                        LabUiState(query = "x", results = FoodSuggestions(longestNames)),
                        { DashboardHeader(3, 360) }, {}, {}, {}, {}, {},
                    )
                }
            }
        }

        longestNames.forEach { assertNameFits(it, uppercase = false) }
    }

    private fun assertNameFits(food: Food, uppercase: Boolean = true) {
        val label = if (uppercase) food.name.uppercase(BrushyLocale) else food.name
        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(label, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val layout = layouts.single()
        assertFalse("Text overflow for ${food.name}", layout.hasVisualOverflow)
        assertFalse("Ellipsis for ${food.name}", (0 until layout.lineCount).any(layout::isLineEllipsized))
    }
}
