package hr.brushy.app.feature.timer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import hr.brushy.app.LocalAppContainer

/**
 * Brushy reads [line] aloud once when it appears; leaving the screen or changing [line] stops it.
 * Silent when the recording is missing or the parent turned sound or voice off.
 */
@Composable
fun SayOnce(line: VoiceLine?) {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    LaunchedEffect(line) {
        if (line != null) AudioCuePlayer(context, container.clock, container.settingsRepository).say(line)
    }
}
