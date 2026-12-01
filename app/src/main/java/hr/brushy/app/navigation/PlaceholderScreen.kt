package hr.brushy.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType

/**
 * Temporary body of every feature screen until its department replaces it: the title plus one
 * button per navigation callback, so the whole flow is clickable. Not for production copy.
 */
@Composable
fun PlaceholderScreen(
    title: String,
    vararg actions: Pair<String, () -> Unit>,
    background: Color = BrushyColors.ScreenBg,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().background(background).safeDrawingPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = BrushyType.Headline, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        actions.forEach { (label, action) ->
            BrushyButton(label, action, Modifier.fillMaxWidth().padding(vertical = 6.dp), variant = ButtonVariant.Cyan, size = ButtonSize.Medium)
        }
    }
}
