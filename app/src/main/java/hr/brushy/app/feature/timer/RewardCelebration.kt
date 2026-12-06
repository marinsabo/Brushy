package hr.brushy.app.feature.timer

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.core.haptics.HapticMood
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.core.haptics.toPattern
import hr.brushy.app.core.ui.mascot.systemRemovesAnimations
import hr.brushy.app.core.audio.UiSound
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.domain.reward.RewardIntensity
import kotlinx.coroutines.isActive
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
internal fun rememberRewardAnimation(
    feedback: RewardFeedback,
    enabled: Boolean = true,
    skipped: Boolean = false,
    playSound: Boolean = true,
    withCountUp: Boolean = false,
): Boolean {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    val haptics = LocalHaptics.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var started by rememberSaveable { mutableStateOf(false) }
    var finished by rememberSaveable { mutableStateOf(false) }
    val removeAnimations = systemRemovesAnimations()
    LaunchedEffect(enabled, skipped, lifecycle) {
        if (!enabled || skipped || started) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (started) return@repeatOnLifecycle
            started = true
            try {
                if (playSound) {
                    val moment = feedback.event.uiSound()
                    if (moment != null) container.uiSounds.play(moment, feedback.bedtime)
                    // Outside the timeout: the milestone jingle rings slightly longer than the animation.
                    else launch { AudioCuePlayer(context, container.clock, container.settingsRepository, container.uiSounds).playReward(feedback) }
                }
                withTimeoutOrNull(feedback.durationMillis.toLong()) {
                    haptics.play(feedback.event.toPattern(),
                        mood = HapticMood.EVENING.takeIf { feedback.bedtime }, withCountUp = withCountUp)
                    delay(feedback.durationMillis.toLong())
                }
            } finally {
                if (!coroutineContext.isActive && feedback.event.intensity != RewardIntensity.LIGHT) haptics.cancel()
                finished = true
            }
        }
    }
    return enabled && !skipped && !finished && feedback.animate(removeAnimations)
}

/** Small moments get a short pooled sound; brushing and milestones keep the longer jingles. */
private fun RewardEvent.uiSound() = when (this) {
    RewardEvent.CORRECT_ANSWER -> UiSound.QUIZ_CORRECT
    RewardEvent.PURCHASE -> UiSound.PURCHASE
    RewardEvent.EQUIP -> UiSound.EQUIP
    else -> null
}
