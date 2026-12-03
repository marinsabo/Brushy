package hr.brushy.app.feature.mojbrushy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.brushy.app.data.prefs.AppSettings
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.data.repo.ShopRepository
import hr.brushy.app.domain.economy.SavingsGoal
import hr.brushy.app.domain.journey.Journey
import hr.brushy.app.domain.journey.JourneyProgress
import hr.brushy.app.domain.mascot.CosmeticItem
import hr.brushy.app.domain.mascot.LevelRules
import hr.brushy.app.domain.mascot.ShopCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Long-term progress in one place (PRODUCT_SPEC §9, §9a, §10). */
data class MojBrushyUiState(
    val look: MascotLook? = null,
    val lifetimeEarned: Int = 0,
    val streak: Int = 0,
    val goldenUnlocked: Boolean = false,
    val goal: SavingsGoal? = null,
    val owned: List<CosmeticItem> = emptyList(),
    val journey: JourneyProgress = Journey.progress(0),
) {
    val level: Int get() = look?.level ?: 1
    val levelStart: Int get() = LevelRules.THRESHOLDS[level - 1]
    /** Lifetime Zubići for the next form, or null at L8. */
    val nextThreshold: Int? get() = LevelRules.nextThreshold(level)
}

class MojBrushyViewModel(
    look: Flow<MascotLook>,
    lifetimeEarned: Flow<Int>,
    streak: Flow<Int>,
    balance: Flow<Int>,
    settings: Flow<AppSettings>,
    brushedDays: Flow<Int>,
    private val shop: ShopRepository,
) : ViewModel() {
    private val progress = combine(look, lifetimeEarned, streak, brushedDays) { l, earned, s, days ->
        MojBrushyUiState(look = l, lifetimeEarned = earned, streak = s, journey = Journey.progress(days))
    }

    val state: StateFlow<MojBrushyUiState> = combine(progress, balance, shop.owned, settings) { p, b, owned, s ->
        p.copy(
            goldenUnlocked = s.goldenUnlocked,
            goal = SavingsGoal.of(s.savingsGoal, owned, b),
            owned = ShopCatalog.items.filter { it.id in owned },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MojBrushyUiState())

    private val _equipped = MutableStateFlow<CosmeticItem?>(null)
    val equipped = _equipped.asStateFlow()

    /** Wardrobe tap: wear an owned item, or take it off when it is already worn. */
    fun toggle(item: CosmeticItem) {
        val worn = state.value.look?.loadout?.slot(item.category)?.item?.id == item.id
        viewModelScope.launch {
            if (worn) {
                shop.unequip(item.category)
                if (_equipped.value == item) _equipped.value = null
            } else if (shop.equip(item)) {
                _equipped.value = item
            }
        }
    }
}
