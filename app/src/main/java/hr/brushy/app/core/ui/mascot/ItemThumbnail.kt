package hr.brushy.app.core.ui.mascot

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import hr.brushy.app.R
import hr.brushy.app.core.assets.rememberAssetCatalog

/**
 * An item's card picture: its `item_<id>` art, else the code-drawn effect or frame, else the
 * missing-art badge.
 */
@Composable
fun ItemThumbnail(itemId: String, modifier: Modifier = Modifier) {
    val art = rememberAssetCatalog().item(itemId)
    when {
        art != R.drawable.fallback_unknown -> Image(painterResource(art), null, modifier, contentScale = ContentScale.Fit)
        CodeEffects.has(itemId) -> Canvas(modifier.background(ThumbnailSky, CircleShape)) {
            val body = Rect(size.width * .2f, size.height * .15f, size.width * .8f, size.height * .85f)
            val area = Rect(0f, 0f, size.width, size.height)
            with(CodeEffects) {
                drawEffect(itemId, area, body, CodeEffects.STILL, front = false, grow = 2f)
                drawEffect(itemId, area, body, CodeEffects.STILL, front = true, grow = 2f)
            }
        }
        AvatarFrames.has(itemId) -> Canvas(modifier) {
            drawCircle(ThumbnailSky)
            with(AvatarFrames) { drawFrame(itemId, size.minDimension * .16f, 0f) }
        }
        else -> Image(painterResource(art), null, modifier, contentScale = ContentScale.Fit)
    }
}

private val ThumbnailSky = Color(0xFF3B5BA9)

/** Draws the code frame [frameId] over the edge of a round avatar; the portal turns unless [animate] is off. */
@Composable
fun Modifier.avatarFrame(frameId: String?, animate: Boolean = true): Modifier {
    if (frameId == null || !AvatarFrames.has(frameId)) return this
    val spin: State<Float> = if (animate && frameId == "frame_portal" && !systemRemovesAnimations()) {
        rememberInfiniteTransition(label = "avatar-frame").animateFloat(
            0f, 1f, infiniteRepeatable(tween(6_000, easing = LinearEasing), RepeatMode.Restart), label = "spin",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    return drawWithContent {
        drawContent()
        with(AvatarFrames) { drawFrame(frameId, FRAME_BAND.toPx(), spin.value) }
    }
}

private val FRAME_BAND = 10.dp
