package hr.brushy.app.feature.mojbrushy

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.journey.JourneyStop

private val PostcardShape = RoundedCornerShape(14.dp)
private val Sky = Color(0xFFBDEBFF)

/**
 * A stop's postcard: the bundled art `journey_<id>` (sources in `assets-source/journey/`), or a
 * sky with the stop's initial if a new stop has no art yet. Locked stops are greyed out.
 */
@Composable
fun JourneyPostcard(stop: JourneyStop, reached: Boolean, modifier: Modifier = Modifier) {
    val art = rememberAssetCatalog().drawableOrZero("journey_${stop.id}")
    Box(
        modifier.clip(PostcardShape).background(Sky).border(2.dp, BrushyColors.White, PostcardShape).alpha(if (reached) 1f else 0.45f),
    ) {
        if (art != 0) {
            Image(painterResource(art), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Sky, Color(0xFFE9F7FF)))))
            Text(stop.name.take(1), Modifier.align(Alignment.Center), style = BrushyType.Display, color = BrushyColors.White)
        }
        Text(
            stop.name,
            Modifier.align(Alignment.TopCenter).fillMaxWidth().background(Color.White.copy(alpha = 0.8f)).padding(vertical = 2.dp),
            style = BrushyType.Caption.copy(fontSize = 12.sp),
            color = BrushyColors.TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
