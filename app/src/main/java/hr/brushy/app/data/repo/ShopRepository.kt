package hr.brushy.app.data.repo

import androidx.room.withTransaction
import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.core.time.today
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.db.EquippedItemEntity
import hr.brushy.app.data.db.OwnedItemEntity
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.economy.RefKeys
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.CosmeticItem
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.Rarity
import hr.brushy.app.domain.mascot.ShopCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant

sealed interface PurchaseResult {
    data object Purchased : PurchaseResult
    data object AlreadyOwned : PurchaseResult
    /** "Treba ti još N 🦷". */
    data class NotEnough(val missing: Int) : PurchaseResult
    /** Brushed-day rewards are earned, never bought (§10). */
    data object NotForSale : PurchaseResult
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
            !item.sold -> PurchaseResult.NotForSale
            !economy.postInTransaction(-item.price, LedgerReason.PURCHASE, RefKeys.purchase(item.id)) ->
                PurchaseResult.NotEnough(item.price - economy.balance())
            else -> {
                dao.insertOwned(OwnedItemEntity(item.id, clock.now().toEpochMilli()))
                PurchaseResult.Purchased
            }
        }
    }

    suspend fun firstDayGiftChoices(): List<CosmeticItem> = db.withTransaction {
        if (!isFirstDay() || db.ledgerDao().hasRefKey(RefKeys.FIRST_DAY_GIFT)) return@withTransaction emptyList()
        catalog.filter { it.sold && it.category == CosmeticCategory.CAPE && it.rarity == Rarity.COMMON && !dao.owns(it.id) }
    }

    /** Claims and equips one cape in the same transaction as the zero-value ledger record. */
    suspend fun claimFirstDayGift(itemId: String): Boolean = db.withTransaction {
        val item = catalog.firstOrNull { it.id == itemId } ?: return@withTransaction false
        if (!item.sold || item.category != CosmeticCategory.CAPE || item.rarity != Rarity.COMMON ||
            !isFirstDay() || dao.owns(itemId)
        ) return@withTransaction false
        if (!economy.postInTransaction(0, LedgerReason.FIRST_DAY_GIFT, RefKeys.FIRST_DAY_GIFT)) return@withTransaction false
        check(dao.insertOwned(OwnedItemEntity(itemId, clock.now().toEpochMilli())) != -1L)
        dao.equip(EquippedItemEntity(item.category.name, itemId))
        true
    }

    private suspend fun isFirstDay(): Boolean {
        val createdAt = db.profileDao().get()?.createdAt ?: return false
        return DayRules.localDate(Instant.ofEpochMilli(createdAt), clock.zone()) == clock.today()
    }

    /**
     * Grants every brushed-day reward reached by [brushedDays] (§10). Idempotent: owned items are
     * skipped, so it is safe after each completed brushing and on every app start.
     */
    suspend fun grantEarnedRewards(brushedDays: Int) = db.withTransaction {
        val at = clock.now().toEpochMilli()
        ShopCatalog.earned.filter { brushedDays >= it.earnedAtDays!! }.forEach { dao.insertOwned(OwnedItemEntity(it.id, at)) }
    }

    /** Equips an owned item (replacing the category's current one). Returns false if not owned. */
    suspend fun equip(item: CosmeticItem): Boolean {
        if (!dao.owns(item.id)) return false
        dao.equip(EquippedItemEntity(item.category.name, item.id))
        return true
    }

    suspend fun unequip(category: CosmeticCategory) = dao.unequip(category.name)
}
