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
import hr.brushy.app.core.ui.components.AvatarCircle
import hr.brushy.app.core.ui.mascot.ItemThumbnail
import hr.brushy.app.core.ui.mascot.MascotCrop
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.mascot.CosmeticCategory.BELT
import hr.brushy.app.domain.mascot.CosmeticCategory.BRUSH
import hr.brushy.app.domain.mascot.CosmeticCategory.CAPE
import hr.brushy.app.domain.mascot.CosmeticCategory.CROWN
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.CosmeticCategory.EFFECT
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.ShopCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Every form × the Art department's proof loadouts (cf. assets-source/processed/proof_cosmetics.png). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1500dp-h1360dp-mdpi")
class MascotGalleryScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val forms = (1..8).map { MascotForm.Level(it) } + MascotForm.Golden

    private val loadouts = listOf(
        Loadout(),
        Loadout(mapOf(CAPE to "cape_plavi", CROWN to "crown_cvijece", EFFECT to "fx_iskrice")),
        Loadout(mapOf(CAPE to "cape_zvjezdani", CROWN to "crown_klasicna", BRUSH to "brush_elektricna", EFFECT to "fx_iskrice")),
        Loadout(mapOf(CAPE to "cape_galakticki", CROWN to "crown_dijamantna", BRUSH to "brush_rainbow")),
        // Items still without art show the missing-art badge.
        Loadout(mapOf(CAPE to "cape_zeleni", BELT to "belt_zuti", CROWN to "crown_gusarski_sesir")),
        // Brush pictures drawn along each form's brush axis.
        Loadout(mapOf(CAPE to "cape_gusarski", BRUSH to "brush_sablja")),
        Loadout(mapOf(CAPE to "cape_dino", BRUSH to "brush_kost", EFFECT to "fx_dino_tragovi")),
        Loadout(mapOf(BRUSH to "brush_raketa", EFFECT to "fx_planeti")),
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

    /** Shop step 2: every code-drawn effect on L3 and Golden (back + front), and every Dom frame, with their card thumbnails. */
    @Test fun codeEffectsAndFrames() {
        compose.mainClock.autoAdvance = false
        val effects = ShopCatalog.items.filter { it.category == CosmeticCategory.EFFECT && it.id != "fx_iskrice" }
        val frames = ShopCatalog.byCategory(CosmeticCategory.FRAME)
        val capes = listOf("cape_gusarski", "cape_dino", "cape_nindza", "cape_kockasti").map { ShopCatalog.item(it)!! }
        compose.setContent {
            BrushyTheme {
                Column(Modifier.background(Color.White)) {
                    listOf(MascotForm.Level(3), MascotForm.Golden).forEach { form ->
                        Row {
                            effects.forEach { item ->
                                Column(Modifier.background(BrushyColors.SkyGradientBottom)) {
                                    MascotRenderer(form, Modifier.size(140.dp, 150.dp), Loadout().equip(item), crop = MascotCrop.WithEffects, animateEffects = false)
                                    Text(item.name, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                    Row {
                        frames.forEach { item ->
                            Column {
                                AvatarCircle(size = 140.dp, frame = item.id) {
                                    MascotRenderer(MascotForm.Level(3), Modifier.size(140.dp), Loadout(), crop = MascotCrop.Avatar, animateEffects = false)
                                }
                                Text(item.name, fontSize = 10.sp)
                            }
                        }
                    }
                    Row {
                        capes.forEach { item ->
                            listOf(MascotForm.Level(1), MascotForm.Level(6), MascotForm.Golden).forEach { form ->
                                MascotRenderer(form, Modifier.size(80.dp, 86.dp), Loadout().equip(item), animateEffects = false)
                            }
                        }
                    }
                    Row { (effects + frames + capes).forEach { ItemThumbnail(it.id, Modifier.size(52.dp)) } }
                }
            }
        }
        compose.onRoot().captureRoboImage()
    }
}
