package hr.brushy.app.domain

import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.EmptySlot
import hr.brushy.app.domain.mascot.EquippedSlot
import hr.brushy.app.domain.mascot.LayerPosition
import hr.brushy.app.domain.mascot.LevelRules
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotContext
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.MascotMood
import hr.brushy.app.domain.mascot.MascotMoodResolver
import hr.brushy.app.domain.mascot.ShopCatalog
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.FakeWorld
import hr.brushy.app.testing.daysUntil
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class MascotAndProgressionTest {
    @Test fun levelThresholds() {
        assertEquals(1, LevelRules.levelFor(0))
        val thresholds = listOf(500, 1_500, 3_000, 5_000, 8_000, 11_500, 15_500)
        thresholds.forEachIndexed { index, threshold ->
            val previousLevel = index + 1
            assertEquals("Before $threshold", previousLevel, LevelRules.levelFor(threshold - 1))
            assertEquals("At $threshold", previousLevel + 1, LevelRules.levelFor(threshold))
            assertEquals(threshold, LevelRules.nextThreshold(previousLevel))
        }
        assertEquals(8, LevelRules.levelFor(1_000_000))
        assertNull(LevelRules.nextThreshold(8))
    }

    @Test fun goldenReplacesBaseForm() {
        assertEquals(MascotForm.Level(8), MascotForm.of(8, false))
        assertEquals(MascotForm.Golden, MascotForm.of(8, true))
    }

    @Test fun levelUpPendingUntilAcknowledged() = runTest {
        val world = FakeWorld(FakeClock.at(LocalDateTime.parse("2026-12-01T08:00")))
        world.post(450, LedgerReason.QUIZ, "seed")
        world.brush(LocalDateTime.parse("2026-12-01T08:00"))
        assertEquals(2, world.progression.pendingLevelUp.value)
        world.progression.acknowledgeLevelUp()
        assertNull(world.progression.pendingLevelUp.value)
        assertEquals(2, world.celebrated)
        world.brush(LocalDateTime.parse("2026-12-01T20:00"))
        assertNull(world.progression.pendingLevelUp.value)
    }

    @Test fun purchasesDoNotLowerLevel() = runTest {
        val world = FakeWorld(FakeClock.at(LocalDateTime.parse("2026-12-01T08:00")))
        world.post(600, LedgerReason.QUIZ, "seed")
        world.post(-500, LedgerReason.PURCHASE, "buy")
        assertEquals(2, LevelRules.levelFor(world.lifetimeEarned()))
    }

    @Test fun goldenUnlocksAt66DayStreakPermanently() = runTest {
        val today = LocalDate.of(2026, 12, 1)
        val world = FakeWorld(FakeClock.at(today.atTime(8, 0)))
        world.seedStreakDays(today.minusDays(65).daysUntil(today.minusDays(2)))
        world.brush(today.minusDays(1).atTime(8, 0)) // day 65
        assertFalse(world.golden)
        world.brush(today.atTime(8, 0)) // day 66
        assertTrue(world.golden)
        world.clock.setLocal(today.plusDays(5).atTime(8, 0))
        world.brush(today.plusDays(5).atTime(8, 0)) // streak broken, still golden
        assertTrue(world.golden)
    }

    @Test fun moodResolver() {
        assertEquals(MascotMood.HAPPY, MascotMoodResolver.resolve(MascotContext.HOME))
        assertEquals(MascotMood.SAD, MascotMoodResolver.resolve(MascotContext.HOME, streakBroken = true))
        assertEquals(MascotMood.EXCITED, MascotMoodResolver.resolve(MascotContext.REWARD, streakBroken = true))
        assertEquals(MascotMood.ENCOURAGING, MascotMoodResolver.resolve(MascotContext.QUIZ))
        assertEquals(MascotMood.DOCTOR, MascotMoodResolver.resolve(MascotContext.LAB))
    }

    @Test fun loadoutUsesNullObjectForEmptySlots() {
        val crown = ShopCatalog.item("crown_cvijece")!!
        val loadout = Loadout().equip(crown)
        assertEquals(EmptySlot(CosmeticCategory.CAPE), loadout.slot(CosmeticCategory.CAPE))
        assertEquals(EquippedSlot(crown), loadout.slot(CosmeticCategory.CROWN))
        assertEquals(
            listOf(LayerPosition.EFFECT_BACK, LayerPosition.CAPE, LayerPosition.BELT, LayerPosition.BRUSH, LayerPosition.CROWN, LayerPosition.EFFECT_FRONT),
            loadout.layers().map { it.first },
        )
        // One item per category: equipping another crown replaces it.
        val other = ShopCatalog.item("crown_klasicna")!!
        assertEquals(EquippedSlot(other), loadout.equip(other).slot(CosmeticCategory.CROWN))
        assertEquals(EmptySlot(CosmeticCategory.CROWN), loadout.unequip(CosmeticCategory.CROWN).slot(CosmeticCategory.CROWN))
        // Unknown ids (e.g. removed from the catalogue) degrade to the empty slot.
        assertEquals(EmptySlot(CosmeticCategory.BELT), Loadout(mapOf(CosmeticCategory.BELT to "gone")).slot(CosmeticCategory.BELT))
    }

    @Test fun catalogueMatchesSpecTable() {
        assertEquals(ShopCatalog.items.size, ShopCatalog.items.map { it.id }.toSet().size)
        val tabs = mapOf(
            CosmeticCategory.CAPE to 8, CosmeticCategory.CROWN to 9, CosmeticCategory.BRUSH to 7, CosmeticCategory.EFFECT to 7,
            CosmeticCategory.TIMER to 6, CosmeticCategory.CELEBRATION to 5, CosmeticCategory.FRAME to 6, CosmeticCategory.BELT to 0,
        )
        tabs.forEach { (category, size) -> assertEquals(category.name, size, ShopCatalog.byCategory(category).size) }
        assertEquals(setOf(200, 500, 1_000, 2_000), ShopCatalog.forSale.map { it.price }.toSet())
        assertEquals(2_000, ShopCatalog.item("crown_dijamantna")!!.price)
        assertEquals(500, ShopCatalog.item("timer_plak")!!.price)
        assertEquals(setOf(CosmeticCategory.TIMER, CosmeticCategory.CELEBRATION, CosmeticCategory.FRAME), CosmeticCategory.entries.filterNot { it.wornOnBrushy }.toSet())
        // Earned by brushed days, never sold.
        assertEquals(
            mapOf("belt_zuti" to 7, "belt_zeleni" to 14, "belt_plavi" to 30, "fx_zvjezdana_aura" to 66, "belt_sampionski" to 100),
            ShopCatalog.earned.associate { it.id to it.earnedAtDays },
        )
        // Retired items left the catalogue; a tester's old row resolves to nothing.
        listOf("belt_broncani", "fx_ledeni_prah", "fx_vatreni_prsten", "fx_rainbow_aura", "cape_vatreni", "crown_ledena", "brush_ledena", "brush_vatrena")
            .forEach { assertNull(it, ShopCatalog.item(it)) }
    }
}
