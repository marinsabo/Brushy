package hr.brushy.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.streak.DayMark

/** Every Foundation component on one screen (preview + Roborazzi screenshot). Static (no animation). */
@Composable
fun ComponentsGallery() {
    val week = listOf(DayMark.DONE, DayMark.DONE, DayMark.MISSED, DayMark.DONE, DayMark.DONE, DayMark.EMPTY, DayMark.CHEST)
    Box(Modifier.fillMaxSize().background(BrushyColors.ScreenBg)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            DashboardHeader(streak = 3, balance = 350, avatar = { MascotRenderer(MascotForm.Level(3), Modifier.fillMaxSize().padding(top = 8.dp)) })
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                DashboardHeader(streak = 4, balance = 360)
                BrushyCard(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Tjedni niz", style = BrushyType.Title)
                    WeekStrip(week, Modifier.padding(top = 12.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(0.7f)
                    RewardAmount(40)
                    BrushyButton("Preuzmi", {}, variant = ButtonVariant.Green, size = ButtonSize.Small)
                    CheckMark(Modifier.size(32.dp))
                }
                BrushyButton("NASTAVI", {}, Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrushyButton("Ja sam roditelj", {}, variant = ButtonVariant.Blue, size = ButtonSize.Medium)
                    BrushyButton("KUPI", {}, enabled = false, size = ButtonSize.Medium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    BrushyButton("Dalje", {}, variant = ButtonVariant.Cyan, size = ButtonSize.Small)
                    BrushyPill({}, size = ButtonSize.Small) { Text("500", style = BrushyType.Label, color = BrushyColors.OnYellow); BrushyIcon(AssetKeys.ZUBICI, Modifier.size(18.dp)) }
                    BrushyRoundButton({}, variant = ButtonVariant.Blue) { BrushyIcon(AssetKeys.CLOSE, Modifier.size(28.dp), tint = BrushyColors.White) }
                    BrushyRoundButton({}) { BrushyIcon(AssetKeys.PAUSE, Modifier.size(28.dp), tint = BrushyColors.White) }
                }
                Box(Modifier.fillMaxWidth().background(BrushyColors.Cyan, BrushyShapes.Card).padding(12.dp)) {
                    Bubbles(Modifier.matchParentSize(), animate = false)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        WeekStrip(week, withLetters = false)
                        Text("BLISTAVO!", style = BrushyType.Display, color = BrushyColors.OnCyan, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                }
                Box(Modifier.fillMaxWidth().height(220.dp)) {
                    Confetti(Modifier.fillMaxSize(), animate = false)
                    SpeechBubbleCard(
                        title = "Tvoj niz! ⚡",
                        body = "Ovdje vidiš svoj trenutni niz.",
                        buttonText = "Dalje",
                        onButton = {},
                        tail = BubbleTail.TopStart,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) { PinDots(filled = 2) }
            }
            PinPad({}, {})
            Box(Modifier.height(bottomBarContentPadding))
        }
        Column(Modifier.align(Alignment.BottomCenter)) { BottomNavBar(selected = null, onSelect = {}) }
    }
}

@Preview(widthDp = 390, heightDp = 1500)
@Composable
private fun ComponentsGalleryPreview() = BrushyTheme { ComponentsGallery() }
