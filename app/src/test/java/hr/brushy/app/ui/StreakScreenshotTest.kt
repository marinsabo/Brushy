package hr.brushy.app.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.DayMark.DONE
import hr.brushy.app.domain.streak.DayMark.MISSED
import hr.brushy.app.domain.streak.RepairOption
import hr.brushy.app.feature.levelup.LevelUpContent
import hr.brushy.app.feature.streak.StreakBrokenContent
import hr.brushy.app.feature.streak.StreakExtendedContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Streak screens vs `Streak_extended.webp` / `Streak_broken.webp`, plus the level-up celebration. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h845dp-xhdpi")
class StreakScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val brokenWeek: List<DayMark> = listOf(DONE, DONE, MISSED, DONE, DONE, DONE, MISSED)

    private fun shoot(content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { content() } }
        compose.onRoot().captureRoboImage()
    }

    @Test fun streakExtended() = shoot {
        StreakExtendedContent(4, listOf(DONE, DONE, MISSED, DONE, DONE, DONE, DONE), 100, onContinue = {}, animate = false)
    }

    @Test fun streakBroken() = shoot {
        StreakBrokenContent(0, brokenWeek, RepairOption.Available(200), onRepair = {}, onStartOver = {}, animate = false)
    }

    @Test fun streakBrokenNeedMore() = shoot {
        StreakBrokenContent(0, brokenWeek, RepairOption.NeedMore(150), onRepair = {}, onStartOver = {}, animate = false)
    }

    @Test fun streakBrokenTwoDaysMissed() = shoot {
        StreakBrokenContent(0, listOf(DONE, DONE, DONE, DONE, DONE, MISSED, MISSED), RepairOption.Hidden, onRepair = {}, onStartOver = {}, animate = false)
    }

    @Test fun levelUp() = shoot { LevelUpContent(3, golden = false, loadout = Loadout(), onContinue = {}, animate = false) }

    @Test fun levelUpGolden() = shoot { LevelUpContent(8, golden = true, loadout = Loadout(), onContinue = {}, animate = false) }
}
