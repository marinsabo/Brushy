package hr.brushy.app.feature.mojbrushy

import android.os.SystemClock
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectable
import hr.brushy.app.feature.shop.ShopSections
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.core.ui.theme.rememberProgressFill
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import hr.brushy.app.core.haptics.hapticClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.key
import hr.brushy.app.core.ui.components.Confetti
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.feature.shop.ShopItemThumbnail
import hr.brushy.app.feature.timer.rememberRewardAnimation
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.bottomBarContentPadding
import hr.brushy.app.core.ui.mascot.MascotCrop
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.components.SpeechBubble
import hr.brushy.app.core.audio.LocalUiSounds
import hr.brushy.app.core.audio.UiSound
import hr.brushy.app.core.audio.boopSound
import hr.brushy.app.core.ui.mascot.MascotGesture
import hr.brushy.app.core.ui.mascot.mascotGesture
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.economy.SavingsGoal
import hr.brushy.app.domain.journey.Journey
import hr.brushy.app.domain.journey.JourneyProgress
import hr.brushy.app.domain.mascot.CosmeticItem
import hr.brushy.app.domain.mascot.LevelRules
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import androidx.compose.runtime.remember
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight

/** Streak bonus days (PRODUCT_SPEC §4) on the way to the golden Brushy (§9). */
private val GOLDEN_MILESTONES = listOf(7, 14, 30, LevelRules.GOLDEN_STREAK)

private val PostcardTapShape = RoundedCornerShape(12.dp)

/** "Moj Brushy" tab (PRODUCT_SPEC §9, §9a, §10): level, next form, both 66-day paths, savings and wardrobe. */
@Composable
fun MojBrushyScreen(header: @Composable () -> Unit, onOpenShop: () -> Unit, onOpenDiploma: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: MojBrushyViewModel = viewModel(
        factory = container.vmFactory {
            MojBrushyViewModel(
                mascotRepository.look, economyRepository.lifetimeEarned, brushingRepository.streak.map { it.current },
                economyRepository.balance, settingsRepository.settings, brushingRepository.brushedDays, shopRepository,
            )
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val equipped by vm.equipped.collectAsStateWithLifecycle()
    val animate = equipped?.let { item ->
        key(item.id) { rememberRewardAnimation(RewardFeedback(RewardEvent.EQUIP)) }
    } ?: false
    MojBrushyContent(state, header, onOpenShop, onOpenDiploma, vm::toggle,
        equipped = equipped,
        animateSparkle = animate)
}

/** Stateless Moj Brushy (screenshot tests drive it directly). */
@Composable
fun MojBrushyContent(
    state: MojBrushyUiState,
    header: @Composable () -> Unit,
    onOpenShop: () -> Unit,
    onOpenDiploma: () -> Unit,
    onToggle: (CosmeticItem) -> Unit,
    animateEffects: Boolean = true,
    equipped: CosmeticItem? = null,
    animateSparkle: Boolean = false,
) {
    Column(Modifier.fillMaxSize().background(BrushyColors.White)) {
        header()
        // Wait for the stored progress (one frame) so the bars open at their value instead of filling from 0.
        if (state.look == null) return@Column
        Column(
            Modifier.fillMaxSize().padding(bottom = bottomBarContentPadding).verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LevelCard(state, animateEffects)
            WardrobeCard(state.owned, state.look?.loadout ?: Loadout(), state.goal, onToggle, onOpenShop, equipped, animateSparkle)
            GoldenPathCard(state.streak, state.goldenUnlocked)
            JourneyCard(state.journey, onOpenDiploma)
        }
    }
}

/** Card header: icon, the big number line, the card's name under it and a "?" that shows the rule. */
@Composable
private fun CardHeader(icon: @Composable () -> Unit, title: String, subtitle: String, @StringRes info: Int?) {
    var open by rememberSaveable { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { icon() }
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(title, style = BrushyType.Title, color = BrushyColors.TextPrimary)
            Text(subtitle, style = BrushyType.Caption, color = BrushyColors.TextSecondary)
        }
        if (info != null) {
            val label = stringResource(R.string.cd_brushy_info)
            Box(
                Modifier.size(48.dp).clip(CircleShape)
                    .hapticClickable(role = Role.Button) { open = !open }
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(30.dp).background(if (open) BrushyColors.Cyan else BrushyColors.DayEmpty, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text("?", Modifier.clearAndSetSemantics {}, style = BrushyType.Label, color = BrushyColors.TextPrimary) }
            }
        }
    }
    if (info != null) {
        AnimatedVisibility(open) {
            Text(
                stringResource(info),
                Modifier.fillMaxWidth().padding(top = 10.dp)
                    .background(BrushyColors.CyanLight.copy(alpha = 0.6f), BrushyShapes.ShopCard).padding(12.dp),
                style = BrushyType.Body,
                color = BrushyColors.TextPrimary,
            )
        }
    }
}

@Composable
private fun LevelCard(state: MojBrushyUiState, animateEffects: Boolean) {
    BrushyCard(Modifier.fillMaxWidth(), elevation = 4.dp, horizontalAlignment = Alignment.CenterHorizontally) {
        // Poking Brushy is play: he squishes and hops with a boop, every tap. Quick pokes boop higher until he giggles.
        val sounds = LocalUiSounds.current
        var pokes by remember { mutableIntStateOf(0) }
        var quickPokes by remember { mutableIntStateOf(0) }
        var lastPoke by remember { mutableLongStateOf(0L) }
        MascotRenderer(
            state.look?.form ?: MascotForm.Level(1),
            Modifier.fillMaxWidth().height(200.dp)
                // No ripple: the grey wash covered the whole card; the squish and boop are the feedback.
                .hapticClickable(null, null, onClickLabel = stringResource(R.string.cd_poke_brushy), role = Role.Button) {
                    val now = SystemClock.uptimeMillis()
                    quickPokes = if (now - lastPoke < 700) quickPokes + 1 else 0
                    lastPoke = now
                    val (boop, pitch) = boopSound(quickPokes)
                    sounds.play(boop, pitch = pitch)
                    if (boop == UiSound.BRUSHY_GIGGLE) quickPokes = -1
                    pokes++
                }
                .mascotGesture(MascotGesture.Jump.takeIf { pokes > 0 }, pokes, animateEffects),
            state.look?.loadout ?: Loadout(),
            crop = MascotCrop.WithEffects,
            animateEffects = animateEffects,
        )
        Text(stringResource(R.string.brushy_level, state.level), style = BrushyType.Headline)
        val next = state.nextThreshold
        if (next != null) {
            val done = (state.lifetimeEarned - state.levelStart).coerceAtLeast(0)
            val span = next - state.levelStart
            val description = stringResource(R.string.cd_brushy_level_progress, state.lifetimeEarned, next)
            Column(
                Modifier.fillMaxWidth().padding(top = 4.dp).clearAndSetSemantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // The bar runs into the shadow of the next form: that is where it leads.
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    ProgressBar(done.toFloat() / span, BrushyColors.Cyan, Modifier.weight(1f))
                    if (!state.goldenUnlocked) {
                        Image(
                            painterResource(rememberAssetCatalog().mascotLevel(state.level + 1)), null, Modifier.padding(start = 8.dp).size(56.dp),
                            contentScale = ContentScale.Fit, colorFilter = ColorFilter.tint(BrushyColors.TextPrimary.copy(alpha = 0.55f)),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.brushy_level_left, (next - state.lifetimeEarned).coerceAtLeast(0)), style = BrushyType.Label)
                    BrushyIcon(AssetKeys.TOOTH, Modifier.padding(start = 4.dp).size(18.dp), tint = BrushyColors.TextPrimary)
                }
            }
        } else {
            Text(stringResource(R.string.brushy_max_level), style = BrushyType.Label)
        }
    }
}

@Composable
private fun ProgressBar(progress: Float, color: Color, modifier: Modifier = Modifier) {
    val fill = rememberProgressFill(progress)
    Box(modifier.fillMaxWidth().height(14.dp).background(BrushyColors.DayEmpty, BrushyShapes.Pill)) {
        Box(Modifier.fillMaxWidth(fill).height(14.dp).background(color, BrushyShapes.Pill))
    }
}

/** ●──●──●──🏆: streak bonuses at 7/14/30 and the golden Brushy at 66 (§4, §9). */
@Composable
private fun GoldenPathCard(streak: Int, goldenUnlocked: Boolean) {
    BrushyCard(Modifier.fillMaxWidth(), elevation = 4.dp) {
        CardHeader(
            icon = { BrushyIcon(AssetKeys.STREAK, Modifier.size(36.dp)) },
            title = if (goldenUnlocked) stringResource(R.string.brushy_golden_owned) else pluralStringResource(R.plurals.brushy_streak_days, streak, streak),
            subtitle = stringResource(R.string.brushy_golden_title),
            info = if (goldenUnlocked) null else R.string.brushy_golden_hint,
        )
        if (goldenUnlocked) return@BrushyCard
        Spacer(Modifier.height(14.dp))
        // How far along the dots the streak is: full segments for passed milestones, part of the next one.
        val passed = GOLDEN_MILESTONES.count { streak >= it }
        val reach = if (passed == GOLDEN_MILESTONES.size) 1f else {
            val from = GOLDEN_MILESTONES.getOrElse(passed - 1) { 0 }
            val part = (streak - from).toFloat() / (GOLDEN_MILESTONES[passed] - from)
            ((passed - 1).coerceAtLeast(0) + if (passed == 0) 0f else part) / (GOLDEN_MILESTONES.size - 1)
        }
        Box(Modifier.fillMaxWidth()) {
            Canvas(Modifier.matchParentSize().padding(horizontal = 15.dp)) {
                val y = 15.dp.toPx()
                drawLine(BrushyColors.DayEmpty, Offset(0f, y), Offset(size.width, y), 6.dp.toPx())
                drawLine(BrushyColors.Yellow, Offset(0f, y), Offset(size.width * reach, y), 6.dp.toPx())
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                GOLDEN_MILESTONES.forEach { day ->
                    val reached = streak >= day
                    val label = stringResource(if (reached) R.string.cd_brushy_milestone_done else R.string.cd_brushy_milestone_open, day)
                    Column(Modifier.semantics { contentDescription = label }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(30.dp).background(if (reached) BrushyColors.Yellow else BrushyColors.DayEmpty, CircleShape)
                                .border(2.dp, BrushyColors.White, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (day == LevelRules.GOLDEN_STREAK) Text("🏆", fontSize = 15.sp) else BrushyIcon(AssetKeys.STREAK, Modifier.size(18.dp))
                        }
                        Text(day.toString(), style = BrushyType.Caption)
                    }
                }
            }
        }
    }
}

/** Put od 66 dana: brushed days in total, the trip across Croatia and the diploma (§9a). */
@Composable
private fun JourneyCard(journey: JourneyProgress, onOpenDiploma: () -> Unit) {
    BrushyCard(Modifier.fillMaxWidth(), elevation = 4.dp) {
        val days = journey.brushedDays
        CardHeader(
            icon = { BrushyIcon(AssetKeys.CALENDAR, Modifier.size(32.dp), tint = BrushyColors.GreenShadow) },
            title = pluralStringResource(R.plurals.journey_days, days, days),
            subtitle = stringResource(R.string.journey_title),
            info = R.string.journey_rule,
        )
        Spacer(Modifier.height(12.dp))
        ProgressBar(days.coerceAtMost(Journey.DIPLOMA_DAYS).toFloat() / Journey.DIPLOMA_DAYS, BrushyColors.Green)
        Spacer(Modifier.height(14.dp))
        // Every stop shows from day one; the next one counts down (also before the trip starts).
        // A reached postcard opens its message under the row instead of a long caption under each card.
        var reading by rememberSaveable { mutableStateOf<String?>(null) }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Journey.stops.forEach { stop ->
                val reached = stop in journey.reached
                val label = stringResource(if (reached) R.string.cd_journey_stop_reached else R.string.cd_journey_stop_locked, stop.name)
                Column(
                    Modifier.width(132.dp)
                        .then(if (reached) Modifier.clip(PostcardTapShape).hapticClickable(role = Role.Button) { reading = stop.id.takeIf { it != reading } } else Modifier)
                        .semantics(mergeDescendants = true) { contentDescription = label },
                ) {
                    JourneyPostcard(stop, reached, Modifier.fillMaxWidth().height(92.dp))
                    val left = journey.daysToNext
                    if (stop == journey.next && left != null) {
                        Text(pluralStringResource(R.plurals.journey_days_left, left, left), Modifier.padding(top = 4.dp), style = BrushyType.Label)
                    }
                }
            }
        }
        val message = Journey.stops.firstOrNull { it.id == reading && it in journey.reached }
        AnimatedVisibility(message != null) {
            Text(
                message?.postcard.orEmpty(),
                Modifier.fillMaxWidth().padding(top = 10.dp)
                    .background(BrushyColors.CyanLight.copy(alpha = 0.6f), BrushyShapes.ShopCard).padding(12.dp),
                style = BrushyType.Body,
                color = BrushyColors.TextPrimary,
            )
        }
        if (journey.next == null) {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.journey_trip_done), style = BrushyType.Label)
        }
        if (journey.diplomaEarned) {
            Spacer(Modifier.height(12.dp))
            BrushyButton(stringResource(R.string.journey_see_diploma), onOpenDiploma, Modifier.fillMaxWidth(), variant = ButtonVariant.Green, size = ButtonSize.Medium)
        }
    }
}

/** Item, bar and "620 / 1500 🦷" (also the thin line on Dom). */
@Composable
fun SavingsBar(goal: SavingsGoal, modifier: Modifier = Modifier, compact: Boolean = false) {
    val description = stringResource(R.string.cd_brushy_savings, goal.item.name, goal.balance.coerceAtMost(goal.item.price), goal.item.price)
    Row(
        modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(painterResource(rememberAssetCatalog().item(goal.item.id)), null, Modifier.size(if (compact) 26.dp else 44.dp), contentScale = ContentScale.Fit)
        Column(Modifier.weight(1f)) {
            if (!compact) Text(goal.item.name, style = BrushyType.Label)
            ProgressBar(goal.progress, BrushyColors.Yellow, Modifier.height(if (compact) 8.dp else 14.dp))
        }
        Text(
            stringResource(R.string.brushy_savings_progress, goal.balance.coerceAtMost(goal.item.price), goal.item.price),
            style = if (compact) BrushyType.Caption else BrushyType.Body,
        )
        BrushyIcon(AssetKeys.TOOTH, Modifier.size(if (compact) 12.dp else 16.dp), tint = BrushyColors.TextPrimary)
    }
}

/**
 * Right under Brushy so a tap visibly dresses him: the savings goal, the shop button, then owned items
 * one category at a time (a tap wears or takes off, one item per category, §9). Tabs show only the
 * categories the child owns, so a full wardrobe never means a long scroll.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WardrobeCard(
    owned: List<CosmeticItem>,
    loadout: Loadout,
    goal: SavingsGoal?,
    onToggle: (CosmeticItem) -> Unit,
    onOpenShop: () -> Unit,
    equipped: CosmeticItem?,
    animateSparkle: Boolean,
) {
    BrushyCard(Modifier.fillMaxWidth(), elevation = 4.dp, contentPadding = PaddingValues(vertical = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.brushy_wardrobe_title), Modifier.weight(1f),
                style = BrushyType.Title, color = BrushyColors.TextPrimary,
            )
            Row(
                Modifier.heightIn(min = 48.dp).clip(BrushyShapes.Pill).background(BrushyColors.Yellow)
                    .hapticClickable(role = Role.Button, onClick = onOpenShop)
                    .padding(start = 8.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BrushyIcon(AssetKeys.NAV_SHOP, Modifier.size(34.dp))
                Text(stringResource(R.string.brushy_shop), style = BrushyType.Caption.copy(fontWeight = FontWeight.ExtraBold), color = BrushyColors.OnYellow, maxLines = 1)
            }
        }
        if (goal != null) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp)) {
                Text(stringResource(R.string.brushy_savings_title), style = BrushyType.Caption, color = BrushyColors.TextSecondary)
                SavingsBar(goal, Modifier.padding(top = 4.dp))
                if (goal.ready) Text(stringResource(R.string.brushy_savings_ready), Modifier.padding(top = 6.dp), style = BrushyType.Label)
            }
        }
        if (owned.isEmpty()) {
            // Brushy asks for his first outfit himself.
            SpeechBubble(null, Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp)) {
                Text(stringResource(R.string.brushy_wardrobe_empty), style = BrushyType.Body, textAlign = TextAlign.Center)
            }
            return@BrushyCard
        }
        val tabs = WardrobeTabs.filter { (_, category) -> owned.any { it.category == category } }
        // Opens on the category just worn (back from the shop), else the first one.
        var picked by rememberSaveable { mutableStateOf(equipped?.category) }
        val category = picked?.takeIf { c -> tabs.any { it.second == c } } ?: tabs.first().second
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp).horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            tabs.forEach { (title, c) ->
                val selected = c == category
                val worn = loadout.slot(c).item != null
                Row(
                    Modifier.heightIn(min = 44.dp).clip(BrushyShapes.Pill)
                        .background(if (selected) BrushyColors.Cyan else BrushyColors.White)
                        .border(2.dp, if (selected) BrushyColors.Cyan else BrushyColors.DayEmpty, BrushyShapes.Pill)
                        .selectable(selected, role = Role.Tab) { picked = c }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(stringResource(title), style = BrushyType.Label, color = if (selected) BrushyColors.OnCyan else BrushyColors.TextPrimary, maxLines = 1)
                    // Something from this tab is on Brushy.
                    if (worn) Box(Modifier.size(8.dp).background(BrushyColors.Green, CircleShape))
                }
            }
        }
        FlowRow(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            owned.filter { it.category == category }.forEach { item ->
                val worn = loadout.slot(item.category).item?.id == item.id
                val label = stringResource(if (worn) R.string.cd_brushy_take_off else R.string.cd_brushy_wear, item.name)
                Column(
                    Modifier.width(88.dp).heightIn(min = 104.dp)
                        .background(if (worn) BrushyColors.CyanLight else BrushyColors.White, BrushyShapes.ShopCard)
                        .border(2.dp, if (worn) BrushyColors.Cyan else BrushyColors.DayEmpty, BrushyShapes.ShopCard)
                        .hapticClickable(role = Role.Button) { onToggle(item) }
                        .clearAndSetSemantics { contentDescription = label }
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        ShopItemThumbnail(item.id, Modifier.size(52.dp))
                        if (worn && equipped == item) {
                            val feedback = RewardFeedback(RewardEvent.EQUIP)
                            Confetti(Modifier.size(42.dp), count = feedback.particles,
                                animate = animateSparkle, burstMillis = feedback.durationMillis)
                        }
                        if (worn) BrushyIcon(AssetKeys.CHECK, Modifier.size(18.dp).background(BrushyColors.Green, CircleShape), tint = BrushyColors.White)
                    }
                    Text(item.name, style = BrushyType.Caption, textAlign = TextAlign.Center, maxLines = 2)
                }
            }
        }
    }
}

private val WardrobeTabs = ShopSections + (R.string.shop_section_belts to CosmeticCategory.BELT)

@Composable
fun SavingsLine(onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val container = LocalAppContainer.current
    val flow = remember(container) {
        combine(container.settingsRepository.settings, container.shopRepository.owned, container.economyRepository.balance) { s, owned, balance ->
            SavingsGoal.of(s.savingsGoal, owned, balance)
        }
    }
    val goal by flow.collectAsStateWithLifecycle(initialValue = null)
    goal?.let {
        SavingsBar(
            it,
            modifier.heightIn(min = 48.dp).then(if (onClick == null) Modifier else Modifier.hapticClickable(role = Role.Button, onClick = onClick)),
            compact = true,
        )
    }
}
