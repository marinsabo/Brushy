package hr.brushy.app.data.repo

import androidx.room.withTransaction
import hr.brushy.app.core.time.Clock
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.db.EquippedItemEntity
import hr.brushy.app.data.db.OwnedItemEntity
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.economy.RefKeys
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.CosmeticItem
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.ShopCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed interface PurchaseResult {
    data object Purchased : PurchaseResult
    data object AlreadyOwned : PurchaseResult
    /** "Treba ti još N 🦷". */
    data class NotEnough(val missing: Int) : PurchaseResult
}

/** Store: catalogue is `ShopCatalog`; ownership and equipment live in Room. */
class ShopRepository(
    private val db: BrushyDatabase,
    private val economy: EconomyRepository,
    private val clock: Clock,
) {
    private val dao = db.shopDao()

    val catalog: List<CosmeticItem> get() = ShopCatalog.items
    val owned: Flow<Set<String>> = dao.observeOwned().map { list -> list.mapTo(HashSet()) { it.itemId } }
    val loadout: Flow<Loadout> = dao.observeEquipped().map { list ->
        Loadout(list.mapNotNull { e -> runCatching { CosmeticCategory.valueOf(e.category) }.getOrNull()?.let { it to e.itemId } }.toMap())
    }

    /** Ledger debit and ownership insert in one transaction; balance never goes negative. */
    suspend fun purchase(item: CosmeticItem): PurchaseResult = db.withTransaction {
        when {
            dao.owns(item.id) -> PurchaseResult.AlreadyOwned
            !economy.postInTransaction(-item.price, LedgerReason.PURCHASE, RefKeys.purchase(item.id)) ->
                PurchaseResult.NotEnough(item.price - economy.balance())
            else -> {
                dao.insertOwned(OwnedItemEntity(item.id, clock.now().toEpochMilli()))
                PurchaseResult.Purchased
            }
        }
    }

    /** Equips an owned item (replacing the category's current one). Returns false if not owned. */
    suspend fun equip(item: CosmeticItem): Boolean {
        if (!dao.owns(item.id)) return false
        dao.equip(EquippedItemEntity(item.category.name, item.id))
        return true
    }

    suspend fun unequip(category: CosmeticCategory) = dao.unequip(category.name)
}
