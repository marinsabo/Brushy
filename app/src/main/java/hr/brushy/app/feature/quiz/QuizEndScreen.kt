package hr.brushy.app.feature.quiz

import hr.brushy.app.core.ui.theme.rememberCountUp
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.feature.timer.rememberRewardAnimation
import hr.brushy.app.data.repo.QuizRepository
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import hr.brushy.app.core.haptics.hapticTap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.components.Brushy3DSurface
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.CheckMark
import hr.brushy.app.core.ui.components.Confetti
import hr.brushy.app.feature.streak.rememberBurstDone
import hr.brushy.app.feature.streak.wornCelebrationPiece
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.core.ui.theme.LargeTextAsIs
import hr.brushy.app.domain.mascot.MascotMood
import hr.brushy.app.domain.quiz.QuizScoring
import hr.brushy.app.domain.quiz.QuizVerdict

/** Quiz end (DESIGN_SPEC §3.17, PRODUCT_SPEC §7 texts). The level was already credited by the session. */
@Composable
fun QuizEndScreen(levelId: String, correct: Int, total: Int, coinsEarned: Int, onContinue: () -> Unit) {
    val container = LocalAppContainer.current
    val balance by container.economyRepository.balance.collectAsState(initial = 0)
    val streak by container.brushingRepository.streak.collectAsState(initial = null)
    val haptics = LocalHaptics.current
    // The coins are heard landing in the Zubići chip of the next screen, after the jingle (rememberCoinArrival).
    val proceed = { haptics.cancel(); container.arrivingCoins.value = coinsEarned; onContinue() }
    BackHandler(onBack = proceed)
    val feedback = RewardFeedback(
        if (levelId.startsWith(QuizRepository.DAILY_PREFIX)) RewardEvent.DAILY_QUIZ else RewardEvent.QUIZ_LEVEL,
    )
    val animate = rememberRewardAnimation(feedback, withCountUp = coinsEarned > 0)
    // The header shows the balance before this quiz; the coins land in it on the next screen.
    QuizEndContent(correct, total, coinsEarned, streak?.current ?: 0, (balance - coinsEarned).coerceAtLeast(0), proceed, animate, feedback)
}

@Composable
fun QuizEndContent(correct: Int, total: Int, coinsEarned: Int, streak: Int, balance: Int, onContinue: () -> Unit, animate: Boolean = true, feedback: RewardFeedback? = null) {
    val bravo = QuizScoring.isBravo(correct, total)
    val verdict = QuizScoring.verdict(correct, total)
    BoxWithConstraints(Modifier.fillMaxSize().hapticTap(onContinue).background(BrushyColors.White)) {
        Column(Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight), horizontalAlignment = Alignment.CenterHorizontally) {
            DashboardHeader(streak = streak, balance = balance)
            Box(Modifier.fillMaxWidth().height(270.dp), contentAlignment = Alignment.Center) {
                val confetti = bravo || feedback != null
                if (confetti) {
                    Confetti(
                        Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 30.dp), count = feedback?.particles ?: 32,
                        animate = animate, burstMillis = feedback?.durationMillis, piece = wornCelebrationPiece(),
                    )
                }
                // One loud thing at a time: Brushy's effect waits until the burst is over (PRODUCT_SPEC §10).
                val burstDone = rememberBurstDone(animate, if (confetti) feedback?.durationMillis else null)
                MascotRenderer(modifier = Modifier.size(width = 336.dp, height = 248.dp), mood = if (bravo) MascotMood.EXCITED else MascotMood.ENCOURAGING, animateEffects = animate && burstDone)
            }
            Spacer(Modifier.height(48.dp))
            LargeTextAsIs {
                Text(
                    stringResource(if (bravo) R.string.quiz_end_bravo else R.string.quiz_end_good_try),
                    style = BrushyType.Display.copy(fontSize = if (bravo) 44.sp else 36.sp, lineHeight = 50.sp),
                    color = BrushyColors.RewardText,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(48.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                val earnedDescription = stringResource(R.string.cd_streak_earned, coinsEarned)
                ResultCard(stringResource(R.string.quiz_end_zubici), BrushyColors.Yellow, earnedDescription, Modifier.weight(1f)) {
                    BrushyIcon(AssetKeys.ZUBICI, Modifier.size(56.dp))
                    // Silent: the jingle is this screen's sound; the coins are heard landing on the next screen.
                    val earned = rememberCountUp(coinsEarned, animate && feedback != null, sound = false)
                    Text("+$earned", style = BrushyType.Numeric.copy(fontSize = 37.sp, lineHeight = 40.sp), color = BrushyColors.RewardText)
                }
                val (label, color) = when (verdict) {
                    QuizVerdict.GENIUS -> R.string.quiz_end_genius to BrushyColors.Green
                    QuizVerdict.GREAT -> R.string.quiz_end_great to BrushyColors.Green
                    QuizVerdict.TRY_AGAIN -> R.string.quiz_end_try_again to BrushyColors.BrushyBlue
                }
                val scoreDescription = stringResource(R.string.cd_quiz_end_score, correct, total)
                ResultCard(stringResource(label), color, scoreDescription, Modifier.weight(1f)) {
                    if (bravo) {
                        Box(Modifier.size(46.dp).background(Color(0xFF07B58D), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                            CheckMark(Modifier.size(32.dp), BrushyColors.White, strokeFraction = 0.20f)
                        }
                    }
                    Text(
                        stringResource(R.string.quiz_end_score, correct, total),
                        style = BrushyType.Numeric.copy(fontSize = 37.sp, lineHeight = 40.sp),
                        color = BrushyColors.TextPrimary,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(24.dp))
            Brushy3DSurface(
                onContinue,
                BrushyColors.Yellow,
                BrushyColors.YellowShadow,
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).windowInsetsPadding(WindowInsets.navigationBars).padding(bottom = 54.dp),
                edge = 6.dp,
                minHeight = 60.dp,
            ) { Text(stringResource(R.string.quiz_continue), style = BrushyType.Display.copy(fontSize = 30.sp, lineHeight = 34.sp), color = BrushyColors.OnYellow) }
        }
    }
}

private val ResultShape = RoundedCornerShape(20.dp)

/** White card on a coloured header strip ("Zubići" yellow, verdict green). */
@Composable
private fun ResultCard(title: String, color: Color, description: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier
            .shadow(8.dp, ResultShape, ambientColor = Color.Black.copy(alpha = 0.2f), spotColor = Color.Black.copy(alpha = 0.2f))
            .background(color, ResultShape),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            title,
            style = BrushyType.Label.copy(fontSize = 17.sp),
            color = if (color == BrushyColors.Yellow) BrushyColors.OnYellow else BrushyColors.White,
            modifier = Modifier.padding(top = 4.dp, bottom = 5.dp),
        )
        LargeTextAsIs {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 92.dp).background(BrushyColors.White, ResultShape)
                    .clearAndSetSemantics { contentDescription = description },
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) { content() }
        }
    }
}
