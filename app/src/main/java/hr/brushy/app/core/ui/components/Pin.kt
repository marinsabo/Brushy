package hr.brushy.app.core.ui.components

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.tick
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType

/** Four 40 dp outlined circles, filled per entered digit (DESIGN_SPEC §2.5). [error] tints them red. */
@Composable
fun PinDots(filled: Int, modifier: Modifier = Modifier, length: Int = 4, error: Boolean = false) {
    val color = if (error) BrushyColors.Red else BrushyColors.TextPrimary
    val description = stringResource(R.string.cd_pin_entered, filled, length)
    Row(modifier.semantics { contentDescription = description; liveRegion = LiveRegionMode.Polite }, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        repeat(length) { i ->
            Box(
                Modifier
                    .size(40.dp)
                    .border(2.dp, color, CircleShape)
                    .then(if (i < filled) Modifier.background(color, CircleShape) else Modifier),
            )
        }
    }
}

private val PressedKey = Color(0xFFD5DADF)

/**
 * iOS-style numeric keypad (DESIGN_SPEC §2.5): grey panel, white rounded keys 1–9, then empty, 0,
 * ⌫. Used for PINs and the birth year. Extends under the navigation bar.
 */
@Composable
fun PinPad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
    panelColor: Color = BrushyColors.Keypad,
) {
    val haptics = LocalHapticFeedback.current
    Column(
        modifier.fillMaxWidth().background(panelColor).padding(start = 6.dp, end = 6.dp, top = 23.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        listOf("123", "456", "789", " 0<").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                row.forEach { c ->
                    val keyModifier = Modifier.weight(1f).height(52.dp)
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    when (c) {
                        ' ' -> Spacer(keyModifier)
                        '<' -> Box(
                            keyModifier.clip(BrushyShapes.Key).background(if (pressed) BrushyColors.White.copy(alpha = 0.5f) else Color.Transparent)
                                .clickable(interaction, indication = null, role = Role.Button) { haptics.tick(); onBackspace() },
                            contentAlignment = Alignment.Center,
                        ) { BrushyIcon(AssetKeys.BACKSPACE, Modifier.size(28.dp), stringResource(R.string.cd_backspace)) }
                        else -> Box(
                            // Pressed key dims so a child sees the tap even before the dot fills.
                            keyModifier.clip(BrushyShapes.Key).background(if (pressed) PressedKey else BrushyColors.White)
                                .clickable(interaction, indication = null, role = Role.Button) { haptics.tick(); onDigit(c) },
                            contentAlignment = Alignment.Center,
                        ) { Text(c.toString(), style = BrushyType.Body.copy(fontSize = 23.sp, fontWeight = FontWeight.SemiBold)) }
                    }
                }
            }
        }
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}
