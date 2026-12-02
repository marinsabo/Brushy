package hr.brushy.app.feature.streak

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import hr.brushy.app.core.ui.theme.tick
import hr.brushy.app.core.ui.theme.rememberCountUp
import hr.brushy.app.core.ui.theme.rememberPopIn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.brushy.app.AppContainer
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BrushyPill
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.Confetti
import hr.brushy.app.core.ui.components.DayCircle
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.core.ui.theme.LargeTextAsIs
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.mascot.LevelRules
import hr.brushy.app.domain.mascot.MascotContext
import hr.brushy.app.domain.mascot.MascotMood
import hr.brushy.app.domain.mascot.MascotMoodResolver
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.RepairOption
import java.time.LocalDate

/**
 * "BLISTAVO!" (DESIGN_SPEC §3.8) after the first completed session of the day. [onGoldenUnlocked]
 * instead of [onContinue] when today made the streak reach the golden-Brushy length (PRODUCT_SPEC §9).
 */
@Composable
fun StreakExtendedScreen(coinsEarned: Int, onContinue: () -> Unit, onGoldenUnlocked: () -> Unit = onContinue) {
    val container = LocalAppContainer.current
    val vm: StreakExtendedViewModel = viewModel(factory = container.vmFactory { StreakExtendedViewModel(brushingRepository.streak) })
    val info by vm.streak.collectAsStateWithLifecycle()
    val streak = info?.current ?: 0
    val next = { if (streak == LevelRules.GOLDEN_STREAK) onGoldenUnlocked() else onContinue() }
    BackHandler { next() }
    StreakExtendedContent(streak, info?.week.orEmpty(), coinsEarned, onContinue = next)
}

/** "NIZ JE PUKAO!" (DESIGN_SPEC §3.9): paid repair or start over, then [onDone]. */
@Composable
fun StreakBrokenScreen(onDone: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: StreakBrokenViewModel = viewModel(factory = container.vmFactory { StreakBrokenViewModel(streakRepair, brushingRepository.streak) })
    val ui by vm.ui.collectAsStateWithLifecycle()
    LaunchedEffect(vm) { vm.done.collect { onDone() } }
    StreakBrokenContent(ui.streak, ui.week, ui.option, onRepair = vm::repair, onStartOver = vm::startOver, enabled = !ui.busy)
}

/**
 * Start/resume hook: the nav host calls this whenever the dashboard resumes and shows
 * StreakBroken when it returns true. A break is offered once per foreground visit, so leaving the
 * screen with system back doesn't trap the child; it comes back after the app was in the background.
 */
object StreakBreakCheck {
    private var shownFor: LocalDate? = null
    private var observing = false

    suspend fun shouldShow(container: AppContainer): Boolean {
        val brk = container.streakRepair.pendingBreak() ?: return false
        if (brk.firstMissedDay == shownFor) return false
        shownFor = brk.firstMissedDay
        observeBackground()
        return true
    }

    private fun observeBackground() {
        if (observing) return
        observing = true
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) { shownFor = null }
        })
    }
}

/** Stateless "BLISTAVO!" (screenshot tests drive it directly). */
@Composable
fun StreakExtendedContent(streak: Int, week: List<DayMark>, coinsEarned: Int, onContinue: () -> Unit, animate: Boolean = true) {
    CelebrationLayout(
        title = stringResource(R.string.streak_extended_title),
        mascot = { MoodMascot(MascotMoodResolver.resolve(MascotContext.REWARD), it) },
        confetti = true,
        animate = animate,
    ) {
        Row(Modifier.fillMaxWidth().height(121.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ValueCard(Modifier.weight(150f)) {
                BrushyIcon(AssetKeys.STREAK, Modifier.size(76.dp))
                Text(streak.toString(), style = BrushyType.Numeric.copy(fontSize = 62.sp, lineHeight = 66.sp), color = BrushyColors.TextPrimary)
            }
            ValueCard(Modifier.weight(194f)) {
                BrushyIcon(AssetKeys.ZUBICI, Modifier.size(68.dp))
                Text("+${rememberCountUp(coinsEarned, animate)}", style = BrushyType.Numeric.copy(fontSize = 39.sp, lineHeight = 44.sp), color = BrushyColors.Yellow, maxLines = 1)
            }
        }
        Spacer(Modifier.height(26.dp))
        StreakWeekPill(week)
        Spacer(Modifier.height(62.dp))
        CelebrationButton(stringResource(R.string.streak_continue), onContinue)
        Spacer(Modifier.height(42.dp))
    }
}

/** Stateless "NIZ JE PUKAO!". */
@Composable
fun StreakBrokenContent(
    streak: Int,
    week: List<DayMark>,
    option: RepairOption,
    onRepair: () -> Unit,
    onStartOver: () -> Unit,
    enabled: Boolean = true,
    animate: Boolean = true,
) {
    CelebrationLayout(
        title = stringResource(R.string.streak_broken_title),
        mascot = { MoodMascot(MascotMoodResolver.resolve(MascotContext.HOME, streakBroken = true), it) },
        confetti = false,
        animate = animate,
    ) {
        DaysCard(streak, active = false)
        Spacer(Modifier.height(38.dp))
        StreakWeekPill(week)
        Spacer(Modifier.height(40.dp))
        when (option) {
            is RepairOption.Available -> RepairButton(option.cost, onRepair, enabled)
            is RepairOption.NeedMore -> {
                RepairButton(RewardRules.STREAK_REPAIR_COST, onRepair, enabled = false)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.streak_need_more, option.missing), style = BrushyType.Body.copy(fontSize = 17.sp), color = BrushyColors.White)
                    BrushyIcon(AssetKeys.TOOTH, Modifier.size(18.dp), tint = BrushyColors.White)
                }
            }
            RepairOption.Hidden -> Unit
        }
        Spacer(Modifier.height(if (option is RepairOption.NeedMore) 10.dp else 26.dp))
        Text(
            stringResource(R.string.streak_start_over),
            Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onStartOver).padding(horizontal = 16.dp, vertical = 12.dp),
            style = BrushyType.Label.copy(fontSize = 20.sp, lineHeight = 24.sp),
            color = BrushyColors.White,
        )
        Spacer(Modifier.height(6.dp))
    }
}

/**
 * Shared layout of the cyan celebration screens (Streak extended/broken, Level-up): white
 * Display title, mascot in the free space (with confetti), then the screen's [bottom] content.
 */
@Composable
fun CelebrationLayout(
    title: String,
    mascot: @Composable (Modifier) -> Unit,
    confetti: Boolean,
    animate: Boolean,
    bottom: @Composable ColumnScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(Unit) { if (animate) haptics.tick() }
    Column(
        Modifier.fillMaxSize().background(BrushyColors.Cyan).statusBarsPadding().navigationBarsPadding().padding(horizontal = 15.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(26.dp))
        // Long titles ("ZLATNI BRUSHY!") step down so they stay on one line at 390 dp.
        val size = if (title.length > 13) 36 else 44
        LargeTextAsIs { Text(title, style = BrushyType.Display.copy(fontSize = size.sp, lineHeight = 52.sp), color = BrushyColors.White, textAlign = TextAlign.Center, maxLines = 1) }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (confetti) Confetti(Modifier.fillMaxWidth(0.87f).fillMaxHeight(0.62f), count = 22, animate = animate)
            val pop = rememberPopIn(animate)
            mascot(Modifier.fillMaxHeight(0.88f).fillMaxWidth(if (confetti) 0.9f else 0.68f).graphicsLayer { scaleX = 0.5f + 0.5f * pop; scaleY = 0.5f + 0.5f * pop; alpha = pop.coerceIn(0f, 1f) })
        }
        bottom()
    }
}

/** White card with ⚡ + "N DANA" (StreakBroken; level-up golden variant). Grey when not [active]. */
@Composable
fun DaysCard(days: Int, active: Boolean, modifier: Modifier = Modifier) {
    val color = if (active) BrushyColors.TextPrimary else BrushyColors.Disabled
    ValueCard(modifier.fillMaxWidth().height(94.dp)) {
        BrushyIcon(AssetKeys.STREAK, Modifier.size(70.dp).alpha(if (active) 1f else 0.5f))
        Text(days.toString(), style = BrushyType.Numeric.copy(fontSize = 66.sp, lineHeight = 70.sp), color = color)
        Spacer(Modifier.width(22.dp))
        Text(stringResource(R.string.streak_days), style = BrushyType.Numeric.copy(fontSize = 48.sp, lineHeight = 52.sp), color = color)
    }
}

/** Pose art for a mood (`mascot_celebrating`, `mascot_sad`, … via AssetCatalog). */
@Composable
private fun MoodMascot(mood: MascotMood, modifier: Modifier) {
    Image(painterResource(rememberAssetCatalog().mascot(mood)), null, modifier, contentScale = ContentScale.Fit)
}

@Composable
private fun ValueCard(modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    BrushyCard(modifier, elevation = 3.dp, contentPadding = PaddingValues(horizontal = 8.dp)) {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, content = content)
    }
}

private val PillFace = Color(0xFF66E5F8)
private val PillEdge = Color(0xFF3FC3DB)
private val PillHighlight = Color(0xFFB9FFFF)

/** This week's days in the raised light-cyan pill of the streak screens. */
@Composable
fun StreakWeekPill(week: List<DayMark>, modifier: Modifier = Modifier, circle: Dp = 40.dp) {
    val shape = RoundedCornerShape(50)
    Box(modifier.fillMaxWidth().background(PillEdge, shape).padding(bottom = 5.dp)) {
        Row(
            Modifier.fillMaxWidth().background(PillFace, shape).border(1.5.dp, PillHighlight, shape).padding(horizontal = 11.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) { week.forEach { DayCircle(it, circle) } }
    }
}

/** Big yellow CTA with the 32 sp label of the streak exports. */
@Composable
fun CelebrationButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    BrushyPill(onClick, modifier.fillMaxWidth().height(64.dp), ButtonVariant.Yellow, ButtonSize.Large, enabled) {
        Text(text, style = BrushyType.Label.copy(fontSize = 31.sp, lineHeight = 36.sp), color = BrushyColors.White, maxLines = 1)
    }
}

@Composable
private fun RepairButton(cost: Int, onClick: () -> Unit, enabled: Boolean) {
    BrushyPill(onClick, Modifier.fillMaxWidth().height(56.dp), ButtonVariant.Yellow, ButtonSize.Large, enabled) {
        Text(stringResource(R.string.streak_repair, cost), style = BrushyType.Label.copy(fontSize = 23.sp, lineHeight = 27.sp), color = BrushyColors.White, maxLines = 1)
        BrushyIcon(AssetKeys.TOOTH, Modifier.size(20.dp), tint = BrushyColors.White)
        Text(")", style = BrushyType.Label.copy(fontSize = 23.sp, lineHeight = 27.sp), color = BrushyColors.White)
    }
}
