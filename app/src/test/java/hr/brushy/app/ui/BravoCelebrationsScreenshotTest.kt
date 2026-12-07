package hr.brushy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.components.Confetti
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.feature.streak.BravoCelebrationThumbnail
import hr.brushy.app.feature.streak.BravoCelebrations
import hr.brushy.app.feature.streak.BravoContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The BRAVO celebrations (PRODUCT_SPEC §10): the burst pieces, mid-burst, and the loudest outfit on BRAVO. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h1000dp-mdpi")
class BravoCelebrationsScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val ids = listOf("bravo_zvjezdice", "bravo_srca", "bravo_mjehurici", "bravo_zlatni", "bravo_trakice")

    @Composable
    private fun Bursts(animate: Boolean) {
        Column(Modifier.background(BrushyColors.Cyan)) {
            ids.forEach { id ->
                Box(Modifier.size(330.dp, 170.dp), contentAlignment = Alignment.Center) {
                    Confetti(Modifier.fillMaxWidth(0.87f).fillMaxHeight(), animate = animate, burstMillis = 1_000, piece = BravoCelebrations.piece(id))
                    MascotRenderer(MascotForm.Level(3), Modifier.fillMaxHeight(), animateEffects = false)
                }
            }
        }
    }

    @Test fun celebrationsSettled() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BrushyTheme {
                Column {
                    Bursts(animate = false)
                    Row(Modifier.background(BrushyColors.Cyan)) { ids.forEach { BravoCelebrationThumbnail(it, Modifier.size(52.dp)) } }
                }
            }
        }
        compose.onRoot().captureRoboImage()
    }

    @Test fun celebrationsMidBurst() {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { Bursts(animate = true) } }
        compose.mainClock.advanceTimeBy(400)
        compose.onRoot().captureRoboImage()
    }

    /**
     * Worst case: the busiest effect, cape, crown, brush and a celebration together on BRAVO, mid-burst.
     * If this reads as busy, the outfit rules in PRODUCT_SPEC §10 are broken.
     */
    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun loudestOutfitOnBravoStaysCalm() {
        compose.mainClock.autoAdvance = false
        val loadout = Loadout(
            mapOf(
                CosmeticCategory.EFFECT to "fx_planeti", CosmeticCategory.CAPE to "cape_galakticki",
                CosmeticCategory.CROWN to "crown_dijamantna", CosmeticCategory.BRUSH to "brush_raketa",
                CosmeticCategory.CELEBRATION to "bravo_trakice", CosmeticCategory.FRAME to "frame_portal",
            ),
        )
        compose.setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalMascotLook provides MascotLook(6, MascotForm.Level(6), loadout)) {
                    BravoContent(4, 100, "Super jutro! Vidimo se večeras 🌙", "NASTAVI", onContinue = {}, today = {})
                }
            }
        }
        compose.mainClock.advanceTimeBy(500)
        compose.onRoot().captureRoboImage()
    }
}
