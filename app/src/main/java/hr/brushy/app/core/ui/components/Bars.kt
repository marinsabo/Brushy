package hr.brushy.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyDimens
import hr.brushy.app.core.ui.theme.pressScale
import hr.brushy.app.core.ui.theme.tick

/**
 * Child-area top bar (DESIGN_SPEC §2.1): cyan, X on the left (→ Dashboard), Zubići chip on the
 * right. Draws behind the status bar (edge-to-edge).
 */
@Composable
fun ChildTopBar(balance: Int, onClose: () -> Unit, modifier: Modifier = Modifier, onBalanceClick: (() -> Unit)? = null) {
    Box(modifier.fillMaxWidth().background(BrushyColors.Cyan).windowInsetsPadding(WindowInsets.statusBars)) {
        Row(
            Modifier.fillMaxWidth().height(BrushyDimens.TopBarHeight + 8.dp).padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val closeInteraction = remember { MutableInteractionSource() }
            val haptics = LocalHapticFeedback.current
            Box(
                Modifier.size(BrushyDimens.MinTouch).pressScale(closeInteraction, 0.88f).clip(CircleShape)
                    .clickable(closeInteraction, indication = null, role = Role.Button) { haptics.tick(); onClose() },
                contentAlignment = Alignment.Center,
            ) { BrushyIcon(AssetKeys.CLOSE, Modifier.size(30.dp), stringResource(R.string.cd_close), tint = BrushyColors.Icon) }
            ZubiciChip(balance, Modifier.padding(end = 4.dp), onBalanceClick)
        }
    }
}

/**
 * Dashboard / quiz-session header (DESIGN_SPEC §2.2): cyan band with the streak chip (left) and
 * Zubići chip (right). With [avatar] (dashboard only) a 110 dp ringed circle overlaps the band and
 * the content below; the composable's height includes that overlap.
 */
@Composable
fun DashboardHeader(
    streak: Int,
    balance: Int,
    modifier: Modifier = Modifier,
    onStreakClick: (() -> Unit)? = null,
    onBalanceClick: (() -> Unit)? = null,
    /** Extra modifiers for the chips / avatar (e.g. tutorial spotlight anchors). */
    streakChipModifier: Modifier = Modifier,
    balanceChipModifier: Modifier = Modifier,
    avatarModifier: Modifier = Modifier,
    bandHeight: Dp = BrushyDimens.HeaderBandHeight + 8.dp,
    avatarSize: Dp = BrushyDimens.AvatarSize,
    avatar: (@Composable BoxScope.() -> Unit)? = null,
) {
    Box(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().background(BrushyColors.Cyan).windowInsetsPadding(WindowInsets.statusBars).height(bandHeight)) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StreakChip(streak, streakChipModifier, onClick = onStreakClick)
                ZubiciChip(balance, balanceChipModifier, onClick = onBalanceClick)
            }
        }
        if (avatar != null) {
            Box(Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars).padding(top = 6.dp)) {
                AvatarCircle(avatarModifier, size = avatarSize, content = avatar)
            }
            // Reserve the overlap so following content starts below the avatar.
            Box(Modifier.windowInsetsPadding(WindowInsets.statusBars).height(6.dp + avatarSize + 4.dp))
        }
    }
}

/** White ring + cyan outer ring around a mascot crop (dashboard avatar). */
@Composable
fun AvatarCircle(modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = BrushyDimens.AvatarSize, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier
            .size(size)
            .shadow(6.dp, CircleShape)
            .background(BrushyColors.Cyan, CircleShape)
            .padding(3.dp)
            .background(BrushyColors.White, CircleShape)
            .padding(4.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(BrushyColors.White, BrushyColors.CyanLight))),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** Bottom-nav slots in design order (DESIGN_SPEC §2.3). */
enum class BottomTab(val iconKey: String) {
    Lab(AssetKeys.NAV_LAB),
    Quiz(AssetKeys.NAV_QUIZ),
    Timer(AssetKeys.NAV_TIMER),
    Shop(AssetKeys.NAV_SHOP),
    Parent(AssetKeys.NAV_PARENT),
}

/**
 * Child-area bottom bar: light-cyan bar, icons only, and a yellow 3D toothbrush button
 * protruding above it. Total height = protrusion + bar + navigation-bar inset; place it at
 * the bottom of a Box and give content `bottomBarContentPadding` of bottom padding.
 */
@Composable
fun BottomNavBar(selected: BottomTab?, onSelect: (BottomTab) -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    val descriptions = mapOf(
        BottomTab.Lab to stringResource(R.string.cd_nav_lab),
        BottomTab.Quiz to stringResource(R.string.cd_nav_quiz),
        BottomTab.Timer to stringResource(R.string.cd_nav_timer),
        BottomTab.Shop to stringResource(R.string.cd_nav_shop),
        BottomTab.Parent to stringResource(R.string.cd_nav_parent),
    )
    Box(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .padding(top = BrushyDimens.CenterButtonProtrusion)
                .fillMaxWidth()
                .background(BrushyColors.CyanLight)
                .drawBehind {
                    drawLine(BrushyColors.BrushyBlue.copy(alpha = 0.35f), Offset.Zero, Offset(size.width, 0f), 1.dp.toPx())
                },
        ) {
            Row(Modifier.fillMaxWidth().height(BrushyDimens.BottomBarHeight).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                BottomTab.entries.forEach { tab ->
                    if (tab == BottomTab.Timer) {
                        Spacer(Modifier.weight(1.8f))
                    } else {
                        val tabInteraction = remember { MutableInteractionSource() }
                        Box(
                            Modifier
                                .weight(1f)
                                .height(BrushyDimens.BottomBarHeight)
                                .semantics { this.selected = tab == selected }
                                .pressScale(tabInteraction, 0.9f)
                                .clickable(tabInteraction, indication = null, role = Role.Tab) { haptics.tick(); onSelect(tab) },
                            contentAlignment = Alignment.Center,
                        ) {
                            val opacity = if (tab == BottomTab.Parent) 0.6f else 1f
                            BrushyIcon(tab.iconKey, Modifier.size(46.dp).alpha(opacity), descriptions[tab])
                        }
                    }
                }
            }
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
        BrushyRoundButton(
            onClick = { onSelect(BottomTab.Timer) },
            modifier = Modifier.align(Alignment.TopCenter).semantics { this.selected = selected == BottomTab.Timer },
            variant = ButtonVariant.Yellow,
            diameter = BrushyDimens.CenterButtonSize,
        ) {
            Box(Modifier.fillMaxSize().padding(3.dp).border(2.dp, BrushyColors.White, CircleShape), contentAlignment = Alignment.Center) {
                BrushyIcon(BottomTab.Timer.iconKey, Modifier.size(76.dp), descriptions[BottomTab.Timer])
            }
        }
    }
}

/** Bottom padding screens with [BottomNavBar] should leave for their scrollable content. */
val bottomBarContentPadding = BrushyDimens.BottomBarHeight + BrushyDimens.CenterButtonProtrusion
