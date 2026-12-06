package hr.brushy.app.core.ui.mascot

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow

/**
 * Eye boxes of each painted form (assets/mascot/motion_landmarks.json), normalized to the form's
 * canvas: left, top, right, bottom per eye. Keyed by art name without "mascot_" (level_3, golden, parent).
 */
@Serializable
internal data class MascotEyes(val forms: Map<String, Form> = emptyMap()) {
    @Serializable data class Form(val eyes: List<List<Float>> = emptyList())

    companion object {
        @Volatile private var cached: MascotEyes? = null
        fun get(context: Context): MascotEyes = cached ?: synchronized(this) {
            cached ?: runCatching {
                context.assets.open("mascot/motion_landmarks.json").bufferedReader().use {
                    Json { ignoreUnknownKeys = true }.decodeFromString(serializer(), it.readText())
                }
            }.getOrDefault(MascotEyes()).also { cached = it }
        }
    }
}

/** One eye of a baked painting: its box in canvas pixels, the enamel above it (lid) and its darkest ink (lashes). */
internal class Eyelid(val left: Float, val top: Float, val right: Float, val bottom: Float, val lid: Int, val lash: Int)

/** Lids for [eyes] on [body], sampling the painting's own colours so gold and white forms both blink in kind. */
internal fun eyelids(body: Bitmap, eyes: List<List<Float>>): List<Eyelid> = eyes.mapNotNull { e ->
    if (e.size < 4) return@mapNotNull null
    val w = body.width
    val h = body.height
    val l = e[0] * w
    val t = e[1] * h
    val r = e[2] * w
    val b = e[3] * h
    fun px(x: Float, y: Float) = body.getPixel(x.toInt().coerceIn(0, w - 1), y.toInt().coerceIn(0, h - 1))
    // Enamel just above the eye, between the eye and the brow.
    val lid = px((l + r) / 2, t - (b - t) * .08f)
    var lash = Color.rgb(40, 52, 80)
    var dark = Float.MAX_VALUE
    val step = max(1f, (r - l) / 24)
    var y = t
    while (y < b) {
        var x = l
        while (x < r) {
            val c = px(x, y)
            val lum = Color.red(c) * .3f + Color.green(c) * .59f + Color.blue(c) * .11f
            if (Color.alpha(c) > 200 && lum < dark) { dark = lum; lash = c }
            x += step
        }
        y += step
    }
    Eyelid(l, t, r, b, lid or (0xFF shl 24), lash or (0xFF shl 24))
}

/** Length of one life cycle: three breaths and three irregular blinks. */
internal const val LIFE_SECONDS = 12.6f

/** Lid closure 0..1 at [seconds] into the life cycle: blinks at 0.65, 4.55 and 7.85 s. */
internal fun blinkAt(seconds: Float): Float = listOf(.65f, 4.55f, 7.85f).maxOf { at ->
    val d = abs(seconds - at)
    if (d < .13f) (1 - d / .13f).pow(.65f) else 0f
}

/** Late in the evening: heavy lids that never quite open, and two slow blinks a cycle. */
internal fun sleepyBlinkAt(seconds: Float): Float = SLEEPY_LIDS + (1 - SLEEPY_LIDS) * listOf(2.2f, 8.6f).maxOf { at ->
    val d = abs(seconds - at)
    if (d < .45f) (1 - d / .45f).pow(.8f) else 0f
}

private const val SLEEPY_LIDS = .58f

/** Breath 0..1 at [seconds] into the life cycle: one slow breath every 4.2 s. */
internal fun breathAt(seconds: Float): Float = (1 - cos(seconds / 4.2f * 2 * Math.PI.toFloat())) / 2
