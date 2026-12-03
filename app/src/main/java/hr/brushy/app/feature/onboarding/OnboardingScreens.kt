package hr.brushy.app.feature.onboarding

import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.withLink
import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BrushyPill
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.CheckMark
import hr.brushy.app.core.ui.components.PinDots
import hr.brushy.app.core.ui.components.PinPad
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.mascot.MascotMood
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Onboarding steps (PRODUCT_SPEC §2, DESIGN_SPEC §3.1–3.3). The steps live in the nested
// `Route.Onboarding` graph and share one [OnboardingViewModel]; `onboardingDone` is set by the nav host.

/**
 * Welcome / role choice — `First-load-page.webp`. Both role buttons fit a 360 × 806 dp phone at font
 * scale 1.35 without scrolling; taller screens spread the space between the two groups.
 */
@Composable
fun WelcomeScreen(onParent: () -> Unit, onChild: () -> Unit) {
    val catalog = rememberAssetCatalog()
    BoxWithConstraints(Modifier.fillMaxSize().background(BrushyColors.SkyGradient).windowInsetsPadding(WindowInsets.statusBars)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(horizontal = 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.welcome_title),
                    Modifier.padding(horizontal = 30.dp),
                    style = BrushyType.Headline.copy(fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.Black),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Image(
                    painterResource(catalog.mascot(MascotMood.HAPPY)),
                    contentDescription = null,
                    modifier = Modifier.width(180.dp).height(150.dp),
                    contentScale = ContentScale.Fit,
                )
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.welcome_who), style = BrushyType.Headline.copy(fontSize = 31.sp, fontWeight = FontWeight.Black), textAlign = TextAlign.Center)
            }
            Column {
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(17.dp)) {
                    RoleCard(catalog.mascotParent(), stringResource(R.string.welcome_parent), onParent, Modifier.weight(1f))
                    RoleCard(catalog.mascotLevel(2), stringResource(R.string.welcome_child), onChild, Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            }
        }
    }
}

@Composable
private fun RoleCard(art: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // The whole card is the tap target (the pill alone is only 37 dp tall); TalkBack reads it as one button.
    BrushyCard(
        modifier.height(220.dp).semantics(mergeDescendants = true) {}.clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        elevation = 6.dp,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 10.dp, end = 10.dp, top = 24.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The cut-outs carry transparent margins; the design shows them larger than the card's content box.
        Image(painterResource(art), null, Modifier.fillMaxWidth().weight(1f).graphicsLayer { scaleX = 1.15f; scaleY = 1.15f }, contentScale = ContentScale.Fit)
        Spacer(Modifier.height(20.dp))
        BrushyPill(onClick, Modifier.fillMaxWidth(), variant = ButtonVariant.Blue, size = ButtonSize.Small) {
            Text(label, style = BrushyType.Label.copy(fontSize = 16.sp, fontWeight = FontWeight.Black), color = BrushyColors.White, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}

/** "Ja sam dijete" → ask a parent (PRODUCT_SPEC §2.1; no image, composed from the welcome patterns). */
@Composable
fun AskParentScreen(onParentHere: () -> Unit, onBack: () -> Unit) {
    val catalog = rememberAssetCatalog()
    OnboardingPage(onBack, Modifier.fillMaxSize().background(BrushyColors.SkyGradient), scroll = false) {
        Spacer(Modifier.height(36.dp))
        Text(stringResource(R.string.ask_parent_title), style = BrushyType.Headline, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Text(
            stringResource(R.string.ask_parent_body),
            Modifier.padding(horizontal = 20.dp),
            style = BrushyType.Body.copy(fontSize = 17.sp),
            color = BrushyColors.TextSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(36.dp))
        Image(painterResource(catalog.mascotLevel(2)), null, Modifier.fillMaxWidth(0.75f).aspectRatio(1.14f), contentScale = ContentScale.Fit)
        Spacer(Modifier.weight(1f))
        BrushyButton(
            stringResource(R.string.ask_parent_button),
            onParentHere,
            Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            variant = ButtonVariant.Blue,
        )
        Spacer(Modifier.height(48.dp))
    }
}

/** Set parental PIN — `Role-Roditelj (screen 1).webp`. Auto-advances after the 4th digit. */
@Composable
fun PinSetupScreen(vm: OnboardingViewModel, onNext: () -> Unit, onBack: () -> Unit) {
    val state by vm.pin.collectAsState()
    LaunchedEffect(Unit) { vm.startPinSetup() }
    LaunchedEffect(state.firstComplete) {
        if (state.firstComplete) {
            delay(250)
            onNext()
        }
    }
    PinStep(
        title = stringResource(R.string.pin_setup_title),
        filled = state.first.length,
        error = null,
        shakeKey = 0,
        onDigit = vm::pinDigit,
        onBackspace = vm::pinBackspace,
        onBack = onBack,
    )
}

/** "Ponovite PIN": mismatch → shake + "PIN-ovi se ne podudaraju"; match → PIN hash saved → [onConfirmed]. */
@Composable
fun PinConfirmScreen(vm: OnboardingViewModel, onConfirmed: () -> Unit, onBack: () -> Unit) {
    val state by vm.pin.collectAsState()
    LaunchedEffect(Unit) { vm.startPinConfirm() }
    LaunchedEffect(state.saved) { if (state.saved) onConfirmed() }
    PinStep(
        title = stringResource(R.string.pin_confirm_title),
        filled = state.confirm.length,
        error = if (state.showMismatch) stringResource(R.string.pin_mismatch) else null,
        shakeKey = state.mismatches,
        onDigit = vm::confirmDigit,
        onBackspace = vm::confirmBackspace,
        onBack = onBack,
    )
}

/** Shared PIN layout (setup/confirm): title, subtitle, 4 dots, keypad at the bottom. */
@Composable
fun PinStep(
    title: String,
    filled: Int,
    error: String?,
    shakeKey: Int,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onBack: () -> Unit,
) {
    val shake = remember { Animatable(0f) }
    LaunchedEffect(shakeKey) {
        if (shakeKey > 0) {
            for (x in listOf(14f, -12f, 9f, -6f, 3f, 0f)) shake.animateTo(x, tween(45))
        }
    }
    Column(Modifier.fillMaxSize().background(BrushyColors.PinGradient)) {
        OnboardingPage(onBack, Modifier.weight(1f), scroll = false) {
            Spacer(Modifier.height(54.dp))
            Text(title, Modifier.padding(horizontal = 24.dp), style = BrushyType.Headline.copy(fontSize = 31.sp, lineHeight = 44.sp, fontWeight = FontWeight.Black), textAlign = TextAlign.Center)
            Spacer(Modifier.height(26.dp))
            Text(
                stringResource(R.string.pin_setup_subtitle),
                style = BrushyType.Body.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                color = BrushyColors.Disabled,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(118.dp))
            PinDots(filled, Modifier.offset { IntOffset(shake.value.dp.roundToPx(), 0) }, error = error != null && filled == 0)
            Spacer(Modifier.height(18.dp))
            Text(error ?: "", style = BrushyType.Body, color = BrushyColors.Red, textAlign = TextAlign.Center)
        }
        PinPad(onDigit, onBackspace)
    }
}

/** Add child — `Role-Roditelj (screen 2).webp`. Name uses the system keyboard, birth year the custom keypad. */
@Composable
fun AddChildScreen(vm: OnboardingViewModel, onSaved: () -> Unit, onBack: () -> Unit) {
    val state by vm.child.collectAsState()
    LaunchedEffect(state.saved) { if (state.saved) onSaved() }
    AddChildContent(
        state = state,
        onName = vm::setName,
        onYearDigit = vm::yearDigit,
        onYearBackspace = vm::yearBackspace,
        onYearActive = vm::setYearActive,
        onTerms = vm::setTermsAccepted,
        onSave = vm::saveChild,
        onBack = onBack,
    )
}

@Composable
fun AddChildContent(
    state: ChildFormState,
    onName: (String) -> Unit,
    onYearDigit: (Char) -> Unit,
    onYearBackspace: () -> Unit,
    onYearActive: (Boolean) -> Unit,
    onTerms: (Boolean) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    initialPolicyOpen: Boolean = false,
) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val nameFocus = remember { FocusRequester() }
    var policyOpen by rememberSaveable { mutableStateOf(initialPolicyOpen) }
    fun activateYear() {
        focus.clearFocus()
        keyboard?.hide()
        onYearActive(true)
    }
    Column(Modifier.fillMaxSize().background(BrushyColors.SkyGradient).imePadding()) {
        OnboardingPage(onBack, Modifier.weight(1f)) {
            Spacer(Modifier.height(14.dp))
            Text(stringResource(R.string.add_child_title), style = BrushyType.Headline.copy(fontWeight = FontWeight.Black), textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.add_child_caption),
                style = BrushyType.Caption.copy(fontWeight = FontWeight.Normal),
                color = BrushyColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(70.dp))
                FieldLabel(stringResource(R.string.add_child_name_label))
                val nameCd = stringResource(R.string.cd_name_field)
                Spacer(Modifier.height(24.dp))
                PillField(AssetKeys.USER, active = !state.yearActive, onClick = { nameFocus.requestFocus() }) {
                    BasicTextField(
                        value = state.name,
                        onValueChange = onName,
                        modifier = Modifier.fillMaxWidth().focusRequester(nameFocus)
                            .onFocusChanged { if (it.isFocused) onYearActive(false) }
                            .semantics { contentDescription = nameCd },
                        singleLine = true,
                        textStyle = BrushyType.Body.copy(fontSize = 18.sp),
                        cursorBrush = SolidColor(BrushyColors.TextPrimary),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { activateYear() }),
                    )
                }
                FieldError(if (state.nameError) stringResource(R.string.add_child_name_error) else null)
                FieldLabel(stringResource(R.string.add_child_year_label))
                Spacer(Modifier.height(24.dp))
                val yearCd = stringResource(R.string.cd_year_field)
                PillField(AssetKeys.CALENDAR, active = state.yearActive, onClick = ::activateYear, modifier = Modifier.semantics { contentDescription = yearCd }) {
                    Text(state.birthYear, style = BrushyType.Body.copy(fontSize = 18.sp))
                }
                FieldError(if (state.yearError) stringResource(R.string.add_child_year_error, state.currentYear) else null)
                TermsRow(state.termsAccepted, onTerms, onOpenPolicy = { policyOpen = true })
            }
            Spacer(Modifier.height(14.dp))
            BrushyButton(
                stringResource(R.string.add_child_save),
                onSave,
                Modifier.widthIn(min = 172.dp),
                size = ButtonSize.Medium,
                enabled = state.canSave,
            )
            Spacer(Modifier.height(20.dp))
        }
        BackHandler(enabled = state.yearActive) { onYearActive(false) }
        if (state.yearActive) PinPad(onYearDigit, onYearBackspace, panelColor = BrushyColors.Keypad.copy(alpha = 0.55f))
    }
    if (policyOpen) PrivacyPolicyDialog(onDismiss = { policyOpen = false })
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, Modifier.padding(start = 1.dp), style = BrushyType.Title.copy(fontSize = 21.sp, fontWeight = FontWeight.Black))
}

@Composable
private fun FieldError(text: String?) {
    Box(Modifier.fillMaxWidth().heightIn(min = 36.dp).padding(start = 16.dp, top = 4.dp)) {
        if (text != null) Text(text, style = BrushyType.Caption, color = BrushyColors.Red)
    }
}

/** Pill outline field (DESIGN_SPEC §1.3): 1.5 dp TextPrimary outline, black leading icon. */
@Composable
private fun PillField(iconKey: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Row(
        modifier.fillMaxWidth().height(46.dp).clip(BrushyShapes.Pill).background(BrushyColors.White.copy(alpha = 0.35f))
            .border(if (active) 2.dp else 1.5.dp, BrushyColors.TextPrimary, BrushyShapes.Pill)
            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
            .padding(start = 20.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrushyIcon(iconKey, Modifier.size(28.dp), tint = androidx.compose.ui.graphics.Color.Black)
        Spacer(Modifier.width(14.dp))
        Box(Modifier.weight(1f)) { content() }
    }
}

@Composable
private fun TermsRow(checked: Boolean, onChecked: (Boolean) -> Unit, onOpenPolicy: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 2.dp).toggleable(checked, role = Role.Checkbox, onValueChange = onChecked), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(22.dp)
                    .background(if (checked) BrushyColors.Green else BrushyColors.White, RoundedCornerShape(6.dp))
                    .border(1.5.dp, if (checked) BrushyColors.Green else BrushyColors.TextPrimary, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) { if (checked) CheckMark(Modifier.size(18.dp), BrushyColors.White, strokeFraction = 0.2f) }
        }
        val text = buildAnnotatedString {
            append(stringResource(R.string.add_child_terms_prefix))
            withLink(
                LinkAnnotation.Clickable(
                    tag = "privacy",
                    styles = TextLinkStyles(style = SpanStyle(color = BrushyColors.BrushyBlue, textDecoration = TextDecoration.Underline)),
                    linkInteractionListener = { onOpenPolicy() },
                ),
            ) {
                append(stringResource(R.string.add_child_terms_link))
            }
        }
        Text(
            text,
            Modifier.weight(1f).padding(vertical = 4.dp),
            style = BrushyType.Caption,
        )
    }
}

/** Heading/body pairs of the in-app privacy policy, shared by the onboarding dialog and the parent panel. */
internal val PrivacySections = listOf(
    R.string.privacy_h_summary to R.string.privacy_p_summary,
    R.string.privacy_h_who to R.string.privacy_p_who,
    R.string.privacy_h_controller to R.string.privacy_p_controller,
    R.string.privacy_h_offline to R.string.privacy_p_offline,
    R.string.privacy_h_what to R.string.privacy_p_what,
    R.string.privacy_h_retention to R.string.privacy_p_retention,
    R.string.privacy_h_pin to R.string.privacy_p_pin,
    R.string.privacy_h_notifications to R.string.privacy_p_notifications,
    R.string.privacy_h_rights to R.string.privacy_p_rights,
    R.string.privacy_h_complaint to R.string.privacy_p_complaint,
    R.string.privacy_h_children to R.string.privacy_p_children,
    R.string.privacy_h_changes to R.string.privacy_p_changes,
)

/** In-app privacy policy text ([PrivacySections], shared with the parent panel). */
@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        PrivacyPolicyCard(onDismiss)
    }
}

@Composable
fun PrivacyPolicyCard(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    BrushyCard(modifier.fillMaxWidth().heightIn(max = 600.dp), horizontalAlignment = Alignment.CenterHorizontally, contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp)) {
        Text(stringResource(R.string.privacy_policy_title), style = BrushyType.Title, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            PrivacySections.forEach { (h, p) ->
                Text(stringResource(h), style = BrushyType.Body.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold), modifier = Modifier.padding(top = 10.dp))
                Text(stringResource(p), style = BrushyType.Body.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
            }
        }
        Spacer(Modifier.height(16.dp))
        BrushyButton(stringResource(R.string.privacy_policy_close), onDismiss, variant = ButtonVariant.Blue, size = ButtonSize.Small, modifier = Modifier.width(140.dp))
    }
}

/**
 * Parent-facing explanation, then the POST_NOTIFICATIONS request (Android 13+). Whatever the answer,
 * reminders are scheduled (defaults 08:00 / 20:00) and [onDone] marks onboarding finished.
 */
@Composable
fun NotificationPermissionScreen(vm: OnboardingViewModel, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    fun finish() {
        scope.launch {
            vm.scheduleReminders()
            onDone()
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { finish() }
    val needsRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    NotificationPermissionContent(
        needsRequest = needsRequest,
        onAllow = { if (needsRequest) launcher.launch(Manifest.permission.POST_NOTIFICATIONS) else finish() },
        onSkip = ::finish,
    )
}

@Composable
fun NotificationPermissionContent(needsRequest: Boolean, onAllow: () -> Unit, onSkip: () -> Unit) {
    val catalog = rememberAssetCatalog()
    OnboardingPage(onBack = null, Modifier.fillMaxSize().background(BrushyColors.SkyGradient), scroll = false) {
        // Buttons sit at the bottom when everything fits; on a small screen or with a large font
        // the page scrolls instead of pushing "Ne sada" off-screen.
        BoxWithConstraints(Modifier.weight(1f)) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(48.dp))
                    Text(stringResource(R.string.notifications_title), Modifier.padding(horizontal = 24.dp), style = BrushyType.Headline, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(24.dp))
                    Image(painterResource(catalog.mascotParent()), null, Modifier.width(200.dp).height(176.dp), contentScale = ContentScale.Fit)
                    Spacer(Modifier.height(24.dp))
                    BrushyCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp)) {
                        Text(stringResource(R.string.notifications_body), style = BrushyType.Body.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(24.dp))
                    BrushyButton(
                        stringResource(if (needsRequest) R.string.notifications_allow else R.string.notifications_continue),
                        onAllow,
                        Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    )
                    if (needsRequest) {
                        Text(
                            stringResource(R.string.notifications_skip),
                            Modifier.padding(top = 8.dp).clip(BrushyShapes.Pill).clickable(role = Role.Button, onClick = onSkip).padding(horizontal = 24.dp, vertical = 12.dp),
                            style = BrushyType.Label,
                            color = BrushyColors.TextSecondary,
                        )
                    } else {
                        Spacer(Modifier.height(56.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

/** "‹ Nazad" row + centred column body, edge-to-edge aware. [onBack] null hides the back row. */
@Composable
private fun OnboardingPage(
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    scroll: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars)
            .then(if (scroll) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .then(if (onBack == null) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier)
            .heightIn(min = 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (onBack != null) BackRow(onBack)
        content()
    }
}

/** "‹ Nazad" (DESIGN_SPEC §3.2). */
@Composable
fun BackRow(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(Modifier.fillMaxWidth()) {
        Row(
            modifier.padding(start = 8.dp, top = 4.dp).height(48.dp).clip(BrushyShapes.Pill)
                .clickable(role = Role.Button, onClick = onBack).padding(start = 10.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrushyIcon(AssetKeys.BACK, Modifier.size(22.dp), tint = androidx.compose.ui.graphics.Color.Black)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.back_label), style = BrushyType.Label.copy(fontSize = 15.sp))
        }
    }
}
