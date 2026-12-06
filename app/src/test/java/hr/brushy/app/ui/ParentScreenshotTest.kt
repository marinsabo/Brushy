package hr.brushy.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.R
import hr.brushy.app.data.repo.ChildProfile
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.domain.parent.ParentCalendar
import hr.brushy.app.feature.parent.ParentPanelActions
import hr.brushy.app.feature.parent.ParentPanelContent
import hr.brushy.app.feature.parent.ParentTab
import hr.brushy.app.feature.parent.ParentPanelState
import hr.brushy.app.feature.parent.ParentWeek
import hr.brushy.app.feature.parent.PinEntryState
import hr.brushy.app.feature.parent.PinScreen
import hr.brushy.app.feature.parent.PrivacyPolicyScreen
import hr.brushy.app.feature.parent.TermsOfUseScreen
import hr.brushy.app.feature.parent.RepairMessage
import hr.brushy.app.feature.parent.StoredDataContent
import hr.brushy.app.feature.parent.StoredDataState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

/** Parent area vs `images/Parental-Control_access.webp` and `images/Parental-Control_dashboard.webp`. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ParentScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private fun shoot(name: String, content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { content() } }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/parent_$name.png")
    }

    @Config(qualifiers = "w390dp-h844dp-xhdpi")
    @Test fun pinGate() = shoot("pin_gate") {
        PinScreen(R.string.parent_gate_title, R.string.parent_gate_subtitle, PinEntryState(), {}, {}, {}, showChildHome = true)
    }

    @Config(qualifiers = "w390dp-h844dp-xhdpi")
    @Test fun pinGateLockedOut() = shoot("pin_gate_locked") {
        PinScreen(R.string.parent_gate_title, R.string.parent_gate_subtitle, PinEntryState(lockSeconds = 27), {}, {}, {}, showChildHome = true)
    }

    /** April 2026 exactly as the design: yellow 3, 5, 11, 28; red 13, 14, 18, 23; the rest green. */
    private fun april(selected: LocalDate? = null, repaired: Set<LocalDate> = emptySet(), message: RepairMessage? = null): ParentPanelState {
        val month = YearMonth.of(2026, 4)
        val yellow = setOf(3, 5, 11, 28)
        val red = setOf(13, 14, 18, 23)
        val counts = (1..30).associate { d -> month.atDay(d) to if (d in yellow) 1 else if (d in red) 0 else 2 }
        val days = ParentCalendar.month(month, LocalDate.of(2026, 5, 2), counts, repaired, LocalDate.of(2026, 3, 1))
        return ParentPanelState(month, YearMonth.of(2026, 3), YearMonth.of(2026, 5), days, selected, message)
    }

    @Config(qualifiers = "w390dp-h1900dp-xhdpi")
    @Test fun panel() = shoot("panel") { ParentPanelContent(april().withWeek(), ParentPanelActions()) }

    private fun ParentPanelState.withWeek() = copy(week = ParentWeek(morning = 4, evening = 6, previous = 8, averageSeconds = 124, abandoned = 1), streak = 12)

    @Config(qualifiers = "w360dp-h2400dp-xhdpi")
    @Test fun panelAtFontScaleTwo() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                BrushyTheme { ParentPanelContent(april().withWeek(), ParentPanelActions()) }
            }
        }
        compose.onNodeWithText("12").assertIsDisplayed()
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/parent_panel_font2.png")
    }

    /** Small phone, normal font: Popravi niz stays reachable below the heroes and calendar. */
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    @Test fun panelRepairReachableOnSmallScreen() {
        compose.setContent { BrushyTheme { ParentPanelContent(april().withWeek(), ParentPanelActions()) } }
        compose.onNodeWithText("Popravi niz").performScrollTo().assertIsDisplayed()
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/parent_panel_small.png")
    }

    /** A red day selected, an earlier one already repaired (✓), and the weekly-limit message. */
    @Config(qualifiers = "w390dp-h885dp-xhdpi")
    @Test fun panelRepairStates() = shoot("panel_repair") {
        ParentPanelContent(
            april(LocalDate.of(2026, 4, 23), setOf(LocalDate.of(2026, 4, 13)), RepairMessage.WeeklyLimit),
            ParentPanelActions(),
        )
    }

    @Config(qualifiers = "w390dp-h885dp-xhdpi")
    @Test fun panelHint() = shoot("panel_hint") { ParentPanelContent(april(message = RepairMessage.PickADay).copy(durationMin = 3), ParentPanelActions()) }

    /** Every settings group, with a profile, a dentist date and the blocked-notification notice. */
    @Config(qualifiers = "w390dp-h1900dp-xhdpi")
    @Test fun panelSettings() = shoot("panel_settings") {
        ParentPanelContent(
            april().copy(
                child = ChildProfile("Lea", 2018, Instant.parse("2026-03-01T08:00:00Z")),
                today = LocalDate.of(2026, 5, 2),
                dentistDate = LocalDate.of(2026, 6, 12),
                diplomaEarned = true,
            ),
            ParentPanelActions(),
            tab = ParentTab.SETTINGS,
            notificationsBlocked = true,
        )
    }

    @Config(qualifiers = "w390dp-h885dp-xhdpi")
    @Test fun panelPrivacy() = shoot("panel_privacy") { ParentPanelContent(april(), ParentPanelActions(), tab = ParentTab.PRIVACY) }

    @Config(qualifiers = "w360dp-h806dp-xhdpi")
    @Test fun audioSwitchesAtLargeFontScale() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 1.35f)) {
                var sound by remember { mutableStateOf(true) }
                var voice by remember { mutableStateOf(true) }
                BrushyTheme {
                    ParentPanelContent(
                        april().copy(brushingSound = sound, brushingVoice = voice),
                        ParentPanelActions(onBrushingSound = { sound = it }, onBrushingVoice = { voice = it }),
                        tab = ParentTab.SETTINGS,
                    )
                }
            }
        }
        val sound = compose.onNodeWithText("Zvukovi")
        val voice = compose.onNodeWithText("Brushyjev glas")
        voice.performScrollTo().assertIsDisplayed().assertIsOn().performClick()
        voice.assertIsOff()
        sound.performScrollTo().assertIsDisplayed().assertIsOn().performClick()
        voice.assertIsNotEnabled().assertIsOff()
        sound.assertIsOff().performClick()
        voice.assertIsOff().performClick()
        voice.assertIsOn()
    }

    @Config(qualifiers = "w390dp-h1250dp-xhdpi")
    @Test fun storedData() = shoot("stored_data") { StoredDataContent(StoredDataState("Ana", 2018, 42, 350, 3)) {} }

    @Config(qualifiers = "w390dp-h1400dp-xhdpi")
    @Test fun storedDataGroupExpanded() {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { StoredDataContent(StoredDataState("Ana", 2018, 42, 350, 3)) {} } }
        val group = compose.onNodeWithText("Pranje zubi")
        group.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Zatvoreno"))
        group.performClick()
        compose.mainClock.advanceTimeBy(500)
        group.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Otvoreno"))
        compose.onNodeWithText("Niz:", substring = true).assertIsDisplayed()
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/parent_stored_data_expanded.png")
    }

    @Config(qualifiers = "w360dp-h1400dp-xhdpi")
    @Test fun storedDataLargeText() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 1.35f)) {
                BrushyTheme { StoredDataContent(StoredDataState("Magdalena", 2018, 42, 350, 3)) {} }
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/parent_stored_data_large.png")
    }

    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    @Test fun storedDataAtFontScaleTwoKeepsEveryGroupReachable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                BrushyTheme { StoredDataContent(StoredDataState("Ana", 2018, 42, 350, 3)) {} }
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/parent_stored_data_font2.png")
        // Every category stays reachable, and the last one opens to its items.
        listOf(R.string.stored_g_child, R.string.stored_g_brushing, R.string.stored_g_rewards, R.string.stored_g_learning,
            R.string.stored_g_settings, R.string.stored_g_dentist, R.string.stored_g_pin).forEach {
            compose.onNodeWithText(context.getString(it)).performScrollTo().assertIsDisplayed()
        }
        compose.onNodeWithText(context.getString(R.string.stored_g_pin)).performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText(context.getString(R.string.stored_pin), substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.stored_delete_action)).performScrollTo().assertIsDisplayed()
    }

    @Config(qualifiers = "w390dp-h2600dp-xhdpi")
    @Test fun privacyPolicy() = shoot("privacy") { PrivacyPolicyScreen {} }

    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    @Test fun termsContactIsReachableAtLargeFontScale() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val contactHeading = context.getString(R.string.terms_h_contact)
        val contactBody = context.getString(R.string.terms_p_contact)
        compose.setContent {
            val density = Density(LocalDensity.current.density, fontScale = 1.35f)
            CompositionLocalProvider(LocalDensity provides density) {
                BrushyTheme { TermsOfUseScreen(onBack = {}) }
            }
        }

        val heading = compose.onNodeWithText(contactHeading)
        heading.assertIsNotDisplayed()
        heading.performScrollTo().assertIsDisplayed()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        compose.onNodeWithText(contactBody).performScrollTo().assertIsDisplayed()
    }

    @Config(qualifiers = "w390dp-h2000dp-xhdpi")
    @Test fun termsOfUse() = shoot("terms") { TermsOfUseScreen(onBack = {}) }

    @Config(qualifiers = "w390dp-h3600dp-xhdpi")
    @Test fun consentDocuments() = shoot("consent_documents") { TermsOfUseScreen(onBack = {}, includePrivacyPolicy = true) }

    /** Sections open one at a time and tell TalkBack whether they are open. */
    @Config(qualifiers = "w390dp-h2200dp-xhdpi")
    @Test fun termsSectionsOpenOneAtATime() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.setContent { BrushyTheme { TermsOfUseScreen(onBack = {}) } }
        val dental = compose.onNodeWithText(context.getString(R.string.terms_h_dental))
        val data = compose.onNodeWithText(context.getString(R.string.terms_h_data))
        dental.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Zatvoreno"))
        dental.performClick()
        dental.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Otvoreno"))
        compose.onNodeWithText("Zubi Score u Laboratoriju", substring = true).assertIsDisplayed()
        data.performClick()
        dental.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Zatvoreno"))
        data.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Otvoreno"))
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/parent_terms_open.png")
    }

    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    @Test fun privacyAtFontScaleTwoKeepsContactReachable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                BrushyTheme { PrivacyPolicyScreen {} }
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/parent_privacy_font2_top.png")
        val credits = compose.onNodeWithText(context.getString(R.string.credits_title))
        credits.performScrollTo().performClick()
        compose.onNodeWithText("Nunito", substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.privacy_p_contact)).performScrollTo().assertIsDisplayed()
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/parent_privacy_font2_end.png")
    }

    @Config(qualifiers = "w360dp-h3400dp-xhdpi")
    @Test fun termsAtFontScaleTwo() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                BrushyTheme { TermsOfUseScreen(onBack = {}) }
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/parent_terms_font2.png")
    }
}
