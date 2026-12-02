package hr.brushy.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType

enum class TailEdge { Top, Bottom }

/** Where the bubble's tail sits: on [edge], at [fraction] (0 = left, 1 = right) of the width. */
data class BubbleTail(val edge: TailEdge, val fraction: Float) {
    companion object {
        val TopStart = BubbleTail(TailEdge.Top, 0.1f)
        val TopEnd = BubbleTail(TailEdge.Top, 0.9f)
        val TopCenter = BubbleTail(TailEdge.Top, 0.5f)
        val BottomStart = BubbleTail(TailEdge.Bottom, 0.1f)
        val BottomCenter = BubbleTail(TailEdge.Bottom, 0.5f)
        val BottomEnd = BubbleTail(TailEdge.Bottom, 0.9f)
    }
}

/** Rounded rectangle with a triangular tail; the tail lives inside the shape's bounds. */
class BubbleShape(
    private val tail: BubbleTail,
    private val corner: Dp = 20.dp,
    private val tailWidth: Dp = 26.dp,
    private val tailHeight: Dp = 16.dp,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { corner.toPx() }
        val tw = with(density) { tailWidth.toPx() }
        val th = with(density) { tailHeight.toPx() }
        val top = if (tail.edge == TailEdge.Top) th else 0f
        val bottom = if (tail.edge == TailEdge.Bottom) size.height - th else size.height
        val cx = (size.width * tail.fraction).coerceIn(r + tw / 2, size.width - r - tw / 2)
        val path = Path().apply {
            addRoundRect(RoundRect(0f, top, size.width, bottom, CornerRadius(r)))
            if (tail.edge == TailEdge.Top) {
                moveTo(cx - tw / 2, top + 1f); lineTo(cx + tw * 0.15f, 0f); lineTo(cx + tw / 2, top + 1f)
            } else {
                moveTo(cx - tw / 2, bottom - 1f); lineTo(cx - tw * 0.15f, size.height); lineTo(cx + tw / 2, bottom - 1f)
            }
            close()
        }
        return Outline.Generic(path)
    }
}

/** White speech bubble with a tail (tutorial, Brushy remarks); [tail] null = plain rounded card. Content gets padding clear of the tail. */
@Composable
fun SpeechBubble(
    tail: BubbleTail?,
    modifier: Modifier = Modifier,
    color: Color = BrushyColors.White,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = if (tail != null) BubbleShape(tail) else BrushyShapes.Bubble
    Box(
        modifier
            .shadow(8.dp, shape, ambientColor = Color.Black.copy(alpha = 0.3f))
            .background(color, shape)
            .padding(
                top = if (tail?.edge == TailEdge.Top) 16.dp else 0.dp,
                bottom = if (tail?.edge == TailEdge.Bottom) 16.dp else 0.dp,
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** Tutorial-style bubble: optional title, centred body and a cyan "Dalje"/"Završi" pill (DESIGN_SPEC §2.4). */
@Composable
fun SpeechBubbleCard(
    body: String,
    buttonText: String,
    onButton: () -> Unit,
    tail: BubbleTail,
    modifier: Modifier = Modifier,
    title: String? = null,
    showTail: Boolean = true,
) {
    SpeechBubble(tail.takeIf { showTail }, modifier.widthIn(max = 360.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (title != null) {
                Text(title, style = BrushyType.Title.copy(fontSize = 19.sp, fontWeight = FontWeight.Black), textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
            }
            Text(body, style = BrushyType.Body.copy(fontWeight = FontWeight.ExtraBold), textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            // Dark label on cyan, as in Dashboard_instruction-*.webp.
            BrushyPill(onButton, Modifier.widthIn(min = 116.dp), variant = ButtonVariant.Cyan, size = ButtonSize.Small) {
                Text(buttonText, style = BrushyType.Label.copy(fontSize = 15.sp), color = BrushyColors.OnCyan, maxLines = 1)
            }
        }
    }
}
