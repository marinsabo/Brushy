package hr.brushy.app.feature.shop

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import hr.brushy.app.core.ui.mascot.ItemThumbnail
import hr.brushy.app.feature.streak.BravoCelebrationThumbnail
import hr.brushy.app.feature.streak.BravoCelebrations
import hr.brushy.app.feature.timer.TimerStyleThumbnail
import hr.brushy.app.feature.timer.TimerStyles

/** A store or wardrobe card picture: timer styles and celebrations are drawn by their features. */
@Composable
fun ShopItemThumbnail(itemId: String, modifier: Modifier = Modifier) = when {
    TimerStyles.has(itemId) -> TimerStyleThumbnail(itemId, modifier)
    BravoCelebrations.has(itemId) -> BravoCelebrationThumbnail(itemId, modifier)
    else -> ItemThumbnail(itemId, modifier)
}
