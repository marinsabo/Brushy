package hr.brushy.app.core.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * DESIGN_SPEC §1.1 tokens. Yellow/gold only for rewards and the main CTA; green and red are
 * semantic only (success/error).
 */
object BrushyColors {
    val Cyan = Color(0xFF13D5F3)
    val CyanShadow = Color(0xFF0BB3CE)
    val CyanLight = Color(0xFFBAF3FD)
    val SkyGradientTop = Color(0xFFFFFFFF)
    val SkyGradientBottom = Color(0xFFB3F1FC)
    val ScreenBg = Color(0xFFF8F8F8)
    val DashboardBg = Color(0xFFFFFFFF)
    /** Dom's top glow: warm in the morning, dusky at bedtime. */
    val DashboardMorning = Color(0xFFFFF1C7)
    val DashboardEvening = Color(0xFFE3E0FA)
    val QuizBg = Color(0xFFE7F2F5)
    val White = Color(0xFFFFFFFF)
    val BrushyBlue = Color(0xFF2B72C9)
    val BrushyBlueShadow = Color(0xFF1D58A3)
    val Yellow = Color(0xFFFFC800)
    val YellowShadow = Color(0xFFE0A800)
    val YellowLight = Color(0xFFF6E17F)
    val Green = Color(0xFF59CC01)
    val GreenShadow = Color(0xFF46A300)
    val GreenLight = Color(0xFFBDEAB4)
    val Red = Color(0xFFF96161)
    val RedLight = Color(0xFFEAD5DA)
    /** Error text and the wrong-answer sheet: [Red] is too light for reading (3:1); this is 5.6:1 with white. */
    val ErrorText = Color(0xFFC62828)
    val CalendarYellow = Color(0xFFF5C542)
    val TextPrimary = Color(0xFF404040)
    val OnYellow = TextPrimary
    val OnCyan = TextPrimary
    val RewardText = Color(0xFF775800)
    val TextSecondary = Color(0xFF777777)
    val Disabled = Color(0xFF909090)
    val DisabledLight = Color(0xFFE0E0E0)
    val DisabledFace = Color(0xFFC9CED1)
    val DisabledShadow = Color(0xFFA8AEB2)
    val DayEmpty = Color(0xFFE0E4E7)
    val DayEmptyShadow = Color(0xFFC6CCD1)
    val LockedNode = Color(0xFF707070)
    val Keypad = Color(0xFFE3E4E8)
    /** Utility glyphs (X, chevrons) on light/cyan backgrounds. */
    val Icon = Color(0xFF5B6670)
    val RarityCommon = Color(0xFF9E9E9E)
    val RarityRare = Color(0xFF4FC3F7)
    val RarityEpic = Color(0xFF9C27B0)
    val RarityLegendary = Color(0xFFFFC800)
    /** Dim behind the tutorial (~70% black, sampled from Dashboard_instruction-*.webp). */
    val Scrim = Color(0xB3000000)

    /** Welcome / onboarding background. */
    val SkyGradient = Brush.verticalGradient(listOf(SkyGradientTop, SkyGradientBottom))
    /** PIN screens: light cyan → white. */
    val PinGradient = Brush.verticalGradient(listOf(Color(0xFFE3F8FC), SkyGradientTop))
}
