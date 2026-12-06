package hr.brushy.app.feature.timer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.core.audio.UiSound

/**
 * Brushy reads [line] aloud once when it appears, after the sound [before] if given; leaving the screen or
 * changing [line] stops it. Silent when the recording is missing or the parent turned sound or voice off.
 */
@Composable
fun SayOnce(line: VoiceLine?, before: UiSound? = null) {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    LaunchedEffect(line) {
        if (line == null) return@LaunchedEffect
        val player = AudioCuePlayer(context, container.clock, container.settingsRepository, container.uiSounds)
        if (before != null) player.say(before, line) else player.say(line)
    }
}
