package hr.brushy.app.ui

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetCatalog
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.mascot.MascotCompositor
import hr.brushy.app.core.ui.mascot.MascotCrop
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.repo.EconomyRepository
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.data.repo.PurchaseResult
import hr.brushy.app.data.repo.ShopRepository
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.MascotMood
import hr.brushy.app.domain.mascot.ShopCatalog
import hr.brushy.app.testing.FakeClock
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDateTime

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MascotEquipmentTest {
    @get:Rule val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test fun owningIskriceDoesNotDrawItUntilEquippedAndUnequippingRemovesIt() {
        val db = BrushyDatabase.inMemory(context)
        try {
            val clock = FakeClock.at(LocalDateTime.parse("2026-11-20T09:00"))
            val economy = EconomyRepository(db, clock)
            val shop = ShopRepository(db, economy, clock)
            val iskrice = shop.catalog.single { it.id == "fx_iskrice" }
            runBlocking {
                economy.post(iskrice.price, LedgerReason.QUIZ, "test-seed")
                assertEquals(PurchaseResult.Purchased, shop.purchase(iskrice))
            }

            val avatar = context.getString(R.string.cd_avatar)
            val equipped = context.getString(R.string.cd_mascot_outfit, avatar, iskrice.name)
            compose.setContent {
                val loadout by shop.loadout.collectAsState(Loadout())
                CompositionLocalProvider(LocalMascotLook provides MascotLook(1, MascotForm.Level(1), loadout)) {
                    Column {
                        MascotRenderer(modifier = Modifier.size(118.dp), crop = MascotCrop.Avatar, contentDescription = avatar, animateEffects = false)
                        MascotRenderer(modifier = Modifier.size(140.dp), mood = MascotMood.EXCITED, animateEffects = false)
                        MascotRenderer(MascotForm.Level(2), Modifier.size(140.dp), animateEffects = false)
                    }
                }
            }

            compose.onNodeWithContentDescription(avatar).assertExists()
            compose.onNodeWithContentDescription(equipped).assertDoesNotExist()
            runBlocking { assertTrue(shop.equip(iskrice)) }
            compose.waitUntil(5_000) {
                compose.onAllNodesWithContentDescription(equipped).fetchSemanticsNodes().size == 3
            }
            runBlocking { shop.unequip(iskrice.category) }
            compose.waitUntil(5_000) {
                compose.onAllNodesWithContentDescription(equipped).fetchSemanticsNodes().isEmpty()
            }
            compose.onNodeWithContentDescription(avatar).assertExists()
        } finally {
            db.close()
        }
    }

    @Test fun eachCatalogItemHasAThumbnailAndWearableArtOnEveryForm() {
        val compositor = MascotCompositor.get(context)
        val catalog = AssetCatalog.get(context)
        val forms = (1..8).map { MascotForm.Level(it) } + MascotForm.Golden
        forms.forEach { form ->
            val anchors = checkNotNull(compositor.anchors.form(form))
            val rig = checkNotNull(compositor.rig(anchors.drawable, anchors))
            ShopCatalog.items.forEach { item ->
                assertNotEquals(item.id, 0, catalog.drawableOrZero("item_${item.id}"))
                assertTrue("${item.id} on ${anchors.drawable}", rig.supports(item))
            }
        }
    }
}
