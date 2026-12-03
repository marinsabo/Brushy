package hr.brushy.app.feature.mojbrushy

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.ui.mascot.MascotCrop
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.journey.JourneyStop

private val PostcardShape = RoundedCornerShape(14.dp)
private val Sky = Color(0xFFBDEBFF)
private val River = Color(0xFF3F8FD8)
private val Grass = Color(0xFF7CCB5B)
private val Hill = Color(0xFF4FA85A)
private val Roof = Color(0xFFD9553B)
private val Wall = Color(0xFFF3E6CF)
private val Stone = Color(0xFFC9BCA6)

/**
 * A stop's postcard. Bundled art `journey_<id>` wins when the owner adds it; the first stops are
 * drawn from simple shapes with Brushy, the rest show a placeholder until art arrives.
 * Locked stops are greyed out.
 */
@Composable
fun JourneyPostcard(stop: JourneyStop, reached: Boolean, modifier: Modifier = Modifier) {
    val catalog = rememberAssetCatalog()
    val art = catalog.drawableOrZero("journey_${stop.id}")
    Box(
        modifier.clip(PostcardShape).background(Sky).border(2.dp, BrushyColors.White, PostcardShape).alpha(if (reached) 1f else 0.45f),
    ) {
        when {
            art != 0 -> Image(painterResource(art), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            stop.id == "vukovar" -> Scene { vukovar() }
            stop.id == "zagreb" -> Scene { zagreb() }
            stop.id == "plitvice" -> Scene { plitvice() }
            else -> Placeholder(stop)
        }
        if (art == 0 && stop.id in DRAWN) {
            MascotRenderer(
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 4.dp)
                    .fillMaxSize(0.38f).clip(RoundedCornerShape(50)),
                crop = MascotCrop.Avatar,
                animateEffects = false,
            )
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

private val DRAWN = setOf("vukovar", "zagreb", "plitvice")

@Composable
private fun BoxScope.Scene(draw: DrawScope.() -> Unit) {
    Canvas(Modifier.matchParentSize(), onDraw = draw)
}

@Composable
private fun BoxScope.Placeholder(stop: JourneyStop) {
    Canvas(Modifier.matchParentSize()) {
        drawRect(Brush.verticalGradient(listOf(Sky, Color(0xFFE9F7FF))))
        hills(Hill.copy(alpha = 0.5f))
    }
    Text(stop.name.take(1), Modifier.align(Alignment.Center), style = BrushyType.Display, color = BrushyColors.White)
}

private fun DrawScope.hills(color: Color) {
    val w = size.width
    val h = size.height
    drawPath(
        Path().apply {
            moveTo(0f, h * 0.78f)
            quadraticTo(w * 0.25f, h * 0.58f, w * 0.5f, h * 0.74f)
            quadraticTo(w * 0.75f, h * 0.6f, w, h * 0.72f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        },
        color,
    )
}

/** The Danube and the water tower. */
private fun DrawScope.vukovar() {
    val w = size.width
    val h = size.height
    drawRect(Grass, Offset(0f, h * 0.62f), Size(w, h * 0.38f))
    drawPath(
        Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(w * 0.3f, h * 0.7f, w * 0.6f, h * 0.9f, w, h * 0.8f)
            lineTo(w, h * 0.95f)
            cubicTo(w * 0.6f, h * 1.02f, w * 0.3f, h * 0.86f, 0f, h * 0.94f)
            close()
        },
        River,
    )
    val towerX = w * 0.68f
    drawRect(Stone, Offset(towerX - w * 0.05f, h * 0.3f), Size(w * 0.1f, h * 0.36f))
    drawRoundRect(Stone, Offset(towerX - w * 0.12f, h * 0.2f), Size(w * 0.24f, h * 0.13f), CornerRadius(w * 0.05f))
    drawRect(Color(0xFF8C1C13), Offset(towerX - 1.5f, h * 0.06f), Size(3f, h * 0.15f))
    drawRect(Roof, Offset(towerX + 1.5f, h * 0.06f), Size(w * 0.09f, h * 0.035f))
    drawRect(Color.White, Offset(towerX + 1.5f, h * 0.095f), Size(w * 0.09f, h * 0.035f))
    drawRect(River, Offset(towerX + 1.5f, h * 0.13f), Size(w * 0.09f, h * 0.035f))
}

/** Red roofs and the cathedral's two spires. */
private fun DrawScope.zagreb() {
    val w = size.width
    val h = size.height
    hills(Grass)
    listOf(0.08f, 0.26f, 0.44f).forEach { x -> house(w * x, h * 0.6f, w * 0.17f, h * 0.18f) }
    listOf(0.7f, 0.82f).forEach { x ->
        drawRect(Wall, Offset(w * x, h * 0.3f), Size(w * 0.08f, h * 0.48f))
        drawPath(
            Path().apply {
                moveTo(w * x - 2f, h * 0.3f)
                lineTo(w * (x + 0.04f), h * 0.08f)
                lineTo(w * (x + 0.08f) + 2f, h * 0.3f)
                close()
            },
            Stone,
        )
    }
    drawRect(Wall, Offset(w * 0.68f, h * 0.5f), Size(w * 0.24f, h * 0.28f))
}

private fun DrawScope.house(x: Float, y: Float, width: Float, height: Float) {
    drawRect(Wall, Offset(x, y), Size(width, height))
    drawPath(
        Path().apply {
            moveTo(x - 3f, y)
            lineTo(x + width / 2, y - height * 0.6f)
            lineTo(x + width + 3f, y)
            close()
        },
        Roof,
    )
}

/** Green hills, a waterfall and the lakes. */
private fun DrawScope.plitvice() {
    val w = size.width
    val h = size.height
    drawPath(
        Path().apply {
            moveTo(0f, h * 0.55f)
            quadraticTo(w * 0.3f, h * 0.2f, w * 0.6f, h * 0.45f)
            quadraticTo(w * 0.85f, h * 0.25f, w, h * 0.4f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        },
        Hill,
    )
    drawRect(Color(0xFF9BE3F2), Offset(w * 0.52f, h * 0.38f), Size(w * 0.12f, h * 0.38f))
    drawRect(Color.White.copy(alpha = 0.7f), Offset(w * 0.56f, h * 0.38f), Size(w * 0.03f, h * 0.38f))
    drawOval(Color(0xFF2EC4C9), Offset(w * 0.3f, h * 0.72f), Size(w * 0.65f, h * 0.2f))
    drawOval(Color(0xFF2EC4C9), Offset(w * 0.55f, h * 0.3f), Size(w * 0.3f, h * 0.1f))
}
