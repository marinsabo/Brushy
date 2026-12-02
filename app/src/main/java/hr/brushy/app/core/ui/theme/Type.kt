package hr.brushy.app.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import hr.brushy.app.R

val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(R.font.nunito_black, FontWeight.Black),
)

private fun style(weight: FontWeight, size: Int, line: Double = 1.25) = TextStyle(
    fontFamily = Nunito,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * line).sp,
    color = BrushyColors.TextPrimary,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

/** DESIGN_SPEC §1.2. Titles use TextPrimary (#404040), never black. Button text is white ExtraBold. */
object BrushyType {
    /** "NIZ JE PUKAO!", "BLISTAVO!", "BRAVO!!!" — ALL CAPS. */
    val Display = style(FontWeight.Black, 36, 1.15)
    val Headline = style(FontWeight.ExtraBold, 29, 1.3)
    val Title = style(FontWeight.ExtraBold, 21)
    val QuizQuestion = style(FontWeight.Bold, 20, 1.4)
    val Body = style(FontWeight.Bold, 15, 1.4)
    val Label = style(FontWeight.ExtraBold, 16)
    val Caption = style(FontWeight.SemiBold, 13)
    /** Timer "1:30", streak "4", "0 DANA". */
    val Numeric = style(FontWeight.Black, 48, 1.1)
}

/**
 * Runs [content] with the system font scale capped at 1.0. For the 36–44 sp ALL-CAPS display
 * titles that already count as large text and must stay on one line ("ZLATNI BRUSHY!").
 */
@Composable
fun LargeTextAsIs(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = minOf(density.fontScale, 1f)), content = content)
}
