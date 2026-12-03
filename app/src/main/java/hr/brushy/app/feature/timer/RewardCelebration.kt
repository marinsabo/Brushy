package hr.brushy.app.feature.timer

import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.core.ui.theme.tick
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.domain.reward.RewardIntensity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
internal fun rememberRewardAnimation(
    feedback: RewardFeedback,
    enabled: Boolean = true,
    skipped: Boolean = false,
    playSound: Boolean = true,
): Boolean {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = LocalHapticFeedback.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var started by rememberSaveable { mutableStateOf(false) }
    var finished by rememberSaveable { mutableStateOf(false) }
    val removeAnimations = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    LaunchedEffect(enabled, skipped, lifecycle) {
        if (!enabled || skipped || started) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (started) return@repeatOnLifecycle
            started = true
            try {
                withTimeoutOrNull(feedback.durationMillis.toLong()) {
                    if (playSound) {
                        launch { AudioCuePlayer(context, container.clock, container.settingsRepository).playReward(feedback) }
                    }
                    haptics.tick()
                    if (!feedback.bedtime && feedback.event.intensity != RewardIntensity.LIGHT) {
                        delay(105)
                        val confirm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            HapticFeedbackConstants.CONFIRM
                        } else HapticFeedbackConstants.LONG_PRESS
                        view.performHapticFeedback(confirm)
                        if (feedback.event.intensity == RewardIntensity.MILESTONE) {
                            delay(120)
                            haptics.tick()
                        }
                    }
                    delay(feedback.durationMillis.toLong())
                }
            } finally {
                finished = true
            }
        }
    }
    return enabled && !skipped && !finished && feedback.animate(removeAnimations)
}
