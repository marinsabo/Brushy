package hr.brushy.app.feature.dashboard

import hr.brushy.app.feature.streak.RepairConfirm
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import hr.brushy.app.core.haptics.hapticClickable
import hr.brushy.app.core.audio.UiSound
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import hr.brushy.app.core.ui.theme.BrushyMotion
import hr.brushy.app.core.ui.theme.rememberCoinArrival
import hr.brushy.app.feature.mojbrushy.SavingsLine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.time.today
import hr.brushy.app.core.time.Slot
import hr.brushy.app.core.time.DayRules
import androidx.compose.ui.graphics.Brush
import java.time.LocalTime
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BubbleTail
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.CheckMark
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.components.ProgressRing
import hr.brushy.app.core.ui.components.RewardAmount
import hr.brushy.app.core.ui.components.SpeechBubble
import hr.brushy.app.core.ui.components.bottomBarContentPadding
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.mascot.MascotCrop
import hr.brushy.app.core.ui.mascot.MascotGesture
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.mascot.mascotGesture
import hr.brushy.app.core.ui.mascot.systemRemovesAnimations
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.tasks.TaskStatus
import hr.brushy.app.domain.tasks.WeeklyTaskState
import hr.brushy.app.domain.tasks.WeeklyTaskType
import hr.brushy.app.feature.dentist.DentistStoryCard
import hr.brushy.app.feature.tutorial.TutorialAnchor
import hr.brushy.app.feature.tutorial.TutorialAnchors
import hr.brushy.app.feature.tutorial.tutorialAnchor
import java.time.DayOfWeek

@Composable
fun dashboardViewModel(): DashboardViewModel {
    val container = LocalAppContainer.current
    return viewModel(factory = container.vmFactory {
        DashboardViewModel(
            brushingRepository.streak,
            economyRepository.balance,
            mascotRepository.look,
            weeklyTaskRepository.state,
            weeklyTaskActivity,
            clock,
            brushingRepository::observeSlots,
            streakRepair,
        )
    })
}

@Composable
fun DashboardScreen(
    onOpenShop: () -> Unit,
    onOpenStreak: () -> Unit,
    onOpenParent: () -> Unit,
    onBrush: () -> Unit,
    anchors: TutorialAnchors? = null,
    onOpenDentistStory: () -> Unit = {},
    onOpenBrushy: (() -> Unit)? = null,
) {
    val vm = dashboardViewModel()
    // Re-collect "today"-dependent state on every resume (midnight / new week while backgrounded).
    LifecycleResumeEffect(vm) {
        vm.onResume()
        onPauseOrDispose { vm.onPause() }
    }
    val state by vm.state.collectAsState()
    val container = LocalAppContainer.current
    val scope = rememberCoroutineScope()
    val settings by container.settingsRepository.settings.collectAsState(initial = null)
    // One gentle bounce after the tutorial shows that the avatar opens Moj Brushy.
    val avatarHint = onOpenBrushy != null && settings?.let { it.tutorialDone && !it.avatarHintShown } == true
    // Morning or evening on Dom: a greeting by name, a warm or dusky glow, and a sleepy Brushy late at night.
    val name = container.profileRepository.profile.collectAsState(initial = null).value?.name
    val time = remember(state) { container.clock.now().atZone(container.clock.zone()).toLocalTime() }
    val dayPart = DayPart.of(time)
    // Zubići earned on BRAVO land here: the chip shows the old balance, then counts up.
    val (shownBalance, balanceScale) = rememberCoinArrival(state.balance, container.arrivingCoins)
    DashboardContent(
        state.copy(balance = shownBalance), onOpenShop, { task -> container.uiSounds.play(UiSound.TASK_CLAIM); vm.claim(task) }, anchors,
        // Poking Brushy is play, not navigation, so it is heard (the one tap with a sound, PRODUCT_SPEC §3).
        onOpenBrushy = onOpenBrushy?.let { open ->
            { container.uiSounds.play(UiSound.BRUSHY_BOOP); scope.launch { container.settingsRepository.setAvatarHintShown() }; open() }
        },
        avatarHint = avatarHint,
        balanceScale = balanceScale,
        greeting = name?.let { greeting(dayPart, state.slots, it) },
        dayPart = dayPart,
        maintenance = settings?.maintenanceMode == true,
        onAvatarHintShown = { scope.launch { container.settingsRepository.setAvatarHintShown() } },
        savings = { SavingsLine(onOpenBrushy, Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)) },
        onOpenStreak = onOpenStreak, onOpenParent = onOpenParent, onBrush = onBrush, onRepair = vm::repairBreak,
        dentistCard = { DentistStoryCard(container.clock.today(), onOpenDentistStory) },
    )
}

@Composable
fun DashboardContent(
    state: DashboardUiState,
    onOpenShop: () -> Unit,
    onClaim: (WeeklyTaskType) -> Unit,
    anchors: TutorialAnchors? = null,
    initiallyExpanded: WeeklyTaskType? = null,
    onOpenStreak: (() -> Unit)? = null,
    onOpenParent: (() -> Unit)? = null,
    onBrush: () -> Unit = {},
    onRepair: () -> Unit = {},
    dentistCard: @Composable () -> Unit = {},
    onOpenBrushy: (() -> Unit)? = null,
    avatarHint: Boolean = false,
    balanceScale: Float = 1f,
    greeting: String? = null,
    dayPart: DayPart = DayPart.DAY,
    onAvatarHintShown: () -> Unit = {},
    maintenance: Boolean = false,
    savings: @Composable () -> Unit = {},
) {
    val animateAvatar = !systemRemovesAnimations()
    var showAvatarJump by remember { mutableStateOf(false) }
    LaunchedEffect(avatarHint, animateAvatar) {
        showAvatarJump = false
        if (!avatarHint) return@LaunchedEffect
        if (animateAvatar) {
            delay(600)
            showAvatarJump = true
            delay(700)
        }
        onAvatarHintShown()
    }
    val avatarMotion = Modifier.mascotGesture(MascotGesture.Jump.takeIf { showAvatarJump }, Unit, animateAvatar)
    val openBrushyLabel = stringResource(R.string.cd_open_brushy)
    Column(
        Modifier.fillMaxSize().background(BrushyColors.Cyan).statusBarsPadding()
            .background(Brush.verticalGradient(0f to dayPart.glow, 0.45f to BrushyColors.DashboardBg))
            .padding(bottom = bottomBarContentPadding).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DashboardHeader(
            streak = state.streak,
            balance = state.balance,
            onBalanceClick = onOpenShop,
            onStreakClick = onOpenStreak,
            streakChipModifier = Modifier.height(52.dp).widthIn(min = 108.dp),
            balanceChipModifier = Modifier.height(52.dp).widthIn(min = 108.dp).tutorialAnchor(anchors, TutorialAnchor.ZUBICI_CHIP)
                .graphicsLayer { scaleX = balanceScale; scaleY = balanceScale },
            avatarModifier = Modifier.tutorialAnchor(anchors, TutorialAnchor.AVATAR)
                .then(
                    if (onOpenBrushy == null) Modifier
                    else Modifier.hapticClickable(onClickLabel = openBrushyLabel, role = Role.Button, onClick = onOpenBrushy),
                )
                .then(avatarMotion),
            bandHeight = 82.dp,
            avatarSize = 148.dp,
            avatarFrame = LocalMascotLook.current?.loadout?.slot(CosmeticCategory.FRAME)?.item?.id,
        ) {
            val cd = stringResource(R.string.cd_avatar)
            MascotRenderer(
                state.avatar, Modifier.fillMaxSize(), crop = MascotCrop.Avatar, animateEffects = animateAvatar, contentDescription = cd,
                sleepy = dayPart == DayPart.NIGHT,
            )
        }
        if (greeting != null) {
            Text(
                greeting, Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 4.dp),
                style = BrushyType.Label, textAlign = TextAlign.Center,
            )
        }
        savings()
        Spacer(Modifier.height(16.dp))
        if (maintenance) {
            MaintenanceCard(state.slots?.week?.count { Slot.EVENING in it } ?: 0, Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(16.dp))
        }
        if (state.streakBreak != null) {
            StreakBreakCard(state, onRepair, Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(16.dp))
        }
        TodayCard(state.slots, onBrush, Modifier.padding(horizontal = 16.dp).tutorialAnchor(anchors, TutorialAnchor.TODAY_CARD))
        Spacer(Modifier.height(16.dp))
        dentistCard()
        WeekCard(state, Modifier.padding(horizontal = 16.dp).tutorialAnchor(anchors, TutorialAnchor.WEEK_CARD))
        Spacer(Modifier.height(16.dp))
        TasksCard(state, onClaim, initiallyExpanded, Modifier.padding(horizontal = 16.dp).tutorialAnchor(anchors, TutorialAnchor.TASKS_CARD))
        if (onOpenParent != null) {
            Text(
                stringResource(R.string.dashboard_for_parents),
                Modifier.padding(top = 12.dp).clip(RoundedCornerShape(24.dp))
                    .hapticClickable(role = Role.Button, onClick = onOpenParent)
                    .padding(horizontal = 16.dp, vertical = 14.dp).heightIn(min = 20.dp),
                style = BrushyType.Body,
            )
        }
        Spacer(Modifier.height(24.dp))
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

/** Dom's mood by the clock: morning (the morning slot), day (afternoon), evening (bedtime) and night (sleepy Brushy). */
enum class DayPart(val glow: Color) {
    MORNING(BrushyColors.DashboardMorning), DAY(BrushyColors.DashboardBg), EVENING(BrushyColors.DashboardEvening), NIGHT(BrushyColors.DashboardEvening);

    companion object {
        private val SLEEPY = LocalTime.of(20, 30)
        fun of(time: LocalTime): DayPart = when {
            DayRules.slot(time) == Slot.MORNING -> MORNING
            time >= SLEEPY || time < DayRules.MORNING_START -> NIGHT
            DayRules.isBedtime(time) -> EVENING
            else -> DAY
        }
    }
}

@Composable
private fun greeting(dayPart: DayPart, slots: hr.brushy.app.data.repo.BrushingSlots?, name: String): String? {
    slots ?: return null
    val done = slots.current in slots.today
    return stringResource(
        when (dayPart) {
            DayPart.MORNING -> if (done) R.string.dashboard_hello_morning_done else R.string.dashboard_hello_morning
            DayPart.DAY -> if (done) R.string.dashboard_hello_evening_done else R.string.dashboard_hello_day
            DayPart.EVENING, DayPart.NIGHT -> if (done) R.string.dashboard_hello_goodnight else R.string.dashboard_hello_evening
        },
        name,
    )
}

/** "Čuvar osmijeha" after the diploma (PRODUCT_SPEC §9a): evenings this week instead of a daily goal. */
@Composable
private fun MaintenanceCard(evenings: Int, modifier: Modifier = Modifier) {
    BrushyCard(modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, contentPadding = PaddingValues(12.dp), border = BrushyColors.Green) {
        Text(stringResource(R.string.maintenance_title), style = BrushyType.Title)
        Text(stringResource(R.string.maintenance_text), style = BrushyType.Body)
        Text(pluralStringResource(R.plurals.maintenance_evenings, evenings, evenings), style = BrushyType.Label)
    }
}

@Composable
internal fun TodayCard(slots: hr.brushy.app.data.repo.BrushingSlots?, onBrush: (() -> Unit)?, modifier: Modifier = Modifier) {
    BrushyCard(modifier.fillMaxWidth(), elevation = 8.dp, contentPadding = CardPadding) {
        CardHeader(AssetKeys.NAV_TIMER, R.string.dashboard_today)
        Spacer(Modifier.height(12.dp))
        // Both slots take the taller one's height, whatever each holds (button, reward or a note).
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slot.entries.forEach { slot ->
                val earned = slots?.today?.get(slot)
                val open = slots?.current == slot && earned == null
                val face = if (open || earned != null) BrushyColors.CyanLight else BrushyColors.DayEmpty
                Column(
                    Modifier.weight(1f).fillMaxHeight().background(face, RoundedCornerShape(16.dp)).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(slotLabel(slot, slots?.overnight == true), style = BrushyType.Label, textAlign = TextAlign.Center)
                    Box(Modifier.fillMaxWidth().weight(1f).heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                    when {
                        earned != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CheckMark(Modifier.size(20.dp))
                            val description = pluralStringResource(R.plurals.dashboard_slot_done, earned, earned)
                            RewardAmount(earned, Modifier.clearAndSetSemantics { contentDescription = description })
                        }
                        open && onBrush != null -> BrushyButton(stringResource(R.string.dashboard_brush_now), onBrush, Modifier.fillMaxWidth().heightIn(min = 48.dp), size = ButtonSize.Small)
                        slots != null && !open -> Text(
                            stringResource(
                                when {
                                    slot == Slot.EVENING -> R.string.dashboard_tonight
                                    slots.overnight -> R.string.dashboard_this_morning
                                    else -> R.string.dashboard_tomorrow_morning
                                },
                            ),
                            style = BrushyType.Caption,
                            textAlign = TextAlign.Center,
                        )
                    }
                    }
                }
            }
        }
    }
}

private val CardPadding = PaddingValues(16.dp)

/** The one card header on Dom: icon in a cyan circle, title on the left, optional item at the end. */
@Composable
private fun CardHeader(iconKey: String, @StringRes title: Int, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).background(BrushyColors.Cyan, CircleShape), contentAlignment = Alignment.Center) {
            BrushyIcon(iconKey, Modifier.size(30.dp))
        }
        Text(
            stringResource(title),
            Modifier.weight(1f).padding(start = 12.dp).semantics { heading() },
            style = BrushyType.Title,
        )
        trailing()
    }
}

@Composable
private fun slotLabel(slot: Slot, overnight: Boolean) = stringResource(
    when {
        slot == Slot.MORNING -> R.string.dashboard_slot_morning
        overnight -> R.string.dashboard_slot_overnight
        else -> R.string.dashboard_slot_evening
    },
)

@Composable
private fun SlotWeekStrip(week: List<Set<Slot>>, today: DayOfWeek?, waiting: Boolean = false, loaded: Boolean = true) {
    val letters = stringResource(R.string.week_letters)
    val weekdays = stringArrayResource(R.array.cd_weekdays)
    // Today's circle breathes while this slot's brushing is still to do, and pops once when it fills in.
    val pulse by rememberInfiniteTransition(label = "today").animateFloat(
        0f, if (waiting) 1f else 0f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "todayPulse",
    )
    val todayCount = today?.let { week.getOrNull(it.value - 1)?.size } ?: 0
    var seenCount by rememberSaveable { mutableStateOf<Int?>(null) }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(todayCount, loaded) {
        if (!loaded) return@LaunchedEffect
        val seen = seenCount
        seenCount = todayCount
        if (seen != null && todayCount > seen) {
            delay(300) // after the screen settles
            pop.animateTo(1.3f, tween(140))
            pop.animateTo(1f, BrushyMotion.pop())
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        week.forEachIndexed { index, slots ->
            val isToday = today?.value == index + 1
            val description = listOfNotNull(
                weekdays[index],
                if (isToday) stringResource(R.string.cd_week_today) else null,
                stringResource(if (Slot.MORNING in slots) R.string.dashboard_morning_done else R.string.dashboard_morning_empty),
                stringResource(if (Slot.EVENING in slots) R.string.dashboard_evening_done else R.string.dashboard_evening_empty),
            ).joinToString(", ")
            Column(
                Modifier.weight(1f).clearAndSetSemantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(letters[index].toString(), style = BrushyType.Caption)
                Column(
                    Modifier.size(36.dp)
                        .then(
                            if (isToday) Modifier.graphicsLayer {
                                val scale = pop.value * (1f + 0.08f * pulse)
                                scaleX = scale; scaleY = scale
                            } else Modifier,
                        )
                        .clip(CircleShape)
                        .then(if (isToday) Modifier.border((2 + 1.5f * pulse).dp, BrushyColors.BrushyBlue, CircleShape) else Modifier),
                ) {
                    Slot.entries.forEach { slot ->
                        val done = slot in slots
                        val color = when {
                            !done -> BrushyColors.DayEmpty
                            slots.size == 2 -> BrushyColors.Green
                            else -> BrushyColors.Yellow
                        }
                        Box(Modifier.weight(1f).fillMaxWidth().background(color))
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakBreakCard(state: DashboardUiState, onRepair: () -> Unit, modifier: Modifier = Modifier) {
    val streakBreak = state.streakBreak ?: return
    val length = streakBreak.before.length
    BrushyCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Text(pluralStringResource(R.plurals.dashboard_streak_stopped, length, length), style = BrushyType.Label)
        Text(stringResource(R.string.dashboard_streak_fresh_start), style = BrushyType.Body)
        if (streakBreak.repairableByChild) {
            val price = RewardRules.STREAK_REPAIR_COST
            val day = stringArrayResource(R.array.streak_repair_weekdays)[streakBreak.firstMissedDay.dayOfWeek.value - 1]
            Spacer(Modifier.height(8.dp))
            // About a day's Zubići: a second tap confirms, so a tap to get rid of the card can't spend them.
            var confirming by rememberSaveable { mutableStateOf(false) }
            if (confirming && state.balance >= price) {
                RepairConfirm(price, onYes = { confirming = false; onRepair() }, onNo = { confirming = false })
            } else {
                BrushyButton(
                    stringResource(R.string.dashboard_repair, day, price), { confirming = true },
                    Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    variant = ButtonVariant.Blue, size = ButtonSize.Medium, enabled = state.balance >= price,
                )
            }
            if (state.balance < price) {
                val missing = price - state.balance
                Text(pluralStringResource(R.plurals.dashboard_repair_missing, missing, missing), style = BrushyType.Caption)
            }
        }
    }
}

@Composable
private fun WeekCard(state: DashboardUiState, modifier: Modifier = Modifier) {
    BrushyCard(modifier.fillMaxWidth(), elevation = 8.dp, contentPadding = CardPadding) {
        CardHeader(AssetKeys.CALENDAR, R.string.dashboard_week_title)
        Spacer(Modifier.height(12.dp))
        SlotWeekStrip(state.slots?.week ?: List(7) { emptySet() }, state.today, waiting = state.slots?.canBrushNow == true, loaded = state.slots != null)
    }
}

@Composable
private fun TasksCard(state: DashboardUiState, onClaim: (WeeklyTaskType) -> Unit, initiallyExpanded: WeeklyTaskType?, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    BrushyCard(modifier.fillMaxWidth(), elevation = 8.dp, contentPadding = CardPadding) {
        CardHeader(AssetKeys.CHEST, R.string.dashboard_tasks_title) {
            // The ring fills with overall progress; the label counts finished missions ("1/3").
            val done = state.tasks.count { it.status != TaskStatus.IN_PROGRESS }
            ProgressRing(
                state.ringPercent / 100f,
                size = 54.dp,
                stroke = 6.dp,
                color = BrushyColors.BrushyBlue.copy(alpha = 0.75f),
                track = Color(0xFFEBEAE8),
                label = "$done/${state.tasks.size}",
            )
        }
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            state.tasks.forEachIndexed { i, task ->
                TaskRow(i + 1, task, onClick = { expanded = if (expanded == task.type) null else task.type }, onClaim = { onClaim(task.type) })
                if (expanded == task.type) TaskDescription(task)
            }
        }
    }
}

/** In progress: white + grey border, "+40" · completed: green border + "Preuzmi" · claimed: grey + ✓. */
@Composable
private fun TaskRow(number: Int, task: WeeklyTaskState, onClick: () -> Unit, onClaim: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val claimed = task.status == TaskStatus.CLAIMED
    val base = Modifier.fillMaxWidth().heightIn(min = 60.dp)
    val styled = when (task.status) {
        TaskStatus.IN_PROGRESS -> base.background(BrushyColors.White, shape).border(1.5.dp, BrushyColors.DayEmpty, shape)
        TaskStatus.COMPLETED -> base.background(BrushyColors.White, shape).border(1.5.dp, BrushyColors.Green.copy(alpha = 0.55f), shape)
        TaskStatus.CLAIMED -> base.background(Color(0xFFF5F7F9), shape)
    }
    Row(
        styled.clip(shape).hapticClickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(30.dp)
                .background(if (claimed) BrushyColors.Cyan.copy(alpha = 0.5f) else BrushyColors.Cyan, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(number.toString(), style = BrushyType.Label.copy(fontSize = 15.sp), color = BrushyColors.OnCyan)
        }
        Text(
            stringResource(taskName(task.type)),
            Modifier.weight(1f),
            style = BrushyType.Body.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
            color = if (claimed) BrushyColors.Disabled else BrushyColors.TextPrimary,
        )
        when (task.status) {
            TaskStatus.IN_PROGRESS -> Column(Modifier.padding(end = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                BrushyIcon(AssetKeys.ZUBICI, Modifier.size(28.dp).alpha(0.76f))
                Text("+${RewardRules.WEEKLY_TASK}", style = BrushyType.Label.copy(fontSize = 15.sp, lineHeight = 16.sp), color = BrushyColors.RewardText)
            }
            TaskStatus.COMPLETED -> BrushyButton(
                stringResource(R.string.dashboard_claim),
                onClaim,
                // A full-size target: a near miss would open the task's description instead.
                Modifier.heightIn(min = 48.dp),
                variant = ButtonVariant.Green,
                size = ButtonSize.Medium,
            )
            TaskStatus.CLAIMED -> CheckMark(Modifier.size(36.dp), BrushyColors.Green, strokeFraction = 0.2f)
        }
    }
}

/** Small bubble with the task's description and progress, under the tapped row. */
@Composable
private fun TaskDescription(task: WeeklyTaskState) {
    SpeechBubble(BubbleTail.TopCenter, Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(taskDescription(task.type)), style = BrushyType.Body, textAlign = TextAlign.Center)
            Text(
                stringResource(R.string.dashboard_task_progress, task.progress, task.target),
                style = BrushyType.Label.copy(fontSize = 14.sp),
                color = BrushyColors.BrushyBlue,
            )
        }
    }
}

@StringRes
fun taskName(type: WeeklyTaskType): Int = when (type) {
    WeeklyTaskType.MAJSTOR_KVIZOVA -> R.string.task_majstor_kvizova
    WeeklyTaskType.SVEZNALICA -> R.string.task_sveznalica
    WeeklyTaskType.ISTRAZIVAC -> R.string.task_istrazivac
    WeeklyTaskType.CETKAC -> R.string.task_cetkac
    WeeklyTaskType.RANORANILAC -> R.string.task_ranoranilac
    WeeklyTaskType.NOCNA_STRAZA -> R.string.task_nocna_straza
    WeeklyTaskType.SAVRSEN_DAN -> R.string.task_savrsen_dan
}

@StringRes
fun taskDescription(type: WeeklyTaskType): Int = when (type) {
    WeeklyTaskType.MAJSTOR_KVIZOVA -> R.string.task_majstor_kvizova_desc
    WeeklyTaskType.SVEZNALICA -> R.string.task_sveznalica_desc
    WeeklyTaskType.ISTRAZIVAC -> R.string.task_istrazivac_desc
    WeeklyTaskType.CETKAC -> R.string.task_cetkac_desc
    WeeklyTaskType.RANORANILAC -> R.string.task_ranoranilac_desc
    WeeklyTaskType.NOCNA_STRAZA -> R.string.task_nocna_straza_desc
    WeeklyTaskType.SAVRSEN_DAN -> R.string.task_savrsen_dan_desc
}
