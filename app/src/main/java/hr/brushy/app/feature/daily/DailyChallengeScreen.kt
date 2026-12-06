package hr.brushy.app.feature.daily

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.audio.UiSound
import hr.brushy.app.core.audio.rightAnswerSound
import hr.brushy.app.core.haptics.HapticPattern
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.core.ui.components.Brushy3DSurface
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BrushyRoundButton
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.mascot.systemRemovesAnimations
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.data.content.Food
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.feature.quiz.QuizBackground
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * "Pitanje dana" (PRODUCT_SPEC §7): one challenge a day. Format "Prijatelj ili neprijatelj?": five
 * Laboratorij foods, swiped right (friend of teeth) or left (foe), or sorted with the two buttons.
 * Each right card pays [RewardRules.DAILY_SWIPE_CARD]; [onFinished] gets the Zubići actually paid.
 */
@Composable
fun DailyChallengeScreen(day: LocalDate, onQuit: () -> Unit, onFinished: (correct: Int, total: Int, coinsEarned: Int) -> Unit) {
    val container = LocalAppContainer.current
    var cards by remember(day) { mutableStateOf<List<Food>?>(null) }
    LaunchedEffect(day) {
        cards = container.quizRepository.dailySwipe(day).orEmpty()
        if (cards.isNullOrEmpty()) onQuit()
    }
    val list = cards?.takeIf { it.isNotEmpty() } ?: return
    var index by rememberSaveable { mutableStateOf(0) }
    var correct by rememberSaveable { mutableStateOf(0) }
    var inARow by rememberSaveable { mutableStateOf(0) }
    var chosen by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var finishing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHaptics.current
    BackHandler(onBack = onQuit)
    DailySwipeContent(
        cards = list,
        index = index,
        chosen = chosen,
        onChoose = { friend ->
            if (chosen == null) {
                chosen = friend
                if (friend == list[index].isFriend) {
                    correct++; inARow++
                    haptics.play(HapticPattern.CORRECT)
                    container.uiSounds.play(rightAnswerSound(inARow))
                } else {
                    inARow = 0
                    haptics.play(HapticPattern.WRONG)
                    container.uiSounds.play(UiSound.QUIZ_WRONG)
                }
            }
        },
        onNext = {
            if (index < list.lastIndex) {
                index++; chosen = null
            } else if (!finishing) {
                finishing = true
                scope.launch {
                    val coins = container.quizRepository.finishDaily(day, correct * RewardRules.DAILY_SWIPE_CARD, container.economyRepository)
                    container.progression.refresh()
                    onFinished(correct, list.size, coins)
                }
            }
        },
        onClose = onQuit,
    )
}

/** Friend of teeth: the Laboratorij's clearly good foods (the cards only use clear cases, see `dailySwipe`). */
private val Food.isFriend: Boolean get() = score >= 5

/** Stateless swipe layout (also used by screenshot tests). [chosen]: the side picked for the current card, null before. */
@Composable
fun DailySwipeContent(
    cards: List<Food>,
    index: Int,
    chosen: Boolean?,
    onChoose: (friend: Boolean) -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    animate: Boolean = !systemRemovesAnimations(),
) {
    val card = cards[index]
    Column(
        Modifier.fillMaxSize().background(QuizBackground).windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            BrushyRoundButton(onClose, Modifier.alpha(0.6f), variant = ButtonVariant.Blue, diameter = 48.dp) {
                BrushyIcon(AssetKeys.CLOSE, Modifier.size(28.dp), stringResource(R.string.cd_close), tint = BrushyColors.White)
            }
            Text(
                stringResource(R.string.quiz_daily_title),
                Modifier.weight(1f).padding(horizontal = 8.dp),
                style = BrushyType.Label,
                color = BrushyColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
            ProgressDots(cards.size, index, Modifier.widthIn(min = 48.dp))
        }
        Text(
            stringResource(R.string.daily_swipe_title),
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            style = BrushyType.Headline.copy(fontSize = 26.sp, lineHeight = 32.sp),
            color = BrushyColors.TextPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.daily_swipe_help),
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp).alpha(if (chosen == null) 1f else 0f),
            style = BrushyType.Body,
            color = BrushyColors.TextSecondary,
            textAlign = TextAlign.Center,
        )
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            val cardWidth = minOf(maxWidth * 0.7f, maxHeight * 0.78f, 280.dp)
            if (index < cards.lastIndex) {
                FoodCard(cards[index + 1], Modifier.size(cardWidth, cardWidth / 0.8f).offset(y = 24.dp).graphicsLayer { scaleX = 0.92f; scaleY = 0.92f; alpha = 0.7f })
            }
            key(index) {
                SwipeableCard(card, chosen, animate, onChoose, Modifier.size(cardWidth, cardWidth / 0.8f))
            }
        }
        if (chosen == null) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                SideButton(false, Modifier.weight(1f)) { onChoose(false) }
                SideButton(true, Modifier.weight(1f)) { onChoose(true) }
            }
        } else {
            Verdict(card, chosen == card.isFriend, last = index == cards.lastIndex, onNext)
        }
    }
}

@Composable
private fun ProgressDots(total: Int, index: Int, modifier: Modifier = Modifier) {
    Row(modifier.semantics { contentDescription = "${index + 1} / $total" }, horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(total) { i ->
            val color = when {
                i < index -> BrushyColors.BrushyBlue
                i == index -> BrushyColors.Cyan
                else -> BrushyColors.DayEmptyShadow
            }
            Box(Modifier.size(if (i == index) 12.dp else 9.dp).background(color, CircleShape))
        }
    }
}

private val CardShape = RoundedCornerShape(28.dp)

@Composable
private fun FoodCard(food: Food, modifier: Modifier = Modifier, border: Color? = null) {
    Column(
        modifier
            .shadow(10.dp, CardShape, ambientColor = Color.Black.copy(alpha = 0.2f), spotColor = Color.Black.copy(alpha = 0.2f))
            .background(BrushyColors.White, CardShape)
            .then(if (border != null) Modifier.border(4.dp, border, CardShape) else Modifier)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
    ) {
        BrushyIcon(food.icon, Modifier.fillMaxWidth(0.62f).aspectRatio(1f))
        Text(food.name, style = BrushyType.Headline.copy(fontSize = 26.sp, lineHeight = 30.sp), color = BrushyColors.TextPrimary, textAlign = TextAlign.Center, maxLines = 2)
    }
}

/** The top card: follows the finger, tilts, shows a stamp for the side it leans to, and is chosen past a third of its width. */
@Composable
private fun SwipeableCard(food: Food, chosen: Boolean?, animate: Boolean, onChoose: (Boolean) -> Unit, modifier: Modifier) {
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val widthPx = with(LocalDensity.current) { 280.dp.toPx() }
    val rest = widthPx * 0.16f
    // A button answer (or a restored one) leans the card to the chosen side, the same place a swipe settles.
    LaunchedEffect(chosen) {
        if (chosen != null) {
            val target = if (chosen) rest else -rest
            if (animate) offset.animateTo(target) else offset.snapTo(target)
        }
    }
    // Once chosen, the stamp shows in full; while dragging it fades in towards the choice threshold.
    val lean = if (chosen != null) (if (chosen) 1f else -1f) else (offset.value / (widthPx / 3)).coerceIn(-1f, 1f)
    Box(
        modifier
            .offset { IntOffset(offset.value.roundToInt(), 0) }
            .graphicsLayer { rotationZ = offset.value / widthPx * 14f }
            .pointerInput(chosen) {
                if (chosen != null) return@pointerInput
                val threshold = size.width / 3f
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val v = offset.value
                        if (abs(v) > threshold) onChoose(v > 0) else scope.launch { offset.animateTo(0f) }
                    },
                    onDragCancel = { scope.launch { offset.animateTo(0f) } },
                ) { change, dx ->
                    change.consume()
                    scope.launch { offset.snapTo(offset.value + dx) }
                }
            },
    ) {
        val border = when {
            chosen == true -> BrushyColors.Green
            chosen == false -> BrushyColors.Red
            else -> null
        }
        FoodCard(food, Modifier.fillMaxSize(), border)
        if (lean > 0f) Stamp(true, Modifier.align(Alignment.TopStart).padding(14.dp).rotate(-12f).alpha(lean))
        if (lean < 0f) Stamp(false, Modifier.align(Alignment.TopEnd).padding(14.dp).rotate(12f).alpha(-lean))
    }
}

@Composable
private fun Stamp(friend: Boolean, modifier: Modifier) {
    val color = if (friend) FriendText else BrushyColors.ErrorText
    Text(
        stringResource(if (friend) R.string.daily_friend else R.string.daily_foe),
        modifier.border(3.dp, color, RoundedCornerShape(10.dp)).background(BrushyColors.White.copy(alpha = 0.85f), RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 2.dp),
        style = BrushyType.Label.copy(fontSize = 17.sp),
        color = color,
    )
}

/** Dark green for text: [BrushyColors.Green] is too light for words on white. */
private val FriendText = Color(0xFF2E7D00)
private val FoeShadow = Color(0xFFC94545)

@Composable
private fun SideButton(friend: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Brushy3DSurface(
        onClick,
        if (friend) BrushyColors.Green else BrushyColors.Red,
        if (friend) BrushyColors.GreenShadow else FoeShadow,
        modifier,
        shape = RoundedCornerShape(22.dp),
        edge = 5.dp,
        minHeight = 76.dp,
    ) {
        Column(Modifier.padding(horizontal = 6.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            BrushyIcon(if (friend) FRIEND_ICON else FOE_ICON, Modifier.size(34.dp))
            Text(
                stringResource(if (friend) R.string.daily_friend else R.string.daily_foe),
                style = BrushyType.Label.copy(fontSize = 16.sp),
                color = if (friend) BrushyColors.TextPrimary else BrushyColors.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

private const val FRIEND_ICON = "u1f44d"
private const val FOE_ICON = "u1f9a0"

/** Right or not, then what the Laboratorij says about the food, then DALJE. */
@Composable
private fun Verdict(food: Food, right: Boolean, last: Boolean, onNext: () -> Unit) {
    val text = if (right) BrushyColors.TextPrimary else BrushyColors.White
    Column(
        Modifier.fillMaxWidth()
            .heightIn(max = 320.dp)
            .background(if (right) BrushyColors.GreenLight else BrushyColors.ErrorText, BrushyShapes.Sheet)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(if (right) R.string.daily_right else R.string.daily_wrong) + "  " +
                stringResource(if (food.isFriend) R.string.daily_is_friend else R.string.daily_is_foe),
            style = BrushyType.Title.copy(fontSize = 20.sp, lineHeight = 26.sp),
            color = text,
            textAlign = TextAlign.Center,
        )
        if (food.comment.isNotBlank()) {
            Text(food.comment, style = BrushyType.Body.copy(fontSize = 17.sp, lineHeight = 25.sp), color = text, textAlign = TextAlign.Center)
        }
        Brushy3DSurface(onNext, BrushyColors.White, BrushyColors.BrushyBlue, Modifier.widthIn(min = 204.dp), edge = 3.dp, minHeight = 52.dp, contentPadding = 20.dp) {
            Text(stringResource(if (last) R.string.daily_finish else R.string.quiz_next), style = BrushyType.Label.copy(fontSize = 19.sp, lineHeight = 21.sp), color = BrushyColors.BrushyBlue)
        }
    }
}
