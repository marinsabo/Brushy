package hr.brushy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotContext
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.MascotMoodResolver
import hr.brushy.app.feature.streak.BravoCelebration
import hr.brushy.app.feature.streak.BravoCelebrationThumbnail
import hr.brushy.app.feature.streak.BravoContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The five shop BRAVO celebrations (PRODUCT_SPEC §10): settled, mid-show and in the real BRAVO screen. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h1000dp-mdpi")
class BravoCelebrationsScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val ids = listOf("bravo_skrinja", "bravo_vulkan", "bravo_puf", "bravo_lansiranje", "bravo_stadion")

    @Composable
    private fun Stages(animate: Boolean) {
        Column(Modifier.background(BrushyColors.Cyan)) {
            ids.forEach { id ->
                BravoCelebration(id, Modifier.size(330.dp, 170.dp), animate = animate) {
                    MascotRenderer(mood = MascotMoodResolver.resolve(MascotContext.REWARD), modifier = Modifier.fillMaxHeight(), animateEffects = false)
                }
            }
        }
    }

    @Test fun celebrationsSettled() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BrushyTheme {
                Column {
                    Stages(animate = false)
                    Row(Modifier.background(BrushyColors.Cyan)) { ids.forEach { BravoCelebrationThumbnail(it) } }
                }
            }
        }
        compose.onRoot().captureRoboImage()
    }

    @Test fun celebrationsMidShow() {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { Stages(animate = true) } }
        compose.mainClock.advanceTimeBy(600)
        compose.onRoot().captureRoboImage()
    }

    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun bravoWithTreasureChest() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BrushyTheme {
                CompositionLocalProvider(
                    LocalMascotLook provides MascotLook(4, MascotForm.Level(4), Loadout(mapOf(CosmeticCategory.CELEBRATION to "bravo_skrinja"))),
                ) {
                    BravoContent(4, 100, "Super jutro! Vidimo se večeras 🌙", "NASTAVI", onContinue = {}, today = {}, animate = false)
                }
            }
        }
        compose.onRoot().captureRoboImage()
    }
}
