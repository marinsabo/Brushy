package hr.brushy.app.feature.timer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import hr.brushy.app.core.ui.theme.BrushyColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Timer styles (PRODUCT_SPEC §10): only the countdown ring changes. The progress arc takes the
 * theme, the dot that leads it becomes a small object, each 30-second quarter leaves a mark on the
 * ring and the end of the ring shows a small payoff. The middle of the timer never changes.
 */
object TimerStyles {
    private val ids = setOf("timer_blago", "timer_izlijeganje", "timer_mjesec", "timer_bambus", "timer_utakmica", "timer_plak")

    fun has(id: String) = id in ids

    /**
     * Draws [id]'s arc, quarter marks, leading object and payoff around [centre] on a ring of
     * radius [track] and width [stroke]. Angles run clockwise from the top. [time] (seconds) drives
     * a small bob of the leading object; pass 0 when still.
     */
    fun DrawScope.drawStyledArc(id: String, centre: Offset, track: Float, stroke: Float, progress: Float, time: Float) {
        val p = progress.coerceIn(0f, 1f)
        val sweep = 360f * p
        val theme = Themes.getValue(id)
        fun at(degrees: Float, radius: Float = track) = centre + Offset(
            cos(Math.toRadians(degrees - 90.0)).toFloat() * radius,
            sin(Math.toRadians(degrees - 90.0)).toFloat() * radius,
        )
        val box = Size(track * 2, track * 2)
        val topLeft = Offset(centre.x - track, centre.y - track)
        if (sweep > 0f) {
            drawArc(theme.arc, -90f, sweep, false, topLeft, box, style = Stroke(stroke, cap = StrokeCap.Round))
            // Texture along the filled arc: one small detail every 12°.
            var d = 6f
            while (d < sweep - 4f) {
                theme.texture(this, at(d), stroke, d)
                d += 12f
            }
        }
        if (id == "timer_plak") {
            // Four plaque blobs wait on the ring, one per quarter; the brush wipes each away.
            for (q in 0 until 4) {
                val deg = 45f + q * 90f
                if (sweep < deg) plaque(at(deg), stroke * 0.5f)
            }
        }
        // Each finished quarter leaves a mark just outside the ring.
        for (q in 1..3) {
            if (sweep >= q * 90f) theme.mark(this, at(q * 90f, track + stroke * 1.05f), stroke * 0.42f)
        }
        val done = p >= 0.97f
        if (done) {
            theme.payoff(this, at(0f), stroke * 1.05f)
        } else if (sweep > 0f) {
            val bob = sin(time * 4f) * stroke * 0.06f
            val tip = at(sweep, track + bob)
            rotate(sweep, tip) { theme.lead(this, tip, stroke * 0.72f, (p * 4).toInt().coerceAtMost(3)) }
        }
    }

    private class Theme(
        val arc: Color,
        val texture: DrawScope.(Offset, Float, Float) -> Unit,
        val mark: DrawScope.(Offset, Float) -> Unit,
        /** Points along the ring's direction (drawn as if moving right); [beat] is 0..3. */
        val lead: DrawScope.(Offset, Float, Int) -> Unit,
        val payoff: DrawScope.(Offset, Float) -> Unit,
    )

    private val Themes = mapOf(
        "timer_blago" to Theme(
            Color(0xFF2B8FD9),
            { c, s, _ -> drawArc(Color.White.copy(alpha = .7f), 200f, 140f, false, Offset(c.x - s * .2f, c.y - s * .12f), Size(s * .4f, s * .24f), style = Stroke(s * .07f)) },
            { c, s -> cross(c, s, Color(0xFFE53935)) },
            { c, s, _ -> ship(c, s) },
            { c, s -> chest(c, s) },
        ),
        "timer_izlijeganje" to Theme(
            Color(0xFFF2B866),
            { c, s, d -> drawCircle(Color(0xFF8BC34A).copy(alpha = .8f), s * (.07f + .04f * ((d / 12f).toInt() % 2)), c) },
            { c, s -> drawCircle(Color(0xFFFFF3D6), s * .55f, c); drawCircle(Color(0xFFE0A040), s * .55f, c, style = Stroke(s * .15f)) },
            { c, s, beat -> egg(c, s, beat) },
            { c, s -> egg(c, s, 4) },
        ),
        "timer_mjesec" to Theme(
            Color(0xFF283A8C),
            { c, s, d -> if ((d / 12f).toInt() % 2 == 0) sparkle(c, s * .14f, Color.White) },
            { c, s -> puff(c, s) },
            { c, s, beat -> rocket(c, s, beat) },
            { c, s -> moon(c, s) },
        ),
        "timer_bambus" to Theme(
            Color(0xFF7CB342),
            { c, s, d -> rotate(d, c) { drawLine(Color(0xFF33691E), Offset(c.x - s * .5f, c.y), Offset(c.x + s * .5f, c.y), s * .1f) } },
            { c, s -> leaf(c, s, -30f) },
            { c, s, _ -> leaf(c, s, 0f) },
            { c, s -> listOf(-40f, 0f, 40f).forEach { a -> leaf(Offset(c.x, c.y - s * .3f), s * 1.1f, a - 90f) } },
        ),
        "timer_utakmica" to Theme(
            Color(0xFF4CAF50),
            { c, s, _ -> drawLine(Color.White.copy(alpha = .8f), Offset(c.x - s * .15f, c.y), Offset(c.x + s * .15f, c.y), s * .08f) },
            { c, s -> drawCircle(Color.White, s * .3f, c) },
            { c, s, _ -> ball(c, s) },
            { c, s -> goal(c, s) },
        ),
        "timer_plak" to Theme(
            Color(0xFF13D5F3),
            { c, s, d -> if ((d / 12f).toInt() % 3 == 0) sparkle(c, s * .16f, Color.White) },
            { c, s -> sparkle(c, s * .7f, BrushyColors.Yellow) },
            { c, s, _ -> brush(c, s) },
            { c, s -> drawCircle(Color.White, s * .7f, c); sparkle(c, s * .75f, BrushyColors.Yellow) },
        ),
    )
}

/** A ring alone (shop preview and card): the track with the style at [progress]. */
@Composable
fun TimerStylePreview(styleId: String, progress: Float, modifier: Modifier = Modifier, time: Float = 0f) {
    Canvas(modifier) {
        val stroke = size.minDimension * 0.1f
        val track = size.minDimension / 2 - stroke * 1.6f
        drawCircle(Color.White, track - stroke / 2)
        drawCircle(TrackColour, track, center, style = Stroke(stroke))
        with(TimerStyles) { drawStyledArc(styleId, center, track, stroke, progress, time) }
    }
}

/** Card picture: the ring three quarters done. */
@Composable
fun TimerStyleThumbnail(styleId: String, modifier: Modifier = Modifier) {
    TimerStylePreview(styleId, 0.7f, modifier.background(BrushyColors.CyanLight, CircleShape))
}

private val TrackColour = Color(0xFFC89E01)

// ---------------------------------------------------------------- little shapes (s ≈ radius)

private fun DrawScope.cross(c: Offset, s: Float, colour: Color) {
    drawLine(colour, Offset(c.x - s * .5f, c.y - s * .5f), Offset(c.x + s * .5f, c.y + s * .5f), s * .28f, StrokeCap.Round)
    drawLine(colour, Offset(c.x + s * .5f, c.y - s * .5f), Offset(c.x - s * .5f, c.y + s * .5f), s * .28f, StrokeCap.Round)
}

private fun DrawScope.ship(c: Offset, s: Float) {
    val hull = Path().apply {
        moveTo(c.x - s, c.y + s * .1f); lineTo(c.x + s, c.y + s * .1f); lineTo(c.x + s * .6f, c.y + s * .6f); lineTo(c.x - s * .6f, c.y + s * .6f); close()
    }
    drawPath(hull, Color(0xFF8D5A2B))
    drawLine(Color(0xFF5D3A1A), Offset(c.x, c.y + s * .1f), Offset(c.x, c.y - s), s * .1f)
    val sail = Path().apply { moveTo(c.x + s * .05f, c.y - s * .9f); lineTo(c.x + s * .75f, c.y - s * .05f); lineTo(c.x + s * .05f, c.y - s * .05f); close() }
    drawPath(sail, Color.White)
    drawPath(Path().apply { moveTo(c.x, c.y - s); lineTo(c.x - s * .4f, c.y - s * .85f); lineTo(c.x, c.y - s * .7f); close() }, Color(0xFFE53935))
}

private fun DrawScope.chest(c: Offset, s: Float) {
    drawRoundRect(Color(0xFF8D5A2B), Offset(c.x - s, c.y - s * .2f), Size(s * 2, s * .9f), androidx.compose.ui.geometry.CornerRadius(s * .15f))
    drawRect(BrushyColors.Yellow, Offset(c.x - s * .15f, c.y - s * .2f), Size(s * .3f, s * .4f))
    drawArc(Color(0xFFA9713A), 180f, 180f, true, Offset(c.x - s, c.y - s * .95f), Size(s * 2, s * 1.1f))
    drawCircle(Color(0xFFFFD54F), s * .32f, Offset(c.x - s * .35f, c.y - s * .35f))
    drawCircle(Color(0xFFFFD54F), s * .28f, Offset(c.x + s * .3f, c.y - s * .4f))
    sparkle(Offset(c.x + s * .9f, c.y - s * 1.1f), s * .35f, Color.White)
}

private fun DrawScope.egg(c: Offset, s: Float, cracks: Int) {
    if (cracks >= 4) {
        // Hatched: a little green dino head in the lower shell.
        drawCircle(Color(0xFF7CB342), s * .55f, Offset(c.x, c.y - s * .25f))
        drawCircle(Color.White, s * .14f, Offset(c.x + s * .18f, c.y - s * .35f))
        drawCircle(Color(0xFF263238), s * .07f, Offset(c.x + s * .2f, c.y - s * .35f))
        drawArc(Color(0xFFFFF3D6), 0f, 180f, true, Offset(c.x - s * .7f, c.y - s * .35f), Size(s * 1.4f, s * 1.3f))
        return
    }
    drawOval(Color(0xFFFFF3D6), Offset(c.x - s * .6f, c.y - s * .8f), Size(s * 1.2f, s * 1.6f))
    drawOval(Color(0xFFE0A040), Offset(c.x - s * .6f, c.y - s * .8f), Size(s * 1.2f, s * 1.6f), style = Stroke(s * .1f))
    repeat(cracks) { k ->
        val y = c.y - s * .4f + k * s * .3f
        val path = Path().apply { moveTo(c.x - s * .35f, y); lineTo(c.x - s * .1f, y + s * .15f); lineTo(c.x + s * .1f, y - s * .05f); lineTo(c.x + s * .35f, y + s * .1f) }
        drawPath(path, Color(0xFF8D5A2B), style = Stroke(s * .08f))
    }
}

private fun DrawScope.rocket(c: Offset, s: Float, beat: Int) {
    // Pointing right along the ring; one stage (the back segment) is dropped each quarter.
    val back = c.x - s * (1f - beat * .15f)
    drawRoundRect(Color.White, Offset(back, c.y - s * .32f), Size(c.x + s * .6f - back, s * .64f), androidx.compose.ui.geometry.CornerRadius(s * .3f))
    drawPath(Path().apply { moveTo(c.x + s * .55f, c.y - s * .32f); lineTo(c.x + s, c.y); lineTo(c.x + s * .55f, c.y + s * .32f); close() }, Color(0xFFE53935))
    drawCircle(Color(0xFF4FC3F7), s * .15f, Offset(c.x + s * .25f, c.y))
    drawPath(Path().apply { moveTo(back + s * .1f, c.y - s * .3f); lineTo(back - s * .15f, c.y - s * .6f); lineTo(back + s * .35f, c.y - s * .3f); close() }, Color(0xFFE53935))
    drawPath(Path().apply { moveTo(back + s * .1f, c.y + s * .3f); lineTo(back - s * .15f, c.y + s * .6f); lineTo(back + s * .35f, c.y + s * .3f); close() }, Color(0xFFE53935))
    drawPath(Path().apply { moveTo(back, c.y - s * .2f); lineTo(back - s * .5f, c.y); lineTo(back, c.y + s * .2f); close() }, Color(0xFFFF9F1C))
}

private fun DrawScope.puff(c: Offset, s: Float) {
    drawCircle(Color.White, s * .45f, Offset(c.x - s * .3f, c.y))
    drawCircle(Color.White, s * .55f, Offset(c.x + s * .2f, c.y - s * .1f))
}

private fun DrawScope.moon(c: Offset, s: Float) {
    drawCircle(Color(0xFFE0E0E0), s, c)
    drawCircle(Color(0xFFBDBDBD), s * .22f, Offset(c.x - s * .35f, c.y + s * .25f))
    drawCircle(Color(0xFFBDBDBD), s * .15f, Offset(c.x + s * .4f, c.y + s * .1f))
    rotate(-90f, Offset(c.x, c.y - s * .9f)) { rocket(Offset(c.x, c.y - s * .9f), s * .55f, 3) }
}

private fun DrawScope.leaf(c: Offset, s: Float, angle: Float) {
    rotate(angle, c) {
        val path = Path().apply {
            moveTo(c.x - s * .7f, c.y)
            quadraticTo(c.x, c.y - s * .6f, c.x + s * .7f, c.y)
            quadraticTo(c.x, c.y + s * .6f, c.x - s * .7f, c.y)
            close()
        }
        drawPath(path, Color(0xFF8BC34A))
        drawLine(Color(0xFF33691E), Offset(c.x - s * .6f, c.y), Offset(c.x + s * .55f, c.y), s * .08f)
    }
}

private fun DrawScope.ball(c: Offset, s: Float) {
    drawCircle(Color.White, s * .7f, c)
    drawCircle(Color(0xFF263238), s * .7f, c, style = Stroke(s * .08f))
    drawCircle(Color(0xFF263238), s * .22f, c)
    for (k in 0 until 5) {
        val a = Math.toRadians(k * 72.0 - 90.0)
        drawCircle(Color(0xFF263238), s * .12f, Offset(c.x + cos(a).toFloat() * s * .5f, c.y + sin(a).toFloat() * s * .5f))
    }
}

private fun DrawScope.goal(c: Offset, s: Float) {
    val left = c.x - s
    val top = c.y - s * .7f
    drawRect(Color.White, Offset(left, top), Size(s * 2, s * 1.2f), style = Stroke(s * .14f))
    for (k in 1..3) drawLine(Color.White.copy(alpha = .7f), Offset(left + k * s * .5f, top), Offset(left + k * s * .5f, top + s * 1.2f), s * .05f)
    ball(Offset(c.x + s * .2f, c.y + s * .1f), s * .6f)
}

private fun DrawScope.plaque(c: Offset, s: Float) {
    drawCircle(Color(0xFFC0CA33), s, c)
    drawCircle(Color(0xFF9E9D24), s * .35f, Offset(c.x + s * .3f, c.y + s * .25f))
    drawCircle(Color.White, s * .22f, Offset(c.x - s * .3f, c.y - s * .2f))
    drawCircle(Color(0xFF263238), s * .1f, Offset(c.x - s * .28f, c.y - s * .2f))
}

private fun DrawScope.brush(c: Offset, s: Float) {
    drawRoundRect(BrushyColors.BrushyBlue, Offset(c.x - s, c.y - s * .14f), Size(s * 1.5f, s * .28f), androidx.compose.ui.geometry.CornerRadius(s * .14f))
    drawRoundRect(Color.White, Offset(c.x + s * .35f, c.y - s * .55f), Size(s * .6f, s * .42f), androidx.compose.ui.geometry.CornerRadius(s * .1f))
    drawRoundRect(Color(0xFF4FC3F7), Offset(c.x + s * .35f, c.y - s * .55f), Size(s * .6f, s * .42f), androidx.compose.ui.geometry.CornerRadius(s * .1f), style = Stroke(s * .07f))
}

private fun DrawScope.sparkle(c: Offset, r: Float, colour: Color) {
    val path = Path().apply {
        moveTo(c.x, c.y - r)
        quadraticTo(c.x, c.y, c.x + r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y + r)
        quadraticTo(c.x, c.y, c.x - r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y - r)
        close()
    }
    drawPath(path, colour)
}
