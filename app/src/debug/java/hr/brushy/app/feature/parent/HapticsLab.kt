package hr.brushy.app.feature.parent

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import hr.brushy.app.R
import hr.brushy.app.core.haptics.AndroidHaptics
import hr.brushy.app.core.haptics.HapticMood
import hr.brushy.app.core.haptics.HapticPattern
import hr.brushy.app.core.haptics.HapticTextButton
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.core.ui.theme.rememberCountUp

@Composable
internal fun HapticsLabEntry() {
    val haptics = LocalHaptics.current as? AndroidHaptics ?: return
    var open by remember { mutableStateOf(false) }
    var evening by remember { mutableStateOf(false) }
    var forceView by remember { mutableStateOf(false) }
    val mood = if (evening) HapticMood.EVENING else HapticMood.NORMAL
    val close = { haptics.cancel(); open = false }
    HapticTextButton(onClick = { open = true }, modifier = Modifier.heightIn(min = 48.dp)) {
        Text(stringResource(R.string.parent_haptics_lab))
    }
    if (!open) return
    AlertDialog(
        onDismissRequest = close,
        properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
        title = { Text(stringResource(R.string.parent_haptics_lab)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(haptics.diagnostics())
                ParentSwitch(R.string.parent_haptics_lab_evening, evening, { evening = it })
                ParentSwitch(R.string.parent_haptics_lab_view, forceView, { forceView = it })
                var sample by remember { mutableStateOf(false) }
                HapticTextButton(onClick = { sample = !sample }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.parent_haptics_lab_count))
                }
                if (sample) Text("+${rememberCountUp(40, mood = mood)}")
                HapticPattern.entries.forEach { pattern ->
                    HapticTextButton(
                        onClick = { haptics.play(pattern, 0.5f, mood, bar = false, forceView = forceView) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("${pattern.name} · ${haptics.tier(pattern, mood)}")
                    }
                }
            }
        },
        confirmButton = {
            HapticTextButton(onClick = close, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.parent_cancel))
            }
        },
    )
}
