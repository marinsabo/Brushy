package hr.brushy.app.feature.streak

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import hr.brushy.app.core.ui.mascot.CodeEffects
import hr.brushy.app.core.ui.mascot.systemRemovesAnimations
import hr.brushy.app.core.ui.theme.BrushyColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** The shop's BRAVO celebrations (PRODUCT_SPEC §10 Slavlja), all drawn in code. */
object BravoCelebrations {
    private val ids = setOf("bravo_skrinja", "bravo_vulkan", "bravo_puf", "bravo_lansiranje", "bravo_stadion")

    fun has(id: String) = id in ids
}

private const val PUF = "bravo_puf"
private const val SHOW_MS = 2_200
private const val SHOW_BEDTIME_MS = 1_400

/**
 * Plays celebration [celebrationId] once (about two seconds, shorter and with fewer pieces at [bedtime]),
 * then settles into a gentle idle. Still under reduced motion and when [animate] is false. [mascot] is
 * Brushy, drawn between the back and front parts; Puf! hides and reveals him.
 */
@Composable
fun BravoCelebration(
    celebrationId: String,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    bedtime: Boolean = false,
    mascot: @Composable () -> Unit = {},
) {
    val still = !animate || systemRemovesAnimations()
    val show = remember(celebrationId, still) { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(celebrationId, still, bedtime) {
        if (!still) {
            show.snapTo(0f)
            show.animateTo(1f, tween(if (bedtime) SHOW_BEDTIME_MS else SHOW_MS, easing = LinearEasing))
        }
    }
    val idleAnim = rememberInfiniteTransition(label = "bravoIdle").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(if (bedtime) 6_000 else 3_000, easing = LinearEasing), RepeatMode.Restart),
        label = "bravoIdle",
    )
    fun idle() = if (still) CodeEffects.STILL else idleAnim.value
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            drawShow(celebrationId, Stage(size.width, size.height, false, bedtime), show.value, idle(), front = false)
        }
        Box(
            Modifier.matchParentSize().graphicsLayer {
                if (celebrationId == PUF) {
                    val t = show.value
                    alpha = if (t in PUF_HIDDEN_FROM..PUF_REVEAL) 0f else 1f
                    val scale = if (t < PUF_REVEAL) 1f else 0.6f + 0.4f * easeOutBack(seg(t, PUF_REVEAL, 0.75f))
                    scaleX = scale
                    scaleY = scale
                }
            },
            contentAlignment = Alignment.Center,
        ) { mascot() }
        Canvas(Modifier.matchParentSize()) {
            drawShow(celebrationId, Stage(size.width, size.height, false, bedtime), show.value, idle(), front = true)
        }
    }
}

/** Static card picture (52 dp) of [celebrationId]: its most recognisable moment on a soft circle. */
@Composable
fun BravoCelebrationThumbnail(celebrationId: String, modifier: Modifier = Modifier) {
    Box(modifier.size(52.dp).clip(CircleShape).background(BrushyColors.CyanLight)) {
        Canvas(Modifier.matchParentSize()) {
            val stage = Stage(size.width, size.height, true, false)
            val t = when (celebrationId) {
                "bravo_vulkan" -> 0.6f
                PUF -> 0.38f
                "bravo_lansiranje" -> 0.6f
                else -> 1f
            }
            drawShow(celebrationId, stage, t, CodeEffects.STILL, front = false)
            drawShow(celebrationId, stage, t, CodeEffects.STILL, front = true)
        }
    }
}

/** Where a show is drawn. [compact] centres each prop and enlarges it for the thumbnail. */
private class Stage(val w: Float, val h: Float, val compact: Boolean, val bedtime: Boolean) {
    val u = h
    val k = if (compact) 1.5f else 1f
    val ground = h * if (compact) 0.9f else 0.93f

    fun ax(fraction: Float) = if (compact) w / 2 else w * fraction

    /** Particle count, fewer at bedtime. */
    fun n(count: Int) = if (bedtime) count * 3 / 5 else count
}

private const val PUF_HIDDEN_FROM = 0.2f
private const val PUF_REVEAL = 0.45f
private const val TAU = (2 * PI).toFloat()

private fun seg(t: Float, from: Float, to: Float) = ((t - from) / (to - from)).coerceIn(0f, 1f)

private fun easeOutBack(x: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1
    val y = x - 1
    return 1 + c3 * y * y * y + c1 * y * y
}

private fun rnd(i: Int, salt: Int) = CodeEffects.rnd(i, salt)

private fun DrawScope.drawShow(id: String, st: Stage, t: Float, idle: Float, front: Boolean) {
    when (id) {
        "bravo_skrinja" -> if (front) chest(st, t, idle)
        "bravo_vulkan" -> if (front) volcano(st, t)
        PUF -> if (front) puff(st, t, idle)
        "bravo_lansiranje" -> if (front) rocket(st, t, idle) else rocketTrail(st, t, idle)
        "bravo_stadion" -> if (!front) crowd(st, t, idle)
    }
}

private val Gold = Color(0xFFFFD54F)
private val GoldDark = Color(0xFFE0A800)
private val Gems = listOf(Color(0xFF29B6F6), Color(0xFFEC407A), Color(0xFF66BB6A))
private val ChestWood = Color(0xFF8D5A2B)
private val ChestWoodDark = Color(0xFF6B4220)
private val Confetti = listOf(Color(0xFF2B72C9), Color(0xFFFFC800), Color(0xFFF96161), Color(0xFF59CC01), Color(0xFFAB47BC), Color.White)
private val VolcanoRock = Color(0xFF6D4C41)
private val VolcanoShade = Color(0xFF5D4037)
private val Lava = Color(0xFFFF7043)
private val LavaLight = Color(0xFFFFCA28)
private val PuffWhite = Color(0xFFF7FBFD)
private val PuffEdge = Color(0xFFCFD8DC)
private val RocketRed = Color(0xFFF44336)
private val RocketEdge = Color(0xFFB0BEC5)
private val Skin = listOf(Color(0xFFFFE0B2), Color(0xFFF1C27D), Color(0xFFC68642), Color(0xFF8D5524))
private val Shirts = listOf(Color(0xFFF44336), Color(0xFF2B72C9), Color(0xFFFFC800), Color(0xFF59CC01), Color(0xFFAB47BC), Color(0xFFFF7043))

/** Where a particle is at flight progress [p] (0..1): launched from [origin] by [vx], [vy], landing on [landY]. */
private fun flight(origin: Offset, vx: Float, vy: Float, landY: Float, p: Float): Offset {
    val drop = landY - origin.y
    return Offset(origin.x + vx * p, origin.y + vy * p + (drop - vy) * p * p)
}

private fun DrawScope.coin(at: Offset, r: Float, flip: Float) {
    drawOval(GoldDark, Offset(at.x - r * flip, at.y - r), Size(2 * r * flip + 1, 2 * r))
    drawOval(Gold, Offset(at.x - r * .8f * flip, at.y - r * .8f), Size(1.6f * r * flip + 1, 1.6f * r))
    drawCircle(Color.White, r * .18f, Offset(at.x - r * .35f * flip, at.y - r * .35f), alpha = .8f)
}

private fun DrawScope.gem(at: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(at.x, at.y - r)
        lineTo(at.x + r * .8f, at.y)
        lineTo(at.x, at.y + r)
        lineTo(at.x - r * .8f, at.y)
        close()
    }
    drawPath(path, color)
    drawPath(path, Color.White, alpha = .35f, style = Stroke(r * .18f))
    drawCircle(Color.White, r * .16f, Offset(at.x - r * .2f, at.y - r * .3f), alpha = .8f)
}

/** Škrinja: the lid swings open, gold and gems burst out and land around the chest. */
private fun DrawScope.chest(st: Stage, t: Float, idle: Float) {
    val cw = st.u * .4f * st.k
    val ch = cw * .62f
    val cx = st.ax(.8f)
    val top = st.ground - ch
    val open = easeOutBack(seg(t, .1f, .35f))
    val glow = seg(t, .1f, .35f) * (1f - .5f * seg(t, .5f, 1f))
    if (glow > 0f) {
        val center = Offset(cx, top)
        drawCircle(Brush.radialGradient(listOf(Gold.copy(alpha = .75f * glow), Color.Transparent), center, cw * 1.2f), cw * 1.2f, center)
    }
    drawRoundRect(ChestWood, Offset(cx - cw / 2, top), Size(cw, ch), CornerRadius(cw * .06f))
    drawRect(ChestWoodDark, Offset(cx - cw / 2, top + ch * .55f), Size(cw, ch * .45f), alpha = .35f)
    drawRect(GoldDark, Offset(cx - cw / 2, top), Size(cw, ch * .14f))
    drawRect(GoldDark, Offset(cx - cw * .5f, top + ch * .86f), Size(cw, ch * .14f))
    drawRoundRect(Gold, Offset(cx - cw * .08f, top + ch * .12f), Size(cw * .16f, ch * .3f), CornerRadius(cw * .03f))
    if (open > 0f) {
        drawOval(Gold, Offset(cx - cw * .4f, top - ch * .14f), Size(cw * .8f, ch * .32f), alpha = min(1f, open))
    }
    val lidH = ch * .5f
    rotate(105f * open, Offset(cx + cw / 2, top)) {
        drawRoundRect(ChestWood, Offset(cx - cw / 2, top - lidH), Size(cw, lidH), CornerRadius(cw * .22f))
        drawRect(GoldDark, Offset(cx - cw / 2, top - ch * .14f), Size(cw, ch * .14f))
    }
    val origin = Offset(cx, top)
    repeat(st.n(14)) { i ->
        val p = seg(t, .2f + .12f * rnd(i, 1), 1f)
        if (p <= 0f) return@repeat
        val vx = if (st.compact) (rnd(i, 2) - .5f) * st.w * .9f else (rnd(i, 2) * .9f - .8f) * st.w * .5f
        val vy = -st.u * (.55f + .5f * rnd(i, 3))
        val r = st.u * (.035f + .015f * rnd(i, 4)) * st.k
        val at = flight(origin, vx, vy, st.ground - r, p)
        if (i % 3 == 0) {
            gem(at, r * 1.2f, Gems[(i / 3) % Gems.size])
        } else {
            val spin = abs(cos(TAU * (p * 3 + rnd(i, 5))))
            val settle = seg(p, .85f, 1f)
            coin(at, r, spin * (1 - settle) + settle)
        }
    }
    sparkles(st, t, idle, Offset(cx, top - ch * .6f), cw * .9f)
}

/** Twinkles round [center] once the show is up. */
private fun DrawScope.sparkles(st: Stage, t: Float, idle: Float, center: Offset, spread: Float) {
    val appear = seg(t, .5f, .7f)
    if (appear <= 0f) return
    repeat(st.n(4)) { i ->
        val twinkle = .65f + .35f * sin(TAU * (idle * 2 + rnd(i, 7)))
        val at = Offset(center.x + (rnd(i, 8) - .5f) * spread * 2, center.y - rnd(i, 9) * spread * .6f)
        CodeEffects.sparkle(this, at, st.u * .05f * st.k * (.6f + .4f * rnd(i, 10)), Color.White, appear * twinkle)
    }
}

/** Vulkan konfeta: the crater glows, then confetti shoots out and settles on the ground. */
private fun DrawScope.volcano(st: Stage, t: Float) {
    val vw = st.u * .5f * st.k
    val vh = st.u * .38f * st.k
    val cx = st.ax(.2f)
    val base = st.ground
    val craterY = base - vh
    val erupt = seg(t, .05f, .2f)
    val cone = Path().apply {
        moveTo(cx - vw / 2, base)
        lineTo(cx - vw * .14f, craterY)
        lineTo(cx + vw * .14f, craterY)
        lineTo(cx + vw / 2, base)
        close()
    }
    drawPath(cone, VolcanoRock)
    val shade = Path().apply {
        moveTo(cx + vw * .1f, craterY)
        lineTo(cx + vw * .14f, craterY)
        lineTo(cx + vw / 2, base)
        lineTo(cx + vw * .2f, base)
        close()
    }
    drawPath(shade, VolcanoShade)
    drawOval(Lava, Offset(cx - vw * .14f, craterY - vh * .06f), Size(vw * .28f, vh * .12f))
    drawOval(LavaLight, Offset(cx - vw * .09f, craterY - vh * .035f), Size(vw * .18f, vh * .07f), alpha = erupt)
    drawLine(Lava, Offset(cx - vw * .06f, craterY), Offset(cx - vw * .12f, craterY + vh * .42f * erupt), vw * .05f, StrokeCap.Round)
    drawLine(Lava, Offset(cx + vw * .07f, craterY), Offset(cx + vw * .1f, craterY + vh * .3f * erupt), vw * .04f, StrokeCap.Round)
    repeat(3) { j ->
        val q = seg(t, .05f + .1f * j, .6f + .1f * j)
        if (q > 0f) drawCircle(PuffEdge, st.u * st.k * (.04f + .06f * q), Offset(cx + (j - 1) * vw * .12f, craterY - q * st.u * .3f), alpha = (1 - q) * .7f)
    }
    val origin = Offset(cx, craterY)
    repeat(st.n(26)) { i ->
        val p = seg(t, .08f + .18f * rnd(i, 1), 1f)
        if (p <= 0f) return@repeat
        val vx = if (st.compact) (rnd(i, 2) - .5f) * st.w * .9f else (rnd(i, 2) * .6f - .15f) * st.w
        val vy = -st.u * (.6f + .5f * rnd(i, 3))
        val r = st.u * (.022f + .01f * rnd(i, 4)) * st.k
        val at = flight(origin, vx, vy, st.ground - r, p)
        val color = Confetti[i % Confetti.size]
        when (i % 3) {
            0 -> drawCircle(color, r, at)
            else -> rotate(360f * rnd(i, 5) + 540f * p, at) { drawRect(color, Offset(at.x - r * 1.5f, at.y - r * .6f), Size(r * 3f, r * 1.2f)) }
        }
    }
}

/** Puf!: a cloud swells over Brushy, then thins out and leaves a few sparkles. */
private fun DrawScope.puff(st: Stage, t: Float, idle: Float) {
    val c = Offset(st.w / 2, st.h / 2)
    val m = st.u * if (st.compact) .55f else 1f
    val grow = 1f - (1f - seg(t, 0f, .25f)).let { it * it }
    val disperse = seg(t, PUF_REVEAL, .9f)
    val balls = st.n(9)
    fun ball(i: Int): Pair<Offset, Float> {
        val spread = grow * (1f + disperse * 1.2f)
        val at = Offset(c.x + (rnd(i, 1) - .5f) * m * .9f * spread * 1.4f, c.y + (rnd(i, 2) - .5f) * m * .6f * spread * 1.5f)
        return at to m * (.2f + .06f * rnd(i, 3)) * grow * (1f + disperse * .6f)
    }
    val alpha = (1f - disperse) * (1f - disperse)
    if (alpha > 0f && grow > 0f) {
        repeat(balls) { i -> ball(i).let { (at, r) -> drawCircle(PuffEdge, r, at, alpha = alpha) } }
        repeat(balls) { i -> ball(i).let { (at, r) -> drawCircle(PuffWhite, r * .88f, Offset(at.x - r * .05f, at.y - r * .06f), alpha = alpha) } }
        if (st.compact) {
            val r = m * .05f
            drawCircle(Color(0xFF455A64), r, Offset(c.x - m * .13f, c.y - m * .02f))
            drawCircle(Color(0xFF455A64), r, Offset(c.x + m * .13f, c.y - m * .02f))
            drawArc(Color(0xFF455A64), 20f, 140f, false, Offset(c.x - m * .1f, c.y - m * .1f), Size(m * .2f, m * .2f), style = Stroke(r * .8f, cap = StrokeCap.Round))
        }
    }
    val appear = seg(t, .6f, .8f)
    if (appear > 0f) {
        repeat(5) { i ->
            val angle = TAU * (i / 5f + .08f)
            val at = Offset(c.x + cos(angle) * m * (.55f + .1f * rnd(i, 4)), c.y + sin(angle) * m * .42f)
            val twinkle = .7f + .3f * sin(TAU * (idle * 2 + rnd(i, 5)))
            CodeEffects.sparkle(this, at, st.u * .06f * (.7f + .5f * rnd(i, 6)), if (i % 2 == 0) Gold else Color.White, appear * twinkle)
        }
    }
}

/** Lansiranje, behind the rocket: twinkling stars and the smoke column it leaves. */
private fun DrawScope.rocketTrail(st: Stage, t: Float, idle: Float) {
    val launch = seg(t, .1f, .85f)
    repeat(st.n(8)) { i ->
        val appear = seg(t, .3f + .4f * rnd(i, 1), .45f + .4f * rnd(i, 1))
        if (appear <= 0f) return@repeat
        val twinkle = .7f + .3f * sin(TAU * (idle * 2 + rnd(i, 2)))
        val at = Offset(st.w * (.06f + .88f * rnd(i, 3)), st.h * (.1f + .5f * rnd(i, 4)))
        CodeEffects.sparkle(this, at, st.u * .05f * st.k * (.6f + .5f * rnd(i, 5)), if (i % 2 == 0) Gold else Color.White, appear * twinkle)
    }
    if (launch <= 0f) return
    val x = st.ax(.82f)
    val rh = st.u * .42f * st.k
    val tailY = rocketY(st, t) + rh * .5f
    val fade = 1f - .5f * seg(t, .85f, 1f)
    val base = st.ground - st.u * .03f
    repeat(10) { j ->
        val q = j / 9f
        val at = Offset(x + (rnd(j, 6) - .5f) * rh * .18f, lerp(base, tailY, q))
        val r = rh * (.07f + .06f * (1 - q))
        drawCircle(PuffEdge, r, at, alpha = (.25f + .55f * q) * fade * launch)
        drawCircle(PuffWhite, r * .85f, at, alpha = (.25f + .55f * q) * fade * launch)
    }
    val burst = seg(t, .05f, .3f) * (1f - .4f * seg(t, .5f, 1f))
    for (side in listOf(-1f, 1f)) {
        val at = Offset(x + side * rh * .3f * burst, base)
        drawCircle(PuffEdge, rh * .14f * burst, at, alpha = .8f)
        drawCircle(PuffWhite, rh * .12f * burst, at, alpha = .8f)
    }
}

private fun rocketY(st: Stage, t: Float): Float {
    val rh = st.u * .42f * st.k
    val p = seg(t, .1f, .85f)
    return lerp(st.ground - rh * .5f, rh * .6f + st.u * .04f, p * p * (3 - 2 * p))
}

/** Lansiranje: the rocket accelerates up and hovers near the top of the stage. */
private fun DrawScope.rocket(st: Stage, t: Float, idle: Float) {
    val rh = st.u * .42f * st.k
    val rw = rh * .38f
    val rx = st.ax(.82f)
    val cy = rocketY(st, t) + if (t >= .85f) sin(TAU * idle) * st.u * .012f else 0f
    val top = cy - rh / 2
    val bot = cy + rh / 2
    val flicker = .85f + .15f * sin(TAU * (t * 12 + idle * 6))
    val flame = Path().apply {
        moveTo(rx - rw * .3f, bot - rh * .02f)
        quadraticTo(rx, bot + rh * .5f * flicker, rx + rw * .3f, bot - rh * .02f)
        close()
    }
    drawPath(flame, Lava)
    val inner = Path().apply {
        moveTo(rx - rw * .16f, bot - rh * .02f)
        quadraticTo(rx, bot + rh * .28f * flicker, rx + rw * .16f, bot - rh * .02f)
        close()
    }
    drawPath(inner, LavaLight)
    for (side in listOf(-1f, 1f)) {
        val fin = Path().apply {
            moveTo(rx + side * rw * .45f, bot - rh * .34f)
            lineTo(rx + side * rw * .95f, bot + rh * .02f)
            lineTo(rx + side * rw * .45f, bot - rh * .04f)
            close()
        }
        drawPath(fin, RocketRed)
    }
    val body = Path().apply {
        moveTo(rx, top)
        cubicTo(rx + rw * .75f, top + rh * .25f, rx + rw * .5f, top + rh * .5f, rx + rw * .5f, bot)
        lineTo(rx - rw * .5f, bot)
        cubicTo(rx - rw * .5f, top + rh * .5f, rx - rw * .75f, top + rh * .25f, rx, top)
        close()
    }
    drawPath(body, Color.White)
    clipPath(body) {
        drawRect(RocketRed, Offset(rx - rw, top), Size(rw * 2, rh * .26f))
        drawRect(RocketRed, Offset(rx - rw, bot - rh * .1f), Size(rw * 2, rh * .1f))
    }
    drawPath(body, RocketEdge, style = Stroke(rw * .06f))
    val window = Offset(rx, top + rh * .46f)
    drawCircle(RocketEdge, rw * .22f, window)
    drawCircle(Color(0xFF29B6F6), rw * .17f, window)
    drawCircle(Color.White, rw * .05f, Offset(window.x - rw * .06f, window.y - rw * .06f), alpha = .8f)
}

/** Stadion: two rows of fans; a wave of raised arms runs along them, round and round. */
private fun DrawScope.crowd(st: Stage, t: Float, idle: Float) {
    val hr = st.u * if (st.compact) .085f else .065f
    val spacing = hr * 2.5f
    val amp = seg(t, .2f, .5f) * if (st.bedtime) .6f else 1f
    clipRect(0f, 0f, st.w, st.h) {
        for (row in 0..1) {
            val rise = 1f - (1f - seg(t, .05f * row, .3f + .05f * row)).let { it * it }
            val baseY = st.h * (if (row == 0) .64f else .86f) + (1f - rise) * st.h * .4f
            val count = (st.w / spacing).toInt() + 1
            val offset = if (row == 0) spacing * .5f else 0f
            repeat(count) { c ->
                val i = row * 100 + c
                val x = offset + c * spacing
                val lift = amp * max(0f, sin(TAU * (x / st.w - idle + .08f * row)))
                val skin = Skin[(rnd(i, 1) * Skin.size).toInt().coerceAtMost(Skin.size - 1)]
                val shirt = Shirts[(rnd(i, 2) * Shirts.size).toInt().coerceAtMost(Shirts.size - 1)]
                val shoulderY = baseY + hr * 1.3f
                for (side in listOf(-1f, 1f)) {
                    val hand = Offset(x + side * hr * (1.0f + .5f * lift), shoulderY - lift * hr * 2.6f + (1 - lift) * hr * .5f)
                    drawLine(skin, Offset(x + side * hr * .9f, shoulderY), hand, hr * .55f, StrokeCap.Round)
                }
                drawRoundRect(shirt, Offset(x - hr * 1.15f, baseY + hr * .9f), Size(hr * 2.3f, hr * 2.6f), CornerRadius(hr))
                drawCircle(skin, hr, Offset(x, baseY))
                drawCircle(Color(0xFF37474F), hr * .11f, Offset(x - hr * .35f, baseY - hr * .05f))
                drawCircle(Color(0xFF37474F), hr * .11f, Offset(x + hr * .35f, baseY - hr * .05f))
            }
        }
    }
}
