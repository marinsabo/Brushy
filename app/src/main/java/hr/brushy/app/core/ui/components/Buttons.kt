package hr.brushy.app.core.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import hr.brushy.app.core.haptics.hapticClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyDimens
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.core.ui.theme.pressScale

/** Face / bottom-edge / content colours of the 3D buttons (DESIGN_SPEC §1.3). */
enum class ButtonVariant(val face: Color, val edge: Color, val content: Color) {
    /** Main CTA and rewards: "Spremi profil", "NASTAVI", "KUPI", "POPRAVI NIZ". */
    Yellow(BrushyColors.Yellow, BrushyColors.YellowShadow, BrushyColors.OnYellow),
    /** Role buttons, timer X. */
    Blue(BrushyColors.BrushyBlue, BrushyColors.BrushyBlueShadow, BrushyColors.White),
    /** Tutorial "Dalje", quick-search pills. */
    Cyan(BrushyColors.Cyan, BrushyColors.CyanShadow, BrushyColors.OnCyan),
    /** "Preuzmi" (success only). Dark label: white on this green is only 2:1. */
    Green(BrushyColors.Green, BrushyColors.GreenShadow, BrushyColors.TextPrimary),
    /** "DALJE" on the red panel, "POČNI" in the quiz preview. */
    White(BrushyColors.White, Color(0xFFCFD8DC), BrushyColors.BrushyBlue),
}

enum class ButtonSize(val height: Dp, val edge: Dp, val horizontalPadding: Dp, val fontSize: Int) {
    Large(BrushyDimens.CtaHeight, BrushyDimens.ButtonEdge, 28.dp, 22),
    Medium(44.dp, 3.dp, 22.dp, 17),
    Small(BrushyDimens.SmallPillHeight, 3.dp, 14.dp, 14),
}

/**
 * The 3D surface shared by all Brushy buttons: a darker [edge] strip under the face; pressing
 * hides the edge and moves the face down. Width follows [modifier] (e.g. `fillMaxWidth()`),
 * otherwise wraps content.
 */
@Composable
fun Brushy3DSurface(
    onClick: () -> Unit,
    face: Color,
    edgeColor: Color,
    modifier: Modifier = Modifier,
    shape: Shape = BrushyShapes.Pill,
    edge: Dp = BrushyDimens.ButtonEdge,
    minHeight: Dp = BrushyDimens.CtaHeight,
    enabled: Boolean = true,
    contentPadding: Dp = 0.dp,
    tabSelected: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val down = pressed && enabled
    val faceTop = animateDpAsState(if (down) edge else 0.dp, tween(70), label = "face").value.coerceIn(0.dp, edge)
    Box(
        modifier = modifier
            .pressScale(interaction, if (enabled) 0.97f else 1f)
            .hapticClickable(interaction, indication = null, enabled = enabled,
                role = if (tabSelected != null) Role.Tab else Role.Button, selected = tabSelected == true, onClick = onClick),
        propagateMinConstraints = true,
    ) {
        Box(Modifier.matchParentSize().padding(top = edge).background(edgeColor, shape))
        Box(
            modifier = Modifier
                .padding(top = faceTop, bottom = edge - faceTop)
                .heightIn(min = minHeight)
                .background(face, shape)
                .padding(horizontal = contentPadding),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

/** Pill CTA with an ExtraBold label. Disabled → grey (e.g. "KUPI" when Zubići are missing). */
@Composable
fun BrushyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Yellow,
    size: ButtonSize = ButtonSize.Large,
    enabled: Boolean = true,
    leading: (@Composable RowScope.() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    BrushyPill(onClick, modifier, variant, size, enabled) {
        leading?.invoke(this)
        Text(
            text = text,
            style = BrushyType.Label.copy(fontSize = size.fontSize.sp, lineHeight = (size.fontSize * 1.2).sp),
            color = if (enabled) variant.content else BrushyColors.TextPrimary,
            textAlign = TextAlign.Center,
            // Two lines so long Croatian labels wrap at large font sizes instead of being cut off.
            maxLines = 2,
        )
        trailing?.invoke(this)
    }
}

/** Pill with arbitrary row content (price pills "500 🦷", quick-search pills with an icon). */
@Composable
fun BrushyPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Yellow,
    size: ButtonSize = ButtonSize.Large,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Brushy3DSurface(
        onClick = onClick,
        face = if (enabled) variant.face else BrushyColors.DisabledFace,
        edgeColor = if (enabled) variant.edge else BrushyColors.DisabledShadow,
        modifier = modifier,
        edge = size.edge,
        minHeight = size.height,
        enabled = enabled,
        contentPadding = size.horizontalPadding,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically, content = content)
    }
}

/** Round 3D button (timer X / pause, quiz quit / pause). Put a [BrushyIcon] inside. */
@Composable
fun BrushyRoundButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Yellow,
    diameter: Dp = 56.dp,
    enabled: Boolean = true,
    tabSelected: Boolean? = null,
    content: @Composable () -> Unit,
) {
    Brushy3DSurface(
        onClick = onClick,
        face = variant.face,
        edgeColor = variant.edge,
        modifier = modifier.size(diameter + BrushyDimens.ButtonEdge, diameter + BrushyDimens.ButtonEdge),
        shape = CircleShape,
        minHeight = diameter,
        enabled = enabled,
        tabSelected = tabSelected,
    ) { content() }
}
