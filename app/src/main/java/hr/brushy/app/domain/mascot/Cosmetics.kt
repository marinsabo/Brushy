package hr.brushy.app.domain.mascot

/**
 * Item categories in store order (PRODUCT_SPEC §10). Belts are earned, never sold. Timer styles,
 * BRAVO celebrations and Dom frames are not drawn on Brushy ([wornOnBrushy] false).
 */
enum class CosmeticCategory(val wornOnBrushy: Boolean = true) {
    CAPE, CROWN, BRUSH, EFFECT, TIMER(false), CELEBRATION(false), FRAME(false), BELT,
}

/** Price tiers: the only store prices (PRODUCT_SPEC §10). */
enum class Rarity(val price: Int) { COMMON(200), RARE(500), EPIC(1_000), LEGENDARY(2_000) }

/**
 * Store or earned item; [id] maps to art `item_<id>` (card) and `layer_<id>` (worn). Names are UI copy.
 * An item with [earnedAtDays] is granted at that many brushed days (§9a) and never sold.
 */
data class CosmeticItem(
    val id: String,
    val name: String,
    val category: CosmeticCategory,
    val rarity: Rarity,
    val earnedAtDays: Int? = null,
) {
    val price: Int get() = rarity.price
    val sold: Boolean get() = earnedAtDays == null
}

/** The catalogue (PRODUCT_SPEC §10 table and the brushed-day rewards). Retired ids resolve to nothing. */
object ShopCatalog {
    val items: List<CosmeticItem> = listOf(
        CosmeticItem("cape_plavi", "Plavi", CosmeticCategory.CAPE, Rarity.COMMON),
        CosmeticItem("cape_zeleni", "Zeleni", CosmeticCategory.CAPE, Rarity.COMMON),
        CosmeticItem("cape_zvjezdani", "Zvjezdani", CosmeticCategory.CAPE, Rarity.RARE),
        CosmeticItem("cape_galakticki", "Galaktički", CosmeticCategory.CAPE, Rarity.EPIC),
        CosmeticItem("cape_gusarski", "Gusarska zastava", CosmeticCategory.CAPE, Rarity.RARE),
        CosmeticItem("cape_dino", "Dino plašt", CosmeticCategory.CAPE, Rarity.RARE),
        CosmeticItem("cape_nindza", "Nindža plašt", CosmeticCategory.CAPE, Rarity.RARE),
        CosmeticItem("cape_kockasti", "Kockasti plašt", CosmeticCategory.CAPE, Rarity.RARE),
        CosmeticItem("crown_cvijece", "Cvijeće", CosmeticCategory.CROWN, Rarity.COMMON),
        CosmeticItem("crown_klasicna", "Klasična kruna", CosmeticCategory.CROWN, Rarity.RARE),
        CosmeticItem("crown_dijamantna", "Dijamantna kruna", CosmeticCategory.CROWN, Rarity.LEGENDARY),
        CosmeticItem("crown_gusarski_sesir", "Gusarski šešir", CosmeticCategory.CROWN, Rarity.RARE),
        CosmeticItem("crown_ljuska_jajeta", "Ljuska jajeta", CosmeticCategory.CROWN, Rarity.RARE),
        CosmeticItem("crown_antene", "Antene", CosmeticCategory.CROWN, Rarity.RARE),
        CosmeticItem("crown_nindza_traka", "Nindža traka", CosmeticCategory.CROWN, Rarity.RARE),
        CosmeticItem("crown_pehar", "Pehar", CosmeticCategory.CROWN, Rarity.EPIC),
        CosmeticItem("crown_vrtlog_paste", "Vrtlog paste", CosmeticCategory.CROWN, Rarity.RARE),
        CosmeticItem("brush_elektricna", "Električna", CosmeticCategory.BRUSH, Rarity.COMMON),
        CosmeticItem("brush_rainbow", "Rainbow", CosmeticCategory.BRUSH, Rarity.EPIC),
        CosmeticItem("brush_sablja", "Sablja", CosmeticCategory.BRUSH, Rarity.RARE),
        CosmeticItem("brush_kost", "Kost", CosmeticCategory.BRUSH, Rarity.RARE),
        CosmeticItem("brush_raketa", "Raketa", CosmeticCategory.BRUSH, Rarity.EPIC),
        CosmeticItem("brush_bambus", "Bambus", CosmeticCategory.BRUSH, Rarity.RARE),
        CosmeticItem("brush_kist", "Kist", CosmeticCategory.BRUSH, Rarity.RARE),
        CosmeticItem("fx_iskrice", "Iskrice", CosmeticCategory.EFFECT, Rarity.COMMON),
        CosmeticItem("fx_zlatnici", "Zlatnici", CosmeticCategory.EFFECT, Rarity.COMMON),
        CosmeticItem("fx_dino_tragovi", "Dino tragovi", CosmeticCategory.EFFECT, Rarity.COMMON),
        CosmeticItem("fx_planeti", "Planeti", CosmeticCategory.EFFECT, Rarity.COMMON),
        CosmeticItem("fx_latice", "Latice trešnje", CosmeticCategory.EFFECT, Rarity.COMMON),
        CosmeticItem("fx_konfeti", "Navijački konfeti", CosmeticCategory.EFFECT, Rarity.COMMON),
        CosmeticItem("fx_pjena", "Pjena", CosmeticCategory.EFFECT, Rarity.COMMON),
        CosmeticItem("timer_blago", "Potraga za blagom", CosmeticCategory.TIMER, Rarity.EPIC),
        CosmeticItem("timer_izlijeganje", "Izlijeganje", CosmeticCategory.TIMER, Rarity.EPIC),
        CosmeticItem("timer_mjesec", "Let na Mjesec", CosmeticCategory.TIMER, Rarity.EPIC),
        CosmeticItem("timer_bambus", "Bambus raste", CosmeticCategory.TIMER, Rarity.EPIC),
        CosmeticItem("timer_utakmica", "Utakmica", CosmeticCategory.TIMER, Rarity.EPIC),
        CosmeticItem("timer_plak", "Lov na plak", CosmeticCategory.TIMER, Rarity.RARE),
        CosmeticItem("bravo_zvjezdice", "Zvjezdice", CosmeticCategory.CELEBRATION, Rarity.RARE),
        CosmeticItem("bravo_srca", "Srca", CosmeticCategory.CELEBRATION, Rarity.RARE),
        CosmeticItem("bravo_mjehurici", "Mjehurići od paste", CosmeticCategory.CELEBRATION, Rarity.RARE),
        CosmeticItem("bravo_zlatni", "Zlatni pljusak", CosmeticCategory.CELEBRATION, Rarity.EPIC),
        CosmeticItem("bravo_trakice", "Navijačke trakice", CosmeticCategory.CELEBRATION, Rarity.EPIC),
        CosmeticItem("frame_uze", "Uže", CosmeticCategory.FRAME, Rarity.COMMON),
        CosmeticItem("frame_otisci", "Otisci", CosmeticCategory.FRAME, Rarity.COMMON),
        CosmeticItem("frame_portal", "Portal", CosmeticCategory.FRAME, Rarity.COMMON),
        CosmeticItem("frame_bambus", "Bambus", CosmeticCategory.FRAME, Rarity.COMMON),
        CosmeticItem("frame_kockice", "Kockice", CosmeticCategory.FRAME, Rarity.COMMON),
        CosmeticItem("frame_zubici", "Zubići", CosmeticCategory.FRAME, Rarity.COMMON),
        // Earned by brushed days (§10), shown in Moj Brushy's wardrobe, never in the store.
        CosmeticItem("belt_zuti", "Žuti pojas", CosmeticCategory.BELT, Rarity.COMMON, earnedAtDays = 7),
        CosmeticItem("belt_zeleni", "Zeleni pojas", CosmeticCategory.BELT, Rarity.RARE, earnedAtDays = 14),
        CosmeticItem("belt_plavi", "Plavi pojas", CosmeticCategory.BELT, Rarity.EPIC, earnedAtDays = 30),
        CosmeticItem("fx_zvjezdana_aura", "Zvjezdana aura", CosmeticCategory.EFFECT, Rarity.LEGENDARY, earnedAtDays = 66),
        CosmeticItem("belt_sampionski", "Šampionski pojas", CosmeticCategory.BELT, Rarity.LEGENDARY, earnedAtDays = 100),
    )

    /** Items that are sold, i.e. everything but the brushed-day rewards. */
    val forSale: List<CosmeticItem> get() = items.filter { it.sold }
    val earned: List<CosmeticItem> get() = items.filterNot { it.sold }

    fun item(id: String): CosmeticItem? = items.firstOrNull { it.id == id }

    /** One store tab: the items of [category] that are sold. */
    fun byCategory(category: CosmeticCategory) = forSale.filter { it.category == category }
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
