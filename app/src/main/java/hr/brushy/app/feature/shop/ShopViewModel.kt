package hr.brushy.app.feature.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.brushy.app.data.repo.MascotRepository
import hr.brushy.app.data.repo.ShopRepository
import hr.brushy.app.domain.mascot.CosmeticItem
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What the preview sheet's main button does for [ShopUiState.selected]. */
sealed interface ItemAction {
    data class Buy(val price: Int) : ItemAction
    /** Grey "KUPI" + "Treba ti još N 🦷". */
    data class NeedMore(val price: Int, val missing: Int) : ItemAction
    data object Equip : ItemAction
    data object Unequip : ItemAction
}

data class ShopUiState(
    val balance: Int = 0,
    val owned: Set<String> = emptySet(),
    val loadout: Loadout = Loadout(),
    val form: MascotForm = MascotForm.Level(1),
    /** Item shown in the preview sheet (null = sheet closed). */
    val selected: CosmeticItem? = null,
) {
    fun isOwned(item: CosmeticItem) = item.id in owned
    fun isEquipped(item: CosmeticItem) = loadout.slot(item.category).item?.id == item.id

    /** Decorator preview: Brushy as he is now, trying the selected item on (no state change). */
    val previewLoadout: Loadout get() = selected?.let(loadout::preview) ?: loadout

    fun action(item: CosmeticItem): ItemAction = when {
        isEquipped(item) -> ItemAction.Unequip
        isOwned(item) -> ItemAction.Equip
        balance >= item.price -> ItemAction.Buy(item.price)
        else -> ItemAction.NeedMore(item.price, item.price - balance)
    }
}

class ShopViewModel(
    private val shop: ShopRepository,
    mascot: MascotRepository,
    balance: Flow<Int>,
) : ViewModel() {
    private val selected = MutableStateFlow<CosmeticItem?>(null)

    val state: StateFlow<ShopUiState> = combine(balance, shop.owned, mascot.look, selected) { b, owned, look, sel ->
        ShopUiState(b, owned, look.loadout, look.form, sel)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShopUiState())

    fun select(item: CosmeticItem) { selected.value = item }

    /** Closing the sheet discards the preview; nothing was changed. */
    fun dismiss() { selected.value = null }

    /** KUPI / OPREMI / SKINI on the selected item. Purchase is one transaction in the repository. */
    fun act() {
        val item = selected.value ?: return
        viewModelScope.launch {
            when (state.value.action(item)) {
                // NotEnough can only happen if the balance changed meanwhile; the state then shows it.
                is ItemAction.Buy -> shop.purchase(item)
                ItemAction.Equip -> shop.equip(item)
                ItemAction.Unequip -> shop.unequip(item.category)
                is ItemAction.NeedMore -> Unit
            }
        }
    }
}
