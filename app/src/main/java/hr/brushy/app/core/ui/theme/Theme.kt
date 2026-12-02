package hr.brushy.app.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ColorScheme = lightColorScheme(
    primary = BrushyColors.BrushyBlue,
    onPrimary = BrushyColors.White,
    secondary = BrushyColors.Cyan,
    onSecondary = BrushyColors.OnCyan,
    tertiary = BrushyColors.Yellow,
    onTertiary = BrushyColors.OnYellow,
    background = BrushyColors.White,
    onBackground = BrushyColors.TextPrimary,
    surface = BrushyColors.White,
    onSurface = BrushyColors.TextPrimary,
    error = BrushyColors.Red,
    onError = BrushyColors.White,
)

private val Typography = Typography(
    displayLarge = BrushyType.Display,
    headlineLarge = BrushyType.Headline,
    titleLarge = BrushyType.Title,
    titleMedium = BrushyType.QuizQuestion,
    bodyLarge = BrushyType.Body,
    bodyMedium = BrushyType.Body,
    labelLarge = BrushyType.Label,
    labelMedium = BrushyType.Caption,
    bodySmall = BrushyType.Caption,
)

/** Light only (the design has no dark variant). Components use [BrushyColors]/[BrushyType] directly. */
@Composable
fun BrushyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = Typography,
        shapes = Shapes(large = BrushyShapes.Card, medium = BrushyShapes.Bubble),
        content = content,
    )
}
