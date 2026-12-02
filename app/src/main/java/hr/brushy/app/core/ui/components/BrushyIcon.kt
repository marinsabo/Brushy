package hr.brushy.app.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.assets.rememberAssetCatalog

/** Draws the icon for a logical [key] via `AssetCatalog` (`ic_<key>` or its fallback). Size it with [modifier]. */
@Composable
fun BrushyIcon(key: String, modifier: Modifier = Modifier, contentDescription: String? = null, tint: Color? = null) {
    Image(
        painter = painterResource(rememberAssetCatalog().icon(key)),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
        alpha = if (key == AssetKeys.ZUBICI) 0.72f else 1f,
        colorFilter = tint?.let { ColorFilter.tint(it) },
    )
}
