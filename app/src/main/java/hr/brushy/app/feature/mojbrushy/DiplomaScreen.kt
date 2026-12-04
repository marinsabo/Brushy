package hr.brushy.app.feature.mojbrushy

import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.feature.timer.rememberRewardAnimation
import hr.brushy.app.core.ui.mascot.MascotRenderer
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.R
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.mascot.MascotMood
import hr.brushy.app.feature.streak.CelebrationButton
import hr.brushy.app.feature.streak.CelebrationLayout

/** The diploma at 66 brushed days (PRODUCT_SPEC §9a), shown once after BRAVO and again from Moj Brushy. */
@Composable
fun DiplomaScreen(replay: Boolean = false, calm: Boolean = false, onContinue: () -> Unit) {
    val container = LocalAppContainer.current
    val child by container.profileRepository.profile.collectAsStateWithLifecycle(initialValue = null)
    val haptics = LocalHaptics.current
    val proceed = { haptics.cancel(); onContinue() }
    BackHandler(onBack = proceed)
    val feedback = RewardFeedback(RewardEvent.DIPLOMA, calm)
    val animate = rememberRewardAnimation(feedback, enabled = !replay)
    DiplomaContent(child?.name.orEmpty(), proceed, animate, feedback)
}

@Composable
fun DiplomaContent(name: String, onContinue: () -> Unit, animate: Boolean = true, feedback: RewardFeedback? = null) {
    CelebrationLayout(
        title = stringResource(R.string.diploma_title),
        mascot = { MascotRenderer(modifier = it, mood = MascotMood.EXCITED, animateEffects = animate) },
        confetti = true,
        animate = animate,
        onTap = onContinue,
        feedback = feedback,
    ) {
        BrushyCard(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}
                .border(4.dp, BrushyColors.Yellow, BrushyShapes.Card),
            elevation = 4.dp,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.diploma_heading), style = BrushyType.Headline, color = BrushyColors.RewardText)
            Text(stringResource(R.string.diploma_for), style = BrushyType.Body, color = BrushyColors.TextSecondary)
            Text(name, style = BrushyType.Title.copy(fontSize = 26.sp), textAlign = TextAlign.Center)
            Text(stringResource(R.string.diploma_reason), style = BrushyType.Label, textAlign = TextAlign.Center)
            Text("🏅", Modifier.padding(top = 4.dp), fontSize = 30.sp)
            Text(stringResource(R.string.diploma_signed), style = BrushyType.Caption, color = BrushyColors.TextSecondary)
        }
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.diploma_message), style = BrushyType.Label, color = BrushyColors.OnCyan, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        CelebrationButton(stringResource(R.string.diploma_continue), onContinue)
        Spacer(Modifier.height(24.dp))
    }
}
