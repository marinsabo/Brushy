package hr.brushy.app.domain.mascot

/** Store categories in store order (PRODUCT_SPEC §10). */
enum class CosmeticCategory { EFFECT, BELT, CROWN, CAPE, BRUSH }

enum class Rarity(val price: Int) { COMMON(500), RARE(1_500), EPIC(4_000), LEGENDARY(10_000) }

/** Store item; [id] maps to art `item_<id>` (card) and `layer_<id>` (worn). Names are UI copy. */
data class CosmeticItem(val id: String, val name: String, val category: CosmeticCategory, val rarity: Rarity) {
    val price: Int get() = rarity.price
}

/** The store catalogue (PRODUCT_SPEC §10 table). */
object ShopCatalog {
    val items: List<CosmeticItem> = listOf(
        CosmeticItem("fx_iskrice", "Iskrice", CosmeticCategory.EFFECT, Rarity.COMMON),
        CosmeticItem("fx_ledeni_prah", "Ledeni prah", CosmeticCategory.EFFECT, Rarity.RARE),
        CosmeticItem("fx_vatreni_prsten", "Vatreni prsten", CosmeticCategory.EFFECT, Rarity.EPIC),
        CosmeticItem("fx_rainbow_aura", "Rainbow aura", CosmeticCategory.EFFECT, Rarity.LEGENDARY),
        CosmeticItem("belt_broncani", "Brončani", CosmeticCategory.BELT, Rarity.COMMON),
        CosmeticItem("belt_srebrni", "Srebrni", CosmeticCategory.BELT, Rarity.RARE),
        CosmeticItem("belt_zlatni", "Zlatni", CosmeticCategory.BELT, Rarity.EPIC),
        CosmeticItem("belt_dijamantni", "Dijamantni", CosmeticCategory.BELT, Rarity.LEGENDARY),
        CosmeticItem("crown_cvijece", "Cvijeće", CosmeticCategory.CROWN, Rarity.COMMON),
        CosmeticItem("crown_klasicna", "Klasična kruna", CosmeticCategory.CROWN, Rarity.RARE),
        CosmeticItem("crown_ledena", "Ledena kruna", CosmeticCategory.CROWN, Rarity.EPIC),
        CosmeticItem("crown_dijamantna", "Dijamantna kruna", CosmeticCategory.CROWN, Rarity.LEGENDARY),
        CosmeticItem("cape_plavi", "Plavi", CosmeticCategory.CAPE, Rarity.COMMON),
        CosmeticItem("cape_zeleni", "Zeleni", CosmeticCategory.CAPE, Rarity.COMMON),
        CosmeticItem("cape_zvjezdani", "Zvjezdani", CosmeticCategory.CAPE, Rarity.RARE),
        CosmeticItem("cape_vatreni", "Vatreni", CosmeticCategory.CAPE, Rarity.EPIC),
        CosmeticItem("cape_galakticki", "Galaktički", CosmeticCategory.CAPE, Rarity.LEGENDARY),
        CosmeticItem("brush_elektricna", "Električna", CosmeticCategory.BRUSH, Rarity.COMMON),
        CosmeticItem("brush_ledena", "Ledena", CosmeticCategory.BRUSH, Rarity.RARE),
        CosmeticItem("brush_vatrena", "Vatrena", CosmeticCategory.BRUSH, Rarity.EPIC),
        CosmeticItem("brush_rainbow", "Rainbow", CosmeticCategory.BRUSH, Rarity.LEGENDARY),
    )

    fun item(id: String): CosmeticItem? = items.firstOrNull { it.id == id }
    fun byCategory(category: CosmeticCategory) = items.filter { it.category == category }
}

/** One equipment slot. [EmptySlot] is the Null Object (thesis 8.5): it draws nothing and never breaks the layer chain. */
sealed interface CosmeticSlot {
    val category: CosmeticCategory
    val item: CosmeticItem?
}

data class EmptySlot(override val category: CosmeticCategory) : CosmeticSlot {
    override val item: CosmeticItem? get() = null
}

data class EquippedSlot(override val item: CosmeticItem) : CosmeticSlot {
    override val category get() = item.category
}

/** Draw positions back → front (PRODUCT_SPEC §9). Effects have a back and a front part. */
enum class LayerPosition { EFFECT_BACK, BASE, CAPE, BELT, BRUSH, CROWN, EFFECT_FRONT }

/** One item per category; unknown or missing items resolve to [EmptySlot]. */
data class Loadout(val equipped: Map<CosmeticCategory, String> = emptyMap()) {
    fun slot(category: CosmeticCategory): CosmeticSlot =
        equipped[category]?.let(ShopCatalog::item)?.takeIf { it.category == category }?.let(::EquippedSlot) ?: EmptySlot(category)

    fun equip(item: CosmeticItem) = copy(equipped = equipped + (item.category to item.id))
    fun unequip(category: CosmeticCategory) = copy(equipped = equipped - category)

    /** Store preview: this loadout with [item] tried on, without changing the real one. */
    fun preview(item: CosmeticItem) = equip(item)

    /** Slot drawn at each non-base position, in draw order. */
    fun layers(): List<Pair<LayerPosition, CosmeticSlot>> = LayerPosition.entries.filter { it != LayerPosition.BASE }.map { pos ->
        pos to slot(
            when (pos) {
                LayerPosition.EFFECT_BACK, LayerPosition.EFFECT_FRONT -> CosmeticCategory.EFFECT
                LayerPosition.CAPE -> CosmeticCategory.CAPE
                LayerPosition.BELT -> CosmeticCategory.BELT
                LayerPosition.BRUSH -> CosmeticCategory.BRUSH
                LayerPosition.CROWN -> CosmeticCategory.CROWN
                LayerPosition.BASE -> error("unreachable")
            },
        )
    }
}
