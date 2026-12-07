package hr.brushy.app.core.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import hr.brushy.app.core.ui.theme.BrushyColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class PieceKind { Dot, Star, Squiggle, Bar }

private data class Piece(val x: Float, val y: Float, val kind: PieceKind, val color: Color, val size: Float, val angle: Float, val phase: Float)

/**
 * Celebration confetti (Streak extended, Quiz end, correct answer): red dots, yellow stars, green
 * squiggles and blue bars, gently floating. Deterministic for a given [seed] (screenshot tests).
 * Fills [modifier]'s bounds; draw it behind or around the mascot. A BRAVO celebration (PRODUCT_SPEC
 * §10) swaps the pieces through [piece]: piece index, centre and size unit, already rotated.
 */
@Composable
fun Confetti(
    modifier: Modifier = Modifier,
    count: Int = 26,
    seed: Int = 7,
    animate: Boolean = true,
    burstMillis: Int? = null,
    piece: (DrawScope.(index: Int, centre: Offset, unit: Float) -> Unit)? = null,
) {
    val pieces = remember(count, seed) {
        val r = Random(seed)
        val palette = mapOf(
            PieceKind.Dot to BrushyColors.Red, PieceKind.Star to BrushyColors.Yellow,
            PieceKind.Squiggle to BrushyColors.Green, PieceKind.Bar to BrushyColors.BrushyBlue,
        )
        List(count) {
            val kind = PieceKind.entries[it % PieceKind.entries.size]
            Piece(r.nextFloat(), r.nextFloat(), kind, if (kind == PieceKind.Bar && r.nextBoolean()) BrushyColors.Cyan else palette.getValue(kind), 0.6f + r.nextFloat() * 0.6f, r.nextFloat() * 360f, r.nextFloat())
        }
    }
    val burst = if (animate && burstMillis != null) {
        val progress = remember { Animatable(0f) }
        LaunchedEffect(burstMillis) { progress.animateTo(1f, tween(burstMillis)) }
        progress.value
    } else 1f
    val t = if (animate && burstMillis == null) {
        val transition = rememberInfiniteTransition(label = "confetti")
        transition.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse), label = "t").value
    } else 0f
    Canvas(modifier) {
        val unit = size.minDimension / 22f
        pieces.forEachIndexed { i, p ->
            val dy = sin((t + p.phase) * 2 * PI).toFloat() * unit * 0.6f
            val c = Offset(
                (0.5f + (p.x - 0.5f) * burst) * size.width,
                (0.5f + (p.y - 0.5f) * burst) * size.height + dy,
            )
            rotate(p.angle + t * 40f, c) { if (piece != null) piece(i, c, unit * p.size) else drawPiece(p, c, unit * p.size) }
        }
    }
}

private fun DrawScope.drawPiece(p: Piece, c: Offset, u: Float) {
    when (p.kind) {
        PieceKind.Dot -> drawCircle(p.color, u * 0.55f, c)
        PieceKind.Bar -> drawLine(p.color, c.copy(x = c.x - u * 0.6f), c.copy(x = c.x + u * 0.6f), u * 0.32f, StrokeCap.Round)
        PieceKind.Star -> drawPath(star(c, u * 0.9f), p.color)
        PieceKind.Squiggle -> drawPath(
            Path().apply {
                moveTo(c.x - u, c.y)
                quadraticTo(c.x - u * 0.5f, c.y - u * 0.7f, c.x, c.y)
                quadraticTo(c.x + u * 0.5f, c.y + u * 0.7f, c.x + u, c.y)
            },
            p.color, style = Stroke(u * 0.28f, cap = StrokeCap.Round),
        )
    }
}

private fun star(c: Offset, r: Float) = Path().apply {
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) r else r * 0.45f
        val a = -PI / 2 + i * PI / 5
        val x = c.x + (cos(a) * radius).toFloat()
        val y = c.y + (sin(a) * radius).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private data class Bubble(val x: Float, val y: Float, val r: Float, val speed: Float)

/**
 * Floating translucent soap bubbles (Timer background). Bubbles rise slowly and wrap around;
 * deterministic for a given [seed].
 */
@Composable
fun Bubbles(modifier: Modifier = Modifier, count: Int = 14, seed: Int = 3, animate: Boolean = true) {
    val bubbles = remember(count, seed) {
        val r = Random(seed)
        List(count) { Bubble(r.nextFloat(), r.nextFloat(), 0.012f + r.nextFloat() * 0.03f, 0.4f + r.nextFloat() * 0.6f) }
    }
    val t = if (animate) {
        val transition = rememberInfiniteTransition(label = "bubbles")
        transition.animateFloat(0f, 1f, infiniteRepeatable(tween(14_000, easing = LinearEasing)), label = "t").value
    } else 0f
    Canvas(modifier) {
        bubbles.forEach { b ->
            val radius = b.r * size.width
            val y = ((b.y - t * b.speed) % 1f + 1f) % 1f
            val c = Offset(b.x * size.width, y * (size.height + radius * 2) - radius)
            drawCircle(Color.White.copy(alpha = 0.18f), radius, c)
            drawCircle(Color.White.copy(alpha = 0.75f), radius, c, style = Stroke(radius * 0.12f))
            drawCircle(Color.White.copy(alpha = 0.9f), radius * 0.22f, c + Offset(-radius * 0.38f, -radius * 0.38f))
        }
    }
}
