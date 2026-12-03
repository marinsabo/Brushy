package hr.brushy.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import java.time.DayOfWeek
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.DayMark.DONE
import hr.brushy.app.domain.streak.DayMark.MISSED
import hr.brushy.app.domain.streak.RepairOption
import hr.brushy.app.feature.levelup.LevelUpContent
import hr.brushy.app.feature.streak.StreakBrokenContent
import hr.brushy.app.feature.streak.BravoContent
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

    @Test fun bravoMorning() = shoot {
        BravoContent(4, 100, "Super jutro! Vidimo se večeras 🌙", "NASTAVI", onContinue = {}, today = {}, animate = false)
    }

    @Test fun bravoBedtimeAlreadyEarned() = shoot {
        BravoContent(4, 0, "Laku noć, Mia! Zubi blistaju ✨", "LAKU NOĆ", onContinue = {}, today = {}, animate = false)
    }

    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun bravoNewStreakLargeText() = shoot {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
            BravoContent(1, 100, "Super jutro! Vidimo se večeras 🌙", "NASTAVI", onContinue = {}, today = {}, newStreak = true, animate = false)
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun bravoLargeText() = shoot {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.35f)) {
            BravoContent(4, 100, "Laku noć, Mia! Zubi blistaju ✨", "LAKU NOĆ", onContinue = {}, today = {}, animate = false)
        }
    }

    @Test fun streakBroken() = shoot {
        StreakBrokenContent(2, brokenWeek, RepairOption.Available(200), DayOfWeek.TUESDAY, onRepair = {}, onStartOver = {}, animate = false)
    }

    @Test fun streakBrokenNeedMore() = shoot {
        StreakBrokenContent(2, brokenWeek, RepairOption.NeedMore(150), DayOfWeek.TUESDAY, onRepair = {}, onStartOver = {}, animate = false)
    }

    @Test fun streakBrokenTwoDaysMissed() = shoot {
        StreakBrokenContent(5, listOf(DONE, DONE, DONE, DONE, DONE, MISSED, MISSED), RepairOption.Hidden, DayOfWeek.SATURDAY, onRepair = {}, onStartOver = {}, animate = false)
    }

    @Test
    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    fun streakBrokenNeedMoreLargeText() {
        shoot {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                StreakBrokenContent(
                    2, brokenWeek, RepairOption.NeedMore(150), DayOfWeek.TUESDAY,
                    onRepair = {}, onStartOver = {}, animate = false,
                )
            }
        }
        compose.onNodeWithText("Bravo za 2 dana zaredom!").assertIsDisplayed()
        val start = compose.onNodeWithText("Kreni ispočetka – danas je novi dan!").assertIsDisplayed()
        val repair = compose.onNodeWithContentDescription("Popravi utorak za 200 Zubića")
            .assertIsDisplayed().assertIsNotEnabled()
        assertTrue(start.getUnclippedBoundsInRoot().bottom < repair.getUnclippedBoundsInRoot().top)
    }

    @Test fun levelUp() = shoot { LevelUpContent(3, golden = false, loadout = Loadout(), onContinue = {}, animate = false) }

    @Test fun levelUpGolden() = shoot { LevelUpContent(8, golden = true, loadout = Loadout(), onContinue = {}, animate = false) }
}
