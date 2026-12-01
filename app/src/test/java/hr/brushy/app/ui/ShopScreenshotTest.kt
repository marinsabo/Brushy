package hr.brushy.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureScreenRoboImage
import hr.brushy.app.core.ui.components.BottomNavBar
import hr.brushy.app.core.ui.components.BottomTab
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.ShopCatalog
import hr.brushy.app.feature.shop.ShopContent
import hr.brushy.app.feature.shop.ShopUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Trgovina vs `images/Shop.webp` and `images/Shop_active-item.webp`. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h1043dp-xhdpi")
class ShopScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val iskrice = ShopCatalog.item("fx_iskrice")!!
    private val base = ShopUiState(balance = 350, form = MascotForm.Level(3))

    private fun shoot(name: String, state: ShopUiState) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BrushyTheme {
                Box(Modifier.fillMaxSize()) {
                    ShopContent(state, onClose = {}, onSelect = {}, onDismiss = {}, onAct = {}, animateEffects = false)
                    BottomNavBar(BottomTab.Shop, onSelect = {}, modifier = Modifier.align(Alignment.BottomCenter))
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        captureScreenRoboImage("build/outputs/roborazzi/shop_$name.png")
    }

    /** Shop.webp: balance 350, nothing owned. */
    @Test fun store() = shoot("store", base)

    /** Shop_active-item.webp: Iskrice selected, enough Zubići → yellow KUPI (500). */
    @Test fun previewIskrice() = shoot("preview_iskrice", base.copy(balance = 650, selected = iskrice))

    /** Not enough Zubići: grey KUPI + "Treba ti još 150 🦷". */
    @Test fun previewInsufficient() = shoot("preview_insufficient", base.copy(selected = iskrice))

    /** Owned cards show ✓; the equipped item offers SKINI. */
    @Test fun ownedEquipped() = shoot(
        "owned_equipped",
        base.copy(
            owned = setOf("fx_iskrice", "belt_broncani", "crown_cvijece"),
            loadout = Loadout(mapOf(CosmeticCategory.EFFECT to "fx_iskrice", CosmeticCategory.BELT to "belt_broncani")),
            selected = iskrice,
        ),
    )

    /** Owned but not worn: OPREMI. */
    @Test fun ownedNotEquipped() = shoot(
        "owned_equip",
        base.copy(owned = setOf("crown_cvijece"), selected = ShopCatalog.item("crown_cvijece")),
    )
}
