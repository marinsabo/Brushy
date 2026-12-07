package hr.brushy.app.feature.shop

import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import hr.brushy.app.core.haptics.hapticClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import hr.brushy.app.core.haptics.HapticTextButton
import androidx.compose.foundation.layout.heightIn
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.brushy.app.core.ui.components.Confetti
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.feature.streak.BravoCelebrations
import hr.brushy.app.feature.timer.TimerStylePreview
import hr.brushy.app.feature.timer.rememberRewardAnimation
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import kotlinx.coroutines.flow.map
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.components.AvatarCircle
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BrushyPill
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.bottomBarContentPadding
import hr.brushy.app.core.ui.mascot.MascotCrop
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.CosmeticItem
import hr.brushy.app.domain.mascot.Rarity
import hr.brushy.app.domain.mascot.ShopCatalog
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/** Trgovina (DESIGN_SPEC §3.18–3.19, PRODUCT_SPEC §10). */
@Composable
fun ShopScreen(header: @Composable () -> Unit, onOpenWardrobe: () -> Unit = {}) {
    val container = LocalAppContainer.current
    val vm: ShopViewModel = viewModel(
        factory = container.vmFactory {
            ShopViewModel(
                shopRepository, mascotRepository, economyRepository.balance,
                goal = settingsRepository.settings.map { it.savingsGoal }, saveGoal = settingsRepository::setSavingsGoal,
            )
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val animatePurchase = if (state.purchased != null) rememberRewardAnimation(RewardFeedback(RewardEvent.PURCHASE)) else false
    ShopContent(
        state, header = header, onSelect = vm::select, onDismiss = vm::dismiss, onAct = vm::act,
        onToggleGoal = vm::toggleGoal, onOpenWardrobe = onOpenWardrobe, animatePurchase = animatePurchase, onWear = vm::wear,
    )
}

/** The sold tabs, in shop order; the wardrobe adds earned belts after them. */
internal val ShopSections = listOf(
    R.string.shop_section_capes to CosmeticCategory.CAPE,
    R.string.shop_section_crowns to CosmeticCategory.CROWN,
    R.string.shop_section_brushes to CosmeticCategory.BRUSH,
    R.string.shop_section_effects to CosmeticCategory.EFFECT,
    R.string.shop_section_timers to CosmeticCategory.TIMER,
    R.string.shop_section_celebrations to CosmeticCategory.CELEBRATION,
    R.string.shop_section_frames to CosmeticCategory.FRAME,
)

/** Stateless store: sections of horizontal card rows and, with a selection, the preview sheet. */
@Composable
fun ShopContent(
    state: ShopUiState,
    header: @Composable () -> Unit,
    onSelect: (CosmeticItem) -> Unit,
    onDismiss: () -> Unit,
    onAct: () -> Unit,
    animateEffects: Boolean = true,
    onToggleGoal: () -> Unit = {},
    onOpenWardrobe: () -> Unit = {},
    animatePurchase: Boolean = false,
    onWear: () -> Unit = {},
) {
    Box(Modifier.fillMaxSize().background(BrushyColors.White)) {
        Column(Modifier.fillMaxSize()) {
            header()
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 26.dp, bottom = bottomBarContentPadding + 24.dp)) {
                ShopSections.forEach { (title, category) -> ShopSection(title, ShopCatalog.byCategory(category), state, onSelect) }
            }
        }
        state.selected?.let { item -> PreviewSheet(item, state, onDismiss, onAct, animateEffects, onToggleGoal, onOpenWardrobe, animatePurchase, onWear) }
    }
}

@Composable
private fun ShopSection(@StringRes title: Int, items: List<CosmeticItem>, state: ShopUiState, onSelect: (CosmeticItem) -> Unit) {
    Text(stringResource(title), style = BrushyType.Title.copy(fontSize = 20.sp), modifier = Modifier.padding(start = 17.dp, top = 30.dp, bottom = 4.dp))
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 17.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items.forEach { item -> ShopCard(item, state, selected = state.selected?.id == item.id, onClick = { onSelect(item) }) }
    }
}

private val Rarity.border: Color
    get() = when (this) {
        Rarity.COMMON -> BrushyColors.RarityCommon
        Rarity.RARE -> BrushyColors.RarityRare
        Rarity.EPIC -> BrushyColors.RarityEpic
        Rarity.LEGENDARY -> BrushyColors.RarityLegendary
    }

/** Item card: icon, name, price pill (✓ once owned). Selected → dark 2 dp border, lifted. */
@Composable
private fun ShopCard(item: CosmeticItem, state: ShopUiState, selected: Boolean, onClick: () -> Unit) {
    val shape = BrushyShapes.ShopCard
    val owned = state.isOwned(item)
    val outlined = selected || state.isEquipped(item)
    val ownedText = stringResource(if (state.isEquipped(item)) R.string.shop_equipped else R.string.shop_owned)
    Column(
        Modifier
            .size(143.dp, 170.dp)
            .shadow(if (selected) 14.dp else 3.dp, shape, ambientColor = Color.Black.copy(alpha = 0.3f), spotColor = Color.Black.copy(alpha = 0.3f))
            .background(BrushyColors.White, shape)
            .border(if (outlined) 2.dp else 1.5.dp, if (outlined) BrushyColors.TextPrimary else item.rarity.border, shape)
            .semantics { this.selected = selected; if (owned) contentDescription = ownedText }
            .hapticClickable(role = Role.Button, onClick = onClick)
            .padding(top = 16.dp, bottom = 14.dp, start = 8.dp, end = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ShopItemThumbnail(item.id, Modifier.size(52.dp))
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(item.name, style = BrushyType.Label.copy(fontSize = 15.sp, lineHeight = 18.sp), textAlign = TextAlign.Center, maxLines = 2)
        }
        if (owned) {
            BrushyPill(onClick, Modifier.width(112.dp), ButtonVariant.Green, ButtonSize.Small) {
                BrushyIcon(AssetKeys.CHECK, Modifier.size(18.dp), tint = BrushyColors.White)
            }
        } else {
            val affordable = state.action(item) is ItemAction.Buy
            val priceColor = if (affordable) BrushyColors.OnYellow else BrushyColors.TextPrimary
            BrushyPill(onClick, Modifier.width(112.dp), ButtonVariant.Yellow, ButtonSize.Small, enabled = affordable) {
                Text(item.price.toString(), style = BrushyType.Label.copy(fontSize = 15.sp), color = priceColor)
                BrushyIcon(AssetKeys.TOOTH, Modifier.size(15.dp), tint = priceColor)
            }
        }
    }
}

/**
 * Preview bottom sheet (Shop_active-item.webp): Brushy wearing the candidate item (Decorator
 * preview of the current loadout), the item name and KUPI / OPREMI / SKINI. Tapping outside,
 * system back or dragging the handle down closes it without changing anything.
 */
@Composable
private fun PreviewSheet(
    item: CosmeticItem,
    state: ShopUiState,
    onDismiss: () -> Unit,
    onAct: () -> Unit,
    animateEffects: Boolean,
    onToggleGoal: () -> Unit,
    onOpenWardrobe: () -> Unit,
    animatePurchase: Boolean,
    onWear: () -> Unit,
) {
    var drag by remember(item) { mutableFloatStateOf(0f) }
    val dismissPx = with(LocalDensity.current) { 90.dp.toPx() }
    BackHandler(onBack = onDismiss)
    Popup(alignment = Alignment.BottomCenter, onDismissRequest = onDismiss, properties = PopupProperties(focusable = true)) {
        Column(
            Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, drag.roundToInt()) }
                .shadow(18.dp, BrushyShapes.Sheet)
                .background(BrushyColors.White, BrushyShapes.Sheet)
                .border(1.5.dp, Color(0xFF8A8A8A), BrushyShapes.Sheet)
                .hapticClickable(enabled = false, onClick = {})
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val handleText = stringResource(R.string.cd_shop_sheet_handle)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .semantics { contentDescription = handleText }
                    .hapticClickable(role = Role.Button, onClick = onDismiss)
                    .draggable(
                        rememberDraggableState { drag = (drag + it).coerceAtLeast(0f) },
                        Orientation.Vertical,
                        onDragStopped = { if (drag > dismissPx) onDismiss() else drag = 0f },
                    ),
                contentAlignment = Alignment.Center,
            ) { Box(Modifier.size(52.dp, 6.dp).background(Color(0xFF9E9E9E), BrushyShapes.Pill)) }
            if (item.category == CosmeticCategory.TIMER) {
                // The countdown ring wearing the style, its two minutes looped in a few seconds.
                val progress = if (animateEffects) {
                    rememberInfiniteTransition(label = "timer-style-preview").animateFloat(
                        0f, 1f, infiniteRepeatable(tween(6_000, easing = LinearEasing), RepeatMode.Restart), label = "progress",
                    ).value
                } else {
                    0.7f
                }
                Box(Modifier.fillMaxWidth().height(246.dp), contentAlignment = Alignment.Center) {
                    TimerStylePreview(item.id, progress, Modifier.size(230.dp), time = progress * 6f)
                }
            } else if (item.category == CosmeticCategory.CELEBRATION) {
                // The BRAVO burst made of the celebration's pieces, replayed.
                var replay by remember { mutableIntStateOf(0) }
                LaunchedEffect(item.id, animateEffects) {
                    while (animateEffects) {
                        delay(2_600)
                        replay++
                    }
                }
                Box(Modifier.fillMaxWidth().height(246.dp), contentAlignment = Alignment.Center) {
                    key(replay) {
                        Confetti(
                            Modifier.fillMaxWidth(0.87f).fillMaxHeight(), animate = animateEffects, burstMillis = 1_000,
                            piece = BravoCelebrations.piece(item.id),
                        )
                    }
                    MascotRenderer(state.form, Modifier.fillMaxHeight(), state.loadout, animateEffects = false)
                }
            } else if (item.category == CosmeticCategory.FRAME) {
                // Frames are worn by the Dom avatar, so the preview is that circle.
                Box(Modifier.fillMaxWidth().height(246.dp), contentAlignment = Alignment.Center) {
                    AvatarCircle(size = 200.dp, frame = item.id) {
                        MascotRenderer(state.form, Modifier.fillMaxSize(), state.loadout, crop = MascotCrop.Avatar, animateEffects = animateEffects)
                    }
                }
            } else {
                MascotRenderer(
                    state.form,
                    Modifier.fillMaxWidth().height(246.dp),
                    state.previewLoadout,
                    crop = MascotCrop.WithEffects,
                    animateEffects = animateEffects,
                )
            }
            Text(item.name, style = BrushyType.Title.copy(fontSize = 24.sp), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
            SheetAction(
                state.action(item), onAct, state.purchasing != null, state.purchased == item.id, onOpenWardrobe, animatePurchase,
                equipped = state.isEquipped(item), onWear = onWear,
            )
            if (!state.isOwned(item)) {
                Spacer(Modifier.height(10.dp))
                if (state.goal == item.id) {
                    HapticTextButton(onClick = onToggleGoal, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.shop_remove_goal), style = BrushyType.Body, color = BrushyColors.TextSecondary)
                    }
                } else {
                    BrushyButton(
                        stringResource(R.string.shop_set_goal), onToggleGoal, Modifier.fillMaxWidth(0.85f),
                        variant = ButtonVariant.White, size = ButtonSize.Medium,
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

@Composable
private fun SheetAction(
    action: ItemAction,
    onAct: () -> Unit,
    busy: Boolean,
    purchased: Boolean,
    onOpenWardrobe: () -> Unit,
    animatePurchase: Boolean,
    equipped: Boolean,
    onWear: () -> Unit,
) {
    val modifier = Modifier.fillMaxWidth(0.85f)
    if (purchased) {
        val feedback = RewardFeedback(RewardEvent.PURCHASE)
        BrushyPill({}, modifier, ButtonVariant.Green, ButtonSize.Large, enabled = false) {
            Box(contentAlignment = Alignment.Center) {
                Confetti(Modifier.size(32.dp), count = feedback.particles, animate = animatePurchase, burstMillis = feedback.durationMillis)
                BrushyIcon(AssetKeys.CHECK, Modifier.size(20.dp), tint = BrushyColors.White)
            }
            Text(
                stringResource(R.string.shop_purchased),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = BrushyType.Label,
                color = BrushyColors.White,
            )
        }
        return
    }
    when (action) {
        is ItemAction.Buy -> BuyButton(action.price, enabled = !busy, onAct, modifier)
        is ItemAction.NeedMore -> {
            BuyButton(action.price, enabled = false, onAct, modifier)
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.shop_need_more, action.missing), style = BrushyType.Body.copy(fontSize = 16.sp), color = BrushyColors.TextSecondary)
                BrushyIcon(AssetKeys.ZUBICI, Modifier.padding(start = 4.dp).size(22.dp))
            }
            Row(
                Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.shop_brushing_reward, RewardRules.PER_SESSION),
                    Modifier.weight(1f, fill = false),
                    style = BrushyType.Body,
                    textAlign = TextAlign.Center,
                )
                BrushyIcon(AssetKeys.ZUBICI, Modifier.size(22.dp), stringResource(R.string.cd_zubici))
            }
        }
        ItemAction.Owned -> {
            if (equipped) {
                Text(stringResource(R.string.shop_already_wearing), style = BrushyType.Body, textAlign = TextAlign.Center)
            } else {
                BrushyButton(stringResource(R.string.shop_wear_now), onWear, modifier)
            }
            Spacer(Modifier.height(10.dp))
            BrushyButton(stringResource(R.string.shop_open_brushy), onOpenWardrobe, modifier, variant = ButtonVariant.Blue)
        }
    }
}

/** "KUPI (500 🦷)" with the tooth glyph; grey when Zubići are missing. */
@Composable
private fun BuyButton(price: Int, enabled: Boolean, onClick: () -> Unit, modifier: Modifier) {
    BrushyPill(onClick, modifier, ButtonVariant.Yellow, ButtonSize.Large, enabled) {
        val style = BrushyType.Label.copy(fontSize = 22.sp)
        val description = pluralStringResource(R.plurals.cd_shop_buy, price, price)
        Row(
            Modifier.clearAndSetSemantics { contentDescription = description },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(stringResource(R.string.shop_buy, price), Modifier.weight(1f, fill = false), style = style, color = BrushyColors.OnYellow, textAlign = TextAlign.Center)
            BrushyIcon(AssetKeys.TOOTH, Modifier.size(20.dp), tint = BrushyColors.OnYellow)
            Text(stringResource(R.string.shop_buy_close), style = style, color = BrushyColors.OnYellow)
        }
    }
}
