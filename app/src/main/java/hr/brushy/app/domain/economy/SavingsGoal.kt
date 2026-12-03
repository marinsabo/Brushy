package hr.brushy.app.domain.economy

import hr.brushy.app.domain.mascot.CosmeticItem
import hr.brushy.app.domain.mascot.ShopCatalog

/** "Štedim za…" (PRODUCT_SPEC §10): the one store item the child is saving toward. */
data class SavingsGoal(val item: CosmeticItem, val balance: Int) {
    val missing: Int get() = (item.price - balance).coerceAtLeast(0)
    val progress: Float get() = (balance.toFloat() / item.price).coerceIn(0f, 1f)
    val ready: Boolean get() = missing == 0

    companion object {
        /** Null when nothing is chosen, the id is unknown or the item is already owned. */
        fun of(itemId: String?, owned: Set<String>, balance: Int): SavingsGoal? =
            itemId?.takeIf { it !in owned }?.let(ShopCatalog::item)?.let { SavingsGoal(it, balance) }
    }
}
