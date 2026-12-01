package hr.brushy.app.core.ui.mascot

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import hr.brushy.app.core.assets.AssetCatalog
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.domain.mascot.LayerPosition
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.MascotMood

/** Decorator component (thesis 8.5): something that draws the mascot. */
interface MascotLayer {
    @Composable
    fun Draw(modifier: Modifier)
}

/** Concrete component: the base Brushy art (evolution level, golden, or a mood pose). */
class BaseMascot(@DrawableRes private val art: Int) : MascotLayer {
    @Composable
    override fun Draw(modifier: Modifier) {
        Image(painterResource(art), contentDescription = null, modifier = modifier, contentScale = ContentScale.Fit)
    }
}

/** Decorator: draws [inner] plus one cosmetic layer, behind it (effect-back) or in front. */
class CosmeticLayer(private val inner: MascotLayer, @DrawableRes private val art: Int, private val behind: Boolean) : MascotLayer {
    @Composable
    override fun Draw(modifier: Modifier) {
        Box(modifier) {
            if (behind) Image(painterResource(art), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            inner.Draw(Modifier.fillMaxSize())
            if (!behind) Image(painterResource(art), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        }
    }
}

/** Null Object: an empty slot (or an item without worn art) passes drawing through unchanged. */
class EmptyLayer(private val inner: MascotLayer) : MascotLayer {
    @Composable
    override fun Draw(modifier: Modifier) = inner.Draw(modifier)
}

/** Wraps [base] in one layer per position, back → front (effect-back, cape, belt, brush, crown, effect-front). */
fun decorate(base: MascotLayer, loadout: Loadout, catalog: AssetCatalog): MascotLayer =
    loadout.layers().fold(base) { inner, (position, slot) ->
        val art = slot.item?.let { catalog.layer(it.id, position) }
        if (art == null) EmptyLayer(inner) else CosmeticLayer(inner, art, behind = position == LayerPosition.EFFECT_BACK)
    }

/**
 * Draws Brushy: [form] art (or a [mood] pose when given) with [loadout] cosmetics layered on top.
 * Store previews pass `loadout.preview(item)`. Size it with [modifier]; layer art shares the base
 * canvas so all layers align.
 */
@Composable
fun MascotRenderer(form: MascotForm, modifier: Modifier = Modifier, loadout: Loadout = Loadout(), mood: MascotMood? = null) {
    val catalog = rememberAssetCatalog()
    val base = BaseMascot(if (mood != null) catalog.mascot(mood) else catalog.mascot(form))
    decorate(base, loadout, catalog).Draw(modifier)
}
