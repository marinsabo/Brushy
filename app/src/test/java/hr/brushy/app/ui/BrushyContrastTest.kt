package hr.brushy.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.theme.BrushyColors
import org.junit.Assert.assertTrue
import org.junit.Test

class BrushyContrastTest {
    @Test fun yellowAndCyanLabelsMeetTheNormalTextThreshold() {
        assertContrast(ButtonVariant.Yellow.content, ButtonVariant.Yellow.face)
        assertContrast(ButtonVariant.Cyan.content, ButtonVariant.Cyan.face)
        assertContrast(BrushyColors.OnCyan, BrushyColors.CyanLight)
        assertContrast(BrushyColors.OnCyan, BrushyColors.White.copy(alpha = 0.32f).compositeOver(BrushyColors.Cyan))
    }

    @Test fun goldRewardTextMeetsTheNormalTextThreshold() {
        assertContrast(BrushyColors.RewardText, BrushyColors.White)
        assertContrast(BrushyColors.RewardText, BrushyColors.White.copy(alpha = 0.5f).compositeOver(BrushyColors.Cyan))
    }

    private fun assertContrast(text: Color, surface: Color) {
        val lighter = maxOf(text.luminance(), surface.luminance())
        val darker = minOf(text.luminance(), surface.luminance())
        val ratio = (lighter + 0.05f) / (darker + 0.05f)
        assertTrue("Contrast was $ratio for $text on $surface", ratio >= 4.5f)
    }
}
