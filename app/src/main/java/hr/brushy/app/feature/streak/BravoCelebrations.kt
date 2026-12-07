package hr.brushy.app.feature.streak

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.domain.mascot.CosmeticCategory
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Celebrations (PRODUCT_SPEC §10): each one only changes what the big reward confetti bursts are made
 * of (BRAVO, quiz end, streak and level-up screens). Same size, same length (about a second) as the
 * default confetti; nothing else on screen.
 */
object BravoCelebrations {
    private val pieces: Map<String, DrawScope.(Int, Offset, Float) -> Unit> = mapOf(
        "bravo_zvjezdice" to { i, c, u -> star(c, u * 0.95f, StarColours[i % StarColours.size]) },
        "bravo_srca" to { i, c, u -> heart(c, u * 0.85f, HeartColours[i % HeartColours.size]) },
        "bravo_mjehurici" to { i, c, u -> bubble(c, u * (0.55f + 0.25f * (i % 3))) },
        "bravo_zlatni" to { i, c, u -> if (i % 3 == 2) gem(c, u * 0.8f, GemColours[i % GemColours.size]) else coin(c, u * 0.7f) },
        "bravo_trakice" to { i, c, u -> streamer(c, u, if (i % 2 == 0) BrushyColors.BrushyBlue else BrushyColors.Yellow) },
    )

    fun has(id: String) = id in pieces

    /** The burst piece for [id], for `Confetti(piece = …)`; null for the default confetti. */
    fun piece(id: String?): (DrawScope.(Int, Offset, Float) -> Unit)? = id?.let(pieces::get)
}

/** The worn celebration's burst piece, or null for the default confetti. */
@Composable
fun wornCelebrationPiece() = BravoCelebrations.piece(LocalMascotLook.current?.loadout?.slot(CosmeticCategory.CELEBRATION)?.item?.id)

/**
 * One loud thing at a time (PRODUCT_SPEC §10): false while a reward burst of [burstMillis] plays,
 * so Brushy's effect waits for it.
 */
@Composable
fun rememberBurstDone(animate: Boolean, burstMillis: Int?): Boolean {
    var done by remember { mutableStateOf(!animate || burstMillis == null) }
    LaunchedEffect(Unit) {
        delay((burstMillis ?: 0).toLong())
        done = true
    }
    return done
}

/** Card picture: a few of the celebration's pieces on a soft circle. */
@Composable
fun BravoCelebrationThumbnail(celebrationId: String, modifier: Modifier = Modifier) {
    val piece = BravoCelebrations.piece(celebrationId) ?: return
    Canvas(modifier.background(BrushyColors.CyanLight, CircleShape)) {
        val u = size.minDimension / 7f
        ThumbnailSpots.forEachIndexed { i, (x, y, angle) ->
            val c = Offset(x * size.width, y * size.height)
            rotate(angle, c) { piece(i, c, u) }
        }
    }
}

private val ThumbnailSpots = listOf(
    Triple(.5f, .5f, 0f), Triple(.26f, .32f, -20f), Triple(.74f, .3f, 15f),
    Triple(.28f, .72f, 25f), Triple(.72f, .72f, -10f),
)

private val StarColours = listOf(BrushyColors.Yellow, Color.White, Color(0xFFFFE066), Color(0xFF9FE3F7))
private val HeartColours = listOf(Color(0xFFF96161), Color(0xFFFF8FB1), Color(0xFFE53935), Color.White)
private val GemColours = listOf(Color(0xFF4FC3F7), Color(0xFFFF5CA8), Color(0xFF59CC01))

private fun DrawScope.star(c: Offset, r: Float, colour: Color) {
    val path = Path().apply {
        for (k in 0 until 10) {
            val radius = if (k % 2 == 0) r else r * 0.45f
            val a = -PI / 2 + k * PI / 5
            val x = c.x + (cos(a) * radius).toFloat()
            val y = c.y + (sin(a) * radius).toFloat()
            if (k == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(path, colour)
    drawPath(path, BrushyColors.YellowShadow.copy(alpha = 0.6f), style = Stroke(r * 0.1f))
}

private fun DrawScope.heart(c: Offset, r: Float, colour: Color) {
    val path = Path().apply {
        moveTo(c.x, c.y + r * 0.85f)
        cubicTo(c.x - r * 1.3f, c.y, c.x - r * 0.75f, c.y - r * 1.05f, c.x, c.y - r * 0.4f)
        cubicTo(c.x + r * 0.75f, c.y - r * 1.05f, c.x + r * 1.3f, c.y, c.x, c.y + r * 0.85f)
        close()
    }
    drawPath(path, colour)
    drawCircle(Color.White.copy(alpha = 0.7f), r * 0.16f, Offset(c.x - r * 0.42f, c.y - r * 0.35f))
}

private fun DrawScope.bubble(c: Offset, r: Float) {
    drawCircle(Color.White.copy(alpha = 0.5f), r, c)
    drawCircle(Color(0xFF4FC3F7), r, c, style = Stroke(r * 0.14f))
    drawCircle(Color.White, r * 0.24f, Offset(c.x - r * 0.38f, c.y - r * 0.38f))
}

private fun DrawScope.coin(c: Offset, r: Float) {
    drawCircle(BrushyColors.YellowShadow, r, c)
    drawCircle(Color(0xFFFFD54F), r * 0.78f, c)
    drawCircle(Color.White.copy(alpha = 0.8f), r * 0.18f, Offset(c.x - r * 0.3f, c.y - r * 0.3f))
}

private fun DrawScope.gem(c: Offset, r: Float, colour: Color) {
    val path = Path().apply {
        moveTo(c.x, c.y - r); lineTo(c.x + r * 0.7f, c.y); lineTo(c.x, c.y + r); lineTo(c.x - r * 0.7f, c.y); close()
    }
    drawPath(path, colour)
    drawLine(Color.White.copy(alpha = 0.75f), Offset(c.x - r * 0.25f, c.y - r * 0.45f), Offset(c.x, c.y - r * 0.7f), r * 0.14f, StrokeCap.Round)
}

private fun DrawScope.streamer(c: Offset, u: Float, colour: Color) {
    val path = Path().apply {
        moveTo(c.x - u * 1.2f, c.y)
        cubicTo(c.x - u * 0.6f, c.y - u * 0.9f, c.x - u * 0.2f, c.y + u * 0.9f, c.x + u * 0.3f, c.y)
        cubicTo(c.x + u * 0.6f, c.y - u * 0.6f, c.x + u, c.y + u * 0.4f, c.x + u * 1.2f, c.y - u * 0.1f)
    }
    drawPath(path, colour, style = Stroke(u * 0.3f, cap = StrokeCap.Round))
}
