package hr.brushy.app.feature.tutorial

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import hr.brushy.app.R
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.mascot.CosmeticItem
import hr.brushy.app.domain.mascot.MascotMood

@Composable
fun HandoffScreen(childName: String, onReady: () -> Unit) {
    val catalog = rememberAssetCatalog()
    FirstRunLayout {
        Image(painterResource(catalog.mascot(MascotMood.HAPPY)), null, Modifier.size(192.dp))
        Text(stringResource(R.string.onboarding_handoff_title), style = BrushyType.Headline, textAlign = TextAlign.Center)
        Text(stringResource(R.string.onboarding_handoff_body, childName), style = BrushyType.Body, textAlign = TextAlign.Center)
        BrushyButton(stringResource(R.string.onboarding_handoff_ready, childName), onReady, Modifier.fillMaxWidth())
    }
}

@Composable
fun FirstDayGiftScreen(choices: List<CosmeticItem>, claiming: Boolean, onChoose: (String) -> Unit) {
    val catalog = rememberAssetCatalog()
    FirstRunLayout {
        Text(stringResource(R.string.tutorial_gift_title), style = BrushyType.Headline, textAlign = TextAlign.Center)
        Text(stringResource(R.string.tutorial_gift_body), style = BrushyType.Body, textAlign = TextAlign.Center)
        choices.forEach { item ->
            val label = if (item.id == "cape_plavi") R.string.tutorial_gift_blue else R.string.tutorial_gift_green
            BrushyButton(
                stringResource(label), { onChoose(item.id) }, Modifier.fillMaxWidth(),
                variant = ButtonVariant.Blue, enabled = !claiming,
                leading = { Image(painterResource(catalog.item(item.id)), null, Modifier.size(44.dp)) },
            )
        }
    }
}

@Composable
private fun FirstRunLayout(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(BrushyColors.Cyan).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) { content() }
}
