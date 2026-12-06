package hr.brushy.app.core.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import hr.brushy.app.core.haptics.hapticClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType

/**
 * Translucent pill used on cyan bars (DESIGN_SPEC §1.3 "Chips in headers") and for the timer's
 * "+25" chip. [onClick] null → not clickable.
 */
@Composable
fun PillChip(
    modifier: Modifier = Modifier,
    fill: Color = BrushyColors.White.copy(alpha = 0.32f),
    borderColor: Color = BrushyColors.White.copy(alpha = 0.75f),
    onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(start = 12.dp, end = 18.dp, top = 4.dp, bottom = 4.dp),
    spacing: Dp = 10.dp,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .background(fill, BrushyShapes.Pill)
            .border(1.5.dp, borderColor, BrushyShapes.Pill)
            .then(if (onClick != null) Modifier.hapticClickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(padding),
        horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Icon + bold number chip. */
@Composable
fun ValueChip(
    iconKey: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = BrushyColors.OnCyan,
    contentDescription: String? = null,
    onClick: (() -> Unit)? = null,
) {
    // A long value tightens the pill so the number keeps clear of its rounded end.
    val compact = value.length >= 3
    PillChip(
        modifier,
        onClick = onClick,
        padding = if (compact) PaddingValues(start = 2.dp, end = 10.dp, top = 4.dp, bottom = 4.dp) else PaddingValues(start = 12.dp, end = 18.dp, top = 4.dp, bottom = 4.dp),
        spacing = if (compact) 2.dp else 10.dp,
    ) {
        BrushyIcon(iconKey, Modifier.size(38.dp), contentDescription)
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, minOf(density.fontScale, 1.3f))) {
            Text(
                value,
                style = BrushyType.Label.copy(fontSize = (if (compact) minOf(18, 60 / value.length) else 21).sp),
                color = valueColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/** Header ⚡ chip with the current streak. */
@Composable
fun StreakChip(streak: Int, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) =
    ValueChip(AssetKeys.STREAK, streak.toString(), modifier, contentDescription = stringResource(R.string.cd_streak), onClick = onClick)

/** Header 🦷 chip with the Zubići balance; tapping opens the Store. */
@Composable
fun ZubiciChip(balance: Int, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) =
    ValueChip(AssetKeys.ZUBICI, balance.toString(), modifier, contentDescription = stringResource(R.string.cd_zubici), onClick = onClick)

/** Reward amount "+40" / "+100" with the sparkle tooth (task rows, timer chip, result cards). */
@Composable
fun RewardAmount(amount: Int, modifier: Modifier = Modifier, iconSize: Int = 26, fontSize: Int = 18) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        BrushyIcon(AssetKeys.ZUBICI, Modifier.size(iconSize.dp))
        Text("+$amount", style = BrushyType.Label.copy(fontSize = fontSize.sp), color = BrushyColors.RewardText)
    }
}
