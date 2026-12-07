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
import hr.brushy.app.core.ui.mascot.AvatarFrames
import hr.brushy.app.core.ui.mascot.BaseMascot
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.mascot.MascotCompositor
import hr.brushy.app.core.ui.mascot.MascotCrop
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.mascot.decorate
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.repo.EconomyRepository
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.data.repo.PurchaseResult
import hr.brushy.app.data.repo.ShopRepository
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.mascot.CosmeticCategory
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

    @Test fun equippingABrushReplacesTheDefaultBristlesAndBothSidesOfTheHandle() {
        val compositor = MascotCompositor.get(context)
        // Sample the bristles, both ends of the handle, the grip, and the face on bare and golden art.
        val points = mapOf(
            MascotForm.Level(1) to listOf(237 to 136, 155 to 227, 200 to 191, 176 to 210, 187 to 152),
            MascotForm.Golden to listOf(262 to 115, 77 to 227, 171 to 169, 110 to 211, 170 to 107),
        )
        points.forEach { (form, samples) ->
            val anchors = checkNotNull(compositor.anchors.form(form))
            val rig = checkNotNull(compositor.rig(anchors.drawable, anchors))
            val pixels = samples.map { (x, y) -> x * rig.width / 320 to y * rig.height / 281 }
            val mask = checkNotNull(rig.bitmap(checkNotNull(anchors.brush).mask))
            // Brushes with a recolour; the others wait for their art (missing-art badge).
            ShopCatalog.items.filter { it.category == CosmeticCategory.BRUSH && it.id in compositor.anchors.tints }.forEach { item ->
                val layer = decorate(BaseMascot(), Loadout().preview(item), anchors, compositor.anchors)
                val equipped = layer.bake(rig)
                pixels.forEachIndexed { index, (x, y) ->
                    val before = rig.base.getPixel(x, y)
                    val after = equipped.getPixel(x, y)
                    val label = "${item.id} on ${anchors.drawable} at $x,$y"
                    assertEquals(label, before ushr 24, after ushr 24)
                    if (index < 3) {
                        assertEquals(label, 255, mask.getPixel(x, y) ushr 24)
                        assertNotEquals(label, before, after)
                    } else {
                        assertEquals(label, before, after)
                    }
                }
                equipped.recycle()
            }
        }
    }

    @Test fun brushPicturesReplaceThePaintedBrushAndLeaveTheFaceAlone() {
        val compositor = MascotCompositor.get(context)
        // The bristles and the face (same points as the recolour test) on bare and golden art.
        val points = mapOf(
            MascotForm.Level(1) to (237 to 136 to (187 to 152)),
            MascotForm.Golden to (262 to 115 to (170 to 107)),
        )
        points.forEach { (form, sample) ->
            val anchors = checkNotNull(compositor.anchors.form(form))
            val rig = checkNotNull(compositor.rig(anchors.drawable, anchors))
            val (bristle, face) = sample.first to sample.second
            ShopCatalog.items.filter { it.category == CosmeticCategory.BRUSH && it.id !in compositor.anchors.tints }.forEach { item ->
                assertTrue(item.id, rig.supports(item))
                val equipped = decorate(BaseMascot(), Loadout().preview(item), anchors, compositor.anchors).bake(rig)
                val (fx, fy) = face.first * rig.width / 320 to face.second * rig.height / 281
                val (bx, by) = bristle.first * rig.width / 320 to bristle.second * rig.height / 281
                assertEquals("${item.id} face", rig.base.getPixel(fx, fy), equipped.getPixel(fx, fy))
                assertNotEquals("${item.id} bristles", rig.base.getPixel(bx, by), equipped.getPixel(bx, by))
                equipped.recycle()
            }
        }
    }

    @Test fun beltsCoverTheCapeGapAndStayWithinTheTorsoEdges() {
        val compositor = MascotCompositor.get(context)
        // Sample the ends of each belt and the cape behind the bottom of each buckle.
        val changed = mapOf(
            1 to listOf(128 to 221, 216 to 216, 172 to 235),
            6 to listOf(220 to 202, 185 to 209, 176 to 226),
            8 to listOf(171 to 219),
        )
        val occluded = mapOf(
            1 to listOf(120 to 219, 171 to 209, 157 to 224),
            6 to listOf(234 to 190, 130 to 211),
            8 to listOf(234 to 190),
        )
        changed.forEach { (level, waist) ->
            val anchors = checkNotNull(compositor.anchors.form(MascotForm.Level(level)))
            val rig = checkNotNull(compositor.rig(anchors.drawable, anchors))
            // Belts with worn art (the brushed-day belts get theirs in shop step 4).
            ShopCatalog.items.filter { it.category == CosmeticCategory.BELT && rig.supports(it) }.forEach { item ->
                val layer = decorate(BaseMascot(), Loadout().preview(item), anchors, compositor.anchors)
                val equipped = layer.bake(rig)
                (waist + occluded.getValue(level)).forEach { point ->
                    val (x, y) = point.first * rig.width / 320 to point.second * rig.height / 281
                    val before = rig.base.getPixel(x, y)
                    val after = equipped.getPixel(x, y)
                    val label = "${item.id} on ${anchors.drawable} at $x,$y"
                    assertEquals(label, before ushr 24, after ushr 24)
                    if (point in waist) {
                        assertNotEquals(label, before, after)
                    } else {
                        // Native premultiplied-alpha blending rounds the restored pixels.
                        listOf(0, 8, 16).forEach { shift ->
                            val original = (before ushr shift) and 255
                            val restored = (after ushr shift) and 255
                            assertTrue(label, kotlin.math.abs(original - restored) <= 1)
                        }
                    }
                }
                equipped.recycle()
            }
        }
    }

    @Test fun eachWornItemWithAThumbnailIsWearableOnEveryForm() {
        val compositor = MascotCompositor.get(context)
        val catalog = AssetCatalog.get(context)
        val drawn = ShopCatalog.items.filter { catalog.drawableOrZero("item_${it.id}") != 0 }
        assertEquals(
            setOf(
                "cape_plavi", "cape_zeleni", "cape_zvjezdani", "cape_galakticki", "cape_gusarski", "cape_dino", "cape_nindza",
                "cape_kockasti", "crown_cvijece", "crown_klasicna",
                "crown_dijamantna", "brush_elektricna", "brush_rainbow", "brush_sablja", "brush_kost", "brush_raketa",
                "brush_bambus", "brush_kist", "fx_iskrice",
            ),
            drawn.map { it.id }.toSet(),
        )
        assertTrue(ShopCatalog.byCategory(CosmeticCategory.FRAME).all { AvatarFrames.has(it.id) })
        val forms = (1..8).map { MascotForm.Level(it) } + MascotForm.Golden
        forms.forEach { form ->
            val anchors = checkNotNull(compositor.anchors.form(form))
            val rig = checkNotNull(compositor.rig(anchors.drawable, anchors))
            drawn.filter { it.category.wornOnBrushy }.forEach { item ->
                assertTrue("${item.id} on ${anchors.drawable}", rig.supports(item))
            }
            // Every effect is drawn (art or code), so none falls back to the missing-art badge.
            ShopCatalog.items.filter { it.category == CosmeticCategory.EFFECT }.forEach { item ->
                assertTrue("${item.id} on ${anchors.drawable}", rig.supports(item))
            }
        }
    }
}
