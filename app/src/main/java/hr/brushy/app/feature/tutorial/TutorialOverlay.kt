@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package hr.brushy.app.feature.tutorial

import hr.brushy.app.feature.timer.VoiceLine
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import hr.brushy.app.R
import hr.brushy.app.core.time.Slot
import hr.brushy.app.core.ui.components.BubbleTail
import hr.brushy.app.core.ui.components.SpeechBubbleCard
import hr.brushy.app.core.ui.components.TailEdge
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.domain.mascot.MascotMood
import kotlin.math.roundToInt

/** Dashboard elements the tutorial can spotlight. [corner] = hole corner radius (dp); null = circle. */
enum class TutorialAnchor(val corner: Float?) {
    AVATAR(null),
    TODAY_CARD(22f),
    WEEK_CARD(22f),
    TASKS_CARD(22f),
    ZUBICI_CHIP(100f),
    TIMER_BUTTON(null),
    QUIZ_TAB(22f),
}

/** Bounds (in root coordinates) of the dashboard's anchor elements, written by the dashboard, read by the overlay. */
@Stable
class TutorialAnchors {
    val bounds = mutableStateMapOf<TutorialAnchor, Rect>()
    val scrollTargets = TutorialAnchor.entries.associateWith { BringIntoViewRequester() }
}

/** Records this element's bounds as [anchor] (no-op when [anchors] is null). */
fun Modifier.tutorialAnchor(anchors: TutorialAnchors?, anchor: TutorialAnchor): Modifier =
    if (anchors == null) this else this
        .bringIntoViewRequester(anchors.scrollTargets.getValue(anchor))
        .onGloballyPositioned { anchors.bounds[anchor] = it.boundsInRoot() }

private enum class BubblePlacement { Below, Above }
private enum class Peek { None, Left, Right }

private data class TutorialStep(
    val anchor: TutorialAnchor,
    @StringRes val title: Int?,
    @StringRes val body: Int,
    val placement: BubblePlacement,
    val tail: BubbleTail?,
    val peek: Peek,
)

/** Dashboard tour, ending at the toothbrush. */
private val STEPS = listOf(
    TutorialStep(TutorialAnchor.AVATAR, null, R.string.tutorial_1_body, BubblePlacement.Below, BubbleTail.TopCenter, Peek.None),
    TutorialStep(TutorialAnchor.TODAY_CARD, R.string.dashboard_today, R.string.tutorial_today_body, BubblePlacement.Above, BubbleTail.BottomCenter, Peek.None),
    TutorialStep(TutorialAnchor.WEEK_CARD, R.string.tutorial_2_title, R.string.tutorial_2_body, BubblePlacement.Below, BubbleTail.TopEnd, Peek.Left),
    TutorialStep(TutorialAnchor.TASKS_CARD, R.string.tutorial_3_title, R.string.tutorial_3_body, BubblePlacement.Above, BubbleTail.BottomEnd, Peek.Left),
    TutorialStep(TutorialAnchor.ZUBICI_CHIP, R.string.tutorial_4_title, R.string.tutorial_4_body, BubblePlacement.Below, BubbleTail.TopEnd, Peek.Left),
    TutorialStep(TutorialAnchor.TIMER_BUTTON, null, R.string.tutorial_brush_body, BubblePlacement.Above, BubbleTail.BottomCenter, Peek.None),
)

/** Brushy reads each step's bubble aloud, in [STEPS] order. */
private val STEP_VOICES = listOf(
    VoiceLine.TUTORIAL_HELLO, VoiceLine.TUTORIAL_TODAY, VoiceLine.TUTORIAL_WEEK,
    VoiceLine.TUTORIAL_TASKS, VoiceLine.TUTORIAL_ZUBICI, VoiceLine.TUTORIAL_BRUSH,
)

const val TUTORIAL_STEP_COUNT = 6

/**
 * The 6-step tutorial over the dashboard (DESIGN_SPEC §3.5): ~55% scrim with the current anchor
 * left un-dimmed, a speech bubble pointing at it, and a small winking Brushy peeking over the
 * bubble on steps 2–4. Shown while `AppSettings.tutorialDone` is false; [onFinish] after "Završi"
 * (the nav host persists it). Touches outside the bubble are swallowed.
 */
@Composable
fun TutorialOverlay(
    anchors: TutorialAnchors,
    onFinish: () -> Unit,
    initialStep: Int = 0,
    childName: String? = null,
    canBrushNow: Boolean = true,
    slot: Slot = Slot.MORNING,
    onFirstAction: (() -> Unit)? = null,
    /** Reads the step aloud (Brushy's voice); screenshot tests leave it silent. */
    voice: @Composable (VoiceLine) -> Unit = {},
) {
    var index by rememberSaveable { mutableIntStateOf(initialStep) }
    val last = index == STEPS.lastIndex
    val step = STEPS[index.coerceIn(STEPS.indices)].let {
        if (last && !canBrushNow) it.copy(
            anchor = TutorialAnchor.QUIZ_TAB,
            body = if (slot == Slot.MORNING) R.string.tutorial_quiz_tonight else R.string.tutorial_quiz_morning,
            tail = null,
        ) else it
    }
    voice(
        when {
            last && !canBrushNow -> if (slot == Slot.MORNING) VoiceLine.TUTORIAL_QUIZ_TONIGHT else VoiceLine.TUTORIAL_QUIZ_MORNING
            else -> STEP_VOICES[index.coerceIn(STEP_VOICES.indices)]
        },
    )
    val isScrollTarget = !last
    LaunchedEffect(step.anchor) {
        if (isScrollTarget) anchors.scrollTargets.getValue(step.anchor).bringIntoView()
    }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current
    val hole = anchors.bounds[step.anchor]?.takeUnless { it.isEmpty }?.translate(-origin)
    // Bubbles under the header sit below the avatar, as in the design.
    val headerBottom = anchors.bounds[TutorialAnchor.AVATAR]?.translate(-origin)?.bottom

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)) {
            drawRect(BrushyColors.Scrim)
            if (hole != null) {
                val r = step.anchor.corner?.dp?.toPx() ?: (hole.minDimension / 2)
                drawRoundRect(Color.Black, hole.topLeft, hole.size, CornerRadius(r), blendMode = BlendMode.Clear)
            }
        }
        val inHeader = step.anchor != TutorialAnchor.WEEK_CARD && step.anchor != TutorialAnchor.TASKS_CARD
        val below = maxOf(hole?.bottom ?: 0f, if (inHeader) headerBottom ?: 0f else 0f)
        // The bubble stays clear of the status bar and of the bottom navigation.
        val safeTop = WindowInsets.safeDrawing.getTop(density) - origin.y
        val navTop = listOfNotNull(anchors.bounds[TutorialAnchor.QUIZ_TAB], anchors.bounds[TutorialAnchor.TIMER_BUTTON])
            .filterNot { it.isEmpty }.minOfOrNull { it.top - origin.y }
        val body = if (index == 0 && childName != null) stringResource(R.string.tutorial_named_body, childName) else stringResource(step.body)
        val buttonText = stringResource(
            if (!last) R.string.tutorial_next
            else if (onFirstAction == null) R.string.tutorial_finish
            else if (canBrushNow) R.string.dashboard_brush_now
            else R.string.tutorial_open_quiz,
        )
        val title = step.title?.let { stringResource(it) }
        val bubble: @Composable (BubbleTail, Modifier) -> Unit = { tail, modifier ->
            Box(modifier.fillMaxWidth()) {
                SpeechBubbleCard(
                    body = body,
                    buttonText = buttonText,
                    onButton = { if (last) (onFirstAction ?: onFinish)() else index++ },
                    tail = tail,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    title = title,
                    showTail = step.tail != null,
                )
                if (step.peek != Peek.None) PeekingBrushy(step.peek == Peek.Right, tail.edge == TailEdge.Top)
            }
        }
        SubcomposeLayout(Modifier.fillMaxSize()) { constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val preferredTail = step.tail ?: BubbleTail.TopCenter
            // The tail lives inside the bubble's bounds, so its height is the same on either side.
            // The probe is only measured, never shown, so screen readers must not find it.
            val height = subcompose("probe") { bubble(preferredTail, Modifier.clearAndSetSemantics {}) }.first().measure(loose).height
            val top = maxOf(0f, safeTop) + 8.dp.toPx()
            val bottom = minOf(constraints.maxHeight.toFloat(), navTop ?: constraints.maxHeight.toFloat()) - 8.dp.toPx()
            fun yFor(placement: BubblePlacement): Float = when {
                hole == null -> (constraints.maxHeight - height) / 2f
                placement == BubblePlacement.Below -> below + when {
                    // Below a card the peeking Brushy needs room; under the header it overlaps the avatar's bottom edge.
                    index == 0 -> 30.dp
                    step.peek == Peek.None -> 14.dp
                    inHeader -> 0.dp
                    else -> 60.dp
                }.toPx()
                else -> hole.top - (if (last) 14.dp else 48.dp).toPx() - height
            }
            // Brushy peeking over the bubble's top edge needs room too.
            val rise = if (step.peek == Peek.None) 0f else 60.dp.toPx()
            fun fits(placement: BubblePlacement) = yFor(placement).let { it - rise >= top && it + height <= bottom }
            val other = if (step.placement == BubblePlacement.Below) BubblePlacement.Above else BubblePlacement.Below
            // On a short phone the preferred side may have no room: use the other side, else the roomier one.
            val placement = when {
                hole == null || fits(step.placement) -> step.placement
                fits(other) -> other
                step.placement == BubblePlacement.Below && hole.top - top > bottom - hole.bottom -> other
                step.placement == BubblePlacement.Above && bottom - hole.bottom > hole.top - top -> other
                else -> step.placement
            }
            val tail = if (placement == step.placement) preferredTail else preferredTail.copy(
                edge = if (preferredTail.edge == TailEdge.Top) TailEdge.Bottom else TailEdge.Top,
            )
            val y = yFor(placement).coerceIn(top + rise, maxOf(top + rise, bottom - height))
            val placeable = subcompose("bubble") { bubble(tail, Modifier) }.first().measure(loose)
            layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(0, y.roundToInt()) }
        }
    }
}

/** Small winking Brushy (ENCOURAGING pose) sitting on the bubble's top corner. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.PeekingBrushy(right: Boolean, tailOnTop: Boolean) {
    MascotRenderer(
        mood = MascotMood.ENCOURAGING,
        modifier = Modifier
            .align(if (right) Alignment.TopEnd else Alignment.TopStart)
            .offset { IntOffset(if (right) (-18).dp.roundToPx() else 0, (if (tailOnTop) -44 else -60).dp.roundToPx()) }
            .size(84.dp),
    )
}
