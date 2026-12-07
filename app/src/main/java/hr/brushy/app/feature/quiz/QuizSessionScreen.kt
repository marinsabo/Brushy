package hr.brushy.app.feature.quiz

import hr.brushy.app.core.ui.theme.rememberProgressFill
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.core.haptics.HapticPattern
import hr.brushy.app.core.ui.components.Confetti
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.feature.timer.rememberRewardAnimation
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import hr.brushy.app.core.haptics.hapticClickable
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.layout.Layout
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.core.audio.UiSound
import hr.brushy.app.core.audio.rightAnswerSound
import hr.brushy.app.R
import hr.brushy.app.data.content.QuizLevel
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.components.Brushy3DSurface
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BrushyRoundButton
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.mascot.systemRemovesAnimations
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyMotion
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.core.ui.theme.pressScale
import hr.brushy.app.data.content.QuizAnswer
import hr.brushy.app.data.content.StoryCast
import hr.brushy.app.feature.timer.AudioCuePlayer
import androidx.compose.ui.platform.LocalContext

/** Soft blue-white quiz background (DESIGN_SPEC §1.1 "quiz question"). */
internal val QuizBackground = Brush.verticalGradient(listOf(Color(0xFFE1EDFA), Color(0xFFEEF9FF), Color(0xFFE6F6FE)))

/**
 * A quiz session (DESIGN_SPEC §3.14–3.16). On the last answer the attempt is credited through
 * `quizActivity` and [onFinished] gets the credited Zubići. [onQuit] exits without saving after "Izađi".
 */
@Composable
fun QuizSessionScreen(levelId: String, onQuit: () -> Unit, onFinished: (correct: Int, total: Int, coinsEarned: Int) -> Unit) {
    val container = LocalAppContainer.current
    var load by remember(levelId) { mutableStateOf<Pair<Boolean, QuizLevel?>>(false to null) }
    LaunchedEffect(levelId) {
        load = true to container.quizRepository.level(levelId)
    }
    if (!load.first) return
    val story = remember(levelId) { container.quizRepository.story(levelId) }
    val storyFolder = remember(levelId) { "stories/${container.quizRepository.chapterId(levelId)}" }
    val vm: QuizSessionViewModel = viewModel(
        key = "quiz-$levelId",
        factory = container.vmFactory {
            QuizSessionViewModel(levelId, load.second, quizRepository, quizActivity, story = story)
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

    val haptics = LocalHaptics.current
    val context = LocalContext.current
    // A panel's recording plays once when it appears, and again each time the child taps the ear;
    // leaving the panel stops it.
    var replays by remember(state.panel) { mutableIntStateOf(0) }
    val settings by container.settingsRepository.settings.collectAsState(initial = null)
    val voiceOn = settings?.let { it.brushingSound && it.brushingVoice } == true
    LaunchedEffect(state.panel, replays) {
        val audio = state.panel?.audio.orEmpty()
        if (audio.isNotBlank()) AudioCuePlayer(context, container.clock, container.settingsRepository, container.uiSounds).sayStory("$storyFolder/$audio")
    }
    var wrongPlayed by rememberSaveable(state.question?.id, state.index) { mutableStateOf(false) }
    LaunchedEffect(state.question?.id, state.phase) {
        if (state.phase == AnswerPhase.WRONG && !wrongPlayed) {
            wrongPlayed = true
            haptics.play(HapticPattern.WRONG)
            container.uiSounds.play(UiSound.QUIZ_WRONG)
        }
    }
    val sparkle = if (state.phase == AnswerPhase.CORRECT) {
        key(state.question?.id) {
            // The quiz plays its own sound so it can climb the chord with a run of right answers.
            var played by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                if (!played) container.uiSounds.play(rightAnswerSound(state.consecutiveCorrect))
                played = true
            }
            rememberRewardAnimation(RewardFeedback(RewardEvent.CORRECT_ANSWER), playSound = false)
        }
    } else false

    QuizSessionContent(
        state = state,
        animateSparkle = sparkle,
        streak = streak?.current ?: 0,
        balance = balance,
        onAnswer = vm::answer,
        onNext = vm::continueAfterWrong,
        onPause = vm::pause,
        onResume = resume,
        onRequestExit = requestExit,
        confirmExit = confirmExit,
        onQuit = { vm.quit(); onQuit() },
        storyFolder = storyFolder,
        onReplay = { replays += 1 }.takeIf { voiceOn },
        cast = container.quizRepository.cast,
        onStoryNext = vm::nextPanel,
        onPick = vm::pick,
        onFind = { haptics.play(HapticPattern.HINT); vm.find(it) },
        onMiss = vm::miss,
        onSkipStory = vm::skipStory,
    )
}

/** Session layout (also used by screenshot tests). */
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
    animateSparkle: Boolean = false,
    storyFolder: String = "",
    cast: StoryCast = StoryCast(),
    onStoryNext: () -> Unit = {},
    onPick: (Int) -> Unit = {},
    onFind: (Int) -> Unit = {},
    onMiss: () -> Unit = {},
    onSkipStory: () -> Unit = {},
    /** Null when the voice is off: then there is nothing to listen to again. */
    onReplay: (() -> Unit)? = null,
) {
    val question = state.question
    val haptics = LocalHaptics.current
    val hint = question?.hint.orEmpty()
    val panel = state.panel
    val canShowHint = state.phase == AnswerPhase.ANSWERING && hint.isNotBlank() && panel == null
    var hintOpen by rememberSaveable(question?.id, state.index) { mutableStateOf(false) }
    val animateBrushy = !systemRemovesAnimations()
    Box(Modifier.fillMaxSize().background(QuizBackground)) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.navigationBars)) {
            DashboardHeader(streak = streak, balance = balance, bandHeight = 56.dp)
            QuizProgressBar(state.progress, Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
            if (panel != null) {
                Box(Modifier.weight(1f)) {
                    QuizStoryPanel(panel, state.moment, storyFolder, cast, onPick, onFind, onMiss, Modifier.fillMaxSize().padding(top = 4.dp))
                    if (state.canSkipStory) {
                        BrushyButton(
                            stringResource(R.string.quiz_story_skip), onSkipStory,
                            Modifier.align(Alignment.TopEnd).padding(end = 20.dp, top = 12.dp).heightIn(min = 48.dp),
                            variant = ButtonVariant.White, size = ButtonSize.Medium,
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FadedRoundButton(onRequestExit, ButtonVariant.Blue, AssetKeys.CLOSE, stringResource(R.string.cd_close))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (onReplay != null && panel.audio.isNotBlank()) {
                            BrushyRoundButton(onReplay, variant = ButtonVariant.White, diameter = 48.dp) {
                                BrushyIcon(StoryListenIcon, Modifier.size(28.dp), stringResource(R.string.cd_quiz_story_listen))
                            }
                        }
                        BrushyButton(
                            stringResource(R.string.quiz_next), onStoryNext, Modifier.heightIn(min = 48.dp),
                            size = ButtonSize.Medium, enabled = state.moment.complete(panel),
                        )
                    }
                    FadedRoundButton(onPause, ButtonVariant.Yellow, AssetKeys.PAUSE, stringResource(R.string.cd_quiz_pause))
                }
            } else {
            BrushyOverQuestion(
                Modifier.weight(1f),
                brushy = { QuizBrushy(state, canShowHint, hintOpen, animateBrushy, Modifier.fillMaxSize()) },
            ) {
            // The viewport only scrolls when the wrapped content exceeds the available height.
            key(question?.id, state.phase) {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    // The question stays during the wrong-answer sheet too (smaller, to leave it room), so the
                    // explanation is read next to what was asked.
                    val wrong = state.phase == AnswerPhase.WRONG
                    Text(
                        question?.text.orEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        style = BrushyType.QuizQuestion.copy(
                            fontSize = if (wrong) 17.sp else 21.sp, lineHeight = if (wrong) 22.sp else 27.sp,
                        ),
                        textAlign = TextAlign.Center,
                    )
                    if (question != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            question.answers.chunked(2).forEach { row ->
                                Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    row.forEach { answer ->
                                        AnswerCard(
                                            answer = answer,
                                            look = cardLook(state, answer.id, question.correct),
                                            celebrate = state.phase == AnswerPhase.CORRECT,
                                            animateSparkle = animateSparkle,
                                            enabled = state.phase == AnswerPhase.ANSWERING,
                                            onClick = { onAnswer(answer.id) },
                                            modifier = Modifier.weight(1f).fillMaxHeight(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (state.phase == AnswerPhase.CORRECT && state.rewardPill) RewardPill(5)
                }
            }
            }
            if (state.phase == AnswerPhase.WRONG && question != null) {
                WrongSheet(question.explanationFor(state.chosenAnswer ?: question.answers.first()), onNext)
            } else {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FadedRoundButton(onRequestExit, ButtonVariant.Blue, AssetKeys.CLOSE, stringResource(R.string.cd_close))
                    if (canShowHint) {
                        BrushyButton(stringResource(R.string.quiz_hint), { hintOpen = true; haptics.play(HapticPattern.HINT) }, Modifier.heightIn(min = 48.dp), size = ButtonSize.Medium)
                    }
                    FadedRoundButton(onPause, ButtonVariant.Yellow, AssetKeys.PAUSE, stringResource(R.string.cd_quiz_pause))
                }
            }
            }
        }
        if (canShowHint && hintOpen && !state.paused) {
            AlertDialog(
                onDismissRequest = { hintOpen = false },
                title = { Text(stringResource(R.string.quiz_hint)) },
                text = { Text(hint, style = BrushyType.Body) },
                confirmButton = {
                    BrushyButton(stringResource(R.string.quiz_hint_close), { hintOpen = false }, Modifier.heightIn(min = 48.dp), size = ButtonSize.Medium)
                },
            )
        }
        if (state.paused) PauseOverlay(onResume, onQuit, confirmExit)
    }
}

/**
 * Measures the question and answers first, then gives Brushy the height that is left (at least 72 dp),
 * and centres the pair. The question scrolls only when even the smallest Brushy leaves too little room.
 */
@Composable
private fun BrushyOverQuestion(modifier: Modifier, brushy: @Composable () -> Unit, content: @Composable () -> Unit) {
    Layout(contents = listOf(brushy, content), modifier = modifier) { (brushyM, contentM), constraints ->
        val minBrushy = 72.dp.roundToPx()
        val maxBrushy = 216.dp.roundToPx()
        val loose = constraints.copy(minHeight = 0)
        val body = contentM.first().measure(loose.copy(maxHeight = (constraints.maxHeight - minBrushy).coerceAtLeast(0)))
        val brushyHeight = (constraints.maxHeight - body.height).coerceIn(minBrushy, maxBrushy)
        val top = brushyM.first().measure(loose.copy(minHeight = brushyHeight, maxHeight = brushyHeight))
        layout(constraints.maxWidth, constraints.maxHeight) {
            val y = (constraints.maxHeight - top.height - body.height) / 2
            top.place(0, y)
            body.place(0, y + top.height)
        }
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
    val fill = rememberProgressFill(progress)
    Box(modifier.fillMaxWidth().height(12.dp).clip(BrushyShapes.Pill).background(BrushyColors.YellowLight)) {
        if (fill > 0f) Box(Modifier.fillMaxWidth(fill).fillMaxHeight().clip(BrushyShapes.Pill).background(BrushyColors.Yellow))
    }
}

private val AnswerShape = RoundedCornerShape(20.dp)

@Composable
private fun AnswerCard(answer: QuizAnswer, look: CardLook, celebrate: Boolean, animateSparkle: Boolean, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (fill, border) = when (look) {
        CardLook.Plain -> BrushyColors.White to null
        CardLook.Correct -> BrushyColors.GreenLight to BrushyColors.Green
        CardLook.Wrong -> BrushyColors.RedLight to BrushyColors.Red
    }
    val interaction = remember { MutableInteractionSource() }
    // The right answer pops.
    val pop by animateFloatAsState(if (look == CardLook.Correct) 1.04f else 1f, BrushyMotion.pop(), label = "pop")
    Box(modifier.heightIn(min = 48.dp)) {
        Column(
            Modifier
                .fillMaxSize()
                .graphicsLayer { scaleX = pop; scaleY = pop }
                .pressScale(interaction)
                .shadow(6.dp, AnswerShape, ambientColor = Color.Black.copy(alpha = 0.18f), spotColor = Color.Black.copy(alpha = 0.18f))
                .background(fill, AnswerShape)
                .then(if (border != null) Modifier.border(2.dp, border, AnswerShape) else Modifier)
                .hapticClickable(interaction, indication = null, enabled = enabled, role = Role.Button) { onClick() }
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            BrushyIcon(answer.icon, Modifier.size(52.dp))
            Text(answer.label, modifier = Modifier.fillMaxWidth(), style = BrushyType.Body.copy(fontSize = 17.sp, lineHeight = 21.sp), textAlign = TextAlign.Center)
        }
        if (look == CardLook.Correct && celebrate) {
            val feedback = RewardFeedback(RewardEvent.CORRECT_ANSWER)
            Confetti(Modifier.size(48.dp).align(Alignment.TopEnd), count = feedback.particles,
                animate = animateSparkle, burstMillis = feedback.durationMillis)
        }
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
/** 👂: listen to the panel again. */
private const val StoryListenIcon = "u1f442"

@Composable
private fun FadedRoundButton(onClick: () -> Unit, variant: ButtonVariant, icon: String, description: String) {
    BrushyRoundButton(onClick, Modifier.alpha(0.6f), variant = variant, diameter = 48.dp) {
        val tint = if (variant == ButtonVariant.Yellow) BrushyColors.OnYellow else BrushyColors.White
        BrushyIcon(icon, Modifier.size(28.dp), description, tint = tint)
    }
}

@Composable
private fun WrongSheet(explanation: String, onNext: () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(BrushyColors.ErrorText, BrushyShapes.Sheet)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.width(58.dp).height(4.dp).background(BrushyColors.White, BrushyShapes.Pill))
        Text(stringResource(R.string.quiz_wrong_title), style = BrushyType.Title.copy(fontSize = 22.sp), color = BrushyColors.White, textAlign = TextAlign.Center)
        Text(explanation, style = BrushyType.Body.copy(fontSize = 18.sp, lineHeight = 28.sp), color = BrushyColors.White, textAlign = TextAlign.Center)
        Brushy3DSurface(onNext, BrushyColors.White, BrushyColors.BrushyBlue, Modifier.width(204.dp), edge = 3.dp, minHeight = 48.dp) {
            Text(stringResource(R.string.quiz_next), style = BrushyType.Label.copy(fontSize = 19.sp, lineHeight = 21.sp), color = BrushyColors.BrushyBlue)
        }
    }
}

@Composable
private fun PauseOverlay(onResume: () -> Unit, onExit: () -> Unit, confirmExit: Boolean) {
    Box(
        Modifier.fillMaxSize().background(BrushyColors.Scrim).hapticClickable(remember { MutableInteractionSource() }, indication = null, onClick = onResume),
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
