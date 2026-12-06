package hr.brushy.app.feature.shop

import hr.brushy.app.data.repo.PurchaseResult
import kotlinx.coroutines.delay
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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What the preview sheet's main button does for [ShopUiState.selected]. */
sealed interface ItemAction {
    data class Buy(val price: Int) : ItemAction
    /** Grey "KUPI" + "Treba ti još N 🦷". */
    data class NeedMore(val price: Int, val missing: Int) : ItemAction
    /** Bought: wearing it happens in Moj Brushy (PRODUCT_SPEC §10). */
    data object Owned : ItemAction
}

data class ShopUiState(
    val balance: Int = 0,
    val owned: Set<String> = emptySet(),
    val loadout: Loadout = Loadout(),
    val form: MascotForm = MascotForm.Level(1),
    /** Item shown in the preview sheet (null = sheet closed). */
    val selected: CosmeticItem? = null,
    val purchasing: String? = null,
    val purchased: String? = null,
    /** Item id of the savings goal ("Štedim za…"). */
    val goal: String? = null,
) {
    fun isOwned(item: CosmeticItem) = item.id in owned
    fun isEquipped(item: CosmeticItem) = loadout.slot(item.category).item?.id == item.id

    /** Decorator preview: Brushy as he is now, trying the selected item on (no state change). */
    val previewLoadout: Loadout get() = selected?.let(loadout::preview) ?: loadout

    fun action(item: CosmeticItem): ItemAction = when {
        isOwned(item) -> ItemAction.Owned
        balance >= item.price -> ItemAction.Buy(item.price)
        else -> ItemAction.NeedMore(item.price, item.price - balance)
    }
}

class ShopViewModel(
    private val shop: ShopRepository,
    mascot: MascotRepository,
    balance: Flow<Int>,
    goal: Flow<String?> = flowOf(null),
    private val saveGoal: suspend (String?) -> Unit = {},
) : ViewModel() {
    private val selected = MutableStateFlow<CosmeticItem?>(null)

    private val purchase = MutableStateFlow<PurchaseFeedback?>(null)

    private data class PurchaseFeedback(val itemId: String, val success: Boolean = false)

    val state: StateFlow<ShopUiState> = combine(
        combine(balance, shop.owned, mascot.look, selected, purchase) { b, owned, look, sel, feedback ->
            ShopUiState(b, owned, look.loadout, look.form, sel, feedback?.itemId, feedback?.takeIf { it.success }?.itemId)
        },
        goal,
    ) { state, g -> state.copy(goal = g) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShopUiState())

    fun select(item: CosmeticItem) { selected.value = item }

    /** Closing the sheet discards the preview; nothing was changed. */
    fun dismiss() { selected.value = null }

    /** "ŽELIM OVO": save toward the selected item, or stop saving toward it. */
    fun toggleGoal() {
        val item = selected.value ?: return
        val next = if (state.value.goal == item.id) null else item.id
        viewModelScope.launch { saveGoal(next) }
    }

    /** "OBUCI ODMAH": a child who just bought something wants to see Brushy wearing it now. */
    fun wear() {
        val item = selected.value ?: return
        viewModelScope.launch { shop.equip(item) }
    }

    /** KUPI on the selected item. Purchase is one transaction in the repository. */
    fun act() {
        val item = selected.value ?: return
        if (purchase.value != null) return
        val action = state.value.action(item)
        if (action is ItemAction.Buy) purchase.value = PurchaseFeedback(item.id)
        viewModelScope.launch {
            when (action) {
                is ItemAction.Buy -> try {
                    if (shop.purchase(item) == PurchaseResult.Purchased) {
                        purchase.value = PurchaseFeedback(item.id, success = true)
                        delay(600)
                    }
                } finally {
                    purchase.value = null
                }
                is ItemAction.NeedMore, ItemAction.Owned -> Unit
            }
        }
    }
}
