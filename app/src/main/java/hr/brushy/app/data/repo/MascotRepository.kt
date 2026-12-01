package hr.brushy.app.data.repo

import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Everything needed to draw the child's Brushy: base form (level/golden) + equipped cosmetics. */
data class MascotLook(val level: Int, val form: MascotForm, val loadout: Loadout)

class MascotRepository(economy: EconomyRepository, settings: SettingsRepository, shop: ShopRepository) {
    val look: Flow<MascotLook> = combine(economy.level, settings.settings, shop.loadout) { level, s, loadout ->
        MascotLook(level, MascotForm.of(level, s.goldenUnlocked), loadout)
    }
}
