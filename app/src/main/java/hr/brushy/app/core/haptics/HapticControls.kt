package hr.brushy.app.core.haptics

import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role

private fun Modifier.pressFeedback(haptics: Haptics, enabled: Boolean, pass: PointerEventPass = PointerEventPass.Main): Modifier {
    if (!enabled) return this
    return pointerInput(haptics, pass) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = true, pass = pass)
            haptics.pressDown()
        }
    }
}

fun Modifier.hapticClickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    onClick: () -> Unit,
) = composed {
    hapticClickable(null, LocalIndication.current, enabled, onClickLabel, role, onClick = onClick)
}

fun Modifier.hapticClickable(
    interactionSource: MutableInteractionSource?,
    indication: Indication?,
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    selected: Boolean = false,
    onClick: () -> Unit,
) = composed {
    val haptics = LocalHaptics.current
    val source = interactionSource ?: remember { MutableInteractionSource() }
    // The click fires only for accepted releases, and also handles TalkBack activation.
    clickable(source, indication, enabled, onClickLabel, role) {
        if (role != Role.Tab) haptics.pressUp()
        else if (!selected) haptics.play(HapticPattern.TAB)
        onClick()
    }.pressFeedback(haptics, enabled && role != Role.Tab)
}

fun Modifier.hapticSelectable(selected: Boolean, role: Role, onClick: () -> Unit) = composed {
    val haptics = LocalHaptics.current
    val source = remember { MutableInteractionSource() }
    selectable(selected, source, LocalIndication.current, role = role) {
        if (role != Role.Tab) haptics.pressUp()
        else if (!selected) haptics.play(HapticPattern.TAB)
        onClick()
    }.pressFeedback(haptics, enabled = role != Role.Tab)
}

fun Modifier.hapticToggleable(
    value: Boolean,
    enabled: Boolean = true,
    role: Role,
    onValueChange: (Boolean) -> Unit,
) = composed {
    val haptics = LocalHaptics.current
    val source = remember { MutableInteractionSource() }
    toggleable(value, source, LocalIndication.current, enabled, role) {
        // The toggle pattern is the release; a KEY_UP right before it would be cut off by it.
        haptics.play(if (it) HapticPattern.TOGGLE_ON else HapticPattern.TOGGLE_OFF)
        onValueChange(it)
    }.pressFeedback(haptics, enabled)
}

@Composable
fun HapticTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val haptics = LocalHaptics.current
    TextButton(
        onClick = { haptics.pressUp(); onClick() },
        modifier = modifier.pressFeedback(haptics, enabled, PointerEventPass.Initial),
        enabled = enabled,
        content = content,
    )
}


// Celebration backgrounds mirror a visible button without merging the screen's semantics.
fun Modifier.hapticTap(onTap: () -> Unit) = composed {
    val haptics = LocalHaptics.current
    val currentTap = rememberUpdatedState(onTap)
    pointerInput(haptics) {
        detectTapGestures(
            onPress = { haptics.pressDown() },
            onTap = {
                haptics.pressUp()
                currentTap.value()
            },
        )
    }
}
