package hr.brushy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.mascot.MascotCrop
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.mascot.CosmeticCategory.BELT
import hr.brushy.app.domain.mascot.CosmeticCategory.BRUSH
import hr.brushy.app.domain.mascot.CosmeticCategory.CAPE
import hr.brushy.app.domain.mascot.CosmeticCategory.CROWN
import hr.brushy.app.domain.mascot.CosmeticCategory.EFFECT
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Every form × the Art department's proof loadouts (cf. assets-source/processed/proof_cosmetics.png). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1000dp-h1360dp-mdpi")
class MascotGalleryScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val forms = (1..8).map { MascotForm.Level(it) } + MascotForm.Golden

    private val loadouts = listOf(
        Loadout(),
        Loadout(mapOf(CAPE to "cape_plavi", BELT to "belt_broncani", CROWN to "crown_cvijece", EFFECT to "fx_iskrice")),
        Loadout(mapOf(CAPE to "cape_zvjezdani", BELT to "belt_srebrni", CROWN to "crown_klasicna", BRUSH to "brush_elektricna", EFFECT to "fx_ledeni_prah")),
        Loadout(mapOf(CAPE to "cape_vatreni", BELT to "belt_zlatni", CROWN to "crown_ledena", BRUSH to "brush_vatrena", EFFECT to "fx_vatreni_prsten")),
        Loadout(mapOf(CAPE to "cape_galakticki", BELT to "belt_dijamantni", CROWN to "crown_dijamantna", BRUSH to "brush_rainbow", EFFECT to "fx_rainbow_aura")),
        Loadout(mapOf(CAPE to "cape_zeleni", BRUSH to "brush_ledena")),
    )

    @Test fun mascotGallery() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BrushyTheme {
                Column(Modifier.background(Color.White)) {
                    forms.forEach { form ->
                        Row {
                            Text(if (form is MascotForm.Level) "L${form.level}" else "Golden", Modifier.width(60.dp), fontSize = 10.sp)
                            loadouts.forEachIndexed { i, loadout ->
                                Box(Modifier.size(140.dp, 150.dp).background(if (i % 2 == 1) BrushyColors.SkyGradientBottom else Color.White)) {
                                    MascotRenderer(form, Modifier.size(140.dp, 150.dp), loadout, crop = MascotCrop.WithEffects, animateEffects = false)
                                }
                            }
                            Box(Modifier.size(100.dp).clip(CircleShape).background(BrushyColors.CyanLight)) {
                                MascotRenderer(form, Modifier.size(100.dp), loadouts[2], crop = MascotCrop.Avatar, animateEffects = false)
                            }
                        }
                    }
                }
            }
        }
        compose.onRoot().captureRoboImage()
    }

    /** Every form mid-blink (0.65 s into its life cycle), full and in the dashboard circle, bare and dressed. */
    @Test fun mascotBlink() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BrushyTheme {
                Column(Modifier.background(Color.White)) {
                    listOf(loadouts[0], loadouts[1]).forEach { loadout ->
                        Row {
                            forms.forEach { form ->
                                Column {
                                    MascotRenderer(form, Modifier.size(110.dp, 120.dp), loadout)
                                    Box(Modifier.size(110.dp).clip(CircleShape).background(BrushyColors.CyanLight)) {
                                        MascotRenderer(form, Modifier.size(110.dp), loadout, crop = MascotCrop.Avatar)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(650)
        compose.onRoot().captureRoboImage()
    }
}
