package hr.brushy.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.ui.components.AvatarCircle
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.mascot.MascotCrop
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.domain.mascot.CosmeticItem
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.MascotMood
import hr.brushy.app.domain.mascot.ShopCatalog
import hr.brushy.app.feature.shop.ShopUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** One sheet per form. Cells use each surface's crop and relative art slot dimensions. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1024dp-h2350dp-mdpi")
class ShopArtScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test fun level1() = capture(1)
    @Test fun level2() = capture(2)
    @Test fun level3() = capture(3)
    @Test fun level4() = capture(4)
    @Test fun level5() = capture(5)
    @Test fun level6() = capture(6)
    @Test fun level7() = capture(7)
    @Test fun level8() = capture(8)
    @Test fun golden() = capture(8, golden = true)

    private fun capture(level: Int, golden: Boolean = false) {
        compose.mainClock.autoAdvance = false
        val form = MascotForm.of(level, golden)
        val name = if (golden) "golden" else "level_$level"
        compose.setContent {
            BrushyTheme {
                Column(Modifier.background(Color.White)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(name, Modifier.width(128.dp), fontSize = 14.sp)
                        listOf("Shop grid", "Item sheet", "Wardrobe", "Moj Brushy", "Dom", "BRAVO", "Level-up", "Bedtime").forEach {
                            Text(it, Modifier.width(112.dp), fontSize = 13.sp)
                        }
                    }
                    ShopCatalog.items.forEach { item -> AuditRow(level, form, item) }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/shop_audit/$name.png")
    }
}

@Composable
private fun AuditRow(level: Int, form: MascotForm, item: CosmeticItem) {
    val loadout = Loadout().preview(item)
    val shop = ShopUiState(form = form, selected = item)
    val thumbnail = painterResource(rememberAssetCatalog().item(item.id))
    CompositionLocalProvider(LocalMascotLook provides MascotLook(level, form, loadout)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item.id, Modifier.width(128.dp), fontSize = 11.sp)
            ArtCell(BrushyColors.SkyGradientBottom) { Image(thumbnail, null, Modifier.size(52.dp)) }
            ArtCell(Color.White) {
                MascotRenderer(shop.form, Modifier.size(112.dp, 80.dp), shop.previewLoadout, crop = MascotCrop.WithEffects, animateEffects = false)
            }
            ArtCell(BrushyColors.SkyGradientBottom) { Image(thumbnail, null, Modifier.size(52.dp)) }
            ArtCell(BrushyColors.SkyGradientBottom) {
                MascotRenderer(form, Modifier.size(112.dp, 72.dp), loadout, crop = MascotCrop.WithEffects, animateEffects = false)
            }
            ArtCell(BrushyColors.SkyGradientBottom) {
                AvatarCircle(size = 88.dp) {
                    MascotRenderer(form, Modifier.fillMaxSize(), crop = MascotCrop.Avatar, animateEffects = false)
                }
            }
            ArtCell(BrushyColors.Cyan) {
                MascotRenderer(modifier = Modifier.height(76.dp), mood = MascotMood.EXCITED, animateEffects = false)
            }
            ArtCell(BrushyColors.Cyan) {
                MascotRenderer(form, Modifier.size(100.dp, 102.dp), loadout, animateEffects = false)
            }
            ArtCell(Color(0xFF18254C)) {
                MascotRenderer(modifier = Modifier.size(94.dp).alpha(0.78f), poseArt = "mascot_standing", animateEffects = false)
            }
        }
    }
}

@Composable
private fun ArtCell(background: Color, art: @Composable () -> Unit) {
    Box(Modifier.size(112.dp, 107.dp).background(background), contentAlignment = Alignment.Center) {
        art()
    }
}
