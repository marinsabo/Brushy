package hr.brushy.app.core.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** DESIGN_SPEC §1.3 — no sharp corners anywhere. */
object BrushyShapes {
    val Card = RoundedCornerShape(22.dp)
    val ShopCard = RoundedCornerShape(18.dp)
    val Bubble = RoundedCornerShape(20.dp)
    val Pill = CircleShape
    val Key = RoundedCornerShape(6.dp)
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}

/** Shared dimensions (DESIGN_SPEC §1.3, §2). */
object BrushyDimens {
    val CtaHeight = 56.dp
    val SmallPillHeight = 34.dp
    val ButtonEdge = 4.dp
    val TopBarHeight = 56.dp
    val HeaderBandHeight = 64.dp
    val AvatarSize = 110.dp
    val BottomBarHeight = 80.dp
    val CenterButtonSize = 106.dp
    val CenterButtonProtrusion = 50.dp
    val ScreenPadding = 16.dp
    val MinTouch = 48.dp
}
