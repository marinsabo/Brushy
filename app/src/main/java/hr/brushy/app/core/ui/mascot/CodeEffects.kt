package hr.brushy.app.core.ui.mascot

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * Effects drawn in code around Brushy (PRODUCT_SPEC §10: Efekti and Zvjezdana aura). [u] is the
 * position in one seamless [LOOP_MS] loop (0..1): every particle moves a whole number of cycles
 * per loop. Under reduced motion the caller passes a fixed [STILL].
 */
internal object CodeEffects {
    const val LOOP_MS = 9_600
    const val STILL = 0.3f

    private val ids = setOf(
        "fx_zlatnici", "fx_dino_tragovi", "fx_planeti", "fx_latice", "fx_konfeti", "fx_pjena", "fx_zvjezdana_aura",
    )

    fun has(id: String) = id in ids

    /**
     * Draws [id]'s back (behind Brushy) or front part. [body] is Brushy's canvas, [area] the
     * canvas grown by the effect margin; both in the same units. [grow] enlarges the particles (thumbnails).
     */
    fun DrawScope.drawEffect(id: String, area: Rect, body: Rect, u: Float, front: Boolean, grow: Float = 1f) {
        val fx = Fx(area, body, u, grow)
        when (id) {
            "fx_zlatnici" -> fx.coins(this, front)
            "fx_dino_tragovi" -> fx.dino(this, front)
            "fx_planeti" -> fx.planets(this, front)
            "fx_latice" -> fx.petals(this, front)
            "fx_konfeti" -> fx.confetti(this, front)
            "fx_pjena" -> fx.foam(this, front)
            "fx_zvjezdana_aura" -> if (!front) fx.aura(this)
        }
    }

    private class Fx(val area: Rect, val body: Rect, val u: Float, grow: Float) {
        val w = body.width
        val h = body.height
        /** Particle size unit. */
        val px = w * 1.5f * grow
        val tau = 2 * PI.toFloat()

        /** x in the side bands, clear of Brushy's face. */
        fun sideX(r: Float): Float {
            val band = (body.left + w * .27f) - area.left
            return if (r < .5f) area.left + r * 2 * band else area.right - (r - .5f) * 2 * band
        }

        /** Falling progress of particle [i] (k cycles per loop), 0 at the top. */
        fun fall(i: Int, k: Int) = fract(rnd(i, 1) + u * k)

        fun coins(d: DrawScope, front: Boolean) {
            repeat(12) { i ->
                if ((i % 3 == 0) != front) return@repeat
                val p = fall(i, 1 + i % 2)
                val x = sideX(rnd(i, 2))
                val y = area.top + p * area.height
                val r = px * (.035f + .015f * rnd(i, 3))
                val flip = abs(cos(tau * (u * (2 + i % 3) + rnd(i, 4))))
                val a = fade(p)
                d.drawOval(GoldDark, Offset(x - r * flip, y - r), Size(2 * r * flip + 1, 2 * r), alpha = a)
                d.drawOval(Gold, Offset(x - r * .8f * flip, y - r * .8f), Size(1.6f * r * flip + 1, 1.6f * r), alpha = a)
                d.drawCircle(Color.White, r * .18f, Offset(x - r * .35f * flip, y - r * .35f), alpha = a * .8f)
            }
        }

        fun petals(d: DrawScope, front: Boolean) {
            repeat(14) { i ->
                if ((i % 4 == 0) != front) return@repeat
                val p = fall(i, 1)
                val x = area.left + rnd(i, 2) * area.width + sin(tau * (p * 2 + rnd(i, 5))) * w * .05f
                if (front && x > body.left + w * .25f && x < body.right - w * .25f) return@repeat
                val y = area.top + p * area.height
                val r = px * (.022f + .01f * rnd(i, 3))
                d.rotate(360f * (u * (1 + i % 2) + rnd(i, 4)), Offset(x, y)) {
                    petal(this, x, y, r, if (i % 2 == 0) PetalLight else PetalDark, fade(p))
                }
            }
        }

        fun confetti(d: DrawScope, front: Boolean) {
            repeat(18) { i ->
                if ((i % 3 == 0) != front) return@repeat
                val p = fall(i, 1 + i % 2)
                val x = sideX(rnd(i, 2)) + sin(tau * (p + rnd(i, 6))) * w * .03f
                val y = area.top + p * area.height
                val s = px * (.018f + .01f * rnd(i, 3))
                val turn = cos(tau * (u * (3 + i % 2) + rnd(i, 4)))
                d.rotate(360f * rnd(i, 7) + 90f * u, Offset(x, y)) {
                    drawRect(Confetti[i % Confetti.size], Offset(x - s, y - s * .5f * abs(turn)), Size(2 * s, s * abs(turn) + 1), alpha = fade(p))
                }
            }
        }

        fun foam(d: DrawScope, front: Boolean) {
            repeat(14) { i ->
                if ((i % 4 == 0) != front) return@repeat
                val p = fract(rnd(i, 1) + u * (1 + i % 2))
                val x = sideX(rnd(i, 2)) + sin(tau * (p * 2 + rnd(i, 5))) * w * .025f
                val y = area.bottom - p * area.height * .85f
                val r = px * (.02f + .03f * rnd(i, 3)) * (.7f + .3f * p)
                val a = if (p > .85f) (1 - p) / .15f else minOf(1f, p * 8)
                d.drawCircle(Color.White, r, Offset(x, y), alpha = .45f * a)
                d.drawCircle(FoamEdge, r, Offset(x, y), alpha = .9f * a, style = Stroke(r * .14f))
                d.drawCircle(Color.White, r * .22f, Offset(x - r * .4f, y - r * .4f), alpha = a)
            }
        }

        fun planets(d: DrawScope, front: Boolean) {
            val c = Offset(body.center.x, body.top + h * .56f)
            val a = w * .6f
            val b = h * .13f
            if (!front) d.drawOval(Orbit, Offset(c.x - a, c.y - b), Size(2 * a, 2 * b), alpha = .35f, style = Stroke(w * .006f))
            Planets.forEachIndexed { i, planet ->
                val angle = tau * (u * planet.turns + i / Planets.size.toFloat())
                val depth = sin(angle)
                if ((depth > 0) != front) return@forEachIndexed
                val pos = Offset(c.x + a * cos(angle), c.y + b * depth)
                val r = px * planet.size * (.85f + .15f * depth)
                if (planet.ring) d.drawOval(planet.light, Offset(pos.x - r * 1.8f, pos.y - r * .4f), Size(r * 3.6f, r * .8f), style = Stroke(r * .22f))
                d.drawCircle(Brush.radialGradient(listOf(planet.light, planet.dark), Offset(pos.x - r * .4f, pos.y - r * .4f), r * 1.6f), r, pos)
            }
        }

        fun dino(d: DrawScope, front: Boolean) {
            val ground = body.bottom - h * .03f
            if (!front) {
                fern(d, Offset(body.left + w * .08f, ground), h * .42f, -1f)
                fern(d, Offset(body.right - w * .06f, ground), h * .36f, 1f)
                return
            }
            // A trail of footprints appears step by step across the ground, then fades.
            repeat(6) { i ->
                val appear = i / 8f
                val age = fract(u * 2 - appear)
                val a = when {
                    age < .05f -> age / .05f
                    age < .55f -> 1f
                    age < .75f -> (.75f - age) / .2f
                    else -> 0f
                }
                if (a <= 0f) return@repeat
                val x = area.left + area.width * (.12f + i * .15f)
                val y = ground + h * (if (i % 2 == 0) .015f else -.015f)
                footprint(d, Offset(x, y), px * .04f, DinoPrint, a * .75f, 90f)
            }
        }

        fun aura(d: DrawScope) {
            val c = Offset(body.center.x, body.top + h * .52f)
            d.drawOval(
                Brush.radialGradient(listOf(AuraGlow.copy(alpha = .55f), AuraGlow.copy(alpha = 0f)), c, w * .62f),
                Offset(c.x - w * .62f, c.y - h * .6f), Size(w * 1.24f, h * 1.2f),
            )
            // 66 sparkles, one per day of the habit (§10).
            repeat(66) { i ->
                val angle = tau * i / 66f
                val wobble = 1f + .06f * rnd(i, 2)
                val pos = Offset(c.x + cos(angle) * w * .56f * wobble, c.y + sin(angle) * h * .56f * wobble)
                val twinkle = .35f + .65f * abs(sin(tau * (u * (1 + i % 3) + rnd(i, 3))))
                sparkle(d, pos, px * (.012f + .012f * rnd(i, 4)) * (.6f + .4f * twinkle), if (i % 3 == 0) Color.White else Gold, twinkle)
            }
        }

        fun fade(p: Float) = when {
            p < .08f -> p / .08f
            p > .9f -> (1 - p) / .1f
            else -> 1f
        }
    }

    // ---------------------------------------------------------------- shapes

    fun petal(d: DrawScope, x: Float, y: Float, r: Float, color: Color, alpha: Float) {
        val path = Path().apply {
            moveTo(x, y - r * 1.2f)
            cubicTo(x + r * 1.1f, y - r * .8f, x + r * .9f, y + r * .9f, x, y + r * 1.2f)
            cubicTo(x - r * .9f, y + r * .9f, x - r * 1.1f, y - r * .8f, x, y - r * 1.2f)
            close()
        }
        d.drawPath(path, color, alpha = alpha)
        d.drawLine(Color.White, Offset(x, y - r * .6f), Offset(x, y + r * .7f), r * .15f, alpha = alpha * .6f)
    }

    /** A three-toed print pointing along [angle] degrees (0 = right). */
    fun footprint(d: DrawScope, at: Offset, r: Float, color: Color, alpha: Float, angle: Float) {
        d.rotate(angle, at) {
            drawOval(color, Offset(at.x - r * .7f, at.y - r * .2f), Size(r * 1.4f, r * 1.3f), alpha = alpha)
            listOf(-.75f, 0f, .75f).forEach { side ->
                val toe = Offset(at.x + side * r * .75f, at.y - r * (if (side == 0f) .95f else .6f))
                drawOval(color, Offset(toe.x - r * .22f, toe.y - r * .4f), Size(r * .44f, r * .7f), alpha = alpha)
            }
        }
    }

    fun sparkle(d: DrawScope, at: Offset, r: Float, color: Color, alpha: Float) {
        val path = Path().apply {
            moveTo(at.x, at.y - r)
            quadraticTo(at.x, at.y, at.x + r, at.y)
            quadraticTo(at.x, at.y, at.x, at.y + r)
            quadraticTo(at.x, at.y, at.x - r, at.y)
            quadraticTo(at.x, at.y, at.x, at.y - r)
            close()
        }
        d.drawPath(path, color, alpha = alpha)
    }

    fun fern(d: DrawScope, root: Offset, height: Float, lean: Float) {
        val stem = height * .012f + 1f
        val tip = Offset(root.x + lean * height * .25f, root.y - height)
        val mid = Offset(root.x + lean * height * .02f, root.y - height * .6f)
        val path = Path().apply { moveTo(root.x, root.y); quadraticTo(mid.x, mid.y, tip.x, tip.y) }
        d.drawPath(path, FernDark, style = Stroke(stem * 2, cap = StrokeCap.Round))
        for (k in 1..9) {
            val t = k / 10f
            val p = quad(root, mid, tip, t)
            val len = height * .2f * (1 - t * .7f)
            listOf(-1f, 1f).forEach { side ->
                val leaf = Offset(p.x + side * len, p.y - len * .35f)
                d.drawLine(FernLight, p, leaf, stem * 2.6f * (1 - t * .5f), cap = StrokeCap.Round)
            }
        }
    }

    private fun quad(a: Offset, b: Offset, c: Offset, t: Float) =
        Offset((1 - t) * (1 - t) * a.x + 2 * (1 - t) * t * b.x + t * t * c.x, (1 - t) * (1 - t) * a.y + 2 * (1 - t) * t * b.y + t * t * c.y)

    /** Stable pseudo-random 0..1 per particle [i] and property [salt]. */
    fun rnd(i: Int, salt: Int): Float {
        var x = i * 374761393 + salt * 668265263
        x = (x xor (x ushr 13)) * 1274126177
        return ((x xor (x ushr 16)) and 0xFFFF) / 65535f
    }

    fun fract(x: Float) = x - floor(x)

    private class Planet(val light: Color, val dark: Color, val size: Float, val turns: Int, val ring: Boolean = false)

    private val Planets = listOf(
        Planet(Color(0xFFFFCC80), Color(0xFFE65100), .055f, 1, ring = true),
        Planet(Color(0xFF80DEEA), Color(0xFF1565C0), .045f, 2),
        Planet(Color(0xFFEF9A9A), Color(0xFFC62828), .03f, 3),
    )

    private val Gold = Color(0xFFFFD54F)
    private val GoldDark = Color(0xFFE0A800)
    private val PetalLight = Color(0xFFF8BBD0)
    private val PetalDark = Color(0xFFF48FB1)
    private val Confetti = listOf(Color(0xFF2B72C9), Color(0xFFFFC800), Color(0xFFF96161), Color(0xFF59CC01), Color(0xFF13D5F3), Color.White)
    private val FoamEdge = Color(0xFF81D4FA)
    private val Orbit = Color(0xFF90CAF9)
    private val DinoPrint = Color(0xFF6D8B3A)
    private val FernLight = Color(0xFF8BC34A)
    private val FernDark = Color(0xFF558B2F)
    private val AuraGlow = Color(0xFFFFF3B0)
}

/** Dom avatar frames drawn in code (PRODUCT_SPEC §10 Okviri). [spin] 0..1 turns the portal. */
internal object AvatarFrames {
    private val ids = setOf("frame_uze", "frame_otisci", "frame_portal", "frame_bambus", "frame_kockice", "frame_zubici")

    fun has(id: String) = id in ids

    /** Draws [id] as a ring [band] wide on the edge of the circle filling this scope. */
    fun DrawScope.drawFrame(id: String, band: Float, spin: Float) {
        val r = size.minDimension / 2 - band / 2
        val c = center
        val ring = Stroke(band)
        fun around(n: Int, block: DrawScope.(angle: Float, at: Offset) -> Unit) = repeat(n) { i ->
            val deg = 360f * i / n
            val rad = deg * PI.toFloat() / 180f
            block(deg, Offset(c.x + r * cos(rad), c.y + r * sin(rad)))
        }
        when (id) {
            "frame_uze" -> {
                drawCircle(Color(0xFFC8955A), r, c, style = ring)
                around(30) { deg, at ->
                    rotate(deg + 35f, at) { drawLine(Color(0xFF8A5A2B), Offset(at.x, at.y - band * .55f), Offset(at.x, at.y + band * .55f), band * .22f, cap = StrokeCap.Round) }
                }
            }
            "frame_otisci" -> {
                drawCircle(Color(0xFF9CCC65), r, c, style = ring)
                around(10) { deg, at -> CodeEffects.footprint(this, at, band * .3f, Color(0xFF33691E), .9f, deg + 180f) }
            }
            "frame_portal" -> {
                rotate(360f * spin, c) {
                    drawCircle(
                        Brush.sweepGradient(listOf(Color(0xFF7C4DFF), Color(0xFF13D5F3), Color(0xFFE040FB), Color(0xFF7C4DFF)), c),
                        r, c, style = ring,
                    )
                }
                drawCircle(Color.White, r - band * .35f, c, alpha = .5f, style = Stroke(band * .12f))
            }
            "frame_bambus" -> {
                drawCircle(Color(0xFF7CB342), r, c, style = ring)
                drawCircle(Color(0xFFC5E1A5), r - band * .18f, c, alpha = .8f, style = Stroke(band * .16f))
                around(14) { deg, at ->
                    rotate(deg, at) { drawLine(Color(0xFF33691E), Offset(at.x - band * .5f, at.y), Offset(at.x + band * .5f, at.y), band * .16f) }
                }
            }
            "frame_kockice" -> {
                val n = 32
                listOf(r - band / 4, r + band / 4).forEachIndexed { row, rr ->
                    repeat(n) { i ->
                        drawArc(
                            if ((i + row) % 2 == 0) Color(0xFFE53935) else Color.White,
                            360f * i / n, 360f / n + .6f, false,
                            Offset(c.x - rr, c.y - rr), Size(2 * rr, 2 * rr), style = Stroke(band / 2),
                        )
                    }
                }
            }
            "frame_zubici" -> {
                drawCircle(Color(0xFF2B72C9), r, c, style = ring)
                around(12) { deg, at -> rotate(deg + 90f, at) { tooth(this, at, band * .36f) } }
            }
        }
    }

    private fun tooth(d: DrawScope, at: Offset, r: Float) {
        val path = Path().apply {
            moveTo(at.x - r, at.y - r * .5f)
            cubicTo(at.x - r, at.y - r * 1.2f, at.x - r * .1f, at.y - r * 1.1f, at.x, at.y - r * .8f)
            cubicTo(at.x + r * .1f, at.y - r * 1.1f, at.x + r, at.y - r * 1.2f, at.x + r, at.y - r * .5f)
            cubicTo(at.x + r, at.y + r * .2f, at.x + r * .6f, at.y + r * 1.1f, at.x + r * .4f, at.y + r * 1.1f)
            cubicTo(at.x + r * .2f, at.y + r * 1.1f, at.x + r * .15f, at.y + r * .3f, at.x, at.y + r * .3f)
            cubicTo(at.x - r * .15f, at.y + r * .3f, at.x - r * .2f, at.y + r * 1.1f, at.x - r * .4f, at.y + r * 1.1f)
            cubicTo(at.x - r * .6f, at.y + r * 1.1f, at.x - r, at.y + r * .2f, at.x - r, at.y - r * .5f)
            close()
        }
        d.drawPath(path, Color.White)
    }
}
