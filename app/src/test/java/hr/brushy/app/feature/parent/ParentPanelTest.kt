package hr.brushy.app.feature.parent

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.R
import hr.brushy.app.core.ui.theme.BrushyTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.YearMonth

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class ParentPanelTest {
    @get:Rule val compose = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private fun text(id: Int) = compose.onNodeWithText(context.getString(id))

    @Test fun tabsAndWarningFitAtLargeFontScale() {
        var tab by mutableStateOf(ParentTab.OVERVIEW)
        var opened = false
        val month = YearMonth.of(2026, 12)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.35f)) {
                BrushyTheme {
                    ParentPanelContent(
                        ParentPanelState(month, month, month, week = ParentWeek(2, 1, 0, 120, 1)),
                        ParentPanelActions(onNotificationSettings = { opened = true }),
                        tab, { tab = it }, notificationsBlocked = true,
                    )
                }
            }
        }

        text(R.string.parent_week).assertIsDisplayed()
        val settings = text(R.string.parent_controls)
        val bounds = settings.getUnclippedBoundsInRoot()
        assertTrue(bounds.bottom - bounds.top >= 48.dp && bounds.right - bounds.left >= 48.dp)
        settings.performClick()
        text(R.string.parent_notifications_blocked).performScrollTo().assertIsDisplayed()
        text(R.string.parent_notification_settings).performScrollTo().performClick()
        compose.runOnIdle { assertTrue(opened) }
        text(R.string.parent_privacy_tab).performClick()
        text(R.string.parent_stored_data).assertIsDisplayed()
    }

    @Test fun reminderSwitchesAreIndependentAtLargeFontScale() {
        val month = YearMonth.of(2026, 12)
        var state by mutableStateOf(ParentPanelState(month, month, month))
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.35f)) {
                BrushyTheme {
                    ParentPanelContent(
                        state,
                        ParentPanelActions(
                            onMorningEnabled = { state = state.copy(morningEnabled = it) },
                            onEveningEnabled = { state = state.copy(eveningEnabled = it) },
                        ),
                        tab = ParentTab.SETTINGS,
                    )
                }
            }
        }

        val morning = text(R.string.parent_morning)
        val evening = text(R.string.parent_evening)
        morning.performScrollTo().assertIsOn().performClick()
        morning.assertIsOff()
        val bounds = morning.getUnclippedBoundsInRoot()
        assertTrue(bounds.bottom - bounds.top >= 48.dp)
        evening.performScrollTo().assertIsOn().performClick()
        evening.assertIsOff()
        morning.assertIsOff()
    }

    @Test fun guideChangesWithAgeAndEmergencyPageReachesEscalationAtLargeFontScale() {
        val today = LocalDate.of(2026, 12, 3)
        var birthYear by mutableStateOf(2018)
        var page by mutableStateOf(ParentGuide.HELP)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.35f)) {
                BrushyTheme { ParentGuideScreen(page, birthYear, today) {} }
            }
        }
        text(R.string.parent_help_evening_young).assertIsDisplayed()
        compose.runOnIdle { birthYear = 2017 }
        text(R.string.parent_help_evening_older).assertIsDisplayed()
        text(R.string.parent_help_paste).performScrollTo().assertIsDisplayed()
        text(R.string.parent_help_paste_source).performScrollTo().assertIsDisplayed()
        text(R.string.parent_guide_reviewed).performScrollTo().assertIsDisplayed()
        compose.runOnIdle { page = ParentGuide.EMERGENCY }
        text(R.string.parent_emergency_tooth).performScrollTo().assertIsDisplayed()
        text(R.string.parent_help_paste).assertDoesNotExist()
        text(R.string.parent_emergency_signs_source).performScrollTo().assertIsDisplayed()
        text(R.string.parent_guide_reviewed).performScrollTo().assertIsDisplayed()
        text(R.string.parent_emergency_call).performScrollTo().assertIsDisplayed()
    }
}
