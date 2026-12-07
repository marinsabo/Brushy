package hr.brushy.app.core.ui.mascot

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import hr.brushy.app.R
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.LayerPosition
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.MascotMood
import kotlin.math.PI
import kotlin.math.sin

/**
 * Decorator component (thesis 8.5): something that paints Brushy onto the shared mascot canvas.
 * [bake] produces the static body; [effects] lists effect art drawn live around it, back → front.
 */
interface MascotLayer {
    fun bake(rig: MascotRig): Bitmap
    fun effects(): List<EffectArt> = emptyList()
}

/** Effect sprite names; the sprites cover the canvas grown by `fx_bounds`. */
data class EffectArt(val back: String, val front: String)

/** Concrete component: the base Brushy art (evolution form or mood pose). */
class BaseMascot : MascotLayer {
    override fun bake(rig: MascotRig): Bitmap = rig.base.copy(Bitmap.Config.ARGB_8888, true)
}

/** Null Object: an empty slot (or an item without art) passes painting through unchanged. */
class EmptyLayer(private val inner: MascotLayer) : MascotLayer by inner

/** Decorator: recolours the cape through its cloth mask, preserving the painted shading. */
class RecolourLayer(
    private val inner: MascotLayer,
    private val target: MascotAnchors.Recolour,
    private val tint: MascotAnchors.Tint,
) : MascotLayer by inner {
    override fun bake(rig: MascotRig): Bitmap {
        val body = inner.bake(rig)
        val mask = rig.bitmap(target.mask) ?: return body
        val pattern = tint.pattern?.let { rig.bitmap("pattern_$it") }
        if (tint.kind == "pattern" && pattern == null) return body
        val colour = tint.color?.let { android.graphics.Color.parseColor(it) } ?: 0
        Recolour.apply(body, mask, target.refLuma, target.bbox, colour, pattern)
        return body
    }
}

/** Decorator: swaps the complete visible brush while keeping the pose's grip and silhouette. */
internal class BrushLayer(
    private val inner: MascotLayer,
    private val target: MascotAnchors.Recolour,
    private val tint: MascotAnchors.Tint,
) : MascotLayer by inner {
    override fun bake(rig: MascotRig): Bitmap {
        val body = inner.bake(rig)
        val mask = rig.bitmap(target.mask) ?: return body
        val pattern = tint.pattern?.let { rig.bitmap("pattern_$it") } ?: return body
        val replacement = rig.base.copy(Bitmap.Config.ARGB_8888, true)
        Recolour.apply(replacement, mask, target.refLuma, target.bbox, 0, pattern)
        Recolour.clipTo(Canvas(replacement), mask, rig.width, rig.height)
        val canvas = Canvas(body)
        Recolour.remove(canvas, mask, rig.width, rig.height)
        canvas.drawBitmap(replacement, null, android.graphics.Rect(0, 0, rig.width, rig.height), null)
        replacement.recycle()
        return body
    }
}

/**
 * Decorator: a brush picture in place of the painted brush. The painted brush is replaced by the
 * base with it painted out ([MascotAnchors.BrushSprite.patch]), the picture is drawn along the
 * brush axis, then the gripping fingers (`mask_front_*` without the brush) go back on top.
 */
internal class BrushSpriteLayer(
    private val inner: MascotLayer,
    private val target: MascotAnchors.Recolour,
    private val sprite: MascotAnchors.BrushSprite,
    private val art: String,
    private val front: String?,
) : MascotLayer by inner {
    override fun bake(rig: MascotRig): Bitmap {
        val body = inner.bake(rig)
        val mask = rig.bitmap(target.mask) ?: return body
        val picture = rig.bitmap(art) ?: return body
        val patch = rig.bitmap(sprite.patch) ?: return body
        val w = rig.width
        val h = rig.height
        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        val fingers = front?.let(rig::bitmap)?.let { frontMask ->
            body.copy(Bitmap.Config.ARGB_8888, true).also {
                val c = Canvas(it)
                Recolour.clipTo(c, frontMask, w, h)
                Recolour.remove(c, mask, w, h)
            }
        }
        val fill = rig.newCanvasBitmap()
        val b = sprite.patchBbox
        Canvas(fill).apply {
            drawBitmap(patch, null, android.graphics.RectF(b[0] * w, b[1] * h, b[2] * w, b[3] * h), paint)
            Recolour.clipTo(this, mask, w, h)
        }
        val canvas = Canvas(body)
        Recolour.remove(canvas, mask, w, h)
        canvas.drawBitmap(fill, 0f, 0f, null)
        fill.recycle()
        val fx = sprite.from[0] * w
        val fy = sprite.from[1] * h
        val tx = sprite.to[0] * w
        val ty = sprite.to[1] * h
        val s = kotlin.math.hypot(tx - fx, ty - fy) / picture.width
        canvas.save()
        canvas.translate((fx + tx) / 2, (fy + ty) / 2)
        canvas.rotate(Math.toDegrees(kotlin.math.atan2((ty - fy).toDouble(), (tx - fx).toDouble())).toFloat())
        canvas.scale(s, if (sprite.flip) -s else s)
        canvas.drawBitmap(picture, -picture.width / 2f, -picture.height / 2f, paint)
        canvas.restore()
        fingers?.let {
            canvas.drawBitmap(it, 0f, 0f, null)
            it.recycle()
        }
        return body
    }
}

/**
 * Decorator: the belt sprite on the waist anchor, clipped to the torso mask, then
 * the brush and gripping hands (`mask_front_*`) redrawn on top so he still holds the brush.
 */
class BeltLayer(private val inner: MascotLayer, private val sprite: String) : MascotLayer by inner {
    override fun bake(rig: MascotRig): Bitmap {
        val body = inner.bake(rig)
        val form = rig.form ?: return body
        val belt = rig.bitmap(sprite) ?: return body
        val torso = form.waist.clipMask?.let(rig::bitmap) ?: return body
        val out = rig.newCanvasBitmap()
        val canvas = Canvas(out)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        canvas.drawBitmap(body, 0f, 0f, null)
        val overBody = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP) }
        val layer = canvas.saveLayer(null, overBody)
        val w = form.waist
        val s = w.width * rig.width / belt.width
        canvas.save()
        canvas.translate(w.x * rig.width, w.y * rig.height)
        canvas.rotate(w.angle)
        canvas.scale(s, s)
        canvas.drawBitmap(belt, -belt.width / 2f, -belt.height / 2f, paint)
        canvas.restore()
        Recolour.clipTo(canvas, torso, rig.width, rig.height)
        canvas.restoreToCount(layer)
        form.front?.mask?.let(rig::bitmap)?.let { mask ->
            val front = body.copy(Bitmap.Config.ARGB_8888, true)
            Recolour.clipTo(Canvas(front), mask, rig.width, rig.height)
            canvas.drawBitmap(front, 0f, 0f, overBody)
        }
        return out
    }
}

/** Decorator: the crown sprite with its base (at `crown_pivot_y`) on the head anchor. */
class CrownLayer(private val inner: MascotLayer, private val sprite: String) : MascotLayer by inner {
    override fun bake(rig: MascotRig): Bitmap {
        val body = inner.bake(rig)
        val form = rig.form ?: return body
        val head = form.headTop
        val crown = rig.bitmap(sprite) ?: return body
        val canvas = Canvas(body)
        form.paintedCrownMask?.let(rig::bitmap)?.let { mask ->
            Recolour.remove(canvas, mask, rig.width, rig.height)
        }
        val w = head.width * rig.width
        val h = w * crown.height / crown.width
        val left = head.x * rig.width - w / 2
        val top = head.y * rig.height - h * rig.anchors.crownPivotY
        canvas.drawBitmap(crown, null, android.graphics.RectF(left, top, left + w, top + h), Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
        return body
    }
}

/** Decorator: an effect behind and in front of Brushy (drawn live, so it can shimmer). */
class EffectLayer(private val inner: MascotLayer, private val art: EffectArt) : MascotLayer {
    override fun bake(rig: MascotRig): Bitmap = inner.bake(rig)
    override fun effects(): List<EffectArt> = inner.effects() + art
}

/**
 * Wraps [base] in one decorator per slot, back → front (PRODUCT_SPEC §9): cape recolour, belt,
 * brush replacement, crown, effect. The brush is swapped before the belt so the foreground
 * redraw shows the equipped brush and fingers together.
 */
fun decorate(base: MascotLayer, loadout: Loadout, form: MascotAnchors.FormAnchors?, anchors: MascotAnchors): MascotLayer {
    fun recolour(inner: MascotLayer, target: MascotAnchors.Recolour?, itemId: String?): MascotLayer {
        val tint = itemId?.let { anchors.tints[it] }
        return if (target == null || tint == null) EmptyLayer(inner) else RecolourLayer(inner, target, tint)
    }
    val id = { c: CosmeticCategory -> loadout.slot(c).item?.id }
    return loadout.layers().fold(base) { inner, (position, _) ->
        when (position) {
            LayerPosition.CAPE -> recolour(inner, form?.cape, id(CosmeticCategory.CAPE))
            LayerPosition.BELT -> {
                val brush = form?.brush
                val tint = id(CosmeticCategory.BRUSH)?.let { anchors.tints[it] }
                val brushId = id(CosmeticCategory.BRUSH)
                val sprite = form?.brushSprite
                val withBrush = when {
                    brush != null && tint != null -> BrushLayer(inner, brush, tint)
                    brush != null && sprite != null && brushId != null -> BrushSpriteLayer(inner, brush, sprite, "layer_$brushId", form.front?.mask)
                    else -> inner
                }
                id(CosmeticCategory.BELT)?.let { BeltLayer(withBrush, "layer_$it") } ?: withBrush
            }
            LayerPosition.BRUSH -> EmptyLayer(inner) // swapped before the belt foreground redraw
            LayerPosition.CROWN -> id(CosmeticCategory.CROWN)?.let { CrownLayer(inner, "layer_$it") } ?: EmptyLayer(inner)
            LayerPosition.EFFECT_FRONT -> id(CosmeticCategory.EFFECT)?.let { EffectLayer(inner, EffectArt("layer_${it}_back", "layer_${it}_front")) } ?: EmptyLayer(inner)
            LayerPosition.EFFECT_BACK, LayerPosition.BASE -> EmptyLayer(inner)
        }
    }
}

/** Which part of the mascot canvas [MascotRenderer] shows. */
enum class MascotCrop {
    /** The form's canvas (effects are cut at its edges). */
    Full,
    /** The canvas plus the effect margin, so effects fit and toggling one does not move Brushy. */
    WithEffects,
    /** Portrait when bare, with room for the whole outfit when equipped. */
    Avatar,
}

/** Cache key of a baked body: base art + the items that change the static body. */
private fun bakeKey(art: String, loadout: Loadout): String =
    listOf(CosmeticCategory.CAPE, CosmeticCategory.BRUSH, CosmeticCategory.BELT, CosmeticCategory.CROWN)
        .joinToString("|", prefix = "$art|") { loadout.slot(it).item?.id.orEmpty() }

/** The child's live appearance. Previews and level-up may override it. */
val LocalMascotLook = compositionLocalOf<MascotLook?> { null }

/**
 * Draws [form] wearing [loadout], composited per docs/design/ASSET_MANIFEST.md.
 * A standalone [mood] pose or [poseArt] can be shown when there is no outfit. Store previews pass
 * `loadout.preview(item)`. Size it with [modifier]; the art keeps its aspect ratio (Fit).
 * Baked bodies are cached process-wide, so any size and any screen reuse them; effects shimmer
 * subtly unless [animateEffects] is false.
 */
@Composable
fun MascotRenderer(
    form: MascotForm = LocalMascotLook.current?.form ?: MascotForm.Level(1),
    modifier: Modifier = Modifier,
    loadout: Loadout = LocalMascotLook.current?.loadout ?: Loadout(),
    mood: MascotMood? = null,
    crop: MascotCrop = MascotCrop.Full,
    animateEffects: Boolean = true,
    contentDescription: String? = null,
    poseArt: String? = null,
    /** Dom late in the evening: Brushy's lids hang heavy. */
    sleepy: Boolean = false,
) {
    val context = LocalContext.current
    val catalog = rememberAssetCatalog()
    val compositor = remember(context) { MascotCompositor.get(context) }
    val items = remember(loadout) { CosmeticCategory.entries.filter { it.wornOnBrushy }.mapNotNull { loadout.slot(it).item } }
    // Standalone poses have no wearable anchors or recolour masks.
    val pose = (poseArt ?: mood?.let(::moodArt)).takeIf { items.isEmpty() }
    val formAnchors = compositor.anchors.form(form).takeIf { pose == null }
    val art = pose ?: formAnchors?.drawable ?: formArt(form)

    val description = if (items.isEmpty()) contentDescription else stringResource(
        R.string.cd_mascot_outfit,
        contentDescription ?: stringResource(R.string.cd_avatar),
        items.joinToString { it.name },
    )
    val result = remember(art, loadout, crop) {
        val rig = compositor.rig(art, formAnchors) ?: return@remember null
        val missing = items.filterNot(rig::supports)
        val supportedLoadout = missing.fold(loadout) { outfit, item -> outfit.unequip(item.category) }
        val layer = decorate(BaseMascot(), supportedLoadout, formAnchors, compositor.anchors)
        val baked = compositor.bake(bakeKey(art, supportedLoadout), layer, rig)
        val eyes = MascotEyes.get(context).forms[(pose ?: formArt(form)).removePrefix("mascot_")]?.eyes
        Baked(
            baked.asImageBitmap(),
            layer.effects().map { fx ->
                compositor.bitmap(fx.back)?.asImageBitmap() to compositor.bitmap(fx.front)?.asImageBitmap()
            },
            region(crop, layer.effects().isNotEmpty(), compositor.anchors, rig.width, rig.height, formAnchors, form, supportedLoadout,
                supportedLoadout.slot(CosmeticCategory.CROWN).item?.id?.let { compositor.bitmap("layer_$it") }?.let {
                    it.height.toFloat() / it.width * (formAnchors?.headTop?.width ?: 0f) * rig.width
                } ?: 0f),
            compositor.anchors.fxBounds,
            missing.map { it.id },
            eyes?.let { eyelids(baked, it) }.orEmpty(),
            supportedLoadout.slot(CosmeticCategory.EFFECT).item?.id?.takeIf(CodeEffects::has),
        )
    }
    val painter = if (result == null) {
        val fallback = if (pose != null && mood != null) catalog.mascot(mood) else catalog.mascot(form)
        painterResource(fallback)
    } else {
        // Effects move; reduced motion makes them still (PRODUCT_SPEC §10).
        val moving = animateEffects && !systemRemovesAnimations()
        val phase: State<Float> = if (moving && result.effects.isNotEmpty()) {
            rememberInfiniteTransition(label = "mascot-fx").animateFloat(
                0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart), label = "phase",
            )
        } else {
            remember { mutableFloatStateOf(0f) }
        }
        val drift: State<Float> = if (moving && result.codeFx != null) {
            rememberInfiniteTransition(label = "mascot-code-fx").animateFloat(
                0f, 1f, infiniteRepeatable(tween(CodeEffects.LOOP_MS, easing = LinearEasing), RepeatMode.Restart), label = "drift",
            )
        } else {
            remember { mutableFloatStateOf(CodeEffects.STILL) }
        }
        // Life: a slow breath and irregular blinks (not under reduced motion or a frozen preview).
        val life: State<Float> = if (animateEffects && !systemRemovesAnimations()) {
            rememberInfiniteTransition(label = "mascot-life").animateFloat(
                0f, LIFE_SECONDS, infiniteRepeatable(tween((LIFE_SECONDS * 1000).toInt(), easing = LinearEasing), RepeatMode.Restart),
                label = "life",
            )
        } else {
            remember { mutableFloatStateOf(0f) }
        }
        remember(result, phase, life, sleepy, drift) { MascotPainter(result, phase, life, sleepy, drift) }
    }
    val missing = result?.missing ?: items.map { it.id }
    val placeholders = missing.map { painterResource(catalog.item(it)) }
    Image(painter, description, modifier.mascotPlaceholders(placeholders), contentScale = ContentScale.Fit)
}

/** Worn art can be missing even when the shop thumbnail is present. */
private fun Modifier.mascotPlaceholders(placeholders: List<Painter>): Modifier {
    if (placeholders.isEmpty()) return this
    return drawWithContent {
        drawContent()
        val diameter = size.minDimension * 0.18f
        val icon = diameter * 0.8f
        placeholders.forEachIndexed { index, painter ->
            val x = center.x + (index - (placeholders.size - 1) / 2f) * diameter
            val y = size.height * 0.69f
            drawCircle(Color(0xFF174A83), diameter / 2f, Offset(x, y))
            translate(x - icon / 2f, y - icon / 2f) {
                with(painter) { draw(Size(icon, icon)) }
            }
        }
    }
}

private fun formArt(form: MascotForm) = when (form) {
    is MascotForm.Level -> "mascot_level_${form.level.coerceIn(1, 8)}"
    MascotForm.Golden -> "mascot_golden"
}

private fun moodArt(mood: MascotMood) = when (mood) {
    MascotMood.HAPPY -> "mascot_standing"
    MascotMood.SAD -> "mascot_sad"
    MascotMood.EXCITED -> "mascot_celebrating"
    MascotMood.ENCOURAGING -> "mascot_winking"
    MascotMood.DOCTOR -> "mascot_doctor"
}

/**
 * Visible region in canvas pixels. The avatar is a head-and-shoulders square on the painted head,
 * taller when a crown is worn or painted, so outfits and effects never shrink Brushy in the circle.
 */
private fun region(
    crop: MascotCrop, hasEffect: Boolean, anchors: MascotAnchors, w: Int, h: Int,
    formAnchors: MascotAnchors.FormAnchors?, form: MascotForm, loadout: Loadout,
    crownHeight: Float,
): Rect {
    if (crop == MascotCrop.Avatar) {
        val head = formAnchors?.headTop
        val crowned = form == MascotForm.Golden || (form is MascotForm.Level && form.level >= 7) || loadout.slot(CosmeticCategory.CROWN).item != null
        val side = w * if (crowned) .64f else .57f
        val x = (head?.x ?: .52f) * w
        val headY = (head?.y ?: .28f) * h
        val defaultTop = headY - if (crowned) 172f else 70f
        val y = if (crownHeight > 0) minOf(defaultTop, headY - crownHeight * anchors.crownPivotY - 12f) else defaultTop
        return Rect(x - side / 2, y, x + side / 2, y + side)
    }
    val bounds = if (crop != MascotCrop.Full || hasEffect) {
        anchors.fxBounds.let { b -> Rect(b[0] * w, b[1] * h, b[2] * w, b[3] * h) }
    } else {
        Rect(0f, 0f, w.toFloat(), h.toFloat())
    }
    return if (hasEffect) bounds.inflate(bounds.size.maxDimension * FX_PULSE / 2) else bounds
}

private const val FX_PULSE = 0.015f

private class Baked(
    val body: ImageBitmap,
    val effects: List<Pair<ImageBitmap?, ImageBitmap?>>,
    val region: Rect,
    val fxBounds: List<Float>,
    val missing: List<String>,
    val eyelids: List<Eyelid>,
    /** An effect drawn in code ([CodeEffects]), if one is worn. */
    val codeFx: String?,
)

/**
 * Paints effect backs, the baked body and effect fronts into [Baked.region], scaled to fit. [life]
 * (seconds into [LIFE_SECONDS]) lets the body breathe from its feet and the painted eyes blink.
 */
private class MascotPainter(
    private val baked: Baked,
    private val phase: State<Float>,
    private val life: State<Float>,
    private val sleepy: Boolean = false,
    private val drift: State<Float>,
) : Painter() {
    private val lidPath = Path()
    override val intrinsicSize: Size get() = baked.region.size

    override fun DrawScope.onDraw() {
        val r = baked.region
        val s = size.width / r.width
        val w = baked.body.width.toFloat()
        val h = baked.body.height.toFloat()
        val b = baked.fxBounds
        val fx = Rect(b[0] * w, b[1] * h, b[2] * w, b[3] * h)
        val t = phase.value * 2 * PI.toFloat()
        clipRect {
            scale(s, s, pivot = Offset.Zero) {
                translate(-r.left, -r.top) {
                    baked.effects.forEach { (back, _) -> back?.let { draw(it, fx, 0.88f + 0.12f * sin(t)) } }
                    val body = Rect(0f, 0f, w, h)
                    baked.codeFx?.let { with(CodeEffects) { drawEffect(it, fx, body, drift.value, front = false) } }
                    val breath = breathAt(life.value)
                    scale(1f + .006f * breath, 1f + .014f * breath, pivot = Offset(w / 2, h * .96f)) {
                        draw(baked.body, Rect(0f, 0f, w, h), 1f)
                        val closure = if (sleepy) sleepyBlinkAt(life.value) else blinkAt(life.value)
                        if (closure > 0f) baked.eyelids.forEach { blink(it, closure) }
                    }
                    baked.effects.forEach { (_, front) ->
                        front?.let {
                            // Subtle shimmer: the front sparkles breathe a little around the centre.
                            val k = 1f + FX_PULSE * sin(t + PI.toFloat() / 2)
                            scale(k, k, pivot = fx.center) { draw(it, fx, 0.8f + 0.2f * sin(t + PI.toFloat())) }
                        }
                    }
                    baked.codeFx?.let { with(CodeEffects) { drawEffect(it, fx, body, drift.value, front = true) } }
                }
            }
        }
    }

    /** A lid in the enamel's colour slides down over the painted eye; its edge is a lash line. */
    private fun DrawScope.blink(eye: Eyelid, closure: Float) {
        val ew = eye.right - eye.left
        val eh = eye.bottom - eye.top
        val oval = Rect(eye.left - ew * .06f, eye.top - eh * .06f, eye.right + ew * .06f, eye.bottom + eh * .06f)
        val edge = oval.top + oval.height * closure
        lidPath.reset()
        lidPath.addOval(oval)
        clipPath(lidPath) {
            drawRect(Color(eye.lid), oval.topLeft, Size(oval.width, edge - oval.top + 1))
        }
        if (closure > .5f) {
            val y = minOf(edge, oval.bottom - eh * .18f)
            val sag = eh * .12f * closure
            lidPath.reset()
            lidPath.moveTo(oval.left + ew * .04f, y - sag * .5f)
            lidPath.quadraticTo(oval.center.x, y + sag, oval.right - ew * .04f, y - sag * .5f)
            drawPath(lidPath, Color(eye.lash), alpha = (closure - .5f) * 2, style = Stroke(ew * .07f, cap = StrokeCap.Round))
        }
    }

    private fun DrawScope.draw(image: ImageBitmap, dst: Rect, alpha: Float) = drawImage(
        image,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(image.width, image.height),
        dstOffset = IntOffset(dst.left.toInt(), dst.top.toInt()),
        dstSize = IntSize(dst.width.toInt(), dst.height.toInt()),
        alpha = alpha,
        filterQuality = FilterQuality.High,
    )
}
