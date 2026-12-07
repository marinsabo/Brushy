package hr.brushy.app.feature.timer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import hr.brushy.app.core.ui.mascot.CodeEffects
import hr.brushy.app.core.ui.mascot.systemRemovesAnimations
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Timer styles (PRODUCT_SPEC §10): shop items that swap the plain ring's disc for a four-beat story. */
object TimerStyles {
    private val ids = setOf("timer_blago", "timer_izlijeganje", "timer_mjesec", "timer_bambus", "timer_utakmica", "timer_plak")

    fun has(id: String) = id in ids
}

private const val Still = 0.3f

/**
 * The story of [styleId] at [progress] (0..1 of the session): one beat per 30-second quadrant, a payoff over
 * the last tenth. Drawn in a square at the centre of [modifier]'s box. Without [animate] (and under reduced
 * motion) nothing moves except the progress itself.
 */
@Composable
fun TimerStyleScene(styleId: String, progress: Float, modifier: Modifier = Modifier, animate: Boolean = true) {
    val running = animate && !systemRemovesAnimations()
    val clock = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                clock.floatValue += (now - last) / 1e9f
                last = now
            }
        }
    }
    Canvas(modifier) {
        val s = size.minDimension
        val p = progress.coerceIn(0f, 1f)
        val t = if (running) clock.floatValue else Still
        // Everything below is drawn in a unit square.
        withTransform({
            translate((size.width - s) / 2, (size.height - s) / 2)
            scale(s, s, Offset.Zero)
        }) {
            clipRect(0f, 0f, 1f, 1f) {
                when (styleId) {
                    "timer_blago" -> drawTreasure(p, t)
                    "timer_izlijeganje" -> drawHatching(p, t)
                    "timer_mjesec" -> drawMoonFlight(p, t)
                    "timer_bambus" -> drawBamboo(p, t)
                    "timer_utakmica" -> drawMatch(p, t)
                    "timer_plak" -> drawPlaque(p, t)
                }
            }
        }
    }
}

/** The payoff frame on a round card, 52 dp, for shop and wardrobe cards. */
@Composable
fun TimerStyleThumbnail(styleId: String, modifier: Modifier = Modifier) {
    Box(modifier.size(52.dp).clip(CircleShape)) {
        TimerStyleScene(styleId, 1f, Modifier.fillMaxSize(), animate = false)
    }
}

private fun smooth(x: Float): Float {
    val c = x.coerceIn(0f, 1f)
    return c * c * (3 - 2 * c)
}

private fun mix(a: Float, b: Float, k: Float) = a + (b - a) * k

/** 0 until the last tenth of the session, then 0..1 for the payoff. */
private fun payoff(p: Float) = smooth((p - 0.9f) / 0.1f)

private fun DrawScope.fill(brush: Brush) = drawRect(brush, size = Size(1f, 1f))

private fun DrawScope.disc(color: Color, x: Float, y: Float, r: Float, alpha: Float = 1f) =
    drawCircle(color, r, Offset(x, y), alpha = alpha)

private fun DrawScope.sky(top: Color, bottom: Color) =
    fill(Brush.verticalGradient(listOf(top, bottom), startY = 0f, endY = 1f))

private fun DrawScope.star(at: Offset, r: Float, color: Color, alpha: Float = 1f) {
    val path = Path()
    for (i in 0 until 8) {
        val a = i * PI / 4 - PI / 2
        val rad = if (i % 2 == 0) r else r * 0.35f
        val x = at.x + cos(a).toFloat() * rad
        val y = at.y + sin(a).toFloat() * rad
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color, alpha)
}

private fun DrawScope.leaf(at: Offset, angle: Float, len: Float, color: Color) = rotate(angle, at) {
    val path = Path().apply {
        moveTo(at.x, at.y)
        quadraticTo(at.x + len * 0.5f, at.y - len * 0.28f, at.x + len, at.y)
        quadraticTo(at.x + len * 0.5f, at.y + len * 0.22f, at.x, at.y)
        close()
    }
    drawPath(path, color)
}

private fun polygon(vararg points: Float) = Path().apply {
    moveTo(points[0], points[1])
    for (i in 2 until points.size step 2) lineTo(points[i], points[i + 1])
    close()
}

// ---- Potraga za blagom: a ship sails to the chest, which opens at the end.

private val SeaLight = Color(0xFF4FC3F7)
private val SeaDeep = Color(0xFF1E88E5)
private val Wood = Color(0xFF8D5524)
private val WoodDark = Color(0xFF5D3A1A)
private val Gold = Color(0xFFFFC800)

private fun DrawScope.drawTreasure(p: Float, t: Float) {
    val pay = payoff(p)
    fill(Brush.verticalGradient(0f to Color(0xFF8FD8FF), 0.62f to Color(0xFFE3F6FF), 0.62f to SeaLight, 1f to SeaDeep, startY = 0f, endY = 1f))
    disc(Color(0xFFFFE066), 0.82f, 0.16f, 0.07f)
    for (row in 0..2) {
        val y0 = 0.72f + row * 0.1f
        val wave = Path().apply {
            moveTo(0f, y0)
            var x = 0f
            while (x <= 1f) {
                lineTo(x, y0 + 0.012f * sin(x * 9f + t * 2f + row * 1.7f))
                x += 0.04f
            }
        }
        drawPath(wave, Color.White, alpha = 0.45f, style = Stroke(0.01f, cap = StrokeCap.Round))
    }
    // Sand bank with the chest.
    drawOval(Color(0xFFFFD98E), Offset(0.64f, 0.64f), Size(0.34f, 0.12f))
    val cx = 0.82f
    val hinge = Offset(cx + 0.08f, 0.6f)
    drawRoundRect(Wood, Offset(cx - 0.08f, 0.6f), Size(0.16f, 0.075f), CornerRadius(0.012f))
    drawRect(Gold, Offset(cx - 0.012f, 0.6f), Size(0.024f, 0.075f))
    if (pay > 0f) {
        disc(Color(0xFFFFF3B0), cx, 0.58f, 0.16f * pay, alpha = 0.7f)
        drawRoundRect(Gold, Offset(cx - 0.07f, 0.585f), Size(0.14f, 0.025f), CornerRadius(0.01f))
        disc(Gold, cx - 0.03f, 0.58f, 0.022f)
        disc(Gold, cx + 0.025f, 0.575f, 0.025f)
        disc(Color(0xFFFFE066), cx, 0.565f, 0.02f)
    }
    rotate(pay * 70f, hinge) {
        drawRoundRect(WoodDark, Offset(cx - 0.08f, 0.55f), Size(0.16f, 0.055f), CornerRadius(0.025f))
        drawRect(Gold, Offset(cx - 0.012f, 0.55f), Size(0.024f, 0.055f))
    }
    drawRoundRect(Gold, Offset(cx - 0.015f, 0.625f), Size(0.03f, 0.025f), CornerRadius(0.006f))
    if (pay > 0f) {
        star(Offset(cx - 0.14f, 0.45f), 0.03f * pay, Color.White)
        star(Offset(cx + 0.1f, 0.4f), 0.04f * pay, Color(0xFFFFE066))
        star(Offset(cx + 0.02f, 0.33f), 0.025f * pay, Color.White)
    }
    // The ship.
    val x = mix(0.17f, 0.5f, p)
    val y = 0.66f + sin(t * 2f) * 0.008f
    drawLine(WoodDark, Offset(x, y - 0.04f), Offset(x, y - 0.25f), 0.012f, StrokeCap.Round)
    drawPath(polygon(x + 0.01f, y - 0.24f, x + 0.11f, y - 0.09f, x + 0.01f, y - 0.09f), Color.White)
    drawPath(polygon(x - 0.01f, y - 0.21f, x - 0.1f, y - 0.09f, x - 0.01f, y - 0.09f), Color(0xFFFFF3E0))
    drawPath(polygon(x, y - 0.25f, x + 0.07f, y - 0.23f, x, y - 0.21f), Color(0xFFF96161))
    drawPath(polygon(x - 0.12f, y - 0.05f, x + 0.12f, y - 0.05f, x + 0.08f, y + 0.035f, x - 0.08f, y + 0.035f), Wood)
    drawRect(WoodDark, Offset(x - 0.115f, y - 0.05f), Size(0.23f, 0.012f))
    drawOval(Color.White, Offset(x - 0.12f, y + 0.02f), Size(0.24f, 0.03f), alpha = 0.6f)
}

// ---- Izlijeganje: an egg cracks a bit more every beat and a baby dino hatches.

private val EggShell = Color(0xFFFFF4D6)
private val EggSpot = Color(0xFFA5D6A7)
private val DinoGreen = Color(0xFF7CC576)
private val DinoBelly = Color(0xFFD9F2B5)

private fun DrawScope.drawHatching(p: Float, t: Float) {
    val pay = payoff(p)
    val beat = minOf(3, (p * 4).toInt())
    sky(Color(0xFFFFF1D0), Color(0xFFFFD7B5))
    // Nest.
    drawOval(Color(0xFF9C6B3C), Offset(0.15f, 0.7f), Size(0.7f, 0.22f))
    for (i in 0 until 14) {
        val a = CodeEffects.rnd(i, 1)
        val x = 0.2f + 0.6f * a
        drawLine(Color(0xFFD9A55B), Offset(x, 0.78f), Offset(x + (CodeEffects.rnd(i, 2) - 0.5f) * 0.12f, 0.72f), 0.012f, StrokeCap.Round)
    }
    val cx = 0.5f
    val cy = 0.5f
    val rx = 0.17f
    val ry = 0.22f
    fun egg() {
        drawOval(EggShell, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))
        drawOval(Color(0xFFE8CFA0), Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2), style = Stroke(0.008f))
        for ((dx, dy, r) in listOf(Triple(-0.08f, -0.1f, 0.022f), Triple(0.07f, -0.14f, 0.017f), Triple(0.09f, 0.08f, 0.024f), Triple(-0.1f, 0.12f, 0.016f))) {
            disc(EggSpot, cx + dx, cy + dy, r)
        }
    }
    if (pay == 0f) {
        val shake = if (t == Still) 0f else sin(t * 16f) * beat * 1.2f
        rotate(shake, Offset(cx, 0.72f)) {
            egg()
            val zig = listOf(-0.15f to 0f, -0.09f to -0.05f, -0.03f to 0.03f, 0.04f to -0.04f, 0.1f to 0.03f, 0.15f to -0.01f)
            val length = (p / 0.9f).coerceIn(0f, 1f) * (zig.size - 1)
            val crack = Path().apply {
                moveTo(cx + zig[0].first, cy + zig[0].second)
                for (i in 1 until zig.size) {
                    val k = (length - (i - 1)).coerceIn(0f, 1f)
                    if (k == 0f) break
                    lineTo(cx + mix(zig[i - 1].first, zig[i].first, k), cy + mix(zig[i - 1].second, zig[i].second, k))
                }
            }
            if (length > 0f) drawPath(crack, Color(0xFF8D6E4B), style = Stroke(0.011f, cap = StrokeCap.Round))
            if (beat >= 2) drawLine(Color(0xFF8D6E4B), Offset(cx - 0.03f, cy + 0.03f), Offset(cx - 0.05f, cy + 0.1f), 0.009f, StrokeCap.Round)
        }
        return
    }
    // Hatched: the dino sits in the lower shell, the top half has flown off.
    val rise = (1f - pay) * 0.1f
    disc(DinoGreen, cx, cy + 0.08f + rise, 0.15f)
    disc(DinoBelly, cx, cy + 0.12f + rise, 0.1f)
    disc(DinoGreen, cx, cy - 0.04f + rise, 0.13f)
    for (dx in listOf(-0.07f, 0f, 0.07f)) {
        drawPath(polygon(cx + dx - 0.025f, cy - 0.15f + rise, cx + dx, cy - 0.21f + rise, cx + dx + 0.025f, cy - 0.15f + rise), Color(0xFFFFA726))
    }
    for (dx in listOf(-0.055f, 0.055f)) {
        disc(Color.White, cx + dx, cy - 0.05f + rise, 0.03f)
        disc(Color(0xFF3E2723), cx + dx, cy - 0.045f + rise, 0.016f)
        disc(Color(0xFFF8BBD0), cx + dx * 1.6f, cy + 0.0f + rise, 0.02f, alpha = 0.8f)
    }
    drawArc(Color(0xFF3E2723), 20f, 140f, false, Offset(cx - 0.035f, cy - 0.025f + rise), Size(0.07f, 0.045f), style = Stroke(0.008f, cap = StrokeCap.Round))
    val y0 = cy
    val shell = Path().apply {
        moveTo(cx + rx, y0)
        arcTo(Rect(cx - rx, cy - ry, cx + rx, cy + ry), 0f, 180f, false)
        var x = cx - rx
        var up = false
        while (x < cx + rx - 0.001f) {
            x += rx * 2 / 6
            lineTo(x, y0 + if (up) 0f else -0.05f)
            up = !up
        }
        close()
    }
    drawPath(shell, EggShell)
    drawPath(shell, Color(0xFFE8CFA0), style = Stroke(0.008f))
    // The top half flies up and away.
    translate(0f, -pay * 0.2f) {
        rotate(pay * 20f, Offset(cx, cy)) {
            clipRect(0f, 0f, 1f, y0) {
                drawOval(EggShell, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2), alpha = 1f - pay)
            }
        }
    }
    star(Offset(0.25f, 0.3f), 0.035f * pay, Color(0xFFFFE066))
    star(Offset(0.76f, 0.26f), 0.045f * pay, Color.White)
}

// ---- Let na Mjesec: a rocket drops a stage every beat and lands on the Moon.

private val MoonGrey = Color(0xFFE0E0E0)

private fun DrawScope.drawMoonFlight(p: Float, t: Float) {
    val pay = payoff(p)
    val beat = minOf(3, (p * 4).toInt())
    val f = p * 4 - beat
    sky(Color(0xFF0D1B4C), Color(0xFF3B2A7A))
    for (i in 0 until 22) {
        val twinkle = if (t == Still) 0.8f else 0.55f + 0.45f * sin(t * 2f + CodeEffects.rnd(i, 3) * 6.3f)
        disc(Color.White, CodeEffects.rnd(i, 1), CodeEffects.rnd(i, 2) * 0.55f, 0.006f + 0.006f * CodeEffects.rnd(i, 4), alpha = twinkle)
    }
    disc(Color(0xFF4FC3F7), 0.16f, 0.2f, 0.07f)
    disc(Color(0xFF66BB6A), 0.14f, 0.19f, 0.03f)
    // The Moon.
    drawCircle(Brush.radialGradient(0f to Color.White, 1f to MoonGrey, center = Offset(0.5f, 1.3f), radius = 0.8f), 0.8f, Offset(0.5f, 1.4f))
    for ((x, y, r) in listOf(Triple(0.3f, 0.72f, 0.04f), Triple(0.62f, 0.74f, 0.05f), Triple(0.8f, 0.7f, 0.025f), Triple(0.46f, 0.85f, 0.035f))) {
        disc(Color(0xFFBDBDBD), x, y, r)
    }
    // Flag planted on landing.
    if (pay > 0f) {
        val top = 0.64f - 0.14f * pay
        drawLine(Color.White, Offset(0.76f, 0.64f), Offset(0.76f, top), 0.008f, StrokeCap.Round)
        drawPath(polygon(0.76f, top, 0.85f, top + 0.025f, 0.76f, top + 0.05f), Color(0xFFF96161))
        star(Offset(0.2f, 0.38f), 0.03f * pay, Color(0xFFFFE066))
        star(Offset(0.82f, 0.32f), 0.035f * pay, Color.White)
    }
    val cx = 0.5f
    val cb = 0.3f + 0.3f * p
    val left = 3 - beat
    val flame = (1f - pay) * (0.07f + if (t == Still) 0f else 0.025f * sin(t * 30f))
    val tail = cb + 0.05f * left
    drawPath(
        Path().apply {
            moveTo(cx - 0.035f, tail)
            quadraticTo(cx, tail + flame * 2.2f, cx + 0.035f, tail)
            close()
        },
        Color(0xFFFFA726),
    )
    drawPath(
        Path().apply {
            moveTo(cx - 0.02f, tail)
            quadraticTo(cx, tail + flame * 1.4f, cx + 0.02f, tail)
            close()
        },
        Color(0xFFFFF176),
    )
    fun stage(top: Float, i: Int, alpha: Float = 1f) {
        drawRoundRect(if (i % 2 == 0) Color(0xFFB0BEC5) else Color(0xFFFF8A65), Offset(cx - 0.05f, top), Size(0.1f, 0.045f), CornerRadius(0.008f), alpha = alpha)
    }
    for (i in 0 until left) stage(cb + 0.05f * i, i)
    // The stage that just dropped falls away.
    if (beat >= 1 && f < 0.4f) stage(cb + 0.05f * left + f / 0.4f * 0.3f, left, 1f - f / 0.4f)
    if (pay > 0f) {
        drawLine(Color(0xFFB0BEC5), Offset(cx - 0.05f, cb - 0.02f), Offset(cx - 0.1f, cb + 0.03f), 0.012f, StrokeCap.Round)
        drawLine(Color(0xFFB0BEC5), Offset(cx + 0.05f, cb - 0.02f), Offset(cx + 0.1f, cb + 0.03f), 0.012f, StrokeCap.Round)
    }
    drawPath(polygon(cx - 0.06f, cb - 0.07f, cx - 0.115f, cb + 0.01f, cx - 0.06f, cb), Color(0xFFF96161))
    drawPath(polygon(cx + 0.06f, cb - 0.07f, cx + 0.115f, cb + 0.01f, cx + 0.06f, cb), Color(0xFFF96161))
    val body = Path().apply {
        moveTo(cx - 0.06f, cb)
        lineTo(cx - 0.06f, cb - 0.12f)
        quadraticTo(cx, cb - 0.28f, cx + 0.06f, cb - 0.12f)
        lineTo(cx + 0.06f, cb)
        close()
    }
    drawPath(body, Color.White)
    drawPath(body, Color(0xFFCFD8DC), style = Stroke(0.007f))
    disc(Color(0xFF4FC3F7), cx, cb - 0.12f, 0.028f)
    drawCircle(Color(0xFFF96161), 0.028f, Offset(cx, cb - 0.12f), style = Stroke(0.008f))
}

// ---- Bambus raste: one segment per beat, leaves at the end.

private val BambooLight = Color(0xFF9CCC65)
private val BambooDark = Color(0xFF558B2F)

private fun DrawScope.drawBamboo(p: Float, t: Float) {
    val pay = payoff(p)
    sky(Color(0xFFDFF5E0), Color(0xFFFFF8E1))
    disc(Color(0xFFFFE066), 0.82f, 0.17f, 0.07f)
    for ((x, h) in listOf(0.2f to 0.3f, 0.78f to 0.38f, 0.9f to 0.24f)) {
        drawRoundRect(Color(0xFFC5E1A5), Offset(x - 0.02f, 0.86f - h), Size(0.04f, h), CornerRadius(0.015f))
    }
    val base = 0.86f
    val seg = 0.165f
    val grown = p * 4 * seg
    val cx = 0.5f
    for (i in 0 until 4) {
        val len = (grown - i * seg).coerceIn(0f, seg)
        if (len <= 0f) break
        val sway = if (t == Still) 0f else sin(t * 1.5f) * 0.004f * (i + 1)
        val bottom = base - i * seg
        translate(sway, 0f) {
            drawRoundRect(
                Brush.horizontalGradient(listOf(BambooDark, BambooLight, BambooDark), startX = cx - 0.045f, endX = cx + 0.045f),
                Offset(cx - 0.045f, bottom - len), Size(0.09f, len), CornerRadius(0.012f),
            )
            drawRoundRect(BambooDark, Offset(cx - 0.05f, bottom - len - 0.006f), Size(0.1f, 0.014f), CornerRadius(0.006f))
        }
    }
    if (pay > 0f) {
        val top = Offset(cx + 0.016f, base - 4 * seg)
        leaf(top, -35f, 0.2f * pay, Color(0xFF66BB6A))
        leaf(top, 215f, 0.2f * pay, Color(0xFF7CB342))
        leaf(top, -80f, 0.15f * pay, Color(0xFF8BC34A))
        for (i in 0..2) {
            val at = Offset(cx + 0.004f * (i + 1), base - (i + 1) * seg)
            leaf(at, if (i % 2 == 0) -30f else 210f, 0.14f * pay, Color(0xFF7CB342))
        }
        star(Offset(0.25f, 0.25f), 0.03f * pay, Color(0xFFFFE066))
        star(Offset(0.72f, 0.42f), 0.025f * pay, Color.White)
    }
    // Ground.
    drawRect(Color(0xFF8BC34A), Offset(0f, 0.86f), Size(1f, 0.14f))
    drawRect(Color(0xFF6D4C2A), Offset(0f, 0.93f), Size(1f, 0.07f))
    for (i in 0 until 10) {
        val x = 0.05f + i * 0.1f
        drawLine(Color(0xFF689F38), Offset(x, 0.86f), Offset(x - 0.012f, 0.83f), 0.01f, StrokeCap.Round)
        drawLine(Color(0xFF689F38), Offset(x, 0.86f), Offset(x + 0.014f, 0.835f), 0.01f, StrokeCap.Round)
    }
}

// ---- Utakmica: the ball rolls towards the goal and scores at the end.

private fun DrawScope.drawMatch(p: Float, t: Float) {
    val pay = payoff(p)
    val beat = minOf(3, (p * 4).toInt())
    val f = p * 4 - beat
    sky(Color(0xFF9BDCFF), Color(0xFFE3F6FF))
    // Crowd on the horizon.
    for (i in 0 until 16) {
        val col = listOf(Color(0xFFF96161), Color(0xFFFFC800), Color(0xFF2B72C9), Color.White)[i % 4]
        disc(col, 0.03f + i * 0.062f, 0.27f + 0.01f * sin(i * 2f), 0.02f, alpha = 0.8f)
    }
    drawRect(Brush.verticalGradient(listOf(Color(0xFF6BCB4F), Color(0xFF3FA535)), startY = 0.3f, endY = 1f), Offset(0f, 0.3f), Size(1f, 0.7f))
    for (i in 0 until 8 step 2) drawRect(Color.White, Offset(i * 0.125f, 0.3f), Size(0.125f, 0.7f), alpha = 0.08f)
    drawRect(Color.White, Offset(0f, 0.78f), Size(1f, 0.008f), alpha = 0.7f)
    // Goal: net, then posts.
    val gl = 0.8f
    val gr = 0.97f
    val gt = 0.4f
    val gb = 0.74f
    for (i in 0..6) {
        val x = gl + (gr - gl) * i / 6f
        drawLine(Color.White, Offset(x, gt), Offset(x, gb), 0.005f, alpha = 0.55f)
    }
    for (i in 0..5) {
        val y = gt + (gb - gt) * i / 5f
        drawLine(Color.White, Offset(gl, y), Offset(gr, y), 0.005f, alpha = 0.55f)
    }
    drawPath(Path().apply { moveTo(gl, gb); lineTo(gl, gt); lineTo(gr, gt); lineTo(gr, gb) }, Color.White, style = Stroke(0.014f, cap = StrokeCap.Round))
    // Cones to dribble past.
    for (x in listOf(0.3f, 0.5f, 0.66f)) {
        drawPath(polygon(x - 0.03f, 0.76f, x, 0.69f, x + 0.03f, 0.76f), Color(0xFFFF8A3D))
        drawRect(Color.White, Offset(x - 0.017f, 0.73f), Size(0.034f, 0.008f))
    }
    // The ball hops once per beat and ends up in the net.
    val x = mix(0.14f, 0.88f, p)
    val hop = if (pay > 0f) 0f else abs(sin(f * PI.toFloat())) * 0.07f
    val y = mix(0.72f - hop, 0.6f, pay)
    drawOval(Color.Black, Offset(x - 0.04f, 0.755f), Size(0.08f, 0.02f), alpha = 0.18f)
    val r = 0.045f
    disc(Color.White, x, y, r)
    rotate(p * 1080f, Offset(x, y)) {
        drawPath(
            Path().apply {
                for (i in 0 until 5) {
                    val a = i * 2 * PI / 5 - PI / 2
                    val px = x + cos(a).toFloat() * r * 0.4f
                    val py = y + sin(a).toFloat() * r * 0.4f
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            },
            Color(0xFF263238),
        )
        for (i in 0 until 5) {
            val a = i * 2 * PI / 5 - PI / 2
            disc(Color(0xFF263238), x + cos(a).toFloat() * r * 0.88f, y + sin(a).toFloat() * r * 0.88f, r * 0.2f)
        }
    }
    drawCircle(Color(0xFFB0BEC5), r, Offset(x, y), style = Stroke(0.005f))
    if (pay > 0f) {
        val colors = listOf(Color(0xFF2B72C9), Color(0xFFFFC800), Color(0xFFF96161), Color(0xFF59CC01), Color(0xFF13D5F3))
        for (i in 0 until 16) {
            val spread = (CodeEffects.rnd(i, 1) - 0.5f) * 0.7f
            val rise = 0.12f + CodeEffects.rnd(i, 2) * 0.3f
            val at = Offset(0.88f + spread * pay, 0.4f - rise * pay + pay * pay * 0.1f)
            disc(colors[i % colors.size], at.x, at.y, 0.012f + 0.01f * CodeEffects.rnd(i, 3), alpha = pay)
        }
        star(Offset(0.5f, 0.45f), 0.05f * pay, Color(0xFFFFE066))
    }
}

// ---- Lov na plak: plaque monsters leave the tooth one by one.

private val PlaqueBody = Color(0xFFC3D14F)
private val PlaqueEdge = Color(0xFF8A9A2B)

private val MonsterSpots = listOf(Offset(0.36f, 0.3f), Offset(0.64f, 0.34f), Offset(0.5f, 0.52f), Offset(0.39f, 0.68f))

private fun DrawScope.drawPlaque(p: Float, t: Float) {
    val pay = payoff(p)
    sky(Color(0xFFD7F4FF), Color(0xFFBDEBFF))
    val tooth = Path().apply {
        moveTo(0.25f, 0.22f)
        cubicTo(0.25f, 0.1f, 0.45f, 0.1f, 0.5f, 0.2f)
        cubicTo(0.55f, 0.1f, 0.75f, 0.1f, 0.75f, 0.22f)
        cubicTo(0.82f, 0.45f, 0.7f, 0.55f, 0.68f, 0.72f)
        cubicTo(0.66f, 0.9f, 0.56f, 0.9f, 0.54f, 0.72f)
        cubicTo(0.52f, 0.62f, 0.48f, 0.62f, 0.46f, 0.72f)
        cubicTo(0.44f, 0.9f, 0.34f, 0.9f, 0.32f, 0.72f)
        cubicTo(0.3f, 0.55f, 0.18f, 0.45f, 0.25f, 0.22f)
        close()
    }
    if (pay > 0f) drawCircle(Color.White, 0.42f * pay, Offset(0.5f, 0.5f), alpha = 0.55f)
    drawPath(tooth, Color.White)
    drawPath(tooth, Color(0xFF9CCFE8), style = Stroke(0.012f))
    drawPath(Path().apply { moveTo(0.3f, 0.25f); quadraticTo(0.28f, 0.4f, 0.33f, 0.48f) }, Color(0xFFD7F4FF), style = Stroke(0.016f, cap = StrokeCap.Round))
    for ((k, spot) in MonsterSpots.withIndex()) {
        val gone = smooth((p * 4 - (k + 0.6f)) / 0.4f)
        val bob = if (t == Still) 0f else sin(t * 3f + k) * 0.006f
        val at = Offset(spot.x, spot.y + bob)
        if (gone >= 1f) continue
        if (gone > 0f) {
            star(at, 0.05f * sin(gone * PI.toFloat()), Color(0xFFFFE066))
        }
        val r = 0.09f * (1f - gone)
        for (i in 0 until 8) {
            val a = i * PI / 4
            disc(PlaqueEdge, at.x + cos(a).toFloat() * r * 0.95f, at.y + sin(a).toFloat() * r * 0.95f, r * 0.28f)
        }
        disc(PlaqueBody, at.x, at.y, r)
        for (dx in listOf(-0.35f, 0.35f)) {
            disc(Color.White, at.x + dx * r, at.y - 0.12f * r, r * 0.3f)
            disc(Color(0xFF33401A), at.x + dx * r, at.y - 0.08f * r, r * 0.15f)
        }
        drawArc(
            Color(0xFF33401A), 20f, 140f, false,
            Offset(at.x - r * 0.28f, at.y + r * 0.05f), Size(r * 0.56f, r * 0.4f), style = Stroke(r * 0.1f, cap = StrokeCap.Round),
        )
    }
    if (pay > 0f) {
        for (dx in listOf(-0.07f, 0.07f)) disc(Color(0xFF33401A), 0.5f + dx, 0.44f, 0.014f, alpha = pay)
        drawArc(Color(0xFF33401A), 20f, 140f, false, Offset(0.45f, 0.43f), Size(0.1f, 0.07f), alpha = pay, style = Stroke(0.01f, cap = StrokeCap.Round))
        disc(Color(0xFFF8BBD0), 0.4f, 0.5f, 0.02f, alpha = 0.8f * pay)
        disc(Color(0xFFF8BBD0), 0.6f, 0.5f, 0.02f, alpha = 0.8f * pay)
        star(Offset(0.28f, 0.2f), 0.045f * pay, Color(0xFFFFE066))
        star(Offset(0.74f, 0.3f), 0.035f * pay, Color(0xFFFFE066))
        star(Offset(0.68f, 0.78f), 0.03f * pay, Color.White)
    }
}
