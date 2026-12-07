package hr.brushy.app.core.ui.mascot

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.LruCache
import hr.brushy.app.core.assets.AssetCatalog
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.CosmeticItem
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * What every [MascotLayer] paints with: the form's anchors, its base art and a cached loader for
 * masks, sprites and patterns. Coordinates in anchors.json are normalized; [width] × [height] is
 * the decoded base canvas.
 */
class MascotRig internal constructor(
    val form: MascotAnchors.FormAnchors?,
    val anchors: MascotAnchors,
    val base: Bitmap,
    private val bitmaps: MascotBitmaps,
) {
    val width: Int get() = base.width
    val height: Int get() = base.height

    /** Decoded drawable by resource name, or null if the art does not exist (yet). */
    fun bitmap(name: String): Bitmap? = bitmaps.get(name)

    fun supports(item: CosmeticItem): Boolean = when (item.category) {
        CosmeticCategory.EFFECT -> CodeEffects.has(item.id) || bitmap("layer_${item.id}_back") != null || bitmap("layer_${item.id}_front") != null
        CosmeticCategory.BELT -> form?.waist?.clipMask?.let(::bitmap) != null && bitmap("layer_${item.id}") != null
        CosmeticCategory.CROWN -> form != null && bitmap("layer_${item.id}") != null
        CosmeticCategory.CAPE -> supportsRecolour(form?.cape, item.id)
        CosmeticCategory.BRUSH -> supportsRecolour(form?.brush, item.id) || supportsBrushSprite(item.id)
        CosmeticCategory.TIMER, CosmeticCategory.CELEBRATION, CosmeticCategory.FRAME -> false
    }

    private fun supportsBrushSprite(itemId: String): Boolean {
        val sprite = form?.brushSprite ?: return false
        return form.brush?.mask?.let(::bitmap) != null && bitmap(sprite.patch) != null && bitmap("layer_$itemId") != null
    }

    private fun supportsRecolour(target: MascotAnchors.Recolour?, itemId: String): Boolean {
        val tint = anchors.tints[itemId] ?: return false
        if (target == null || bitmap(target.mask) == null) return false
        return when (tint.kind) {
            "solid" -> tint.color != null
            "pattern" -> tint.pattern?.let { bitmap("pattern_$it") } != null
            else -> false
        }
    }

    fun newCanvasBitmap(): Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
}

/** Decodes drawables once by name (immutable, never scaled by density). */
class MascotBitmaps(private val resources: Resources, private val catalog: AssetCatalog) {
    private val cache = object : LruCache<String, Bitmap>(48 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }
    private val missing = HashSet<String>()

    @Synchronized
    fun get(name: String): Bitmap? {
        cache.get(name)?.let { return it }
        if (name in missing) return null
        val id = catalog.drawableOrZero(name)
        val bmp = if (id == 0) null else BitmapFactory.decodeResource(resources, id, OPTIONS)
        if (bmp == null) missing += name else cache.put(name, bmp)
        return bmp
    }

    private companion object {
        val OPTIONS = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
    }
}

/**
 * Bakes the static part of Brushy (base + recolours + belt + crown) to one bitmap per
 * (base art, loadout) and keeps the most recent ones, so the dashboard, store and level-up screens
 * reuse the same result. Effects are drawn live around the baked body (they may animate).
 */
class MascotCompositor private constructor(context: Context) {
    val anchors: MascotAnchors = MascotAnchors.get(context)
    private val catalog = AssetCatalog.get(context)
    private val bitmaps = MascotBitmaps(context.applicationContext.resources, catalog)
    private val baked = object : LruCache<String, Bitmap>(32 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }

    fun bitmap(name: String): Bitmap? = bitmaps.get(name)

    /** Rig for base art [baseArt] with optional [form] anchors (mood poses have none). */
    fun rig(baseArt: String, form: MascotAnchors.FormAnchors?): MascotRig? = bitmaps.get(baseArt)?.let { MascotRig(form, anchors, it, bitmaps) }

    /** The baked body of [layer], cached under [key]. */
    fun bake(key: String, layer: MascotLayer, rig: MascotRig): Bitmap = synchronized(this) {
        baked.get(key) ?: layer.bake(rig).also { baked.put(key, it) }
    }

    companion object {
        @Volatile private var instance: MascotCompositor? = null

        fun get(context: Context): MascotCompositor = instance ?: synchronized(this) {
            instance ?: MascotCompositor(context.applicationContext).also { instance = it }
        }
    }
}

/** Pixel operations of the compositing recipe (docs/design/ASSET_MANIFEST.md, `tools/cosmetics.py`). */
internal object Recolour {
    /**
     * Shading-preserving recolour of [body] in place, exactly like `tint()` in `tools/cosmetics.py`:
     * k = luma(base) / ref; shaded = colour·k (k ≤ 1) or colour + (1 − colour)·min(k − 1, 1);
     * out = lerp(base, shaded, mask). [colour] is a flat ARGB colour or, with [pattern], the pattern
     * stretched over the mask's bounding box [bbox] (normalized).
     */
    fun apply(body: Bitmap, mask: Bitmap, refLuma: Float, bbox: List<Float>, colour: Int, pattern: Bitmap?) {
        val w = body.width
        val h = body.height
        val m = if (mask.width == w && mask.height == h) mask else Bitmap.createScaledBitmap(mask, w, h, true)
        val x0 = (bbox[0] * w).toInt().coerceIn(0, w - 1)
        val y0 = (bbox[1] * h).toInt().coerceIn(0, h - 1)
        val x1 = (bbox[2] * w).roundToInt().coerceIn(x0 + 1, w)
        val y1 = (bbox[3] * h).roundToInt().coerceIn(y0 + 1, h)
        val bw = x1 - x0
        val bh = y1 - y0
        val px = IntArray(bw * bh).also { body.getPixels(it, 0, bw, x0, y0, bw, bh) }
        val mk = IntArray(bw * bh).also { m.getPixels(it, 0, bw, x0, y0, bw, bh) }
        val pat = pattern?.let { p -> IntArray(bw * bh).also { Bitmap.createScaledBitmap(p, bw, bh, true).getPixels(it, 0, bw, 0, 0, bw, bh) } }
        val ref = refLuma.coerceAtLeast(1e-3f)
        val cr0 = ((colour shr 16) and 0xFF) / 255f
        val cg0 = ((colour shr 8) and 0xFF) / 255f
        val cb0 = (colour and 0xFF) / 255f
        for (i in px.indices) {
            val ma = (mk[i] ushr 24) / 255f
            if (ma <= 0f) continue
            val p = px[i]
            val r = ((p shr 16) and 0xFF) / 255f
            val g = ((p shr 8) and 0xFF) / 255f
            val b = (p and 0xFF) / 255f
            val k = (0.2126f * r + 0.7152f * g + 0.0722f * b) / ref
            val c = pat?.get(i)
            val cr = if (c != null) ((c shr 16) and 0xFF) / 255f else cr0
            val cg = if (c != null) ((c shr 8) and 0xFF) / 255f else cg0
            val cb = if (c != null) (c and 0xFF) / 255f else cb0
            fun shade(ch: Float) = (if (k <= 1f) ch * k else ch + (1f - ch) * min(k - 1f, 1f)).coerceIn(0f, 1f)
            fun mix(base: Float, s: Float) = ((base * (1f - ma) + s * ma) * 255f + 0.5f).toInt().coerceIn(0, 255)
            px[i] = (p and 0xFF000000.toInt()) or (mix(r, shade(cr)) shl 16) or (mix(g, shade(cg)) shl 8) or mix(b, shade(cb))
        }
        body.setPixels(px, 0, bw, x0, y0, bw, bh)
    }

    /** Clears the pixels owned by a replaceable part of the pose. */
    fun remove(canvas: Canvas, mask: Bitmap, width: Int, height: Int) {
        applyMask(canvas, mask, width, height, PorterDuff.Mode.DST_OUT)
    }

    /** Keeps the pixels owned by a replaceable part of the pose. */
    fun clipTo(canvas: Canvas, mask: Bitmap, width: Int, height: Int) {
        applyMask(canvas, mask, width, height, PorterDuff.Mode.DST_IN)
    }

    private fun applyMask(canvas: Canvas, mask: Bitmap, width: Int, height: Int, mode: PorterDuff.Mode) {
        val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply { xfermode = PorterDuffXfermode(mode) }
        canvas.drawBitmap(mask, null, android.graphics.Rect(0, 0, width, height), paint)
    }
}
