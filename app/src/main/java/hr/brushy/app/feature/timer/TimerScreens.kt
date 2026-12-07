package hr.brushy.app.feature.timer

import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import hr.brushy.app.core.audio.UiSound
import hr.brushy.app.core.ui.components.Brushy3DSurface
import hr.brushy.app.core.ui.components.CheckMark
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.core.haptics.HapticPattern
import hr.brushy.app.core.haptics.HapticMood
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.timer.TimerEvent
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import hr.brushy.app.core.haptics.hapticClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.domain.streak.StreakCalculator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.BrushyLocale
import hr.brushy.app.R
import hr.brushy.app.feature.dashboard.TodayCard
import hr.brushy.app.feature.streak.BravoContent
import hr.brushy.app.domain.journey.Journey
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.ui.components.Bubbles
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BrushyRoundButton
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.PillChip
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.core.ui.theme.LargeTextAsIs
import hr.brushy.app.domain.timer.BrushingSurface
import hr.brushy.app.domain.timer.Quadrant
import hr.brushy.app.core.ui.mascot.MascotGesture
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.mascot.mascotGesture
import hr.brushy.app.core.ui.mascot.systemRemovesAnimations
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.mascot.MascotMood

/**
 * Brushing timer (DESIGN_SPEC §3.6, PRODUCT_SPEC §3). Starts after the ready countdown; [onFinished] gets the
 * credited reward and `firstCompletedToday`; [onAbandoned] after "Prekini" was recorded.
 */
@Composable
fun TimerScreen(
    onFinished: (TimerOutcome.Finished) -> Unit,
    onAbandoned: () -> Unit,
) {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    val vm: TimerViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                TimerViewModel(
                    saved = createSavedStateHandle(),
                    engineFactory = container::timerEngine,
                    brushingActivity = container.brushingActivity,
                    durationMin = { container.settingsRepository.current().durationMin },
                    clock = container.clock,
                    claimSideHint = container.settingsRepository::claimTimerSideHint,
                    playAudio = AudioCuePlayer(context, container.clock, container.settingsRepository, container.uiSounds)::play,
                    proBrushing = { container.settingsRepository.current().proBrushing },
                    restartedStreakOn = container.streakRepair::restartedOn,
                    rewardAvailable = container.brushingActivity::rewardAvailable,
                    rewardEventFor = { date ->
                        val history = container.brushingRepository
                        when {
                            Journey.progress(history.brushedDays.first()).arrivedToday != null -> RewardEvent.JOURNEY_STOP
                            StreakCalculator(history.streakDays()).achievedMilestone(date) -> RewardEvent.STREAK
                            else -> RewardEvent.FINISHED_BRUSHING
                        }
                    },
                )
            }
        },
    )
    val ui by vm.ui.collectAsStateWithLifecycle()
    val finished by rememberUpdatedState(onFinished)
    val abandoned by rememberUpdatedState(onAbandoned)
    val haptics = LocalHaptics.current

    KeepScreenOn()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.onForeground() }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { vm.onBackground() }
    var confirmReadyExit by rememberSaveable { mutableStateOf(false) }
    val requestReadyExit = {
        vm.cancelCountdown()
        confirmReadyExit = true
    }
    BackHandler { if (ui.ready) requestReadyExit() else vm.requestQuit() }
    fun timerMood() = if (DayRules.isBedtime(container.clock.now().atZone(container.clock.zone()).toLocalTime())) {
        HapticMood.EVENING
    } else HapticMood.NORMAL
    LaunchedEffect(vm, haptics) {
        vm.zoneTicks.collect { event ->
            val hasNext = when (event) {
                is TimerEvent.QuadrantFinished -> event.completedQuadrants < RewardRules.QUADRANTS
                is TimerEvent.ProZoneFinished -> event.zoneIndex < 2 * RewardRules.QUADRANTS
            }
            if (hasNext) haptics.play(HapticPattern.ZONE_CHANGE, mood = timerMood())
        }
    }
    var starting by remember { mutableStateOf(false) }
    var lastSecond by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(ui.ready, ui.countdown, ui.remainingSec, ui.paused) {
        val second = if (ui.ready) ui.countdown else ui.remainingSec.takeIf { !ui.paused && it in 1..3 }
        if (second != null) {
            if (ui.ready) starting = true
            if (lastSecond != second) haptics.play(HapticPattern.COUNTDOWN_TICK, (3 - second) / 2f, timerMood())
            lastSecond = second
        } else if (!ui.ready && starting) {
            starting = false
            haptics.play(HapticPattern.COUNTDOWN_GO, mood = timerMood())
        } else if (ui.ready) {
            lastSecond = null
            starting = false
        }
    }
    LaunchedEffect(vm) {
        vm.outcome.collect {
            when (it) {
                is TimerOutcome.Finished -> finished(it)
                TimerOutcome.Abandoned -> abandoned()
            }
        }
    }

    if (ui.ready) {
        SayOnce(VoiceLine.READY)
        val look by container.mascotRepository.look.collectAsStateWithLifecycle(initialValue = null)
        TimerReadyContent(ui.countdown, look, vm::startCountdown, requestReadyExit)
        if (confirmReadyExit) QuitDialog(onContinue = { confirmReadyExit = false }, onQuit = onAbandoned, ready = true)
        return
    }

    TimerRunningContent(ui, onQuit = vm::requestQuit, onTogglePause = vm::togglePause, animate = !systemRemovesAnimations())
    if (ui.confirmQuit) QuitDialog(onContinue = vm::dismissQuit, onQuit = vm::confirmQuit)
}

/** BRAVO after brushing: the finish sound, then Brushy's line; it waits for the child to continue. */
@Composable
fun TimerEndScreen(
    coinsEarned: Int,
    newStreak: Boolean = false,
    ending: BrushingEnding = BrushingEnding.MORNING,
    firstCompletedToday: Boolean = false,
    rewardEvent: RewardEvent = RewardEvent.FINISHED_BRUSHING,
    onContinue: () -> Unit,
) {
    val container = LocalAppContainer.current
    val haptics = LocalHaptics.current
    var skipped by rememberSaveable { mutableStateOf(false) }
    val feedback = RewardFeedback(rewardEvent, ending == BrushingEnding.BEDTIME)
    val animate = rememberRewardAnimation(feedback, skipped = skipped, playSound = false, withCountUp = coinsEarned > 0)
    var done by remember { mutableStateOf(false) }
    val proceed = {
        if (!done) {
            done = true
            haptics.cancel()
            onContinue()
        }
    }
    BackHandler { proceed() }
    val context = LocalContext.current
    var soundPlayed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (soundPlayed) return@LaunchedEffect
        soundPlayed = true
        // The finish sound first, then Brushy's BRAVO line, so the two never talk over each other.
        val player = AudioCuePlayer(context, container.clock, container.settingsRepository, container.uiSounds)
        player.playReward(feedback)
        player.say(
            when (ending) {
                BrushingEnding.MORNING -> VoiceLine.BRAVO_MORNING
                BrushingEnding.AFTERNOON -> VoiceLine.BRAVO_AFTERNOON
                BrushingEnding.BEDTIME -> VoiceLine.BRAVO_EVENING
            },
        )
    }
    val slotsFlow = remember(container) { container.brushingRepository.observeSlots() }
    val slots by slotsFlow.collectAsStateWithLifecycle(initialValue = null)
    val streak by container.brushingRepository.streak.collectAsStateWithLifecycle(initialValue = null)
    val child by container.profileRepository.profile.collectAsStateWithLifecycle(initialValue = null)
    val brushedDays by container.brushingRepository.brushedDays.collectAsStateWithLifecycle(initialValue = 0)
    // Today's first brushing can reach a new stop of the 66-day trip (§9a).
    val arrived = Journey.progress(brushedDays).arrivedToday?.takeIf { firstCompletedToday }
    BravoContent(
        streak = streak?.current ?: 0,
        coinsEarned = coinsEarned,
        message = when (ending) {
            BrushingEnding.MORNING -> stringResource(R.string.timer_morning_message)
            BrushingEnding.AFTERNOON -> stringResource(R.string.timer_afternoon_message)
            BrushingEnding.BEDTIME -> stringResource(R.string.timer_evening_message, child?.name.orEmpty())
        },
        button = stringResource(if (ending == BrushingEnding.BEDTIME) R.string.timer_goodnight else R.string.streak_continue),
        onContinue = proceed,
        today = { TodayCard(slots, onBrush = null) },
        newStreak = newStreak,
        note = arrived?.let { stringResource(R.string.journey_arrived, it.name) },
        closingNote = if (ending == BrushingEnding.BEDTIME) stringResource(R.string.timer_bedtime_water) else null,
        animate = animate,
        feedback = feedback,
        onSkip = { haptics.cancel(); skipped = true },
    )
}

/**
 * The calm ending after evening brushing (PRODUCT_SPEC §3): dark, Brushy asleep, no navigation.
 * Any tap or back closes the app.
 */
@Composable
fun BedtimeScreen() {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    val child by container.profileRepository.profile.collectAsStateWithLifecycle(initialValue = null)
    val close = { context.findActivity()?.finish(); Unit }
    BackHandler(onBack = close)
    SayOnce(VoiceLine.GOODNIGHT, before = UiSound.GOODNIGHT)
    BedtimeContent(child?.name.orEmpty(), close)
}

@Composable
fun BedtimeContent(name: String, onClose: () -> Unit) {
    val closeLabel = stringResource(R.string.timer_close_app)
    Box(
        Modifier.fillMaxSize().background(BedtimeSky)
            .hapticClickable(onClickLabel = closeLabel, role = Role.Button, onClick = onClose),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            listOf(0.12f to 0.10f, 0.78f to 0.08f, 0.88f to 0.30f, 0.20f to 0.34f, 0.55f to 0.16f, 0.08f to 0.62f, 0.92f to 0.70f)
                .forEachIndexed { i, (x, y) -> drawCircle(BedtimeStar, radius = (2 + i % 3).dp.toPx(), center = Offset(size.width * x, size.height * y)) }
            val moon = Offset(size.width * 0.74f, size.height * 0.18f)
            val r = 34.dp.toPx()
            drawCircle(BedtimeMoon, r, moon)
            drawCircle(BedtimeSky, r * 0.86f, moon + Offset(-r * 0.45f, -r * 0.2f))
        }
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Spacer(Modifier.height(96.dp))
            Box(contentAlignment = Alignment.TopEnd) {
                MascotRenderer(
                    modifier = Modifier.size(190.dp).alpha(0.78f),
                    poseArt = "mascot_standing",
                    animateEffects = false,
                )
                Text("💤", Modifier.clearAndSetSemantics {}, style = BrushyType.Display)
            }
            Text(stringResource(R.string.timer_sleeping), color = Color.White, style = BrushyType.Headline, textAlign = TextAlign.Center)
            Text(stringResource(R.string.timer_goodnight_name, name), color = Color.White, style = BrushyType.Title, textAlign = TextAlign.Center)
            Text(stringResource(R.string.timer_morning_return), color = BedtimeStar, style = BrushyType.Title, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.timer_tap_to_close), color = BedtimeStar.copy(alpha = 0.7f), style = BrushyType.Body, textAlign = TextAlign.Center)
        }
    }
}

private val BedtimeSky = Color(0xFF13243F)
private val BedtimeStar = Color(0xFFDCE7FF)
private val BedtimeMoon = Color(0xFFFFE9A6)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun ReadyCard(label: String, checked: Boolean, onToggle: () -> Unit, modifier: Modifier, picture: @Composable () -> Unit) {
    val state = stringResource(if (checked) R.string.cd_ready_checked else R.string.cd_ready_unchecked)
    Brushy3DSurface(
        onToggle,
        if (checked) BrushyColors.GreenLight else BrushyColors.White,
        if (checked) BrushyColors.GreenShadow else BrushyColors.CyanShadow,
        modifier.semantics(mergeDescendants = true) { stateDescription = state },
        shape = RoundedCornerShape(20.dp),
        edge = 4.dp,
        minHeight = 150.dp,
    ) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.fillMaxWidth().height(72.dp)) {
                Box(Modifier.align(Alignment.Center)) { picture() }
                Box(
                    Modifier.align(Alignment.TopEnd).size(28.dp)
                        .background(if (checked) BrushyColors.Green else BrushyColors.DayEmpty, CircleShape)
                        .padding(6.dp),
                ) { if (checked) CheckMark(Modifier.fillMaxSize(), BrushyColors.White, strokeFraction = 0.22f) }
            }
            Text(label, style = BrushyType.Label.copy(fontSize = 16.sp, lineHeight = 20.sp), color = BrushyColors.TextPrimary, textAlign = TextAlign.Center)
        }
    }
}

/** A toothbrush head with a pea-sized dab of paste, next to a pea for scale (fluoride dose, PRODUCT_SPEC §3). */
@Composable
private fun PeaSizedPaste(modifier: Modifier) {
    Canvas(modifier) {
        val u = size.height / 64f
        // Handle and head of the brush, bristles up.
        drawRoundRect(BrushyColors.Cyan, Offset(0f, 45 * u), Size(34 * u, 8 * u), CornerRadius(4 * u))
        drawRoundRect(BrushyColors.Cyan, Offset(24 * u, 40 * u), Size(44 * u, 14 * u), CornerRadius(7 * u))
        for (i in 0 until 5) {
            drawRoundRect(Color.White, Offset((29 + i * 7.5f) * u, 27 * u), Size(5 * u, 15 * u), CornerRadius(2.5f * u))
            drawRoundRect(BrushyColors.CyanShadow, Offset((29 + i * 7.5f) * u, 27 * u), Size(5 * u, 15 * u), CornerRadius(2.5f * u), style = Stroke(1f * u))
        }
        // The dab of paste sitting on the bristles: about the size of the pea beside it.
        drawCircle(Color.White, 9 * u, Offset(46 * u, 20 * u))
        drawCircle(BrushyColors.Cyan, 9 * u, Offset(46 * u, 20 * u), style = Stroke(2f * u))
        drawCircle(BrushyColors.CyanLight, 3 * u, Offset(43 * u, 17 * u))
        // The pea.
        drawCircle(BrushyColors.Green, 9 * u, Offset(82 * u, 45 * u))
        drawCircle(Color.White.copy(alpha = 0.6f), 2.5f * u, Offset(79 * u, 42 * u))
    }
}

@Composable
internal fun TimerReadyContent(countdown: Int?, look: MascotLook?, onStart: () -> Unit, onQuit: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(BrushyColors.Cyan).statusBarsPadding().navigationBarsPadding()) {
        // Title on top, the checklist and KRENI! down by the thumbs, and Brushy's stage takes the space
        // between. The column fills the screen and only scrolls when large text makes it taller.
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.fillMaxWidth()) {
                    BrushyRoundButton(onQuit, variant = ButtonVariant.Blue, diameter = 48.dp) {
                        BrushyIcon(AssetKeys.CLOSE, Modifier.size(24.dp), stringResource(R.string.cd_close), tint = Color.White)
                    }
                }
                Text(stringResource(R.string.timer_ready_title), Modifier.fillMaxWidth(), style = BrushyType.Headline, textAlign = TextAlign.Center)
            }
            // Brushy stands at the bottom of his stage; the space above him is where he jumps.
            val animate = !systemRemovesAnimations()
            val gesture = MascotGesture.Jump.takeIf { countdown != null }
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(bottom = 16.dp), contentAlignment = Alignment.BottomCenter) {
                // With very large text there may be no room left: Brushy is decoration, so he steps out.
                val mascot = (maxHeight - ReadyJumpRoom).coerceAtMost(ReadyMascotMax)
                if (mascot >= ReadyMascotMin) {
                    // A soft patch of light on the floor: it stays put while Brushy jumps.
                    Canvas(Modifier.size(width = mascot * 0.7f, height = 18.dp)) {
                        drawOval(BrushyColors.CyanLight.copy(alpha = 0.55f))
                    }
                    MascotRenderer(
                        look?.form ?: MascotForm.Level(1),
                        Modifier.size(width = mascot * (198f / 156f), height = mascot).mascotGesture(gesture, countdown, animate),
                        look?.loadout ?: Loadout(),
                        mood = MascotMood.ENCOURAGING.takeIf { countdown != null },
                        animateEffects = animate,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // The child ticks off both things in the hand; the paste card shows how little paste is enough.
                var brushReady by rememberSaveable { mutableStateOf(false) }
                var pasteReady by rememberSaveable { mutableStateOf(false) }
                // Same height for both cards, whichever label wraps to more lines.
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReadyCard(stringResource(R.string.timer_ready_brush), brushReady, { brushReady = !brushReady }, Modifier.weight(1f).fillMaxHeight()) {
                        BrushyIcon(AssetKeys.NAV_TIMER, Modifier.size(64.dp))
                    }
                    ReadyCard(stringResource(R.string.timer_ready_paste), pasteReady, { pasteReady = !pasteReady }, Modifier.weight(1f).fillMaxHeight()) {
                        PeaSizedPaste(Modifier.size(width = 96.dp, height = 64.dp))
                    }
                }
                val bothReady = brushReady && pasteReady
                // The hint keeps its line (invisible once both are ticked) so KRENI! never moves.
                Text(
                    stringResource(R.string.timer_ready_tap_hint),
                    Modifier.alpha(if (bothReady || countdown != null) 0f else 1f),
                    style = BrushyType.Body, color = BrushyColors.OnCyan, textAlign = TextAlign.Center,
                )
                // The countdown takes the button's place at the same height.
                Box(Modifier.fillMaxWidth().heightIn(min = ReadyActionHeight), contentAlignment = Alignment.Center) {
                    if (countdown == null) {
                        BrushyButton(stringResource(R.string.timer_ready_start), onStart, Modifier.fillMaxWidth(), enabled = bothReady)
                    } else {
                        Text(
                            countdown.toString(), Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            style = BrushyType.Display, textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

/** Headroom above Brushy on the ready screen: his jump rises about 30 dp. */
private val ReadyJumpRoom = 44.dp

private val ReadyMascotMax = 300.dp
private val ReadyMascotMin = 96.dp

/** Height of KRENI! and of the 3–2–1 that replaces it. */
private val ReadyActionHeight = 64.dp

/** Stateless running timer (screenshot tests drive it directly). */
@Composable
fun TimerRunningContent(ui: TimerUiState, onQuit: () -> Unit, onTogglePause: () -> Unit, animate: Boolean = true) {
    TimerLayout(
        title = when (ui.surface) {
            BrushingSurface.OUTER -> stringResource(R.string.timer_pro_outer, stringResource(ui.quadrant.title()))
            BrushingSurface.INNER -> stringResource(R.string.timer_pro_inner, stringResource(ui.quadrant.title()))
            BrushingSurface.FINISH -> stringResource(R.string.timer_pro_finish)
            null -> stringResource(ui.quadrant.title())
        },
        proTitle = ui.surface != null,
        chipAmount = ui.pendingZubici.takeUnless { ui.rewardTaken },
        teeth = { modifier ->
            Teeth(
                dirt = { q ->
                    when {
                        q.ordinal < ui.completedQuadrants -> 0f
                        q == ui.quadrant -> when (ui.surface) {
                            BrushingSurface.OUTER -> 1f - ui.quadrantProgress / 2
                            BrushingSurface.INNER -> (1f - ui.quadrantProgress) / 2
                            else -> 1f - ui.quadrantProgress
                        }
                        else -> 1f
                    }
                },
                sparkling = { q -> q.ordinal < ui.completedQuadrants },
                highlight = ui.quadrant,
                surface = ui.surface,
                zoneProgress = ui.quadrantProgress,
                animate = animate && !ui.paused,
                modifier = modifier,
            )
        },
        remainingSec = ui.remainingSec,
        progress = ui.progress,
        paused = ui.paused,
        showSideHint = ui.showSideHint,
        onQuit = onQuit,
        onTogglePause = onTogglePause,
        animate = animate,
    )
}

/** Measured from Timer-ongoing.webp at 390 dp width. */
private object TimerDimens {
    val ChipTop = 21.dp
    val ChipHeight = 52.dp
    val ChipToTitle = 72.dp
    val Circle = 331.dp
    val TeethWidth = 268.dp
    val Ring = 197.dp
    val RingStroke = 18.dp
    val Band = 107.dp
    val ButtonSide = 13.dp
    val ButtonBottom = 22.dp
}

private val RingTrack = Color(0xFFC89E01)
private val BackgroundCentre = Color(0xFFCBFFFF)

@Composable
private fun TimerLayout(
    title: String,
    /** Null when this slot's Zubići are already earned: the chip shows a tick and no coins fly. */
    chipAmount: Int?,
    teeth: @Composable (Modifier) -> Unit,
    remainingSec: Int,
    progress: Float,
    paused: Boolean,
    onQuit: (() -> Unit)? = null,
    onTogglePause: (() -> Unit)? = null,
    animate: Boolean,
    note: String? = null,
    showSideHint: Boolean = false,
    proTitle: Boolean = false,
    onContinue: (() -> Unit)? = null,
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(BrushyColors.Cyan)) {
        val shortScreen = maxHeight < 720.dp
        // Lighter centre behind the teeth (radial gradient of the design).
        val radius = with(LocalDensity.current) { (maxWidth * 0.49f).toPx() }
        Canvas(Modifier.fillMaxSize()) {
            val centre = Offset(size.width / 2, size.height * 0.45f)
            scale(scaleX = 1f, scaleY = 2.45f, pivot = centre) {
                val glow = Brush.radialGradient(
                    0.34f to BackgroundCentre,
                    0.66f to BackgroundCentre.copy(alpha = 0.64f),
                    1f to BackgroundCentre.copy(alpha = 0f),
                    center = centre,
                    radius = radius,
                )
                drawCircle(glow, radius, centre)
            }
        }
        Bubbles(Modifier.fillMaxSize(), count = 16, animate = animate && !paused)

        // A finished zone's Zubići fly from the teeth into the chip, which counts them when they land.
        var shownChip by remember { mutableIntStateOf(chipAmount ?: 0) }
        var flying by remember { mutableIntStateOf(0) }
        val flight = remember { Animatable(0f) }
        val chipBounce = remember { Animatable(1f) }
        var origin by remember { mutableStateOf(Offset.Zero) }
        var chipCentre by remember { mutableStateOf(Offset.Zero) }
        var teethCentre by remember { mutableStateOf(Offset.Zero) }
        LaunchedEffect(chipAmount) {
            if (chipAmount == null) return@LaunchedEffect
            val gained = chipAmount - shownChip
            if (!animate || gained <= 0) {
                shownChip = chipAmount
                return@LaunchedEffect
            }
            flying = gained
            flight.snapTo(0f)
            flight.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
            flying = 0
            shownChip = chipAmount
            chipBounce.snapTo(1.25f)
            chipBounce.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMediumLow))
        }

        // Passing halfway lights the star on the ring and cheers "Pola puta!".
        val pastHalf = progress >= 0.5f
        var starLit by remember { mutableStateOf(pastHalf) }
        var cheer by remember { mutableStateOf(false) }
        val starPop = remember { Animatable(1f) }
        LaunchedEffect(pastHalf) {
            if (!pastHalf || starLit) return@LaunchedEffect
            starLit = true
            if (!animate) return@LaunchedEffect
            cheer = true
            launch {
                starPop.snapTo(2f)
                starPop.animateTo(1f, spring(dampingRatio = 0.3f, stiffness = Spring.StiffnessLow))
            }
            delay(2600)
            cheer = false
        }

        // White band behind the buttons, its top edge through the ring's centre.
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().height(TimerDimens.Band).background(BrushyColors.White))
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(BrushyColors.White).navigationBarsPadding())

        Column(
            // Measured before the insets, so it is the screen's own corner.
            Modifier.onGloballyPositioned { origin = it.positionInRoot() }.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(TimerDimens.ChipTop))
            PillChip(
                Modifier.width(if (shownChip >= 100) 166.dp else 156.dp).heightIn(min = TimerDimens.ChipHeight)
                    .graphicsLayer { scaleX = chipBounce.value; scaleY = chipBounce.value }
                    .onGloballyPositioned { chipCentre = it.boundsInRoot().center },
                fill = Color.White.copy(alpha = 0.5f),
                borderColor = Color.White.copy(alpha = 0.8f),
            ) {
                BrushyIcon(AssetKeys.ZUBICI, Modifier.size(40.dp))
                Text(if (chipAmount == null) "✓" else "+$shownChip", style = BrushyType.Label.copy(fontSize = 30.sp, lineHeight = 34.sp), color = BrushyColors.RewardText)
            }
            // Short phones (360×640) give the space to the teeth instead.
            Spacer(Modifier.height(if (shortScreen) 16.dp else TimerDimens.ChipToTitle))
            val titleText: @Composable (String) -> Unit = { text ->
                if (proTitle) {
                    Text(
                        text, Modifier.padding(horizontal = 16.dp),
                        style = BrushyType.Display.copy(fontSize = 25.sp, lineHeight = 30.sp),
                        color = BrushyColors.OnCyan, textAlign = TextAlign.Center,
                    )
                } else {
                    LargeTextAsIs { Text(text, style = BrushyType.Display.copy(fontSize = 38.sp, lineHeight = 44.sp), color = BrushyColors.OnCyan, textAlign = TextAlign.Center, maxLines = 1) }
                }
            }
            if (animate) {
                // The next zone's name slides up into place.
                AnimatedContent(
                    title,
                    contentAlignment = Alignment.Center,
                    transitionSpec = {
                        (slideInVertically(spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn()) togetherWith
                            (slideOutVertically { -it } + fadeOut()) using SizeTransform(clip = false)
                    },
                    label = "title",
                ) { titleText(it) }
            } else {
                titleText(title)
            }
            if (showSideHint) {
                Text(
                    stringResource(R.string.timer_right_side_hint),
                    Modifier.align(Alignment.End).padding(top = 4.dp, end = 20.dp)
                        .background(BrushyColors.White, RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    style = BrushyType.Caption,
                    color = BrushyColors.TextPrimary,
                    textAlign = TextAlign.Center,
                )
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                // Never larger than the space left, so the circle stays round and the teeth stay inside it.
                val circle = minOf(TimerDimens.Circle, maxWidth - 32.dp, maxHeight - 10.dp).coerceAtLeast(120.dp)
                Box(
                    Modifier
                        .offset(y = (-5).dp)
                        .size(circle)
                        .shadow(14.dp, CircleShape, ambientColor = Color(0xFF0A8FB0), spotColor = Color(0xFF0A8FB0))
                        .background(BrushyColors.White, CircleShape)
                        .onGloballyPositioned { teethCentre = it.boundsInRoot().center },
                    contentAlignment = Alignment.Center,
                ) {
                    teeth(Modifier.width(circle * (TimerDimens.TeethWidth / TimerDimens.Circle)))
                    if (paused) Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.3f), CircleShape))
                }
                if (note != null) {
                    Text(
                        note,
                        Modifier.align(Alignment.TopCenter).padding(horizontal = 32.dp)
                            .background(BrushyColors.White, RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 8.dp),
                        style = BrushyType.Body,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.height(if (onContinue == null) TimerDimens.Band + TimerDimens.Ring / 2 else TimerDimens.Ring + 76.dp))
        }

        CountdownRing(
            remainingSec, progress,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = if (onContinue == null) TimerDimens.Band - TimerDimens.Ring / 2 else 78.dp),
            paused = paused,
            animate = animate,
            starLit = starLit,
            starScale = { starPop.value },
        )
        AnimatedVisibility(
            cheer,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = TimerDimens.Band + TimerDimens.Ring / 2 + 8.dp),
            enter = scaleIn(spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
        ) {
            Text(
                stringResource(R.string.timer_halfway),
                Modifier.shadow(6.dp, RoundedCornerShape(20.dp)).background(BrushyColors.Yellow, RoundedCornerShape(20.dp))
                    .padding(horizontal = 18.dp, vertical = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = BrushyType.Title,
                color = BrushyColors.RewardText,
            )
        }
        if (flying > 0) {
            val t = flight.value
            val at = lerp(teethCentre, chipCentre, t) - origin
            Row(
                Modifier
                    .layout { measurable, constraints ->
                        val p = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                        layout(0, 0) { p.place((at.x - p.width / 2).roundToInt(), (at.y - p.height / 2).roundToInt()) }
                    }
                    .graphicsLayer {
                        val s = 1.5f - 0.8f * t
                        scaleX = s
                        scaleY = s
                        alpha = ((1f - t) / 0.15f).coerceIn(0f, 1f)
                    }
                    .background(BrushyColors.Yellow, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .clearAndSetSemantics {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrushyIcon(AssetKeys.ZUBICI, Modifier.size(28.dp))
                Text("+$flying", style = BrushyType.Label.copy(fontSize = 26.sp, lineHeight = 30.sp), color = BrushyColors.RewardText)
            }
        }
        if (paused) {
            Text(
                stringResource(R.string.timer_paused),
                Modifier.align(Alignment.Center).background(BrushyColors.White, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = BrushyType.Title,
            )
        }
        if (onContinue != null) {
            BrushyButton(
                stringResource(R.string.timer_end_continue), onContinue,
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 24.dp, vertical = 10.dp).fillMaxWidth(),
            )
        }
        if (onQuit != null && onTogglePause != null) {
            Row(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding()
                    .padding(start = TimerDimens.ButtonSide, end = TimerDimens.ButtonSide, bottom = TimerDimens.ButtonBottom),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BrushyRoundButton(onQuit, variant = ButtonVariant.Blue) {
                    BrushyIcon(AssetKeys.CLOSE, Modifier.size(26.dp), stringResource(R.string.cd_timer_quit), tint = Color.White)
                }
                val playScale = if (paused && animate) {
                    rememberInfiniteTransition(label = "resume")
                        .animateFloat(1f, 1.08f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "scale").value
                } else 1f
                BrushyRoundButton(onTogglePause, Modifier.scale(playScale), variant = ButtonVariant.Yellow) {
                    BrushyIcon(
                        if (paused) AssetKeys.PLAY else AssetKeys.PAUSE, Modifier.size(24.dp),
                        stringResource(if (paused) R.string.cd_timer_play else R.string.cd_timer_pause), tint = BrushyColors.OnYellow,
                    )
                }
            }
        }
    }
}

/**
 * White disc with "1:30" inside a yellow track and a gradient progress arc with a glowing head, a soft golden
 * halo that breathes, and the halfway star. With [animate] off everything holds still.
 */
@Composable
private fun CountdownRing(
    remainingSec: Int,
    progress: Float,
    modifier: Modifier = Modifier,
    paused: Boolean = false,
    animate: Boolean = false,
    starLit: Boolean = progress >= 0.5f,
    starScale: () -> Float = { 1f },
) {
    val running = animate && !paused
    val styleId = LocalMascotLook.current?.loadout?.slot(CosmeticCategory.TIMER)?.item?.id?.takeIf(TimerStyles::has)
    val finale by rememberUpdatedState(remainingSec <= 10)
    val motion = rememberMotionClock(running) { 1f }
    // The halo breathes once every 4 s, four times as fast in the last ten seconds.
    val breath = rememberMotionClock(running) { if (finale) 4f else 1f }
    Box(modifier.size(TimerDimens.Ring), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(TimerDimens.Ring + 36.dp)) {
            val stroke = TimerDimens.RingStroke.toPx()
            val r = TimerDimens.Ring.toPx() / 2
            val inhale = if (animate) 0.5f - 0.5f * cos(breath.value * 2 * PI.toFloat() / HaloBreathSec) else 0.6f
            val glow = r + 12.dp.toPx() + inhale * 10.dp.toPx()
            drawCircle(
                Brush.radialGradient(
                    0f to Color(0x00FFE66B), (r - stroke) / glow to Color(0x00FFE66B),
                    r / glow to Color(0xFFFFF08A).copy(alpha = 0.5f + 0.5f * inhale), 1f to Color(0x00FFF08A),
                    center = center, radius = glow,
                ),
                radius = glow,
            )
            drawCircle(Color.White, r - stroke / 2)
            val arc = Size(r * 2 - stroke, r * 2 - stroke)
            val topLeft = Offset(center.x - r + stroke / 2, center.y - r + stroke / 2)
            val track = r - stroke / 2
            fun onTrack(degrees: Float, radius: Float = track) = center + Offset(
                cos(Math.toRadians(degrees - 90.0)).toFloat() * radius,
                sin(Math.toRadians(degrees - 90.0)).toFloat() * radius,
            )
            drawArc(RingTrack, 0f, 360f, false, topLeft, arc, style = Stroke(stroke))

            // The arc runs from blue at the start to a head that warms from blue through violet to pink.
            // A worn timer style (PRODUCT_SPEC §10) draws its own arc, dot, quarter marks and payoff instead.
            val sweep = 360f * progress.coerceIn(0f, 1f)
            val head = arcHead(progress)
            if (styleId != null) {
                with(TimerStyles) { drawStyledArc(styleId, center, track, stroke, progress, if (animate) motion.value else 0f) }
            } else if (sweep > 0f) {
                rotate(-90f) {
                    drawArc(
                        Brush.sweepGradient(0f to BrushyColors.BrushyBlue, sweep / 360f to head, 1f to head, center = center),
                        0f, sweep, false, topLeft, arc, style = Stroke(stroke),
                    )
                    if (animate) {
                        // A soft light runs along the arc like water in a tube.
                        val at = -ShimmerHalf + (360f + 2 * ShimmerHalf) * ((motion.value / ShimmerSec) % 1f)
                        val from = (at - ShimmerHalf).coerceAtLeast(0f)
                        val to = (at + ShimmerHalf).coerceAtMost(sweep)
                        if (to > from) {
                            drawArc(
                                Brush.sweepGradient(
                                    (at - ShimmerHalf).coerceIn(0f, 360f) / 360f to Color.Transparent,
                                    at.coerceIn(0f, 360f) / 360f to Color.White.copy(alpha = 0.55f),
                                    (at + ShimmerHalf).coerceIn(0f, 360f) / 360f to Color.Transparent,
                                    center = center,
                                ),
                                from, to - from, false, topLeft, arc, style = Stroke(stroke),
                            )
                        }
                    }
                }
                // A glowing head leads the arc, with sparkles trailing behind it.
                val tip = onTrack(sweep)
                drawCircle(Brush.radialGradient(0f to head.copy(alpha = 0.6f), 1f to head.copy(alpha = 0f), center = tip, radius = stroke * 1.5f), stroke * 1.5f, tip)
                if (animate) {
                    for (i in 1..5) {
                        val back = sweep - i * 7f
                        if (back < 0f) break
                        val wobble = sin(motion.value * 9f + i * 1.7f) * stroke * 0.28f
                        drawCircle(Color.White.copy(alpha = 0.8f * (1f - i / 6f)), stroke * (0.2f - i * 0.025f), onTrack(back, track + wobble))
                    }
                }
                drawCircle(head, stroke * 0.56f, tip)
                val twinkle = if (animate) 1f + 0.18f * sin(motion.value * 6f) else 1f
                drawCircle(Color.White, stroke * 0.2f * twinkle, tip)
            }

            // The halfway star waits on the track and lights up when the arc passes it.
            val star = starPath(onTrack(180f), stroke * 0.95f * starScale())
            drawPath(star, if (starLit) BrushyColors.Yellow else Color.White)
            drawPath(star, if (starLit) Color.White else BrushyColors.YellowShadow, style = Stroke(2.dp.toPx()))
        }
        CountdownText(remainingSec, animate)
        if (paused) Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.3f), CircleShape))
    }
}

/** "1:30" where each changed digit drops in from above and the whole time pops when the minute changes. */
@Composable
private fun CountdownText(remainingSec: Int, animate: Boolean) {
    val time = "%d:%02d".format(BrushyLocale, remainingSec / 60, remainingSec % 60)
    val style = BrushyType.Numeric.copy(fontSize = 48.sp, lineHeight = 52.sp)
    if (!animate) {
        Text(time, style = style, color = BrushyColors.TextPrimary)
        return
    }
    val minute = remainingSec / 60
    var shownMinute by remember { mutableIntStateOf(minute) }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(minute) {
        if (minute == shownMinute) return@LaunchedEffect
        shownMinute = minute
        pop.snapTo(1.2f)
        pop.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMediumLow))
    }
    Row(Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }.clearAndSetSemantics { text = AnnotatedString(time) }) {
        time.forEachIndexed { i, char ->
            key(i) {
                AnimatedContent(
                    char,
                    transitionSpec = {
                        (slideInVertically(spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)) { -it / 2 } + fadeIn(tween(150))) togetherWith
                            (slideOutVertically(tween(150)) { it / 2 } + fadeOut(tween(150))) using SizeTransform(clip = false)
                    },
                    label = "digit",
                ) { Text(it.toString(), style = style, color = BrushyColors.TextPrimary) }
            }
        }
    }
}

/** Seconds of motion that only pass while [running], times [rate]; pausing freezes every effect that reads it. */
@Composable
private fun rememberMotionClock(running: Boolean, rate: () -> Float): State<Float> {
    val seconds = remember { mutableFloatStateOf(0f) }
    val currentRate by rememberUpdatedState(rate)
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                seconds.floatValue += (now - last) / 1e9f * currentRate()
                last = now
            }
        }
    }
    return seconds
}

private const val HaloBreathSec = 4f
private const val ShimmerSec = 2.6f
private const val ShimmerHalf = 28f
private val ArcViolet = Color(0xFF7A5AE0)
private val ArcPink = Color(0xFFE0479E)

/** Colour of the arc's head: blue at the start, violet halfway, pink at the end. */
private fun arcHead(progress: Float): Color {
    val p = progress.coerceIn(0f, 1f)
    return if (p < 0.5f) lerp(BrushyColors.BrushyBlue, ArcViolet, p * 2) else lerp(ArcViolet, ArcPink, (p - 0.5f) * 2)
}

/** A five-pointed star around [centre]. */
private fun starPath(centre: Offset, radius: Float) = Path().apply {
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val a = Math.toRadians(-90.0 + i * 36.0)
        val point = centre + Offset(cos(a).toFloat() * r, sin(a).toFloat() * r)
        if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
    }
    close()
}

/**
 * The teeth: `teeth_clean` with one `teeth_dirt_q<n>` overlay per quadrant at alpha [dirt],
 * `fx_sparkle` stars on [sparkling] quadrants and a tooth-shaped overlay on the [highlight]ed one.
 * Quadrants are mirror view: "desni" is the right half of the image.
 */
@Composable
private fun Teeth(
    dirt: (Quadrant) -> Float,
    sparkling: (Quadrant) -> Boolean,
    highlight: Quadrant?,
    animate: Boolean,
    modifier: Modifier = Modifier,
    surface: BrushingSurface? = null,
    /** 0..1 progress of the zone being brushed: its foam builds up with it. */
    zoneProgress: Float = 0f,
) {
    val catalog = rememberAssetCatalog()
    val sparkled = Quadrant.entries.filter(sparkling)
    val enamel = Quadrant.entries.map { ImageBitmap.imageResource(catalog.teeth("focus_enamel_q${it.ordinal + 1}")) }
    val foamCache = remember { mutableMapOf<Pair<Quadrant, BrushingSurface?>, List<FoamBubble>>() }
    fun foamFor(q: Quadrant, s: BrushingSurface?) = foamCache.getOrPut(q to s) { foamBubbles(q, s, enamel) }

    // A finished zone flashes gold.
    val zone = highlight to surface
    var shownZone by remember { mutableStateOf(zone) }
    var flashZone by remember { mutableStateOf<Quadrant?>(null) }
    var flashRect by remember { mutableStateOf<FRect?>(null) }
    var burstFoam by remember { mutableStateOf(emptyList<FoamBubble>()) }
    val flash = remember { Animatable(0f) }
    LaunchedEffect(zone) {
        val finished = shownZone
        shownZone = zone
        val quadrant = finished.first
        if (!animate || finished == zone || quadrant == null) return@LaunchedEffect
        flashZone = quadrant
        flashRect = quadrant.zoneRect(finished.second)
        // ...and its foam bursts.
        burstFoam = foamFor(quadrant, finished.second)
        flash.snapTo(1f)
        flash.animateTo(0f, tween(900))
    }
    val haloClock = rememberMotionClock(animate && highlight != null) { 1f }
    val outlines = rememberTeethOutlines()
    // The new zone's outline draws itself on.
    val outlineDraw = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(zone) {
        if (!animate || highlight == null) {
            outlineDraw.snapTo(1f)
            return@LaunchedEffect
        }
        outlineDraw.snapTo(0f)
        outlineDraw.animateTo(1f, tween(OutlineDrawMs, easing = FastOutSlowInEasing))
    }
    // A newly clean quadrant's stars pop in.
    var shownSparkles by remember { mutableStateOf(sparkled) }
    var popping by remember { mutableStateOf<Quadrant?>(null) }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(sparkled) {
        val fresh = sparkled.firstOrNull { it !in shownSparkles }
        shownSparkles = sparkled
        if (!animate || fresh == null) return@LaunchedEffect
        popping = fresh
        pop.snapTo(0f)
        pop.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessLow))
        popping = null
    }
    val reflectionClock = rememberMotionClock(animate && sparkled.isNotEmpty()) { 1f }
    // Foam grows smoothly between the once-a-second ticks and starts empty in each new zone.
    val foam = remember { Animatable(zoneProgress) }
    LaunchedEffect(zoneProgress, zone) {
        if (!animate || zoneProgress < foam.value) foam.snapTo(zoneProgress)
        else foam.animateTo(zoneProgress, tween(1_000, easing = LinearEasing))
    }
    val foamClock = rememberMotionClock(animate && highlight != null) { 1f }
    val art = ImageBitmap.imageResource(catalog.teeth("clean"))

    BoxWithConstraints(modifier.aspectRatio(TEETH_ASPECT)) {
        val w = maxWidth
        val h = maxHeight
        Image(painterResource(catalog.teeth("clean")), stringResource(R.string.cd_timer_teeth), Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        Quadrant.entries.forEach { q ->
            val a = dirt(q).coerceIn(0f, 1f)
            if (a > 0f) {
                Image(painterResource(catalog.teeth("dirt_q${q.ordinal + 1}")), null, Modifier.fillMaxSize().alpha(a), contentScale = ContentScale.Fit)
            }
        }
        if (highlight != null) {
            // Spotlight: the teeth still to brush and the gums step back so the zone being brushed stands
            // out with its dirt fully visible while it fades. Clean teeth keep most of their shine; the final
            // bite and tongue zone covers the whole mouth, so nothing dims there.
            if (surface != BrushingSurface.FINISH) {
                Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                    val bounds = IntSize(size.width.roundToInt(), size.height.roundToInt())
                    drawImage(art, dstSize = bounds, colorFilter = ColorFilter.tint(SpotlightDim, BlendMode.SrcIn))
                    sparkled.forEach { drawImage(enamel[it.ordinal], dstSize = bounds, alpha = CleanLift, blendMode = BlendMode.DstOut) }
                    drawImage(enamel[highlight.ordinal], dstSize = bounds, blendMode = BlendMode.DstOut)
                }
            }
            // A line around the zone (only its outer or inner side in Pro pranje) with a breathing glow.
            val quadrant = "q${highlight.ordinal + 1}"
            val focus = when (surface) {
                BrushingSurface.OUTER -> "outer_$quadrant"
                BrushingSurface.INNER -> "inner_$quadrant"
                BrushingSurface.FINISH -> "finish"
                null -> quadrant
            }
            ZoneOutline(
                lines = outlines[focus].orEmpty(),
                drawn = { outlineDraw.value },
                clock = { haloClock.value },
                animate = animate,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (sparkled.isNotEmpty()) {
            Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                val phase = (reflectionClock.value % 5.8f) / 2.8f
                if (phase > 0f && phase < 1f) {
                    val bounds = IntSize(size.width.roundToInt(), size.height.roundToInt())
                    sparkled.forEach { drawImage(enamel[it.ordinal], dstSize = bounds) }
                    val centre = Offset(size.width * (-0.4f + 1.8f * phase), size.height * 0.5f)
                    val spread = Offset(size.width * 0.13f, size.width * 0.034f)
                    drawRect(Brush.linearGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.58f), Color.Transparent),
                        centre - spread, centre + spread,
                    ), blendMode = BlendMode.SrcIn)
                }
            }
        }
        if (highlight != null) {
            val bubbles = foamFor(highlight, surface)
            Canvas(Modifier.fillMaxSize()) {
                val scales = bubbles.mapIndexed { i, b ->
                    val grow = ((foam.value - b.appearsAt) / FoamGrow).coerceIn(0f, 1f)
                    grow * grow * (3 - 2 * grow) * (1f + 0.07f * sin(foamClock.value * 3f + i * 1.7f))
                }
                drawFoam(bubbles, scales, 1f)
            }
        }
        if (burstFoam.isNotEmpty() && flash.value > 0f) {
            Canvas(Modifier.fillMaxSize()) {
                drawFoam(burstFoam, burstFoam.map { 1f + 0.6f * (1f - flash.value) }, flash.value)
            }
        }
        flashZone?.let { q ->
            val rect = flashRect
            if (rect != null && flash.value > 0f) {
                Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                    drawRect(BrushyColors.YellowLight.copy(alpha = 0.65f * flash.value),
                        Offset(size.width * rect.left, size.height * rect.top),
                        Size(size.width * (rect.right - rect.left), size.height * (rect.bottom - rect.top)))
                    drawImage(enamel[q.ordinal], dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()), blendMode = BlendMode.DstIn)
                }
            }
        }
        sparkled.forEach { q ->
            val grow = if (q == popping) pop.value else 1f
            q.sparkles().forEach { s ->
                val size = s.size.dp
                Image(
                    painterResource(catalog.drawableOrZero("fx_sparkle").takeIf { it != 0 } ?: R.drawable.fallback_unknown),
                    null,
                    Modifier
                        .offset(w * s.x - size / 2, h * s.y - size / 2)
                        .size(size)
                        .scale(grow),
                )
            }
        }
    }
}

/** A foam bubble on the teeth: centre and radius as fractions of the art's width, and when it appears. */
private data class FoamBubble(val x: Float, val y: Float, val r: Float, val appearsAt: Float)

/** Zone progress over which one bubble grows from nothing to full size. */
private const val FoamGrow = 0.12f

private val FoamRim = Color(0xFFA9E4F2)

/** One stroke of a zone outline: points as fractions of the teeth art, x then y. */
private class OutlineLine(val points: FloatArray, val closed: Boolean)

/** The zone outlines from `res/raw/teeth_outlines.txt` (written by tools/make_teeth.py), by zone name. */
@Composable
private fun rememberTeethOutlines(): Map<String, List<OutlineLine>> {
    val resources = LocalContext.current.resources
    return remember(resources) {
        resources.openRawResource(R.raw.teeth_outlines).bufferedReader().useLines { lines ->
            lines.filter { it.isNotBlank() }.map { line ->
                val parts = line.split(' ')
                parts[0] to OutlineLine(FloatArray(parts.size - 2) { parts[it + 2].toFloat() }, parts[1] == "closed")
            }.groupBy({ it.first }, { it.second })
        }
    }
}

/**
 * The zone's outline: a clean blue line with a white core and a soft blue glow that breathes slowly
 * on the [clock], drawn on as [drawn] goes 0→1. Two wide, soft swells of light drift along it like
 * water: slow and spread out, so there is no dot to chase and nothing hurries the brushing.
 * With [animate] off it holds still.
 */
@Composable
private fun ZoneOutline(
    lines: List<OutlineLine>,
    drawn: () -> Float,
    clock: () -> Float,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    Spacer(modifier.drawWithCache {
        val measures = lines.map { line ->
            val path = Path().apply {
                val p = line.points
                moveTo(p[0] * size.width, p[1] * size.height)
                for (i in 2 until p.size step 2) lineTo(p[i] * size.width, p[i + 1] * size.height)
                if (line.closed) close()
            }
            line to PathMeasure().apply { setPath(path, false) }
        }
        // Sizes are in dp of the 268 dp wide teeth of the design, so the line keeps its weight on any phone.
        val u = size.width / TimerDimens.TeethWidth.value
        val segment = Path()
        val round = { width: Float -> Stroke(width * u, cap = StrokeCap.Round, join = StrokeJoin.Round) }
        onDrawBehind {
            val t = drawn().coerceIn(0f, 1f)
            val time = clock()
            val inhale = if (animate) 0.5f - 0.5f * cos(time * 2f * PI.toFloat() / OutlineBreathSec) else 0.5f
            measures.forEach { (line, measure) ->
                val length = measure.length
                if (length <= 0f || t <= 0f) return@forEach
                segment.reset()
                measure.getSegment(0f, length * t, segment, true)
                OutlineGlow.forEach { (width, alpha) ->
                    drawPath(segment, OutlineGlowColor.copy(alpha = alpha * (0.6f + 0.4f * inhale)), style = round(width * (1f + 0.3f * inhale)))
                }
                drawPath(segment, OutlineBlue, style = round(4.2f))
                drawPath(segment, Color.White, style = round(1.8f))
                if (!animate || t < 1f) return@forEach
                // The swells: each a run of short pieces whose light rises and falls along the line.
                val span = length * OutlineSwellSpan
                val loop = if (line.closed) length else length + span
                repeat(OutlineSwells) { k ->
                    val centre = (time / OutlineSwellSec + k.toFloat() / OutlineSwells) % 1f * loop - (if (line.closed) 0f else span / 2)
                    for (i in 0 until OutlineSwellPieces) {
                        val from = centre - span / 2 + span * i / OutlineSwellPieces
                        val to = from + span / OutlineSwellPieces
                        val light = sin(PI.toFloat() * (i + 0.5f) / OutlineSwellPieces).let { it * it }
                        segment.reset()
                        if (line.closed) {
                            val a = ((from % length) + length) % length
                            val b = a + (to - from)
                            measure.getSegment(a, minOf(b, length), segment, true)
                            if (b > length) measure.getSegment(0f, b - length, segment, true)
                        } else if (to > 0f && from < length) {
                            measure.getSegment(from.coerceAtLeast(0f), to.coerceAtMost(length), segment, true)
                        }
                        drawPath(segment, Color.White.copy(alpha = 0.35f * light), style = round(9f))
                        drawPath(segment, Color.White.copy(alpha = 0.9f * light), style = round(4.2f))
                    }
                }
            }
        }
    })
}

/**
 * Foam for one zone: bubbles placed only on its teeth (read from the enamel masks), seeded by the zone
 * so they sit in the same places every time, appearing one by one through the zone.
 */
private fun foamBubbles(quadrant: Quadrant, surface: BrushingSurface?, enamel: List<ImageBitmap>): List<FoamBubble> {
    val rect = quadrant.zoneRect(surface)
    val masks = if (surface == BrushingSurface.FINISH) enamel else listOf(enamel[quadrant.ordinal])
    val width = masks[0].width
    val height = masks[0].height
    val left = (rect.left * width).toInt()
    val top = (rect.top * height).toInt()
    val w = ((rect.right - rect.left) * width).toInt()
    val h = ((rect.bottom - rect.top) * height).toInt()
    val pixels = masks.map { IntArray(w * h).also { buffer -> it.readPixels(buffer, left, top, w, h) } }
    val random = Random(quadrant.ordinal * 7 + (surface?.ordinal ?: 5))
    val count = when (surface) {
        null -> 24
        BrushingSurface.FINISH -> 32
        else -> 15
    }
    val bubbles = mutableListOf<FoamBubble>()
    var tries = 0
    while (bubbles.size < count && tries++ < 2_000) {
        val px = random.nextInt(w)
        val py = random.nextInt(h)
        if (pixels.none { (it[py * w + px] ushr 24) > 200 }) continue
        val x = (left + px) / width.toFloat()
        val y = (top + py) / height.toFloat() * height / width
        val r = 0.012f + random.nextFloat() * 0.014f
        if (bubbles.any { (it.x - x) * (it.x - x) + (it.y - y) * (it.y - y) < (0.45f * (it.r + r)).let { d -> d * d } }) continue
        bubbles += FoamBubble(x, y, r, 0f)
    }
    // Earliest bubbles first, so the last one is full just as the zone ends.
    return bubbles.mapIndexed { i, b -> b.copy(appearsAt = i * (1f - FoamGrow) / bubbles.size) }
}

/**
 * The bubbles at [scales] of their size: all shadows first, then all bodies, so neighbours merge into
 * one clump of foam with a pale blue underside, then a shine on each.
 */
private fun DrawScope.drawFoam(bubbles: List<FoamBubble>, scales: List<Float>, alpha: Float) {
    fun each(draw: (Offset, Float) -> Unit) = bubbles.forEachIndexed { i, b ->
        val r = b.r * size.width * scales[i]
        if (r > 0.5f) draw(Offset(b.x * size.width, b.y * size.width), r)
    }
    each { c, r -> drawCircle(FoamRim.copy(alpha = alpha), r * 1.08f, c + Offset(0f, r * 0.22f)) }
    each { c, r -> drawCircle(Color.White.copy(alpha = alpha), r, c) }
    each { c, r -> drawCircle(FoamRim.copy(alpha = 0.35f * alpha), r * 0.3f, c + Offset(r * 0.3f, r * 0.3f)) }
    each { c, r -> drawCircle(Color.White.copy(alpha = alpha), r * 0.22f, c + Offset(-r * 0.38f, -r * 0.38f)) }
}

/** Aspect ratio of the 1024×880 teeth art. */
private const val TEETH_ASPECT = 1024f / 880f

/** The highlighted part of the teeth: the quadrant, its outer or inner half in Pro pranje, or the whole bite. */
private fun Quadrant.zoneRect(surface: BrushingSurface?): FRect {
    val quadrant = rect()
    val middle = (quadrant.top + quadrant.bottom) / 2
    val topHalf = (ordinal < 2) == (surface == BrushingSurface.OUTER)
    return when (surface) {
        BrushingSurface.OUTER, BrushingSurface.INNER ->
            if (topHalf) quadrant.copy(bottom = middle) else quadrant.copy(top = middle)
        BrushingSurface.FINISH -> FRect(0.06f, 0.34f, 0.94f, 0.66f)
        null -> quadrant
    }
}

/**
 * Veil over the teeth still to brush and the gums: a deep sea blue, dark enough that the zone being
 * brushed is the one bright patch from across the bathroom. Clean teeth keep part of their light.
 */
private val SpotlightDim = Color(0x80083A5C)
private const val CleanLift = 0.6f


/** How long a new zone's outline takes to draw itself on. */
private const val OutlineDrawMs = 1_000

/** Seconds for one slow breath of the outline's glow. */
private const val OutlineBreathSec = 3.5f

/** The outline's glow: (stroke width in design dp, alpha), widest first. */
private val OutlineGlow = listOf(16f to 0.12f, 11f to 0.18f, 7.5f to 0.26f)

private val OutlineBlue = Color(0xFF29B6F6)
private val OutlineGlowColor = Color(0xFF7FDBFF)

/** The light swells drifting along the outline: how many, the share of the line each covers, and seconds per lap. */
private const val OutlineSwells = 2
private const val OutlineSwellSpan = 0.3f
private const val OutlineSwellSec = 9f
private const val OutlineSwellPieces = 12

private data class FRect(val left: Float, val top: Float, val right: Float, val bottom: Float)

private data class Sparkle(val x: Float, val y: Float, val size: Int)

/** Quadrant areas as fractions of the 1024×880 teeth art (matches the dirt overlays). */
private fun Quadrant.rect(): FRect = when (this) {
    Quadrant.UPPER_RIGHT -> FRect(0.50f, 0.04f, 0.97f, 0.50f)
    Quadrant.UPPER_LEFT -> FRect(0.03f, 0.04f, 0.50f, 0.50f)
    Quadrant.LOWER_RIGHT -> FRect(0.50f, 0.50f, 0.95f, 0.96f)
    Quadrant.LOWER_LEFT -> FRect(0.05f, 0.50f, 0.50f, 0.96f)
}

/** Star positions (fractions of the art) for the upper-right quadrant, mirrored for the others. */
private val BaseSparkles = listOf(Sparkle(0.57f, 0.17f, 40), Sparkle(0.75f, 0.09f, 24), Sparkle(0.90f, 0.21f, 22), Sparkle(0.71f, 0.31f, 18))

private fun Quadrant.sparkles(): List<Sparkle> = BaseSparkles.map { s ->
    val right = this == Quadrant.UPPER_RIGHT || this == Quadrant.LOWER_RIGHT
    val upper = this == Quadrant.UPPER_RIGHT || this == Quadrant.UPPER_LEFT
    Sparkle(if (right) s.x else 1f - s.x, if (upper) s.y else 1.02f - s.y, s.size)
}

private fun Quadrant.title(): Int = when (this) {
    Quadrant.UPPER_RIGHT -> R.string.timer_upper_right
    Quadrant.UPPER_LEFT -> R.string.timer_upper_left
    Quadrant.LOWER_RIGHT -> R.string.timer_lower_right
    Quadrant.LOWER_LEFT -> R.string.timer_lower_left
}

/** "Sigurno želiš prestati?" — [onContinue] keeps brushing, [onQuit] records an abandoned session. */
@Composable
private fun QuitDialog(onContinue: () -> Unit, onQuit: () -> Unit, ready: Boolean = false) {
    Dialog(onDismissRequest = onContinue) {
        BrushyCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(if (ready) R.string.timer_ready_exit else R.string.timer_quit_question), style = BrushyType.Title, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            BrushyButton(stringResource(if (ready) R.string.timer_ready_stay else R.string.timer_quit_continue), onContinue, Modifier.fillMaxWidth().heightIn(min = 48.dp), size = ButtonSize.Medium)
            Spacer(Modifier.height(12.dp))
            BrushyButton(stringResource(R.string.timer_quit_stop), onQuit, Modifier.fillMaxWidth().heightIn(min = 48.dp), variant = ButtonVariant.Blue, size = ButtonSize.Medium)
        }
    }
}

/** Keeps the screen on while the timer is shown (PRODUCT_SPEC §3). */
@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}
