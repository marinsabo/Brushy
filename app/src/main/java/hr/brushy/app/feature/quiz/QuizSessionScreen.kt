package hr.brushy.app.feature.quiz

import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.data.repo.QuizRepository
import hr.brushy.app.data.content.QuizLevel
import java.time.LocalDate
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.components.Brushy3DSurface
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BrushyRoundButton
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyMotion
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.core.ui.theme.pressScale
import hr.brushy.app.core.ui.theme.tick
import hr.brushy.app.data.content.QuizAnswer
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.MascotMood

/** Soft blue-white quiz background (DESIGN_SPEC §1.1 "quiz question"). */
internal val QuizBackground = Brush.verticalGradient(listOf(Color(0xFFE1EDFA), Color(0xFFEEF9FF), Color(0xFFE6F6FE)))

/**
 * A quiz session (DESIGN_SPEC §3.14–3.16). On the last answer the attempt is credited through
 * `quizActivity` and [onFinished] gets the credited Zubići. [onQuit] exits without saving after "Izađi".
 */
@Composable
fun QuizSessionScreen(levelId: String, onQuit: () -> Unit, onFinished: (correct: Int, total: Int, coinsEarned: Int) -> Unit) {
    val container = LocalAppContainer.current
    // "Pitanje dana" sessions use a dated id; their questions are picked from solved levels.
    val daily = levelId.takeIf { it.startsWith(QuizRepository.DAILY_PREFIX) }
        ?.removePrefix(QuizRepository.DAILY_PREFIX)?.let(LocalDate::parse)
    var load by remember(levelId) { mutableStateOf<Pair<Boolean, QuizLevel?>>(false to null) }
    LaunchedEffect(levelId) {
        val level = if (daily == null) container.quizRepository.level(levelId) else container.quizRepository.dailyLevel(daily)
        load = true to level
    }
    if (!load.first) return
    val vm: QuizSessionViewModel = viewModel(
        key = "quiz-$levelId",
        factory = container.vmFactory {
            QuizSessionViewModel(levelId, load.second, quizRepository, quizActivity, finishDaily = daily?.let { day ->
                { correct ->
                    quizRepository.finishDaily(day, correct, economyRepository).also { progression.refresh() }
                }
            })
        },
    )
    val state by vm.state.collectAsState()
    val balance by container.economyRepository.balance.collectAsState(initial = 0)
    val streak by container.brushingRepository.streak.collectAsState(initial = null)

    LaunchedEffect(state.finished) { state.finished?.let { onFinished(it.correct, it.total, it.coinsEarned) } }
    // An empty or unknown level has nothing to play.
    LaunchedEffect(state.total) { if (state.total == 0) onQuit() }
    var confirmExit by rememberSaveable { mutableStateOf(false) }
    val requestExit = { confirmExit = true; vm.pause() }
    val resume = { confirmExit = false; vm.resume() }
    BackHandler { if (state.paused) resume() else requestExit() }

    QuizSessionContent(
        state = state,
        streak = streak?.current ?: 0,
        balance = balance,
        onAnswer = vm::answer,
        onNext = vm::continueAfterWrong,
        onPause = vm::pause,
        onResume = resume,
        onRequestExit = requestExit,
        confirmExit = confirmExit,
        onQuit = { vm.quit(); onQuit() },
    )
}

/** Stateless session UI (also used by screenshot tests). */
@Composable
fun QuizSessionContent(
    state: QuizSessionUiState,
    streak: Int,
    balance: Int,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onQuit: () -> Unit,
    onRequestExit: () -> Unit = onPause,
    confirmExit: Boolean = false,
) {
    val question = state.question
    Box(Modifier.fillMaxSize().background(QuizBackground)) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.navigationBars).padding(bottom = 94.dp)) {
            DashboardHeader(streak = streak, balance = balance)
            val scroll = rememberScrollState()
            LaunchedEffect(state.phase) {
                if (state.phase == AnswerPhase.CORRECT) {
                    val end = snapshotFlow { scroll.maxValue }.first { it != Int.MAX_VALUE }
                    scroll.animateScrollTo(end)
                }
                if (state.phase == AnswerPhase.ANSWERING) scroll.scrollTo(0)
            }
            Column(Modifier.fillMaxWidth().verticalScroll(scroll)) {
                Spacer(Modifier.height(15.dp))
                QuizProgressBar(state.progress, Modifier.padding(horizontal = 16.dp))
                Box(Modifier.fillMaxWidth().heightIn(min = 241.dp).padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
                    when (state.phase) {
                        AnswerPhase.ANSWERING -> Text(
                            question?.text.orEmpty(),
                            style = BrushyType.QuizQuestion.copy(fontSize = 23.sp, lineHeight = 34.sp),
                            textAlign = TextAlign.Center,
                        )
                        // Brushy replaces the question: winking on correct, standing on wrong.
                        AnswerPhase.CORRECT -> MascotRenderer(MascotForm.Level(1), Modifier.size(width = 230.dp, height = 184.dp), mood = MascotMood.ENCOURAGING)
                        AnswerPhase.WRONG -> MascotRenderer(MascotForm.Level(1), Modifier.size(width = 230.dp, height = 190.dp).offset(y = 8.dp), mood = MascotMood.HAPPY)
                    }
                }
                if (question != null) {
                    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        question.answers.chunked(2).forEach { row ->
                            Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                row.forEach { answer ->
                                    AnswerCard(
                                        answer = answer,
                                        look = cardLook(state, answer.id, question.correct),
                                        celebrate = state.phase == AnswerPhase.CORRECT,
                                        onClick = { onAnswer(answer.id) },
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Box(Modifier.fillMaxWidth().heightIn(min = 56.dp), contentAlignment = Alignment.Center) {
                    when {
                        state.phase == AnswerPhase.ANSWERING && !question?.hint.isNullOrBlank() -> HintPill(question!!.hint)
                        state.phase == AnswerPhase.CORRECT && state.rewardPill -> RewardPill(5)
                    }
                }
            }
        }
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 12.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            FadedRoundButton(onRequestExit, ButtonVariant.Blue, AssetKeys.CLOSE, stringResource(R.string.cd_close))
            FadedRoundButton(onPause, ButtonVariant.Yellow, AssetKeys.PAUSE, stringResource(R.string.cd_quiz_pause))
        }
        if (state.phase == AnswerPhase.WRONG && question != null) {
            WrongSheet(question.explanationFor(state.chosenAnswer ?: question.answers.first()), onNext, Modifier.align(Alignment.BottomCenter))
        }
        if (state.paused) PauseOverlay(onResume, onQuit, confirmExit)
    }
}

internal enum class CardLook { Plain, Correct, Wrong }

private fun cardLook(state: QuizSessionUiState, id: String, correct: String) = when (state.phase) {
    AnswerPhase.ANSWERING -> CardLook.Plain
    AnswerPhase.CORRECT -> if (id == state.chosen) CardLook.Correct else CardLook.Plain
    AnswerPhase.WRONG -> when (id) {
        correct -> CardLook.Correct
        state.chosen -> CardLook.Wrong
        else -> CardLook.Plain
    }
}

@Composable
private fun QuizProgressBar(progress: Float, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(26.dp).clip(BrushyShapes.Pill).background(BrushyColors.YellowLight)) {
        if (progress > 0f) Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight().clip(BrushyShapes.Pill).background(BrushyColors.Yellow))
    }
}

private val AnswerShape = RoundedCornerShape(20.dp)

@Composable
private fun AnswerCard(answer: QuizAnswer, look: CardLook, celebrate: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (fill, border) = when (look) {
        CardLook.Plain -> BrushyColors.White to null
        CardLook.Correct -> BrushyColors.GreenLight to BrushyColors.Green
        CardLook.Wrong -> BrushyColors.RedLight to BrushyColors.Red
    }
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    // The right answer pops.
    val pop by animateFloatAsState(if (look == CardLook.Correct) 1.04f else 1f, BrushyMotion.pop(), label = "pop")
    Box(modifier.heightIn(min = 152.dp)) {
        Column(
            Modifier
                .fillMaxSize()
                .graphicsLayer { scaleX = pop; scaleY = pop }
                .pressScale(interaction)
                .shadow(6.dp, AnswerShape, ambientColor = Color.Black.copy(alpha = 0.18f), spotColor = Color.Black.copy(alpha = 0.18f))
                .background(fill, AnswerShape)
                .then(if (border != null) Modifier.border(2.dp, border, AnswerShape) else Modifier)
                .clickable(interaction, indication = null, role = Role.Button) { haptics.tick(); onClick() }
                .padding(top = 14.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrushyIcon(answer.icon, Modifier.size(88.dp))
            Spacer(Modifier.weight(1f))
            Text(answer.label, style = BrushyType.Body.copy(fontSize = 19.sp, lineHeight = 23.sp), textAlign = TextAlign.Center, maxLines = 2)
        }
        if (look == CardLook.Correct && celebrate) {
            // Confetti bursts on the top corners (Quiz_correct-answer.webp).
            BrushyIcon("confetti", Modifier.size(54.dp).align(Alignment.TopStart).offset(x = (-10).dp, y = (-28).dp))
            BrushyIcon("confetti", Modifier.size(54.dp).align(Alignment.TopEnd).offset(x = 10.dp, y = (-28).dp))
        }
    }
}

@Composable
private fun HintPill(text: String) {
    Box(
        Modifier
            .padding(horizontal = 32.dp)
            .fillMaxWidth()
            .heightIn(min = 43.dp)
            .background(BrushyColors.White, BrushyShapes.Pill)
            .border(1.5.dp, BrushyColors.Yellow, BrushyShapes.Pill)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = BrushyType.Caption.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 15.sp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun RewardPill(amount: Int) {
    Row(
        Modifier
            .heightIn(min = 56.dp)
            .shadow(4.dp, BrushyShapes.Pill, ambientColor = Color.Black.copy(alpha = 0.15f), spotColor = Color.Black.copy(alpha = 0.15f))
            .background(BrushyColors.White, BrushyShapes.Pill)
            .border(2.dp, BrushyColors.YellowLight, BrushyShapes.Pill)
            .padding(start = 22.dp, end = 26.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrushyIcon(AssetKeys.ZUBICI, Modifier.size(44.dp))
        Text("+$amount", style = BrushyType.Numeric.copy(fontSize = 30.sp, lineHeight = 34.sp), color = BrushyColors.RewardText)
    }
}

/** The quiz's X / pause buttons look muted in the design (they are secondary to the answers). */
@Composable
private fun FadedRoundButton(onClick: () -> Unit, variant: ButtonVariant, icon: String, description: String) {
    BrushyRoundButton(onClick, Modifier.alpha(0.6f), variant = variant, diameter = 58.dp) {
        BrushyIcon(icon, Modifier.size(28.dp), description, tint = BrushyColors.White)
    }
}

@Composable
private fun WrongSheet(explanation: String, onNext: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .background(BrushyColors.Red, BrushyShapes.Sheet)
            .clickable(remember { MutableInteractionSource() }, indication = null) { }
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.width(58.dp).height(4.dp).background(BrushyColors.White, BrushyShapes.Pill))
        Spacer(Modifier.height(34.dp))
        Text(stringResource(R.string.quiz_wrong_title), style = BrushyType.Title.copy(fontSize = 22.sp), color = BrushyColors.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        Text(explanation, style = BrushyType.Body.copy(fontSize = 18.sp, lineHeight = 28.sp), color = BrushyColors.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Brushy3DSurface(onNext, BrushyColors.White, BrushyColors.BrushyBlue, Modifier.width(204.dp), edge = 3.dp, minHeight = 31.dp) {
            Text(stringResource(R.string.quiz_next), style = BrushyType.Label.copy(fontSize = 19.sp, lineHeight = 21.sp), color = BrushyColors.BrushyBlue)
        }
    }
}

@Composable
private fun PauseOverlay(onResume: () -> Unit, onExit: () -> Unit, confirmExit: Boolean) {
    Box(
        Modifier.fillMaxSize().background(BrushyColors.Scrim).clickable(remember { MutableInteractionSource() }, indication = null, onClick = onResume),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(horizontal = 40.dp)
                .fillMaxWidth()
                .background(BrushyColors.White, BrushyShapes.Card)
                .clickable(remember { MutableInteractionSource() }, indication = null) { }
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(if (confirmExit) R.string.quiz_confirm_exit else R.string.quiz_pause_title), style = BrushyType.Headline, textAlign = TextAlign.Center)
            BrushyButton(stringResource(R.string.quiz_pause_continue), onResume, Modifier.fillMaxWidth().heightIn(min = 48.dp), size = ButtonSize.Medium)
            BrushyButton(stringResource(R.string.quiz_pause_exit), onExit, Modifier.fillMaxWidth().heightIn(min = 48.dp), variant = ButtonVariant.Blue, size = ButtonSize.Medium)
        }
    }
}
