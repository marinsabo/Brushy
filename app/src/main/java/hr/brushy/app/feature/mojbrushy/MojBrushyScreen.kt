package hr.brushy.app.feature.mojbrushy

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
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

/** Streak bonus days (PRODUCT_SPEC §4) on the way to the golden Brushy (§9). */
private val GOLDEN_MILESTONES = listOf(7, 14, 30, LevelRules.GOLDEN_STREAK)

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
            GoldenPathCard(state.streak, state.goldenUnlocked)
            JourneyCard(state.journey, onOpenDiploma)
            SavingsCard(state.goal)
            WardrobeCard(state.owned, state.look?.loadout ?: Loadout(), onToggle, equipped, animateSparkle)
            BrushyButton(
                stringResource(R.string.brushy_shop), onOpenShop, Modifier.fillMaxWidth(),
                leading = { BrushyIcon(AssetKeys.NAV_SHOP, Modifier.size(28.dp)) },
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = BrushyType.Title, color = BrushyColors.TextPrimary)
}

@Composable
private fun LevelCard(state: MojBrushyUiState, animateEffects: Boolean) {
    BrushyCard(Modifier.fillMaxWidth(), elevation = 4.dp, horizontalAlignment = Alignment.CenterHorizontally) {
        MascotRenderer(
            state.look?.form ?: MascotForm.Level(1),
            Modifier.fillMaxWidth().height(200.dp),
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
            Column(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }) {
                ProgressBar(done.toFloat() / span, BrushyColors.Cyan)
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.brushy_level_progress, state.lifetimeEarned, next), style = BrushyType.Body)
                    BrushyIcon(AssetKeys.TOOTH, Modifier.padding(start = 2.dp).size(16.dp), tint = BrushyColors.TextPrimary)
                }
            }
            if (!state.goldenUnlocked) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Image(
                        painterResource(rememberAssetCatalog().mascotLevel(state.level + 1)), null, Modifier.size(64.dp),
                        contentScale = ContentScale.Fit, colorFilter = ColorFilter.tint(BrushyColors.TextPrimary.copy(alpha = 0.55f)),
                    )
                    Text(stringResource(R.string.brushy_next_form), style = BrushyType.Label)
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

/** ●──●──●──○ 🏆: streak bonuses at 7/14/30 and the golden Brushy at 66 (§4, §9). */
@Composable
private fun GoldenPathCard(streak: Int, goldenUnlocked: Boolean) {
    BrushyCard(Modifier.fillMaxWidth(), elevation = 4.dp) {
        SectionTitle(stringResource(R.string.brushy_golden_title))
        Spacer(Modifier.height(8.dp))
        if (goldenUnlocked) {
            Text(stringResource(R.string.brushy_golden_owned), style = BrushyType.Label)
            return@BrushyCard
        }
        Box(Modifier.fillMaxWidth().height(36.dp)) {
            Canvas(Modifier.matchParentSize()) {
                val y = size.height / 2
                val reach = (streak.toFloat() / LevelRules.GOLDEN_STREAK).coerceIn(0f, 1f)
                drawLine(BrushyColors.DayEmpty, Offset(0f, y), Offset(size.width, y), 6.dp.toPx())
                drawLine(BrushyColors.Yellow, Offset(0f, y), Offset(size.width * reach, y), 6.dp.toPx())
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            GOLDEN_MILESTONES.forEach { day ->
                val reached = streak >= day
                val label = stringResource(if (reached) R.string.cd_brushy_milestone_done else R.string.cd_brushy_milestone_open, day)
                Column(Modifier.semantics { contentDescription = label }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(30.dp).background(if (reached) BrushyColors.Yellow else BrushyColors.DayEmpty, RoundedCornerShape(50))
                            .border(2.dp, BrushyColors.White, RoundedCornerShape(50)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (day == LevelRules.GOLDEN_STREAK) Text("🏆", fontSize = 15.sp) else BrushyIcon(AssetKeys.STREAK, Modifier.size(18.dp))
                    }
                    Text(day.toString(), style = BrushyType.Caption)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            pluralStringResource(R.plurals.brushy_golden_progress, streak, streak, LevelRules.GOLDEN_STREAK),
            style = BrushyType.Label,
        )
        Text(stringResource(R.string.brushy_golden_hint), style = BrushyType.Body, color = BrushyColors.TextSecondary)
    }
}

/** Put od 66 dana: brushed days in total, the trip across Croatia and the diploma (§9a). */
@Composable
private fun JourneyCard(journey: JourneyProgress, onOpenDiploma: () -> Unit) {
    BrushyCard(Modifier.fillMaxWidth(), elevation = 4.dp) {
        SectionTitle(stringResource(R.string.journey_title))
        Spacer(Modifier.height(8.dp))
        val days = journey.brushedDays.coerceAtMost(Journey.DIPLOMA_DAYS)
        Text(pluralStringResource(R.plurals.journey_progress, days, days, Journey.DIPLOMA_DAYS), style = BrushyType.Label)
        Spacer(Modifier.height(6.dp))
        ProgressBar(days.toFloat() / Journey.DIPLOMA_DAYS, BrushyColors.Green)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.journey_rule), style = BrushyType.Body, color = BrushyColors.TextSecondary)
        Spacer(Modifier.height(10.dp))
        if (!journey.started) {
            val left = Journey.START_DAYS - journey.brushedDays
            Text(pluralStringResource(R.plurals.journey_starts_in, left, left), style = BrushyType.Body)
        } else {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Journey.stops.forEach { stop ->
                    val reached = stop in journey.reached
                    val label = stringResource(if (reached) R.string.cd_journey_stop_reached else R.string.cd_journey_stop_locked, stop.name)
                    Column(Modifier.width(132.dp).semantics(mergeDescendants = true) { contentDescription = label }) {
                        JourneyPostcard(stop, reached, Modifier.fillMaxWidth().height(92.dp))
                        if (reached) Text(stop.postcard, Modifier.clearAndSetSemantics {}, style = BrushyType.Caption)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            val next = journey.next
            val toNext = journey.daysToNext
            Text(
                if (next != null && toNext != null) pluralStringResource(R.plurals.journey_next_stop, toNext, next.name, toNext)
                else stringResource(R.string.journey_trip_done),
                style = BrushyType.Body,
            )
        }
        if (journey.diplomaEarned) {
            Spacer(Modifier.height(10.dp))
            BrushyButton(stringResource(R.string.journey_see_diploma), onOpenDiploma, Modifier.fillMaxWidth(), variant = ButtonVariant.Green, size = ButtonSize.Medium)
        }
    }
}

@Composable
private fun SavingsCard(goal: SavingsGoal?) {
    BrushyCard(Modifier.fillMaxWidth(), elevation = 4.dp) {
        SectionTitle(stringResource(R.string.brushy_savings_title))
        Spacer(Modifier.height(8.dp))
        if (goal == null) {
            Text(stringResource(R.string.brushy_savings_none), style = BrushyType.Body)
        } else {
            SavingsBar(goal)
            if (goal.ready) Text(stringResource(R.string.brushy_savings_ready), Modifier.padding(top = 6.dp), style = BrushyType.Label)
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

/** Owned items; a tap wears or takes off (one item per category, §9). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WardrobeCard(
    owned: List<CosmeticItem>,
    loadout: Loadout,
    onToggle: (CosmeticItem) -> Unit,
    equipped: CosmeticItem?,
    animateSparkle: Boolean,
) {
    BrushyCard(Modifier.fillMaxWidth(), elevation = 4.dp) {
        SectionTitle(stringResource(R.string.brushy_wardrobe_title))
        Spacer(Modifier.height(8.dp))
        if (owned.isEmpty()) {
            Text(stringResource(R.string.brushy_wardrobe_empty), style = BrushyType.Body)
            return@BrushyCard
        }
        val catalog = rememberAssetCatalog()
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            owned.forEach { item ->
                val worn = loadout.slot(item.category).item?.id == item.id
                val label = stringResource(if (worn) R.string.cd_brushy_take_off else R.string.cd_brushy_wear, item.name)
                Column(
                    Modifier.width(88.dp).heightIn(min = 96.dp)
                        .background(if (worn) BrushyColors.CyanLight else BrushyColors.White, BrushyShapes.ShopCard)
                        .border(2.dp, if (worn) BrushyColors.Cyan else BrushyColors.DayEmpty, BrushyShapes.ShopCard)
                        .hapticClickable(role = Role.Button) { onToggle(item) }
                        .clearAndSetSemantics { contentDescription = label }
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Image(painterResource(catalog.item(item.id)), null, Modifier.size(52.dp), contentScale = ContentScale.Fit)
                        if (worn && equipped == item) {
                            val feedback = RewardFeedback(RewardEvent.EQUIP)
                            Confetti(Modifier.size(42.dp), count = feedback.particles,
                                animate = animateSparkle, burstMillis = feedback.durationMillis)
                        }
                        if (worn) BrushyIcon(AssetKeys.CHECK, Modifier.size(18.dp).background(BrushyColors.Green, RoundedCornerShape(50)), tint = BrushyColors.White)
                    }
                    Text(item.name, style = BrushyType.Caption, textAlign = TextAlign.Center, maxLines = 2)
                }
            }
        }
    }
}

/** Thin "Štedim za…" line under the Dom header; nothing when no goal is set. */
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
