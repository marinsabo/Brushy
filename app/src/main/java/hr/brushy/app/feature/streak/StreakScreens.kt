package hr.brushy.app.feature.streak

import hr.brushy.app.core.ui.components.BrushyButton
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.core.haptics.hapticTap
import hr.brushy.app.core.haptics.HapticPattern
import hr.brushy.app.core.haptics.HapticMood
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.time.today
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BrushyPill
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.Confetti
import hr.brushy.app.core.ui.components.WeekDayCircles
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.core.ui.theme.LargeTextAsIs
import hr.brushy.app.core.ui.theme.rememberCountUp
import hr.brushy.app.core.ui.theme.rememberPopIn
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.MascotContext
import hr.brushy.app.domain.mascot.MascotMood
import hr.brushy.app.domain.mascot.MascotMoodResolver
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.RepairOption
import java.time.DayOfWeek
import kotlinx.coroutines.delay

/** Acknowledge the streak break or repair a single missed day, then [onDone]. */
@Composable
fun StreakBrokenScreen(onDone: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: StreakBrokenViewModel = viewModel(factory = container.vmFactory { StreakBrokenViewModel(streakRepair, brushingRepository.streak) })
    val ui by vm.ui.collectAsStateWithLifecycle()
    LaunchedEffect(vm) { vm.done.collect { onDone() } }
    val haptics = LocalHaptics.current
    val success = ui.repairSuccess
    LaunchedEffect(success) { if (success != null) haptics.play(HapticPattern.STREAK) }
    StreakBrokenContent(
        previousLength = ui.streakBreak?.before?.length,
        week = success?.week ?: ui.week,
        option = ui.option,
        missedDay = ui.streakBreak?.firstMissedDay?.dayOfWeek,
        onRepair = vm::repair, onStartOver = vm::startOver,
        enabled = !ui.busy && success == null,
        repairedLength = success?.current,
        today = container.clock.today().dayOfWeek.takeUnless { success?.includesToday == false },
    )
}

/**
 * The one BRAVO after every completed brushing (PRODUCT_SPEC §3): [today]'s slots with the one just
 * filled, the streak, the Zubići and a [message] naming what comes next, then one [button].
 */
@Composable
fun BravoContent(
    streak: Int,
    coinsEarned: Int,
    message: String,
    button: String,
    onContinue: () -> Unit,
    today: @Composable () -> Unit,
    newStreak: Boolean = false,
    note: String? = null,
    animate: Boolean = true,
    feedback: RewardFeedback = RewardFeedback(RewardEvent.FINISHED_BRUSHING),
    onSkip: (() -> Unit)? = null,
    closingNote: String? = null,
) {
    Column(
        Modifier.fillMaxSize()
            .then(if (onSkip == null) Modifier else Modifier.hapticTap(onSkip))
            .background(BrushyColors.Cyan).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 15.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(20.dp))
        LargeTextAsIs {
            Text(
                stringResource(R.string.timer_bravo), Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = BrushyType.Display.copy(fontSize = 44.sp, lineHeight = 52.sp), color = BrushyColors.OnCyan, maxLines = 1,
            )
        }
        // A worn celebration only changes the burst's pieces (PRODUCT_SPEC §10).
        val celebration = LocalMascotLook.current?.loadout?.slot(CosmeticCategory.CELEBRATION)?.item?.id
        // One loud thing at a time: Brushy's effect waits until the burst is over.
        var burstDone by remember { mutableStateOf(!animate) }
        LaunchedEffect(Unit) {
            delay(feedback.durationMillis.toLong())
            burstDone = true
        }
        Box(Modifier.fillMaxWidth().height(170.dp), contentAlignment = Alignment.Center) {
            Confetti(
                Modifier.fillMaxWidth(0.87f).fillMaxHeight(), count = feedback.particles, animate = animate,
                burstMillis = feedback.durationMillis, piece = BravoCelebrations.piece(celebration),
            )
            val pop = rememberPopIn(animate)
            MascotRenderer(
                mood = MascotMoodResolver.resolve(MascotContext.REWARD),
                modifier = Modifier.fillMaxHeight().graphicsLayer {
                    val scale = if (feedback.bedtime) 0.9f + 0.1f * pop else 0.65f + 0.35f * pop
                    scaleX = scale
                    scaleY = scale
                    translationY = -size.height * (if (feedback.bedtime) 0.05f else 0.22f) * (pop - 1f)
                },
                animateEffects = animate && !feedback.bedtime && burstDone,
            )
        }
        today()
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            val streakLabel = pluralStringResource(R.plurals.streak_extended_days, streak)
            val earnedLabel = stringResource(R.string.streak_extended_coins)
            val streakDescription = pluralStringResource(if (newStreak) R.plurals.timer_new_streak else R.plurals.cd_streak_length, streak, streak)
            val earnedDescription = stringResource(R.string.cd_streak_earned, coinsEarned)
            LabeledValueCard(streakLabel, Modifier.weight(1f).fillMaxHeight().clearAndSetSemantics { contentDescription = streakDescription }) {
                BrushyIcon(AssetKeys.STREAK, Modifier.size(48.dp))
                Text(streak.toString(), style = BrushyType.Numeric.copy(fontSize = 39.sp, lineHeight = 44.sp))
            }
            LabeledValueCard(earnedLabel, Modifier.weight(1f).fillMaxHeight().clearAndSetSemantics { contentDescription = earnedDescription }) {
                BrushyIcon(AssetKeys.ZUBICI, Modifier.size(42.dp))
                val earned = rememberCountUp(
                    coinsEarned, animate,
                    mood = if (feedback.bedtime) HapticMood.EVENING else HapticMood.NORMAL,
                    durationMillis = if (feedback.bedtime) 450 else 800,
                    delayMillis = if (feedback.bedtime) 100 else 250,
                )
                Text("+$earned", style = BrushyType.Numeric.copy(fontSize = 39.sp, lineHeight = 44.sp), color = BrushyColors.RewardText)
            }
        }
        val notes = listOfNotNull(
            if (newStreak) pluralStringResource(R.plurals.timer_new_streak, streak, streak) else null,
            if (coinsEarned == 0) stringResource(R.string.timer_already_earned) else null,
            note,
        )
        notes.forEach {
            Spacer(Modifier.height(8.dp))
            Text(it, style = BrushyType.Body, color = BrushyColors.OnCyan, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(16.dp))
        Text(message, style = BrushyType.Title, color = BrushyColors.OnCyan, textAlign = TextAlign.Center)
        if (closingNote != null) {
            Spacer(Modifier.height(8.dp))
            Text(closingNote, style = BrushyType.Body, color = BrushyColors.OnCyan, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(18.dp))
        CelebrationButton(button, onContinue)
        Spacer(Modifier.height(24.dp))
    }
}

/** Stateless streak break and repair confirmation. */
@Composable
fun StreakBrokenContent(
    previousLength: Int?,
    week: List<DayMark>?,
    option: RepairOption,
    missedDay: DayOfWeek?,
    onRepair: () -> Unit,
    onStartOver: () -> Unit,
    enabled: Boolean = true,
    animate: Boolean = true,
    repairedLength: Int? = null,
    today: DayOfWeek? = null,
) {
    CelebrationLayout(
        title = stringResource(if (repairedLength != null) R.string.streak_repaired else R.string.streak_broken_title),
        mascot = { MoodMascot(MascotMoodResolver.resolve(if (repairedLength != null) MascotContext.REWARD else MascotContext.HOME), it) },
        confetti = false,
        animate = animate,
        titleModifier = if (repairedLength != null) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier,
    ) {
        if (repairedLength != null) {
            DaysCard(repairedLength, active = true)
        } else if (previousLength != null) {
            BrushyCard(Modifier.fillMaxWidth(), elevation = 3.dp, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    pluralStringResource(R.plurals.streak_previous_length, previousLength, previousLength),
                    style = BrushyType.Title,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (week != null) {
            Spacer(Modifier.height(16.dp))
            StreakWeekPill(week, today = today)
        }
        Spacer(Modifier.height(20.dp))
        if (repairedLength == null) {
            BrushyPill(onStartOver, Modifier.fillMaxWidth(), size = ButtonSize.Medium, enabled = enabled) {
                Text(
                    stringResource(R.string.streak_start_over),
                    style = BrushyType.Label,
                    color = BrushyColors.OnYellow,
                    textAlign = TextAlign.Center,
                )
            }
            if (option != RepairOption.Hidden && missedDay != null) {
                Spacer(Modifier.height(12.dp))
                val dayName = stringArrayResource(R.array.streak_repair_weekdays)[missedDay.value - 1]
                val cost = (option as? RepairOption.Available)?.cost ?: RewardRules.STREAK_REPAIR_COST
                // About a day's Zubići: a second tap confirms.
                var confirming by rememberSaveable { mutableStateOf(false) }
                if (confirming && option is RepairOption.Available) {
                    RepairConfirm(cost, onYes = { confirming = false; onRepair() }, onNo = { confirming = false }, textColor = BrushyColors.OnCyan)
                } else {
                    RepairButton(dayName, cost, { confirming = true }, enabled = enabled && option is RepairOption.Available)
                }
                if (option is RepairOption.NeedMore) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            stringResource(R.string.streak_need_more, option.missing),
                            Modifier.weight(1f, fill = false),
                            style = BrushyType.Body,
                            color = BrushyColors.OnCyan,
                        )
                        BrushyIcon(AssetKeys.TOOTH, Modifier.size(18.dp), tint = BrushyColors.OnCyan)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

/**
 * Shared layout of the cyan celebration screens (Streak extended/broken, Level-up): large
 * display title, mascot in the free space (with confetti), then the screen's [bottom] content.
 */
@Composable
fun CelebrationLayout(
    title: String,
    mascot: @Composable (Modifier) -> Unit,
    confetti: Boolean,
    animate: Boolean,
    titleModifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null,
    feedback: RewardFeedback? = null,
    bottom: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxSize().then(if (onTap == null) Modifier else Modifier.hapticTap(onTap))
            .background(BrushyColors.Cyan).statusBarsPadding().navigationBarsPadding().padding(horizontal = 15.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(26.dp))
        // Long titles ("ZLATNI BRUSHY!") step down so they stay on one line at 390 dp.
        val size = if (title.length > 13) 36 else 44
        LargeTextAsIs { Text(title, titleModifier, style = BrushyType.Display.copy(fontSize = size.sp, lineHeight = 52.sp), color = BrushyColors.OnCyan, textAlign = TextAlign.Center, maxLines = 1) }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (confetti) Confetti(Modifier.fillMaxWidth(0.87f).fillMaxHeight(0.62f), count = feedback?.particles ?: 22, animate = animate, burstMillis = feedback?.durationMillis)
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
    LargeTextAsIs {
        ValueCard(modifier.fillMaxWidth().height(94.dp)) {
            BrushyIcon(AssetKeys.STREAK, Modifier.size(70.dp).alpha(if (active) 1f else 0.5f))
            Text(days.toString(), style = BrushyType.Numeric.copy(fontSize = 66.sp, lineHeight = 70.sp), color = color)
            Spacer(Modifier.width(22.dp))
            Text(pluralStringResource(R.plurals.streak_days, days), style = BrushyType.Numeric.copy(fontSize = 48.sp, lineHeight = 52.sp), color = color)
        }
    }
}

/** Pose art for a mood (`mascot_celebrating`, `mascot_sad`, … via AssetCatalog). */
@Composable
private fun MoodMascot(mood: MascotMood, modifier: Modifier) {
    MascotRenderer(modifier = modifier, mood = mood)
}

@Composable
private fun LabeledValueCard(label: String, modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    BrushyCard(modifier, elevation = 3.dp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            LargeTextAsIs {
                Row(Modifier.height(48.dp), verticalAlignment = Alignment.CenterVertically, content = content)
            }
            Text(label, style = BrushyType.Caption, color = BrushyColors.TextPrimary, textAlign = TextAlign.Center)
        }
    }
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
fun StreakWeekPill(week: List<DayMark>, modifier: Modifier = Modifier, circle: Dp = 40.dp, today: DayOfWeek? = null) {
    val shape = RoundedCornerShape(50)
    Box(modifier.fillMaxWidth().background(PillEdge, shape).padding(bottom = 5.dp)) {
        Row(
            Modifier.fillMaxWidth().background(PillFace, shape).border(1.5.dp, PillHighlight, shape).padding(horizontal = 11.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) { WeekDayCircles(week, circle, today) }
    }
}

/** Big yellow CTA with the 32 sp label of the streak exports. */
@Composable
fun CelebrationButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    BrushyPill(onClick, modifier.fillMaxWidth().heightIn(min = 64.dp), ButtonVariant.Yellow, ButtonSize.Large, enabled) {
        Text(text, style = BrushyType.Label.copy(fontSize = 31.sp, lineHeight = 36.sp), color = BrushyColors.OnYellow, textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepairButton(day: String, cost: Int, onClick: () -> Unit, enabled: Boolean) {
    val description = pluralStringResource(R.plurals.cd_streak_repair, cost, day, cost)
    BrushyPill(onClick, Modifier.fillMaxWidth(), ButtonVariant.White, ButtonSize.Medium, enabled) {
        FlowRow(
            Modifier.clearAndSetSemantics { contentDescription = description },
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            val style = BrushyType.Label.copy(fontSize = 17.sp, lineHeight = 20.sp)
            Text(stringResource(R.string.streak_repair, day), style = style, textAlign = TextAlign.Center)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.streak_repair_cost, cost), style = style)
                BrushyIcon(AssetKeys.TOOTH, Modifier.size(18.dp), tint = BrushyColors.TextPrimary)
                Text(")", style = style)
            }
        }
    }
}

/** "Potrošit ćeš 200 Zubića. Sigurno?" with DA, POPRAVI / NE, shown in place of a repair button. */
@Composable
fun RepairConfirm(cost: Int, onYes: () -> Unit, onNo: () -> Unit, textColor: Color = BrushyColors.TextPrimary) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            pluralStringResource(R.plurals.repair_confirm_question, cost, cost),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = BrushyType.Label, color = textColor, textAlign = TextAlign.Center,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BrushyButton(stringResource(R.string.repair_confirm_no), onNo, Modifier.weight(1f).heightIn(min = 48.dp), ButtonVariant.White, ButtonSize.Medium)
            BrushyButton(stringResource(R.string.repair_confirm_yes), onYes, Modifier.weight(1f).heightIn(min = 48.dp), ButtonVariant.Yellow, ButtonSize.Medium)
        }
    }
}
