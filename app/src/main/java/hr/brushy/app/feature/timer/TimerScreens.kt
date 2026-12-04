package hr.brushy.app.feature.timer

import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.core.haptics.HapticPattern
import hr.brushy.app.core.haptics.HapticMood
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.timer.TimerEvent
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.mascot.mascotGesture
import hr.brushy.app.core.ui.mascot.systemRemovesAnimations
import hr.brushy.app.data.repo.MascotLook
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
                    playAudio = AudioCuePlayer(context, container.clock, container.settingsRepository)::play,
                    proBrushing = { container.settingsRepository.current().proBrushing },
                    restartedStreakOn = container.streakRepair::restartedOn,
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
        val look by container.mascotRepository.look.collectAsStateWithLifecycle(initialValue = null)
        TimerReadyContent(ui.countdown, look, vm::startCountdown, requestReadyExit)
        if (confirmReadyExit) QuitDialog(onContinue = { confirmReadyExit = false }, onQuit = onAbandoned, ready = true)
        return
    }

    TimerRunningContent(ui, onQuit = vm::requestQuit, onTogglePause = vm::togglePause)
    if (ui.confirmQuit) QuitDialog(onContinue = vm::dismissQuit, onQuit = vm::confirmQuit)
}

/** The finishing reminder leads to BRAVO, which waits for the child to continue. */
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
    var showSpitCard by rememberSaveable { mutableStateOf(true) }
    if (showSpitCard) {
        val context = LocalContext.current
        val lifecycle = LocalLifecycleOwner.current.lifecycle
        var cueStarted by rememberSaveable { mutableStateOf(false) }
        val advance = { showSpitCard = false }
        KeepScreenOn()
        BackHandler(onBack = advance)
        LaunchedEffect(lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                if (!cueStarted) {
                    cueStarted = true
                    launch {
                        val player = AudioCuePlayer(context, container.clock, container.settingsRepository)
                        player.playReward(feedback)
                        player.play(listOf(AudioCue.SPIT))
                    }
                }
                delay(3_000)
                advance()
            }
        }
        SpitCard(advance)
        return
    }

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

@Composable
private fun SpitCard(onSkip: () -> Unit) {
    val skipLabel = stringResource(R.string.timer_spit_skip)
    Box(
        Modifier.fillMaxSize().background(BrushyColors.Cyan)
            .hapticClickable(interactionSource = null, indication = null, onClickLabel = skipLabel, onClick = onSkip)
            .statusBarsPadding().navigationBarsPadding().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        BrushyCard(
            Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(176.dp), contentAlignment = Alignment.Center) {
                MascotRenderer(
                    modifier = Modifier.fillMaxSize(),
                    mood = MascotMood.ENCOURAGING,
                    animateEffects = false,
                )
                Canvas(Modifier.align(Alignment.BottomEnd).size(48.dp)) {
                    drawCircle(BrushyColors.Cyan, size.width * 0.21f, Offset(size.width * 0.28f, size.height * 0.40f))
                    drawCircle(BrushyColors.Cyan, size.width * 0.14f, Offset(size.width * 0.68f, size.height * 0.25f))
                    drawCircle(BrushyColors.Cyan, size.width * 0.17f, Offset(size.width * 0.64f, size.height * 0.70f))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.timer_spit_reminder),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = BrushyType.Title,
                color = BrushyColors.TextPrimary,
                textAlign = TextAlign.Center,
            )
        }
    }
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
private fun TimerReadyContent(countdown: Int?, look: MascotLook?, onStart: () -> Unit, onQuit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(BrushyColors.Cyan).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BrushyRoundButton(onQuit, variant = ButtonVariant.Blue, diameter = 48.dp) {
                BrushyIcon(AssetKeys.CLOSE, Modifier.size(24.dp), stringResource(R.string.cd_close), tint = Color.White)
            }
            Text(
                stringResource(R.string.timer_ready_title), Modifier.weight(1f).padding(start = 8.dp),
                style = BrushyType.Headline, textAlign = TextAlign.Center,
            )
        }
        val animate = !systemRemovesAnimations()
        val gesture = MascotGesture.Jump.takeIf { countdown != null }
        MascotRenderer(
            look?.form ?: MascotForm.Level(1),
            Modifier.size(width = 198.dp, height = 156.dp).mascotGesture(gesture, countdown, animate),
            look?.loadout ?: Loadout(),
            mood = MascotMood.ENCOURAGING.takeIf { countdown != null },
            animateEffects = animate,
        )
        Text(stringResource(R.string.timer_ready_brush), style = BrushyType.Label)
        Text(stringResource(R.string.timer_ready_paste), style = BrushyType.Label, textAlign = TextAlign.Center)
        if (countdown == null) {
            BrushyButton(stringResource(R.string.timer_ready_start), onStart, Modifier.fillMaxWidth())
        } else {
            Text(
                countdown.toString(), Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = BrushyType.Display, textAlign = TextAlign.Center,
            )
        }
    }
}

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
        chipAmount = ui.pendingZubici,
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
    chipAmount: Int,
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

        // White band behind the buttons, its top edge through the ring's centre.
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().height(TimerDimens.Band).background(BrushyColors.White))
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(BrushyColors.White).navigationBarsPadding())

        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(TimerDimens.ChipTop))
            PillChip(
                Modifier.width(if (chipAmount >= 100) 166.dp else 156.dp).heightIn(min = TimerDimens.ChipHeight),
                fill = Color.White.copy(alpha = 0.5f),
                borderColor = Color.White.copy(alpha = 0.8f),
            ) {
                BrushyIcon(AssetKeys.ZUBICI, Modifier.size(40.dp))
                Text("+$chipAmount", style = BrushyType.Label.copy(fontSize = 30.sp, lineHeight = 34.sp), color = BrushyColors.RewardText)
            }
            Spacer(Modifier.height(TimerDimens.ChipToTitle))
            if (proTitle) {
                Text(
                    title, Modifier.padding(horizontal = 16.dp),
                    style = BrushyType.Display.copy(fontSize = 25.sp, lineHeight = 30.sp),
                    color = BrushyColors.OnCyan, textAlign = TextAlign.Center,
                )
            } else {
                LargeTextAsIs { Text(title, style = BrushyType.Display.copy(fontSize = 38.sp, lineHeight = 44.sp), color = BrushyColors.OnCyan, textAlign = TextAlign.Center, maxLines = 1) }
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
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .offset(y = (-5).dp)
                        .size(TimerDimens.Circle)
                        .shadow(14.dp, CircleShape, ambientColor = Color(0xFF0A8FB0), spotColor = Color(0xFF0A8FB0))
                        .background(BrushyColors.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    teeth(Modifier.width(TimerDimens.TeethWidth))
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
        )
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
                        stringResource(if (paused) R.string.cd_timer_play else R.string.cd_timer_pause), tint = Color.White,
                    )
                }
            }
        }
    }
}

/** White disc with "1:30" inside a yellow-track / blue-progress ring and a soft golden glow. */
@Composable
private fun CountdownRing(remainingSec: Int, progress: Float, modifier: Modifier = Modifier, paused: Boolean = false) {
    Box(modifier.size(TimerDimens.Ring), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(TimerDimens.Ring + 36.dp)) {
            val stroke = TimerDimens.RingStroke.toPx()
            val r = TimerDimens.Ring.toPx() / 2
            drawCircle(
                Brush.radialGradient(
                    0f to Color(0x00FFE66B), (r - stroke) / (r + 18.dp.toPx()) to Color(0x00FFE66B),
                    r / (r + 18.dp.toPx()) to Color(0xCCFFF08A), 1f to Color(0x00FFF08A),
                    center = center, radius = r + 18.dp.toPx(),
                ),
                radius = r + 18.dp.toPx(),
            )
            drawCircle(Color.White, r - stroke / 2)
            val arc = Size(r * 2 - stroke, r * 2 - stroke)
            val topLeft = Offset(center.x - r + stroke / 2, center.y - r + stroke / 2)
            drawArc(RingTrack, 0f, 360f, false, topLeft, arc, style = Stroke(stroke))
            drawArc(BrushyColors.BrushyBlue, -90f, 360f * progress.coerceIn(0f, 1f), false, topLeft, arc, style = Stroke(stroke, cap = StrokeCap.Butt))
        }
        Text(
            "%d:%02d".format(BrushyLocale, remainingSec / 60, remainingSec % 60),
            style = BrushyType.Numeric.copy(fontSize = 48.sp, lineHeight = 52.sp),
            color = BrushyColors.TextPrimary,
        )
        if (paused) Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.3f), CircleShape))
    }
}

/**
 * The teeth: `teeth_clean` with one `teeth_dirt_q<n>` overlay per quadrant at alpha [dirt],
 * `fx_sparkle` stars on [sparkling] quadrants and a soft frame on the [highlight]ed one.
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
) {
    val catalog = rememberAssetCatalog()
    val twinkle = if (animate) {
        rememberInfiniteTransition(label = "twinkle")
            .animateFloat(0.75f, 1f, infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Reverse), label = "s").value
    } else 1f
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
            val pulse = if (animate) {
                rememberInfiniteTransition(label = "quadrant")
                    .animateFloat(0.7f, 1f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "alpha").value
            } else 1f
            val quadrant = highlight.rect()
            val middle = (quadrant.top + quadrant.bottom) / 2
            val topHalf = (highlight.ordinal < 2) == (surface == BrushingSurface.OUTER)
            val rect = when (surface) {
                BrushingSurface.OUTER, BrushingSurface.INNER ->
                    if (topHalf) quadrant.copy(bottom = middle) else quadrant.copy(top = middle)
                BrushingSurface.FINISH -> FRect(0.06f, 0.34f, 0.94f, 0.66f)
                null -> quadrant
            }
            Box(
                Modifier.offset(w * rect.left, h * rect.top)
                    .size(w * (rect.right - rect.left), h * (rect.bottom - rect.top))
                    .border(3.dp, BrushyColors.BrushyBlue.copy(alpha = pulse), RoundedCornerShape(8.dp)),
            )
        }
        Quadrant.entries.filter(sparkling).forEach { q ->
            q.sparkles().forEachIndexed { i, s ->
                val size = s.size.dp
                Image(
                    painterResource(catalog.drawableOrZero("fx_sparkle").takeIf { it != 0 } ?: R.drawable.fallback_unknown),
                    null,
                    Modifier
                        .offset(w * s.x - size / 2, h * s.y - size / 2)
                        .size(size)
                        .scale(if (i % 2 == 0) twinkle else 1.75f - twinkle),
                )
            }
        }
    }
}

/** Aspect ratio of the 1024×880 teeth art. */
private const val TEETH_ASPECT = 1024f / 880f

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
