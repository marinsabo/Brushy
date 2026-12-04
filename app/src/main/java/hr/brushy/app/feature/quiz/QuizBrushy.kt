package hr.brushy.app.feature.quiz

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.R
import hr.brushy.app.core.ui.components.BubbleShape
import hr.brushy.app.core.ui.components.BubbleTail
import hr.brushy.app.core.ui.mascot.MascotGesture
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.mascot.mascotGesture
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.mascot.MascotMood
import kotlinx.coroutines.delay

internal const val QUIZ_BRUSHY_HINT_DELAY_MS = 5_000L
internal const val QUIZ_BRUSHY_REACTION_MS = 1_100L
private const val QUIZ_BRUSHY_STREAK = 3

private val cheers = listOf(R.string.quiz_brushy_correct, R.string.quiz_brushy_correct_great, R.string.quiz_brushy_correct_nice)
private val reactionBubble = BubbleShape(BubbleTail.BottomStart, 12.dp, 14.dp, 6.dp)

@Composable
internal fun QuizBrushy(
    state: QuizSessionUiState,
    hintAvailable: Boolean,
    hintOpen: Boolean,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val questionId = state.question?.id ?: return
    var hinted by rememberSaveable(questionId, state.index) { mutableStateOf(false) }
    var nudge by remember(questionId, state.index) { mutableStateOf(false) }
    var showAnswerReaction by rememberSaveable(questionId, state.index, state.phase) {
        mutableStateOf(state.phase != AnswerPhase.ANSWERING)
    }
    LaunchedEffect(questionId, state.index, state.phase, hintAvailable, hintOpen, state.paused) {
        nudge = false
        if (state.phase != AnswerPhase.ANSWERING) {
            if (!state.paused) delay(QUIZ_BRUSHY_REACTION_MS)
            showAnswerReaction = false
        } else if (hintOpen) {
            hinted = true
        } else if (hintAvailable && !hinted && !state.paused) {
            delay(QUIZ_BRUSHY_HINT_DELAY_MS)
            hinted = true
            nudge = true
            delay(QUIZ_BRUSHY_REACTION_MS)
            nudge = false
        }
    }

    val streak = state.phase == AnswerPhase.CORRECT && state.consecutiveCorrect == QUIZ_BRUSHY_STREAK
    val gesture = when (state.phase) {
        AnswerPhase.ANSWERING -> null
        AnswerPhase.CORRECT -> if (streak) MascotGesture.Cheer else MascotGesture.Jump
        AnswerPhase.WRONG -> MascotGesture.Nod
    }
    val bubble = when {
        state.paused -> null
        nudge && gesture == null && !hintOpen -> stringResource(R.string.quiz_brushy_hint)
        !showAnswerReaction -> null
        streak -> pluralStringResource(R.plurals.quiz_brushy_streak, QUIZ_BRUSHY_STREAK, QUIZ_BRUSHY_STREAK)
        gesture == MascotGesture.Jump -> stringResource(cheers[(state.correctCount - 1).coerceAtLeast(0) % cheers.size])
        gesture == MascotGesture.Nod -> stringResource(R.string.quiz_brushy_wrong)
        else -> null
    }
    val mood = when {
        (nudge && gesture == null) || (showAnswerReaction && gesture == MascotGesture.Nod) -> MascotMood.ENCOURAGING
        showAnswerReaction -> MascotMood.EXCITED
        else -> MascotMood.HAPPY
    }
    val canMove = animate && !state.paused && !hintOpen
    val motion = if (gesture == null && canMove) {
        Modifier.idleBrushyMotion()
    } else {
        Modifier.mascotGesture(gesture, questionId, canMove && showAnswerReaction)
    }
    // Brushy grows into whatever height the question leaves free, so short questions get a big Brushy.
    BoxWithConstraints(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        val mascotSize = minOf(maxHeight, maxWidth * 0.45f, 200.dp).coerceAtLeast(64.dp)
        Row(
            Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MascotRenderer(
                modifier = Modifier.size(mascotSize).then(motion).testTag("quizBrushy").clearAndSetSemantics {},
                mood = mood,
                animateEffects = false,
            )
            // Reserve the bubble’s width so Brushy stays in place when the line appears.
            Box(
                Modifier.weight(1f, fill = false).widthIn(max = 232.dp).fillMaxWidth()
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            ) {
                if (bubble != null) {
                    Text(
                        bubble,
                        Modifier.background(BrushyColors.White, reactionBubble)
                            .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 12.dp),
                        style = BrushyType.Body.copy(fontSize = 15.sp, lineHeight = 19.sp),
                    )
                }
            }
        }
    }
}

@Composable
private fun Modifier.idleBrushyMotion(): Modifier {
    val idle = rememberInfiniteTransition(label = "Brushy idle")
    val breath by idle.animateFloat(1f, 1.02f, infiniteRepeatable(tween(1_300), RepeatMode.Reverse), label = "breath")
    // The mood sprites have different silhouettes, so use a quick squash for the blink.
    val blink by idle.animateFloat(1f, 1f, infiniteRepeatable(keyframes {
        durationMillis = 4_200
        1f at 4_020
        0.91f at 4_090
    }), label = "blink")
    return graphicsLayer {
        scaleX = breath
        scaleY = breath * blink
    }
}
