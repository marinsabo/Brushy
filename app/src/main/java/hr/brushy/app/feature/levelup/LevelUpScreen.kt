package hr.brushy.app.feature.levelup

import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.feature.timer.rememberRewardAnimation
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.R
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.domain.mascot.LevelRules
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.feature.streak.CelebrationButton
import hr.brushy.app.feature.streak.CelebrationLayout
import hr.brushy.app.feature.streak.DaysCard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** The child's current look, so the new form is shown with the equipped cosmetics. */
class LevelUpViewModel(look: Flow<MascotLook>) : ViewModel() {
    val look: StateFlow<MascotLook?> = look.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

/**
 * "NOVA RAZINA!" (PRODUCT_SPEC §9, streak-screen layout): the new Brushy form, "Razina N",
 * "NASTAVI". [golden] = the permanent golden-Brushy unlock at a 66-day streak ("ZLATNI BRUSHY!").
 */
@Composable
fun LevelUpScreen(level: Int, onContinue: () -> Unit, golden: Boolean = false, calm: Boolean = false) {
    val container = LocalAppContainer.current
    val vm: LevelUpViewModel = viewModel(factory = container.vmFactory { LevelUpViewModel(mascotRepository.look) })
    val look by vm.look.collectAsStateWithLifecycle()
    val haptics = LocalHaptics.current
    val proceed = { haptics.cancel(); onContinue() }
    BackHandler(onBack = proceed)
    val feedback = RewardFeedback(RewardEvent.LEVEL_UP, calm)
    val animate = rememberRewardAnimation(feedback)
    LevelUpContent(level, golden, look?.loadout ?: Loadout(), proceed, animate, feedback)
}

/** Stateless level-up celebration (screenshot tests drive it directly). */
@Composable
fun LevelUpContent(level: Int, golden: Boolean, loadout: Loadout, onContinue: () -> Unit, animate: Boolean = true, feedback: RewardFeedback? = null) {
    CelebrationLayout(
        title = stringResource(if (golden) R.string.levelup_golden_title else R.string.levelup_title),
        mascot = { MascotRenderer(MascotForm.of(level, golden), it, loadout, animateEffects = animate) },
        confetti = true,
        onTap = onContinue,
        animate = animate,
        feedback = feedback,
    ) {
        if (golden) {
            DaysCard(LevelRules.GOLDEN_STREAK, active = true)
        } else {
            BrushyCard(Modifier.fillMaxWidth().height(94.dp), elevation = 3.dp) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.levelup_level, level), style = BrushyType.Numeric.copy(fontSize = 44.sp, lineHeight = 50.sp), color = BrushyColors.TextPrimary)
                }
            }
        }
        Spacer(Modifier.height(124.dp))
        CelebrationButton(stringResource(R.string.levelup_continue), onContinue)
        Spacer(Modifier.height(42.dp))
    }
}
