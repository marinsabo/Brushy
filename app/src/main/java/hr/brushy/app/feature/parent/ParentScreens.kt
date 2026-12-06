package hr.brushy.app.feature.parent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import hr.brushy.app.core.ui.theme.BrushyMotion
import android.app.NotificationManager
import hr.brushy.app.core.haptics.hapticToggleable
import android.app.TimePickerDialog
import android.content.Intent
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import hr.brushy.app.core.haptics.hapticClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import hr.brushy.app.core.haptics.hapticSelectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import hr.brushy.app.core.haptics.HapticTextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.brushy.app.BrushyLocale
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.time.today
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.PinDots
import hr.brushy.app.core.ui.components.PinPad
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.model.ProfileRules
import hr.brushy.app.domain.parent.CalendarDay
import hr.brushy.app.domain.parent.DayRing
import hr.brushy.app.domain.parent.PinRules
import hr.brushy.app.reminders.NotificationHelper
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Parent area (PRODUCT_SPEC §11). The nav host protects the window and owns the PIN session.

private val ParentText = BrushyType.Body.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7A7A7A))
private val DayFill = Color(0xFFD9D9D9)
private val DividerColor = Color(0xFF5E5E5E)
private val RowDividerColor = Color(0xFFECECEC)
private val RowText = BrushyType.Body.copy(fontSize = 16.sp, color = BrushyColors.TextPrimary)
private val SupportingText = BrushyType.Caption.copy(lineHeight = 18.sp, color = BrushyColors.TextSecondary)
private val GroupLabelText = BrushyType.Caption.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp, color = BrushyColors.TextSecondary)

/** "Unesite PIN": `parentSettings.unlock(pin)` → [onUnlocked] on `GateResult.Granted`. */
@Composable
fun ParentPinGateScreen(onUnlocked: () -> Unit, onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: ParentGateViewModel = viewModel(factory = container.vmFactory { ParentGateViewModel(parentSettings) })
    val granted by vm.granted.collectAsStateWithLifecycle()
    val entry by vm.pin.state.collectAsStateWithLifecycle()
    LaunchedEffect(granted) { if (granted) onUnlocked() }
    var showHelp by remember { mutableStateOf(false) }
    PinScreen(
        R.string.parent_gate_title, R.string.parent_gate_subtitle, entry, vm.pin::digit, vm.pin::backspace, onBack,
        onForgot = { showHelp = true },
        showChildHome = true,
    )
    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = { ProtectParentDialog(); Text(stringResource(R.string.parent_forgot_pin)) },
            text = { Text(stringResource(R.string.parent_forgot_body)) },
            confirmButton = {
                HapticTextButton(onClick = { showHelp = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.parent_close))
                }
            },
            properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
        )
    }
}

/** PIN layout of Parental-Control_access.webp: back link, title, subtitle, 4 circles, keypad. */
@Composable
fun PinScreen(
    @StringRes title: Int,
    @StringRes subtitle: Int,
    entry: PinEntryState,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onBack: () -> Unit,
    errorOverride: String? = null,
    onForgot: (() -> Unit)? = null,
    showChildHome: Boolean = false,
) {
    val error = errorOverride ?: when {
        entry.locked -> stringResource(R.string.parent_pin_locked, entry.lockSeconds.toInt())
        entry.attemptsLeft != null -> stringResource(R.string.parent_pin_wrong, entry.attemptsLeft)
        else -> null
    }
    Column(Modifier.fillMaxSize().background(BrushyColors.White), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars), horizontalAlignment = Alignment.CenterHorizontally) {
            if (showChildHome) {
                Text(
                    stringResource(R.string.parent_gate_child_note), Modifier.padding(top = 8.dp),
                    style = BrushyType.Body, textAlign = TextAlign.Center,
                )
                BrushyButton(stringResource(R.string.parent_gate_home), onBack, Modifier.padding(top = 4.dp), size = ButtonSize.Large)
            } else {
                BackLink(onBack, Modifier.align(Alignment.Start))
            }
            // Design gaps, shrunk proportionally when a small screen or large font leaves less room,
            // so the error line under the dots never ends up hidden behind the keypad.
            Spacer(Modifier.weight(72f).heightIn(max = 72.dp))
            Text(stringResource(title), style = BrushyType.Headline, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
            Spacer(Modifier.weight(70f).heightIn(max = 70.dp))
            Text(
                stringResource(subtitle),
                style = BrushyType.Body.copy(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.ExtraBold),
                color = Color(0xFF8E8E8E),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 64.dp),
            )
            if (onForgot != null) {
                HapticTextButton(onClick = onForgot, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.parent_forgot_pin))
                }
            }
            Spacer(Modifier.weight(100f).heightIn(max = 100.dp))
            PinDots(entry.digits.length, error = error != null && entry.digits.isEmpty())
            Text(
                error.orEmpty(),
                style = BrushyType.Caption.copy(fontSize = 14.sp),
                color = BrushyColors.ErrorText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
            )
        }
        PinPad(onDigit, onBackspace, Modifier.alpha(if (entry.locked) 0.5f else 1f))
    }
}

/** "‹ Nazad". */
@Composable
internal fun BackLink(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .padding(start = 6.dp, top = 4.dp)
            .heightIn(min = 48.dp)
            .clip(BrushyShapes.Pill)
            .hapticClickable(role = Role.Button, onClick = onBack)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrushyIcon(AssetKeys.BACK, Modifier.size(18.dp), tint = BrushyColors.TextPrimary)
        Text(stringResource(R.string.back_label), style = BrushyType.Label.copy(fontSize = 16.sp), modifier = Modifier.padding(start = 10.dp))
    }
}

@Composable
fun ParentPanelScreen(
    onBack: () -> Unit,
    onChangePin: () -> Unit,
    onStoredData: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    onTermsOfUse: () -> Unit,
    onDataDeleted: () -> Unit,
) {
    val container = LocalAppContainer.current
    val vm: ParentPanelViewModel = viewModel(
        factory = container.vmFactory { ParentPanelViewModel(parentSettings, settingsRepository, profileRepository, clock, brushingRepository, economyRepository.level) },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val denied by vm.denied.collectAsStateWithLifecycle()
    val deleted by vm.deleted.collectAsStateWithLifecycle()
    LaunchedEffect(denied) { if (denied) onBack() }
    LaunchedEffect(deleted) { if (deleted) onDataDeleted() }

    var tab by rememberSaveable { mutableStateOf(ParentTab.OVERVIEW) }
    if (state.deleteStep == DeleteStep.PIN) {
        val entry by vm.deletePin.state.collectAsStateWithLifecycle()
        BackHandler(onBack = vm::cancelDelete)
        PinScreen(R.string.parent_delete_pin_title, R.string.parent_delete_pin_subtitle, entry, vm.deletePin::digit, vm.deletePin::backspace, vm::cancelDelete)
        return
    }
    var showingDentistSummary by remember { mutableStateOf(false) }
    var guidance by remember { mutableStateOf<ParentGuide?>(null) }
    var editing by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var notificationsBlocked by remember { mutableStateOf(false) }
    LifecycleResumeEffect(context) {
        val channel = context.getSystemService(NotificationManager::class.java)
            .getNotificationChannel(NotificationHelper.CHANNEL_ID)
        notificationsBlocked = !NotificationManagerCompat.from(context).areNotificationsEnabled() ||
            channel?.importance == NotificationManager.IMPORTANCE_NONE
        onPauseOrDispose { }
    }
    if (showingDentistSummary) {
        BackHandler { showingDentistSummary = false }
        DentistSummaryScreen(state.dentistSummary) { showingDentistSummary = false }
        return
    }
    guidance?.let { page ->
        BackHandler { guidance = null }
        ParentGuideScreen(page, state.child?.birthYear, state.today) { guidance = null }
        return
    }
    var timePicker by remember { mutableStateOf<TimePickerDialog?>(null) }
    DisposableEffect(timePicker) {
        val dialog = timePicker
        onDispose { dialog?.dismiss() }
    }
    fun pickTime(initial: LocalTime, onPicked: (LocalTime) -> Unit) {
        timePicker = TimePickerDialog(context, { _, h, m -> onPicked(LocalTime.of(h, m)) }, initial.hour, initial.minute, true).apply {
            window?.let(::protectParentWindow)
            setOnDismissListener { if (timePicker === this) timePicker = null }
            show()
        }
    }
    ParentPanelContent(
        state,
        ParentPanelActions(
            onBack = onBack,
            onPreviousMonth = vm::previousMonth,
            onNextMonth = vm::nextMonth,
            onDay = vm::select,
            onRepair = vm::repair,
            onDuration = vm::setDuration,
            onHapticsEnabled = vm::setHapticsEnabled,
            onBrushingSound = vm::setBrushingSound,
            onProBrushing = vm::setProBrushing,
            onBedtimeEnding = vm::setBedtimeEnding,
            onMaintenanceMode = vm::setMaintenanceMode,
            onBrushingVoice = vm::setBrushingVoice,
            onMorning = { pickTime(state.morning, vm::setMorning) },
            onEvening = { pickTime(state.evening, vm::setEvening) },
            onMorningEnabled = vm::setMorningEnabled,
            onEveningEnabled = vm::setEveningEnabled,
            onDentistDate = vm::setDentistDate,
            onDentistReminder = vm::setDentistReminder,
            onDentistConfirm = vm::confirmDentistVisit,
            onDentistSummary = {
                vm.loadDentistSummary()
                showingDentistSummary = true
            },
            onChangePin = onChangePin,
            onStoredData = onStoredData,
            onPrivacyPolicy = onPrivacyPolicy,
            onTermsOfUse = onTermsOfUse,
            onDelete = vm::startDelete,
            onEdit = { editing = true },
            onHowToHelp = { guidance = ParentGuide.HELP },
            onEmergency = { guidance = ParentGuide.EMERGENCY },
            onNotificationSettings = {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                )
            },
        ),
        tab = tab,
        onTab = { tab = it },
        notificationsBlocked = notificationsBlocked,
    )
    state.detail?.let { DayDetailSheet(it, vm::closeDetail) }
    val child = state.child
    if (editing && child != null) {
        EditChildDialog(child.name, child.birthYear, { editing = false }) { name, year ->
            vm.editChild(name, year)
            editing = false
        }
    }
    if (state.deleteStep == DeleteStep.CONFIRM) {
        AlertDialog(
            onDismissRequest = vm::cancelDelete,
            title = { ProtectParentDialog(); Text(stringResource(R.string.parent_delete_confirm_title), style = BrushyType.Title) },
            text = { Text(stringResource(R.string.parent_delete_confirm_body), style = BrushyType.Body) },
            confirmButton = {
                HapticTextButton(onClick = vm::confirmDelete) { Text(stringResource(R.string.parent_delete_continue), style = BrushyType.Label, color = BrushyColors.Red) }
            },
            dismissButton = {
                HapticTextButton(onClick = vm::cancelDelete) { Text(stringResource(R.string.parent_cancel), style = BrushyType.Label, color = BrushyColors.TextPrimary) }
            },
            containerColor = BrushyColors.White,
            // A dialog is its own window: keep it out of screenshots/recents like the panel.
            properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
        )
    }
}

class ParentPanelActions(
    val onBack: () -> Unit = {},
    val onPreviousMonth: () -> Unit = {},
    val onNextMonth: () -> Unit = {},
    val onDay: (CalendarDay) -> Unit = {},
    val onRepair: () -> Unit = {},
    val onDuration: (Int) -> Unit = {},
    val onMorning: () -> Unit = {},
    val onEvening: () -> Unit = {},
    val onMorningEnabled: (Boolean) -> Unit = {},
    val onEveningEnabled: (Boolean) -> Unit = {},
    val onDentistDate: (LocalDate?) -> Unit = {},
    val onDentistReminder: (Boolean) -> Unit = {},
    val onDentistConfirm: (LocalDate) -> Unit = {},
    val onDentistSummary: () -> Unit = {},
    val onChangePin: () -> Unit = {},
    val onStoredData: () -> Unit = {},
    val onPrivacyPolicy: () -> Unit = {},
    val onTermsOfUse: () -> Unit = {},
    val onDelete: () -> Unit = {},
    val onEdit: () -> Unit = {},
    val onHowToHelp: () -> Unit = {},
    val onEmergency: () -> Unit = {},
    val onNotificationSettings: () -> Unit = {},
    val onHapticsEnabled: (Boolean) -> Unit = {},
    val onBrushingSound: (Boolean) -> Unit = {},
    val onProBrushing: (Boolean) -> Unit = {},
    val onBedtimeEnding: (Boolean) -> Unit = {},
    val onMaintenanceMode: (Boolean) -> Unit = {},
    val onBrushingVoice: (Boolean) -> Unit = {},
)

enum class ParentTab(@StringRes val title: Int) {
    OVERVIEW(R.string.parent_overview),
    SETTINGS(R.string.parent_controls),
    PRIVACY(R.string.parent_privacy_tab),
}

@Composable
fun ParentPanelContent(
    state: ParentPanelState,
    actions: ParentPanelActions,
    tab: ParentTab = ParentTab.OVERVIEW,
    onTab: (ParentTab) -> Unit = {},
    notificationsBlocked: Boolean = false,
) {
    Column(
        Modifier.fillMaxSize().background(BrushyColors.White)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        BackLink(actions.onBack)
        Text(stringResource(R.string.parent_panel_title), style = BrushyType.Title, modifier = Modifier.padding(horizontal = 12.dp))
        // Three tab labels share one row; above 1.25× font scale they would break mid-word, so they stop growing there.
        val fontScale = LocalDensity.current.fontScale
        val tabStyle = BrushyType.Label.copy(fontSize = BrushyType.Label.fontSize * (minOf(fontScale, 1.25f) / fontScale))
        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp).selectableGroup()) {
            ParentTab.entries.forEach { item ->
                Text(
                    stringResource(item.title),
                    Modifier.weight(1f).clip(BrushyShapes.Pill)
                        .background(if (item == tab) DayFill else Color.Transparent)
                        .hapticSelectable(item == tab, role = Role.Tab) { onTab(item) }
                        .heightIn(min = 48.dp).padding(vertical = 12.dp),
                    style = tabStyle,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            }
        }
        SectionDivider()
        key(tab) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                when (tab) {
                    ParentTab.OVERVIEW -> {
                        state.week?.let { ParentWeekOverview(it, state.streak) }
                        Column(Modifier.padding(horizontal = 12.dp)) {
                            GroupLabel(R.string.parent_analytics)
                            MonthRow(state, actions)
                        }
                        CalendarCard(state, actions.onDay)
                        BrushyCard(
                            Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 16.dp),
                            shape = BrushyShapes.Bubble,
                            elevation = 4.dp,
                        ) {
                            Text(stringResource(R.string.parent_repair_title), style = BrushyType.Title.copy(fontSize = 19.sp), modifier = Modifier.semantics { heading() })
                            Text(stringResource(R.string.parent_repair_text), style = SupportingText.copy(fontSize = 14.sp, lineHeight = 20.sp), modifier = Modifier.padding(top = 6.dp))
                            BrushyButton(
                                stringResource(R.string.parent_repair_button),
                                actions.onRepair,
                                Modifier.padding(top = 12.dp).heightIn(min = 48.dp),
                                size = ButtonSize.Small,
                            )
                            state.message?.let { RepairMessageText(it) }
                        }
                        SettingsGroup(R.string.parent_group_guides) {
                            LinkRow(R.string.dentist_summary_title, actions.onDentistSummary)
                            RowDivider()
                            LinkRow(R.string.parent_help, actions.onHowToHelp)
                            RowDivider()
                            LinkRow(R.string.parent_emergency, actions.onEmergency)
                        }
                    }
                    ParentTab.SETTINGS -> Column {
                        state.child?.let { child ->
                            SettingsGroup(R.string.parent_group_child) {
                                LinkRow(
                                    child.name, actions.onEdit,
                                    supporting = stringResource(R.string.stored_birth_year, child.birthYear.toString()),
                                    onClickLabel = stringResource(R.string.parent_edit_child),
                                )
                            }
                        }
                        SettingsGroup(R.string.parent_group_brushing) {
                            SettingRow(stringResource(R.string.parent_duration)) { DurationToggle(state.durationMin, actions.onDuration) }
                            RowDivider()
                            val recommendPro = state.brushyLevel >= 4 ||
                                state.child?.let { !ProfileRules.isYoung(it.birthYear, state.today) } == true
                            ParentSwitch(
                                R.string.parent_pro_brushing, state.proBrushing, actions.onProBrushing,
                                supporting = stringResource(if (recommendPro && !state.proBrushing) R.string.parent_pro_suggested else R.string.parent_pro_details),
                            )
                            RowDivider()
                            ParentSwitch(R.string.parent_bedtime_ending, state.bedtimeEnding, actions.onBedtimeEnding)
                            if (state.diplomaEarned) {
                                RowDivider()
                                ParentSwitch(
                                    R.string.parent_maintenance_mode, state.maintenanceMode, actions.onMaintenanceMode,
                                    supporting = stringResource(R.string.parent_maintenance_note),
                                )
                            }
                        }
                        SettingsGroup(R.string.parent_group_sound) {
                            ParentSwitch(R.string.parent_brushing_sound, state.brushingSound, actions.onBrushingSound)
                            RowDivider()
                            ParentSwitch(R.string.parent_brushing_voice, state.brushingVoice, actions.onBrushingVoice, enabled = state.brushingSound)
                            RowDivider()
                            ParentSwitch(R.string.parent_haptics, state.hapticsEnabled, actions.onHapticsEnabled)
                        }
                        SettingsGroup(R.string.parent_group_reminders) {
                            if (notificationsBlocked) NotificationsBlockedNotice(actions.onNotificationSettings)
                            ParentSwitch(R.string.parent_morning, state.morningEnabled, actions.onMorningEnabled) {
                                if (state.morningEnabled) TimePill(state.morning, R.string.parent_morning, actions.onMorning)
                            }
                            RowDivider()
                            ParentSwitch(R.string.parent_evening, state.eveningEnabled, actions.onEveningEnabled) {
                                if (state.eveningEnabled) TimePill(state.evening, R.string.parent_evening, actions.onEvening)
                            }
                        }
                        DentistSettings(state, actions)
                        SettingsGroup(R.string.parent_group_security) {
                            LinkRow(R.string.parent_change_pin, actions.onChangePin)
                        }
                        Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) { HapticsLabEntry() }
                    }
                    ParentTab.PRIVACY -> Column {
                        SettingsGroup(null) {
                            LinkRow(R.string.parent_stored_data, actions.onStoredData)
                            RowDivider()
                            LinkRow(R.string.terms_title, actions.onTermsOfUse)
                            RowDivider()
                            LinkRow(R.string.parent_privacy, actions.onPrivacyPolicy)
                        }
                        SettingsGroup(null, Modifier.padding(top = 20.dp)) {
                            LinkRow(
                                R.string.parent_delete, actions.onDelete, color = BrushyColors.Red,
                                supporting = stringResource(R.string.parent_delete_hint),
                            )
                        }
                    }
                }
                Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            }
        }
    }
}

@Composable
private fun EditChildDialog(
    initialName: String,
    initialYear: Int,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var year by remember { mutableStateOf(initialYear.toString()) }
    val validName = ProfileRules.normalizeName(name) != null
    val currentYear = LocalAppContainer.current.clock.today().year
    val validYear = ProfileRules.isValidBirthYear(year, currentYear)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { ProtectParentDialog(); Text(stringResource(R.string.parent_edit_child)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    name, { name = it }, label = { Text(stringResource(R.string.parent_child_name)) },
                    singleLine = true, isError = !validName,
                    supportingText = if (validName) null else { { Text(stringResource(R.string.parent_invalid_name)) } },
                )
                OutlinedTextField(
                    year, { year = it }, label = { Text(stringResource(R.string.parent_child_year)) },
                    singleLine = true, isError = !validYear,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (validYear) null else { { Text(stringResource(R.string.parent_invalid_year, currentYear)) } },
                )
            }
        },
        confirmButton = {
            HapticTextButton(onClick = { onSave(name, year) }, enabled = validName && validYear, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.parent_save))
            }
        },
        dismissButton = {
            HapticTextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.parent_cancel)) }
        },
        properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
    )
}

@Composable
internal fun ProtectParentDialog() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    SideEffect { protectParentWindow(window) }
}

internal fun protectParentWindow(window: android.view.Window) {
    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    window.decorView.filterTouchesWhenObscured = true
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        runCatching { window.setHideOverlayWindows(true) }
    }
}

/** Small caps label above a settings card or panel section. */
@Composable
private fun GroupLabel(@StringRes title: Int, modifier: Modifier = Modifier) {
    Text(
        stringResource(title).uppercase(),
        style = GroupLabelText,
        modifier = modifier.padding(start = 16.dp, top = 22.dp, bottom = 8.dp).semantics { heading() },
    )
}

/** One card of related rows; separate the rows with [RowDivider]. */
@Composable
internal fun SettingsGroup(
    @StringRes title: Int?,
    modifier: Modifier = Modifier,
    @StringRes footer: Int? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        if (title != null) GroupLabel(title) else Spacer(Modifier.height(16.dp))
        BrushyCard(Modifier.fillMaxWidth(), shape = BrushyShapes.Bubble, elevation = 4.dp, contentPadding = PaddingValues(0.dp)) {
            Column(Modifier.clip(BrushyShapes.Bubble).padding(vertical = 4.dp), content = content)
        }
        footer?.let { Text(stringResource(it), style = SupportingText, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)) }
    }
}

@Composable
internal fun RowDivider(indent: Dp = 16.dp) =
    Box(Modifier.padding(start = indent).fillMaxWidth().height(1.dp).background(RowDividerColor))

@Composable
private fun SectionDivider() = Box(Modifier.fillMaxWidth().height(1.dp).background(DividerColor))

/** "travanj 2026." with the month chevrons (added to the design). */
@Composable
private fun MonthRow(state: ParentPanelState, actions: ParentPanelActions) {
    val months = stringArrayResource(R.array.parent_months)
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("${months[state.month.monthValue - 1]} ${state.month.year}.", style = ParentText, modifier = Modifier.weight(1f))
        Chevron(R.string.cd_prev_month, state.canGoBack, actions.onPreviousMonth, flip = false)
        Chevron(R.string.cd_next_month, state.canGoForward, actions.onNextMonth, flip = true)
    }
}

@Composable
private fun Chevron(@StringRes description: Int, enabled: Boolean, onClick: () -> Unit, flip: Boolean) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).hapticClickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BrushyIcon(
            AssetKeys.BACK,
            Modifier.size(16.dp).rotate(if (flip) 180f else 0f).alpha(if (enabled) 1f else 0.25f),
            stringResource(description),
            tint = BrushyColors.TextPrimary,
        )
    }
}

/** Monday-first month grid. Empty cells preserve the weekday alignment and loading height. */
@Composable
internal fun CalendarCard(state: ParentPanelState, onDay: (CalendarDay) -> Unit) {
    val columnCount = DayOfWeek.entries.size
    val leadingDays = state.month.atDay(1).dayOfWeek.value - 1
    val rows = (leadingDays + state.month.lengthOfMonth() + columnCount - 1) / columnCount
    val days = state.days.associateBy { it.date.dayOfMonth }
    val initials = stringResource(R.string.week_letters)
    val weekdays = stringArrayResource(R.array.cd_weekdays)
    BrushyCard(
        Modifier.fillMaxWidth().padding(horizontal = 6.dp).padding(top = 6.dp),
        shape = BrushyShapes.Bubble,
        elevation = 8.dp,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 13.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            initials.forEachIndexed { column, initial ->
                Text(
                    initial.toString(),
                    Modifier.weight(1f).clearAndSetSemantics { contentDescription = weekdays[column] },
                    style = BrushyType.Caption,
                    textAlign = TextAlign.Center,
                )
            }
        }
        repeat(rows) { row ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                repeat(columnCount) { column ->
                    val day = days[row * columnCount + column + 1 - leadingDays]
                    Box(Modifier.weight(1f).height(49.dp), contentAlignment = Alignment.Center) {
                        if (day != null) DayCircle(day, day.date == state.selected, day.date <= state.today, onDay)
                    }
                }
            }
        }
        CalendarLegend()
    }
}

/** What the ring colours mean; the screen reader already hears the status on every day. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarLegend() {
    FlowRow(
        Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 10.dp).clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LegendItem(R.string.parent_legend_two) { LegendRing(BrushyColors.Green) }
        LegendItem(R.string.parent_legend_one) { LegendRing(BrushyColors.CalendarYellow) }
        LegendItem(R.string.parent_legend_none) { LegendRing(BrushyColors.Red) }
        LegendItem(R.string.parent_legend_repaired) {
            Box(Modifier.size(14.dp).background(BrushyColors.Green, CircleShape), contentAlignment = Alignment.Center) {
                BrushyIcon(AssetKeys.CHECK, Modifier.size(8.dp), tint = BrushyColors.White)
            }
        }
    }
}

@Composable
private fun LegendItem(@StringRes label: Int, mark: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        mark()
        Text(stringResource(label), style = BrushyType.Caption, color = BrushyColors.TextSecondary, modifier = Modifier.padding(start = 6.dp))
    }
}

@Composable
private fun LegendRing(color: Color) = Box(Modifier.size(14.dp).background(DayFill, CircleShape).border(2.dp, color, CircleShape))

@Composable
private fun DayCircle(day: CalendarDay, selected: Boolean, canOpen: Boolean, onDay: (CalendarDay) -> Unit) {
    val ring = when (day.ring) {
        DayRing.GREEN -> BrushyColors.Green
        DayRing.YELLOW -> BrushyColors.CalendarYellow
        DayRing.RED -> BrushyColors.Red
        DayRing.NONE -> null
    }
    val repairedText = stringResource(R.string.cd_day_repaired)
    val selectedText = stringResource(R.string.cd_day_selected)
    val date = day.date.format(DateTimeFormatter.ofPattern("d. MMMM", BrushyLocale))
    val status = when {
        day.repaired -> repairedText
        day.completedSessions > 0 -> androidx.compose.ui.res.pluralStringResource(R.plurals.cd_parent_brushings, day.completedSessions, day.completedSessions)
        day.ring == DayRing.RED -> stringResource(R.string.cd_day_missed)
        else -> stringResource(R.string.cd_day_empty)
    }
    Box(
        Modifier.fillMaxSize().minimumInteractiveComponentSize()
            .semantics { contentDescription = listOfNotNull(date, status, selectedText.takeIf { selected }).joinToString(", ") }
            .hapticClickable(enabled = canOpen, role = Role.Button) { onDay(day) },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(42.dp)) {
            Box(
                Modifier
                    .size(40.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(if (selected) BrushyColors.Red else DayFill, CircleShape)
                    .then(if (ring != null) Modifier.border(2.dp, ring, CircleShape) else Modifier)
                    .clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    day.date.dayOfMonth.toString(),
                    style = BrushyType.Label.copy(fontSize = 13.sp, lineHeight = 15.sp),
                    color = if (selected) BrushyColors.White else BrushyColors.TextPrimary,
                )
            }
            if (day.repaired) {
                Box(
                    Modifier.size(14.dp).align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp).background(BrushyColors.Green, CircleShape).border(1.dp, BrushyColors.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { BrushyIcon(AssetKeys.CHECK, Modifier.size(8.dp), tint = BrushyColors.White) }
            }
        }
    }
}

@Composable
private fun RepairMessageText(message: RepairMessage) {
    val text = when (message) {
        RepairMessage.PickADay -> stringResource(R.string.parent_repair_hint)
        is RepairMessage.Repaired -> stringResource(R.string.parent_repair_done, "${message.date.dayOfMonth}.${message.date.monthValue}.")
        RepairMessage.WeeklyLimit -> stringResource(R.string.parent_repair_weekly_limit)
        RepairMessage.NotAllowed -> stringResource(R.string.parent_repair_not_allowed)
    }
    val color = if (message is RepairMessage.Repaired) BrushyColors.Green else BrushyColors.ErrorText
    Text(text, style = BrushyType.Caption.copy(fontSize = 13.sp), color = color, modifier = Modifier.padding(top = 10.dp))
}

/** The one settings row: title, optional grey line under it, one control at the end. */
@Composable
internal fun SettingRow(
    label: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    color: Color = BrushyColors.TextPrimary,
    enabled: Boolean = true,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp).alpha(if (enabled) 1f else 0.45f)) {
            Text(label, style = RowText, color = color)
            supporting?.let { Text(it, style = SupportingText, modifier = Modifier.padding(top = 2.dp)) }
        }
        trailing()
    }
}

@Composable
internal fun LinkRow(
    @StringRes label: Int,
    onClick: () -> Unit,
    color: Color = BrushyColors.TextPrimary,
    supporting: String? = null,
) = LinkRow(stringResource(label), onClick, color = color, supporting = supporting)

/** A row that opens something: chevron at the end. */
@Composable
internal fun LinkRow(
    label: String,
    onClick: () -> Unit,
    color: Color = BrushyColors.TextPrimary,
    supporting: String? = null,
    onClickLabel: String? = null,
) {
    SettingRow(
        label,
        Modifier.hapticClickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick),
        supporting = supporting,
        color = color,
    ) {
        BrushyIcon(AssetKeys.BACK, Modifier.size(14.dp).rotate(180f), tint = BrushyColors.TextSecondary)
    }
}

/** A switch row; [extra] sits between the text and the switch (the reminder time). */
@Composable
internal fun ParentSwitch(
    @StringRes label: Int,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    extra: @Composable RowScope.() -> Unit = {},
) {
    SettingRow(
        stringResource(label),
        modifier.hapticToggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
        supporting = supporting,
        enabled = enabled,
    ) {
        extra()
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

/** Blocked-notification warning at the top of the reminders card. */
@Composable
private fun NotificationsBlockedNotice(onOpenSettings: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(BrushyShapes.ShopCard)
            .background(BrushyColors.YellowLight.copy(alpha = 0.45f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(stringResource(R.string.parent_notifications_blocked), style = RowText)
        Text(
            stringResource(R.string.parent_notification_settings),
            style = RowText,
            color = BrushyColors.BrushyBlue,
            modifier = Modifier
                .fillMaxWidth()
                .hapticClickable(role = Role.Button, onClick = onOpenSettings)
                .heightIn(min = 48.dp)
                .padding(vertical = 12.dp),
        )
    }
}

/** "2 min | 3 min" segmented toggle. */
@Composable
private fun DurationToggle(minutes: Int, onChange: (Int) -> Unit) {
    Row(Modifier.width(124.dp).heightIn(min = 48.dp).selectableGroup().background(DayFill, BrushyShapes.Pill).padding(2.dp)) {
        listOf(2 to R.string.parent_duration_2, 3 to R.string.parent_duration_3).forEach { (value, label) ->
            val on = value == minutes
            Box(
                Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .clip(BrushyShapes.Pill)
                    .background(if (on) BrushyColors.White else Color.Transparent)
                    .hapticSelectable(selected = on, role = Role.RadioButton) { onChange(value) },
                contentAlignment = Alignment.Center,
            ) { Text(stringResource(label), style = BrushyType.Label.copy(fontSize = 13.sp), color = if (on) BrushyColors.TextPrimary else Color(0xFF6E6E6E)) }
        }
    }
}

/** "08:00" outlined pill; opens a 24 h time picker. */
@Composable
private fun TimePill(time: LocalTime, @StringRes label: Int, onClick: () -> Unit) {
    val formatted = time.format(DateTimeFormatter.ofPattern("HH:mm", BrushyLocale))
    val description = stringResource(R.string.parent_reminder_time, stringResource(label), formatted)
    Box(
        Modifier
            .semantics { contentDescription = description }
            .padding(end = 12.dp)
            .width(80.dp).minimumInteractiveComponentSize().heightIn(min = 48.dp)
            .clip(BrushyShapes.Pill)
            .border(1.dp, Color(0xFFA5A5A5), BrushyShapes.Pill)
            .hapticClickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(formatted, Modifier.clearAndSetSemantics {}, style = BrushyType.Caption.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)) }
}

/** "Promijeni PIN": old → new → confirm, same layout as the gate. */
@Composable
fun ChangePinScreen(onDone: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: ChangePinViewModel = viewModel(factory = container.vmFactory { ChangePinViewModel(parentSettings) })
    val state by vm.state.collectAsStateWithLifecycle()
    val old by vm.oldEntry.state.collectAsStateWithLifecycle()
    if (state.step == ChangePinStep.DONE) {
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(1_200)
            onDone()
        }
    }
    val title = when (state.step) {
        ChangePinStep.OLD -> R.string.change_pin_old
        ChangePinStep.NEW -> R.string.change_pin_new
        ChangePinStep.CONFIRM -> R.string.change_pin_confirm
        ChangePinStep.DONE -> R.string.change_pin_done
    }
    // DONE shows all four circles filled under "PIN je promijenjen."
    val entry = if (state.step == ChangePinStep.OLD) old else PinEntryState(digits = if (state.step == ChangePinStep.DONE) "*".repeat(PinRules.LENGTH) else state.digits)
    PinScreen(
        title,
        R.string.change_pin_subtitle,
        entry,
        vm::digit,
        vm::backspace,
        onDone,
        errorOverride = if (state.mismatch) stringResource(R.string.change_pin_mismatch) else null,
    )
}

/** "Spremljeni podaci": exactly what Brushy stores; nothing leaves the device. */
@Composable
fun StoredDataScreen(onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: StoredDataViewModel = viewModel(
        factory = container.vmFactory { StoredDataViewModel(profileRepository, brushingRepository.completedSessionCount, economyRepository, shopRepository) },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    StoredDataContent(state, onBack)
}

/** One collapsible category of "Spremljeni podaci": what it holds, why, and the exact stored items. */
private class StoredGroup(
    @StringRes val title: Int,
    @StringRes val purpose: Int,
    val icon: String,
    val summary: String?,
    val items: List<String>,
)

@Composable
fun StoredDataContent(state: StoredDataState, onBack: () -> Unit) {
    val none = stringResource(R.string.stored_empty)
    val groups = listOf(
        StoredGroup(
            R.string.stored_g_child, R.string.stored_g_child_why, AssetKeys.USER,
            stringResource(R.string.stored_g_child_summary, state.childName ?: none, state.birthYear?.toString() ?: none),
            listOf(
                stringResource(R.string.stored_child, state.childName ?: none),
                stringResource(R.string.stored_birth_year, state.birthYear?.toString() ?: none),
                stringResource(R.string.stored_created),
            ),
        ),
        StoredGroup(
            R.string.stored_g_brushing, R.string.stored_g_brushing_why, AssetKeys.TOOTH,
            stringResource(R.string.stored_g_brushing_summary, state.sessions),
            listOf(
                stringResource(R.string.stored_sessions, state.sessions),
                stringResource(R.string.stored_streak),
                stringResource(R.string.stored_progress),
            ),
        ),
        StoredGroup(
            R.string.stored_g_rewards, R.string.stored_g_rewards_why, AssetKeys.NAV_SHOP,
            stringResource(R.string.stored_g_rewards_summary, state.balance, state.ownedItems),
            listOf(
                stringResource(R.string.stored_zubici, state.balance),
                stringResource(R.string.stored_items, state.ownedItems),
            ),
        ),
        StoredGroup(
            R.string.stored_g_learning, R.string.stored_g_learning_why, AssetKeys.NAV_QUIZ, null,
            listOf(
                stringResource(R.string.stored_quiz),
                stringResource(R.string.stored_lab),
                stringResource(R.string.stored_tasks),
            ),
        ),
        StoredGroup(
            R.string.stored_g_settings, R.string.stored_g_settings_why, AssetKeys.SETTINGS, null,
            listOf(
                stringResource(R.string.stored_settings),
                stringResource(R.string.stored_vibrate),
                stringResource(R.string.stored_setup),
            ),
        ),
        StoredGroup(R.string.stored_g_dentist, R.string.stored_g_dentist_why, AssetKeys.CALENDAR, null, listOf(stringResource(R.string.stored_dentist))),
        StoredGroup(R.string.stored_g_pin, R.string.stored_g_pin_why, AssetKeys.NAV_PARENT, null, listOf(stringResource(R.string.stored_pin))),
    )
    TextScreen(R.string.stored_title, onBack) {
        Callout(stringResource(R.string.stored_nothing_leaves))
        Paragraph(stringResource(R.string.stored_intro))
        Text(stringResource(R.string.stored_groups_hint), style = SupportingText, modifier = Modifier.padding(bottom = 10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            groups.forEach { StoredGroupCard(it) }
        }
        Column(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.stored_delete_hint), style = BrushyType.Body.copy(lineHeight = 21.sp), modifier = Modifier.fillMaxWidth())
            HapticTextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.stored_delete_action), style = BrushyType.Label, color = BrushyColors.BrushyBlue)
            }
        }
    }
}

@Composable
private fun StoredGroupCard(group: StoredGroup) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    CollapsibleCard(
        expanded,
        onToggle = { expanded = !expanded },
        minHeight = 72.dp,
        header = {
            Box(Modifier.size(44.dp).background(BrushyColors.CyanLight.copy(alpha = 0.5f), CircleShape), contentAlignment = Alignment.Center) {
                BrushyIcon(group.icon, Modifier.size(28.dp))
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(stringResource(group.title), style = RowText)
                Text(stringResource(group.purpose), style = SupportingText, modifier = Modifier.padding(top = 2.dp))
                group.summary?.let {
                    Text(it, style = SupportingText.copy(fontWeight = FontWeight.ExtraBold, color = BrushyColors.BrushyBlue), modifier = Modifier.padding(top = 4.dp))
                }
            }
        },
    ) {
        Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 10.dp)) { group.items.forEach { Bullet(it) } }
    }
}

/**
 * A card whose header opens and closes [body]. Spremljeni podaci and the legal documents share it so the parent
 * area reads as one system. The expand animation follows the system animation scale (reduced motion).
 */
@Composable
private fun CollapsibleCard(
    expanded: Boolean,
    onToggle: () -> Unit,
    minHeight: Dp,
    header: @Composable RowScope.() -> Unit,
    body: @Composable ColumnScope.() -> Unit,
) {
    val stateText = stringResource(if (expanded) R.string.stored_state_open else R.string.stored_state_closed)
    BrushyCard(Modifier.fillMaxWidth(), shape = BrushyShapes.Bubble, elevation = 4.dp, contentPadding = PaddingValues(0.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .clip(BrushyShapes.Bubble)
                .hapticClickable(
                    onClickLabel = stringResource(if (expanded) R.string.stored_action_close else R.string.stored_action_open),
                    role = Role.Button,
                    onClick = onToggle,
                )
                .semantics { stateDescription = stateText }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            header()
            BrushyIcon(AssetKeys.BACK, Modifier.size(14.dp).rotate(if (expanded) 90f else 270f), tint = BrushyColors.TextSecondary)
        }
        AnimatedVisibility(
            expanded,
            enter = expandVertically(BrushyMotion.screen()) + fadeIn(BrushyMotion.screen()),
            exit = shrinkVertically(BrushyMotion.screen()) + fadeOut(BrushyMotion.screen()),
        ) {
            Column {
                RowDivider()
                body()
            }
        }
    }
}

// The summary and contact of each document are shown outside the collapsible sections.
private val TermsSections = listOf(
    R.string.terms_h_provider to R.string.terms_p_provider,
    R.string.terms_h_acceptance to R.string.terms_p_acceptance,
    R.string.terms_h_app to R.string.terms_p_app,
    R.string.terms_h_dental to R.string.terms_p_dental,
    R.string.terms_h_free to R.string.terms_p_free,
    R.string.terms_h_parent to R.string.terms_p_parent,
    R.string.terms_h_permitted to R.string.terms_p_permitted,
    R.string.terms_h_rights to R.string.terms_p_rights,
    R.string.terms_h_data to R.string.terms_p_data,
    R.string.terms_h_warranty to R.string.terms_p_warranty,
    R.string.terms_h_liability to R.string.terms_p_liability,
    R.string.terms_h_changes to R.string.terms_p_changes,
    R.string.terms_h_law to R.string.terms_p_law,
)

/** One icon per "Ukratko" point, in the order of the points in the string. */
private val TermsSummaryIcons = listOf(AssetKeys.CHECK, AssetKeys.TOOTH, AssetKeys.SHIELD, AssetKeys.NAV_PARENT)

private val PrivacySections = listOf(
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

private val PrivacySummaryIcons = listOf(AssetKeys.SHIELD, AssetKeys.USER, AssetKeys.NAV_PARENT)

@Composable
fun TermsOfUseScreen(onBack: () -> Unit, includePrivacyPolicy: Boolean = false) {
    // One section open at a time, across both documents during onboarding.
    var open by rememberSaveable { mutableStateOf<Int?>(null) }
    val toggle = { section: Int -> open = if (open == section) null else section }
    TextScreen(R.string.terms_document_title, onBack) {
        Text(stringResource(R.string.terms_version), style = BrushyType.Caption, color = BrushyColors.TextSecondary)
        SummaryCard(R.string.terms_h_summary, stringResource(R.string.terms_p_summary), TermsSummaryIcons)
        LegalSections(TermsSections, open, toggle)
        ContactCard(stringResource(R.string.terms_h_contact), stringResource(R.string.terms_p_contact))
        if (includePrivacyPolicy) {
            Spacer(Modifier.height(36.dp))
            DocumentTitle(R.string.privacy_title)
            PrivacyPolicyContent(open, toggle)
        }
    }
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    var open by rememberSaveable { mutableStateOf<Int?>(null) }
    TextScreen(R.string.privacy_title, onBack) { PrivacyPolicyContent(open) { section -> open = if (open == section) null else section } }
}

@Composable
private fun PrivacyPolicyContent(open: Int?, onToggle: (Int) -> Unit) {
    Text(stringResource(R.string.privacy_updated), style = BrushyType.Caption, color = BrushyColors.TextSecondary)
    SummaryCard(R.string.privacy_h_parent_summary, stringResource(R.string.privacy_p_parent_summary), PrivacySummaryIcons)
    LegalSections(PrivacySections, open, onToggle) {
        LegalSection(R.string.credits_title, open == R.string.credits_title, { onToggle(R.string.credits_title) }) {
            Heading(stringResource(R.string.credits_h_art))
            LegalText(stringResource(R.string.credits_p_art))
            Heading(stringResource(R.string.credits_h_font))
            LegalText(stringResource(R.string.credits_p_font))
        }
    }
    ContactCard(stringResource(R.string.privacy_h_contact), stringResource(R.string.privacy_p_contact))
}

@Composable
private fun DocumentTitle(@StringRes title: Int) {
    Text(
        stringResource(title),
        style = BrushyType.Headline.copy(fontSize = 26.sp),
        modifier = Modifier.padding(top = 8.dp, bottom = 12.dp).semantics { heading() },
    )
}

/** "Ukratko": the key points of a document, one icon each, always visible above the full text. */
@Composable
private fun SummaryCard(@StringRes title: Int, points: String, icons: List<String>) {
    Column(
        Modifier.fillMaxWidth().padding(top = 14.dp)
            .background(BrushyColors.CyanLight.copy(alpha = 0.5f), BrushyShapes.Card).padding(16.dp),
    ) {
        Text(stringResource(title), style = BrushyType.Title.copy(fontSize = 19.sp), modifier = Modifier.semantics { heading() })
        points.lines().map { it.removePrefix("• ").trim() }.filter { it.isNotEmpty() }.forEachIndexed { i, point ->
            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).background(BrushyColors.White, CircleShape), contentAlignment = Alignment.Center) {
                    BrushyIcon(icons.getOrElse(i) { AssetKeys.CHECK }, Modifier.size(24.dp))
                }
                Text(point, style = LegalBody, modifier = Modifier.padding(start = 12.dp))
            }
        }
    }
}

/** The full text of a document as collapsed sections, opened one at a time. */
@Composable
private fun LegalSections(
    sections: List<Pair<Int, Int>>,
    open: Int?,
    onToggle: (Int) -> Unit,
    more: @Composable ColumnScope.() -> Unit = {},
) {
    Text(
        stringResource(R.string.legal_full_text).uppercase(),
        style = GroupLabelText,
        modifier = Modifier.padding(top = 24.dp).semantics { heading() },
    )
    Text(stringResource(R.string.legal_sections_hint), style = SupportingText, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        sections.forEach { (h, p) ->
            LegalSection(h, open == h, { onToggle(h) }) { LegalText(stringResource(p)) }
        }
        more()
    }
}

@Composable
private fun LegalSection(@StringRes title: Int, expanded: Boolean, onToggle: () -> Unit, body: @Composable ColumnScope.() -> Unit) {
    CollapsibleCard(
        expanded,
        onToggle,
        minHeight = 56.dp,
        header = {
            Text(
                stringResource(title),
                style = RowText.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.weight(1f).padding(end = 12.dp).semantics { heading() },
            )
        },
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 14.dp), content = body)
    }
}

/** Renders a legal string: every line is a paragraph, and lines starting with "• " are bullets. */
@Composable
private fun LegalText(text: String) {
    text.lines().filter { it.isNotBlank() }.forEach { line ->
        if (line.startsWith("• ")) Bullet(line.removePrefix("• ")) else Paragraph(line)
    }
}

/** Contact at the end of a document. Plain, selectable text: the app has no external links (COMPLIANCE.md). */
@Composable
private fun ContactCard(title: String, text: String) {
    BrushyCard(Modifier.fillMaxWidth().padding(top = 18.dp), shape = BrushyShapes.Bubble, elevation = 4.dp) {
        Text(title, style = BrushyType.Title.copy(fontSize = 19.sp), modifier = Modifier.semantics { heading() })
        SelectionContainer {
            Text(contactText(text), style = LegalBody, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

private val ContactHighlight = Regex("""[\w.+-]+@[\w-]+\.[\w.]*\w|„Brushy:”""")

/** Emphasises the e-mail address and the "Brushy:" subject rule. */
private fun contactText(text: String) = buildAnnotatedString {
    append(text)
    ContactHighlight.findAll(text).forEach {
        addStyle(SpanStyle(color = BrushyColors.BrushyBlue, fontWeight = FontWeight.ExtraBold), it.range.first, it.range.last + 1)
    }
}

@Composable
internal fun TextScreen(@StringRes title: Int, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(BrushyColors.White).verticalScroll(rememberScrollState()).windowInsetsPadding(WindowInsets.statusBars)) {
        BackLink(onBack)
        Column(Modifier.padding(horizontal = 18.dp)) {
            DocumentTitle(title)
            content()
            Spacer(Modifier.height(32.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

private val LegalBody = BrushyType.Body.copy(fontWeight = FontWeight.SemiBold, lineHeight = 22.sp, color = BrushyColors.TextPrimary)

@Composable
private fun Heading(text: String) = Text(text, style = BrushyType.Label.copy(fontSize = 17.sp), modifier = Modifier.padding(top = 18.dp, bottom = 4.dp).semantics { heading() })

@Composable
private fun Paragraph(text: String) =
    Text(text, style = LegalBody, modifier = Modifier.padding(vertical = 5.dp))

@Composable
private fun Bullet(text: String) {
    Row(Modifier.padding(vertical = 4.dp)) {
        Box(Modifier.padding(top = 8.dp, end = 10.dp).size(6.dp).background(BrushyColors.BrushyBlue, CircleShape))
        Text(text, style = LegalBody)
    }
}

@Composable
private fun Callout(text: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 14.dp).background(BrushyColors.CyanLight.copy(alpha = 0.5f), BrushyShapes.Card).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Same icon bubble and text as the documents' "Ukratko" card, so the parent area reads as one system.
        Box(Modifier.size(40.dp).background(BrushyColors.White, CircleShape), contentAlignment = Alignment.Center) {
            BrushyIcon(AssetKeys.SHIELD, Modifier.size(24.dp))
        }
        Text(text, style = LegalBody, modifier = Modifier.padding(start = 12.dp))
    }
}
