package hr.brushy.app.ui

import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.BrushyApp
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.ui.components.BottomNavBar
import hr.brushy.app.core.ui.components.BottomTab
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.domain.parent.CalendarDay
import hr.brushy.app.domain.parent.DayRing
import hr.brushy.app.feature.lab.LabOutcome
import hr.brushy.app.feature.lab.LabSearchContent
import hr.brushy.app.feature.lab.LabUiState
import hr.brushy.app.feature.parent.CalendarCard
import hr.brushy.app.feature.parent.ParentPanelState
import hr.brushy.app.feature.quiz.AnswerPhase
import hr.brushy.app.feature.quiz.QuizSessionContent
import hr.brushy.app.feature.quiz.QuizSessionUiState
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.domain.reward.RewardFeedback
import hr.brushy.app.feature.timer.rememberRewardAnimation
import hr.brushy.app.feature.timer.TimerEndScreen
import hr.brushy.app.feature.timer.BrushingEnding
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.YearMonth

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h806dp-xhdpi")
class UXAuditTest {
    @get:Rule val compose = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test fun calendarReservesTheSameHeightBeforeAndAfterLoading() {
        val month = YearMonth.of(2026, 12)
        var state by mutableStateOf(ParentPanelState(month, month, month))
        compose.setContent {
            BrushyTheme {
                Column {
                    CalendarCard(state) {}
                    Text("Below calendar")
                }
            }
        }
        val below = compose.onNodeWithText("Below calendar")
        val initialTop = below.getUnclippedBoundsInRoot().top
        compose.runOnIdle {
            state = state.copy(days = (1..month.lengthOfMonth()).map {
                CalendarDay(month.atDay(it), 0, DayRing.RED, false)
            })
        }
        assertEquals(initialTop, below.getUnclippedBoundsInRoot().top)
        val day = compose.onNodeWithContentDescription("1. prosinca, ${context.getString(R.string.cd_day_missed)}")
            .getUnclippedBoundsInRoot()
        assertTrue(day.right - day.left >= 48.dp)
        assertTrue(day.bottom - day.top >= 48.dp)
    }

    @Test fun calendarAlignsSixWeekMonthAndKeepsMissedDaysSelectable() {
        val month = YearMonth.of(2026, 8)
        val missed = context.getString(R.string.cd_day_missed)
        val days = (1..month.lengthOfMonth()).map { CalendarDay(month.atDay(it), 0, DayRing.RED, false) }
        var selected: LocalDate? = null
        compose.setContent {
            AtFontScale(2f) {
                CalendarCard(ParentPanelState(month, month, month, days)) { selected = it.date }
            }
        }

        val firstSaturday = compose.onNodeWithContentDescription("1. kolovoza, $missed").getUnclippedBoundsInRoot()
        val secondSaturday = compose.onNodeWithContentDescription("8. kolovoza, $missed").getUnclippedBoundsInRoot()
        val monday = compose.onNodeWithContentDescription(context.resources.getStringArray(R.array.cd_weekdays)[0])
            .getUnclippedBoundsInRoot()
        val lastDay = compose.onNodeWithContentDescription("31. kolovoza, $missed")
        assertEquals(firstSaturday.left, secondSaturday.left)
        assertEquals(monday.left, lastDay.getUnclippedBoundsInRoot().left)
        lastDay.assertIsDisplayed().performClick()
        assertEquals(month.atEndOfMonth(), selected)
    }

    @Test fun labScrollsToTheOutcomeAfterTypingAndSearching() {
        var state by mutableStateOf(LabUiState())
        compose.setContent {
            AtFontScale(2f) {
                Box(Modifier.fillMaxSize()) {
                    LabSearchContent(
                        state, {},
                        onQueryChange = { state = state.copy(query = it) },
                        onSearch = { if (state.query == "kamen") state = state.copy(outcome = LabOutcome.NotFound) },
                        onCategory = {}, onChoose = {}, onFactTap = {},
                    )
                    BottomNavBar(BottomTab.Lab, {}, Modifier.align(Alignment.BottomCenter))
                }
            }
        }
        compose.onNodeWithContentDescription(context.getString(R.string.cd_lab_food_field))
            .performScrollTo().performTextInput("kamen")
        compose.onNodeWithText(context.getString(R.string.lab_search)).performScrollTo().performClick()
        val outcome = compose.onNodeWithText(context.getString(R.string.lab_not_found))
            .assertIsDisplayed().getUnclippedBoundsInRoot()
        val toothbrush = compose.onNodeWithContentDescription(context.getString(R.string.cd_nav_timer), useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertTrue(outcome.bottom < toothbrush.top)
    }

    @Test fun headerKeepsItsToothIconClearOfTheAvatarAtLargeFontScale() {
        compose.setContent {
            AtFontScale(2f) {
                DashboardHeader(streak = 3, balance = 10_000, avatarSize = 118.dp) {
                    Box(Modifier.size(100.dp)) { Text("Avatar") }
                }
            }
        }
        val icon = compose.onNodeWithContentDescription(context.getString(R.string.cd_zubici)).getUnclippedBoundsInRoot()
        val avatar = compose.onNodeWithText("Avatar").getUnclippedBoundsInRoot()
        assertEquals(38.dp, icon.right - icon.left)
        assertTrue(icon.left > avatar.right)
        compose.onNodeWithText("10000").assertIsDisplayed()
    }

    @Test fun closingTheQuizAsksBeforeQuitting() {
        var state by mutableStateOf(QuizSessionUiState(questions = questions()))
        var quits = 0
        var confirming by mutableStateOf(false)
        compose.setContent {
            BrushyTheme {
                QuizSessionContent(
                    state, 0, 0, {}, {},
                    onPause = { state = state.copy(paused = true) },
                    onResume = { state = state.copy(paused = false); confirming = false },
                    onQuit = { quits++ },
                    onRequestExit = { state = state.copy(paused = true); confirming = true },
                    confirmExit = confirming,
                )
            }
        }
        compose.onNodeWithContentDescription(context.getString(R.string.cd_close)).performClick()
        compose.onNodeWithText(context.getString(R.string.quiz_confirm_exit)).assertIsDisplayed()
        assertEquals(0, quits)
        compose.onNodeWithText(context.getString(R.string.quiz_pause_exit)).performClick()
        assertEquals(1, quits)
    }

    @Test fun rewardedAnswerScrollsThePillAboveTheQuizControls() {
        val question = questions().first()
        compose.setContent {
            AtFontScale(1.35f) {
                QuizSessionContent(
                    QuizSessionUiState(listOf(question), phase = AnswerPhase.CORRECT, chosen = question.correct, rewardPill = true),
                    0, 0, {}, {}, {}, {}, {},
                )
            }
        }
        val reward = compose.onNodeWithText("+5").assertIsDisplayed().getUnclippedBoundsInRoot()
        val close = compose.onNodeWithContentDescription(context.getString(R.string.cd_close)).getUnclippedBoundsInRoot()
        assertTrue(reward.bottom <= close.top)
    }

    @Test fun timerEndWaitsForContinueWithReward() = checkTimerEnd(100)

    @Test fun timerEndWaitsForContinueWithoutReward() = checkTimerEnd(0)

    @Test fun timerEndOffersOneActionAndOnlyAdvancesOnce() {
        var continuations = 0
        showTimerEnd(100) { continuations++ }
        skipSpitCard()

        compose.onNodeWithContentDescription(context.getString(R.string.cd_timer_quit), useUnmergedTree = true)
            .assertDoesNotExist()
        compose.onNodeWithContentDescription(context.getString(R.string.cd_timer_pause), useUnmergedTree = true)
            .assertDoesNotExist()
        compose.onNode(hasClickAction()).performClick()
        compose.mainClock.advanceTimeBy(3_000)
        compose.runOnIdle { assertEquals(1, continuations) }
    }

    private fun checkTimerEnd(coins: Int) {
        var continuations = 0
        showTimerEnd(coins) { continuations++ }
        skipSpitCard()
        compose.mainClock.advanceTimeBy(10_000)
        compose.runOnIdle { assertEquals(0, continuations) }
        compose.onNodeWithText(context.getString(R.string.streak_continue)).performClick()
        compose.runOnIdle { assertEquals(1, continuations) }
    }

    @Test fun systemAnimationSettingUsesStaticRewardFeedback() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        val container = ApplicationProvider.getApplicationContext<BrushyApp>().container
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                val animate = rememberRewardAnimation(RewardFeedback(RewardEvent.CORRECT_ANSWER))
                Text(if (animate) "Animated" else "Static")
            }
        }
        compose.onNodeWithText("Static").assertIsDisplayed()
    }

    @Test fun eveningBravoSaysGoodNightWithOneButton() {
        var continuations = 0
        showTimerEnd(100, BrushingEnding.BEDTIME) { continuations++ }
        skipSpitCard()
        compose.onNodeWithText(context.getString(R.string.timer_bedtime_water)).assertExists()
        compose.onNodeWithText(context.getString(R.string.streak_continue)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.timer_goodnight)).performClick()
        compose.runOnIdle { assertEquals(1, continuations) }
    }

    @Test fun spitCardAutoAdvancesOnceWithReducedMotion() {
        val scale = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        try {
            compose.mainClock.autoAdvance = false
            showTimerEnd(100, fontScale = 1.35f) { error("BRAVO should wait for its button") }
            val reminder = compose.onNodeWithText(context.getString(R.string.timer_spit_reminder))
            reminder.assertIsDisplayed()
            compose.mainClock.advanceTimeBy(2_900)
            reminder.assertIsDisplayed()
            compose.mainClock.advanceTimeBy(200)
            reminder.assertDoesNotExist()
            compose.onNodeWithText("+100", useUnmergedTree = true).assertExists()
            compose.onNodeWithText(context.getString(R.string.timer_bravo)).assertIsDisplayed()
            compose.mainClock.advanceTimeBy(3_000)
            reminder.assertDoesNotExist()
            compose.onNodeWithText(context.getString(R.string.timer_bedtime_water)).assertDoesNotExist()
        } finally {
            Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, scale)
        }
    }

    @Test fun tappingOutsideSpitCardSkipsItAndAfternoonBravoOmitsWaterLine() {
        showTimerEnd(100, BrushingEnding.AFTERNOON) { error("BRAVO should wait for its button") }
        compose.onNodeWithText(context.getString(R.string.timer_spit_reminder)).assertIsDisplayed()
        compose.onRoot().performTouchInput { click(Offset(center.x, height * 0.15f)) }
        compose.onNodeWithText(context.getString(R.string.timer_spit_reminder)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.timer_bravo)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.timer_bedtime_water)).assertDoesNotExist()
    }

    private fun skipSpitCard() {
        compose.onNode(hasClickAction()).performClick()
    }

    @Composable
    private fun AtFontScale(scale: Float, content: @Composable () -> Unit) {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
            BrushyTheme(content = content)
        }
    }

    private fun questions() = ContentLoader({ context.assets.open("content/$it") })
        .quiz.chapters.first().levels.first().questions

    private fun showTimerEnd(coins: Int, ending: BrushingEnding = BrushingEnding.MORNING, fontScale: Float = 1f, onContinue: () -> Unit) {
        val container = ApplicationProvider.getApplicationContext<BrushyApp>().container
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                AtFontScale(fontScale) { TimerEndScreen(coins, ending = ending, onContinue = onContinue) }
            }
        }
    }
}
