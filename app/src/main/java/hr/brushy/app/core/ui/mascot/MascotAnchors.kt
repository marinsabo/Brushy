package hr.brushy.app.core.ui.mascot

import android.content.Context
import android.util.Log
import hr.brushy.app.domain.mascot.MascotForm
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * `assets/mascot/anchors.json`, written by the Art department (`tools/mascot_layers.py`). All
 * coordinates are normalized to the shared mascot canvas (x / width, y / height).
 */
@Serializable
data class MascotAnchors(
    val canvas: CanvasSize,
    @SerialName("crown_pivot_y") val crownPivotY: Float = 0.97f,
    /** Effect sprites cover the canvas grown by this fraction on every side. */
    @SerialName("fx_bounds") val fxBounds: List<Float> = listOf(-FX_MARGIN, -FX_MARGIN, 1 + FX_MARGIN, 1 + FX_MARGIN),
    val tints: Map<String, Tint> = emptyMap(),
    val forms: Map<String, FormAnchors> = emptyMap(),
) {
    @Serializable data class CanvasSize(val width: Int, val height: Int)

    /** `kind` "solid" → [color]; "pattern" → `pattern_<pattern>` stretched over the mask's bbox. */
    @Serializable data class Tint(val kind: String, val color: String? = null, val pattern: String? = null)

    @Serializable
    data class FormAnchors(
        val drawable: String,
        @SerialName("painted_crown_mask") val paintedCrownMask: String? = null,
        @SerialName("head_top") val headTop: HeadTop,
        val waist: Waist,
        val cape: Recolour? = null,
        val brush: Recolour? = null,
        val front: Front? = null,
        @SerialName("brush_sprite") val brushSprite: BrushSprite? = null,
    )

    /** Centre x / y of the crown base and the crown width. */
    @Serializable data class HeadTop(val x: Float, val y: Float, val width: Float)

    /** Belt buckle centre, belt width and angle in degrees (clockwise positive). */
    @Serializable data class Waist(
        val x: Float,
        val y: Float,
        val width: Float,
        val angle: Float = 0f,
        @SerialName("clip_mask") val clipMask: String? = null,
    )

    /** Mask drawable, its bbox [x0, y0, x1, y1] and the mean luma of the base under the mask. */
    @Serializable data class Recolour(val mask: String, val bbox: List<Float>, @SerialName("ref_luma") val refLuma: Float)

    @Serializable data class Front(val mask: String)

    /**
     * Where a brush picture (`layer_brush_<id>`, horizontal, handle left) is drawn: the painted
     * brush's axis [from] handle [to] bristle tip, normalized; [flip] when the bristles face the
     * other side. [patch] is the base art with the brush painted out, over [patchBbox].
     */
    @Serializable data class BrushSprite(
        val from: List<Float>,
        val to: List<Float>,
        val flip: Boolean = false,
        val thickness: Float = 0f,
        val patch: String,
        @SerialName("patch_bbox") val patchBbox: List<Float>,
    )

    fun form(form: MascotForm): FormAnchors? = forms[form.key]

    companion object {
        const val FX_MARGIN = 0.12f
        private val json = Json { ignoreUnknownKeys = true }

        @Volatile private var instance: MascotAnchors? = null

        fun parse(text: String): MascotAnchors = json.decodeFromString(serializer(), text)

        /** Loaded once; a missing or broken file falls back to default effect bounds and no form anchors. */
        fun get(context: Context): MascotAnchors = instance ?: synchronized(this) {
            instance ?: runCatching {
                context.assets.open("mascot/anchors.json").bufferedReader().use { parse(it.readText()) }
            }.getOrElse {
                Log.w("Brushy", "Mascot anchors could not be loaded", it)
                MascotAnchors(CanvasSize(1024, 899))
            }.also { instance = it }
        }
    }
}

/** Key of a form in anchors.json (`level_3`, `golden`). */
val MascotForm.key: String
    get() = when (this) {
        is MascotForm.Level -> "level_$level"
        MascotForm.Golden -> "golden"
    }
