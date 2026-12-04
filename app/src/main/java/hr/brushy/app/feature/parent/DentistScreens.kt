package hr.brushy.app.feature.parent

import android.app.DatePickerDialog
import android.content.DialogInterface
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import hr.brushy.app.core.haptics.HapticTextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import hr.brushy.app.BrushyLocale
import hr.brushy.app.R
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.parent.DentistConfirmation
import hr.brushy.app.domain.parent.DentistSummary
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
internal fun DentistSettings(state: ParentPanelState, actions: ParentPanelActions) {
    val context = LocalContext.current
    val date = state.dentistDate
    var picker by remember { mutableStateOf<DatePickerDialog?>(null) }
    var confirming by remember(date) { mutableStateOf(false) }
    DisposableEffect(picker) {
        val dialog = picker
        onDispose { dialog?.dismiss() }
    }

    SettingsGroup(R.string.parent_group_dentist, footer = R.string.dentist_putovnica_hint) {
        LinkRow(
            stringResource(R.string.dentist_date_label),
            {
                val initial = maxOf(date ?: state.today, state.today)
                picker = DatePickerDialog(context, { _, year, month, day ->
                    actions.onDentistDate(LocalDate.of(year, month + 1, day))
                }, initial.year, initial.monthValue - 1, initial.dayOfMonth).apply {
                    datePicker.minDate = state.today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    window?.let(::protectParentWindow)
                    setOnDismissListener { if (picker === this) picker = null }
                    show()
                    val minHeight = (48 * context.resources.displayMetrics.density).toInt()
                    getButton(DialogInterface.BUTTON_POSITIVE).minimumHeight = minHeight
                    getButton(DialogInterface.BUTTON_NEGATIVE).minimumHeight = minHeight
                }
            },
            supporting = date?.format(DateTimeFormatter.ofPattern("d. MMMM yyyy.", BrushyLocale))
                ?: stringResource(R.string.dentist_date_empty),
            onClickLabel = stringResource(R.string.dentist_select_date),
        )
        RowDivider()
        ParentSwitch(
            R.string.dentist_reminder_switch, state.dentistReminderEnabled, actions.onDentistReminder,
            supporting = if (state.dentistReminderEnabled) stringResource(R.string.dentist_reminder_hint) else null,
        )
        if (date != null) {
            if (date <= state.today) {
                RowDivider()
                LinkRow(R.string.dentist_confirm, { confirming = true })
            }
            RowDivider()
            LinkRow(R.string.dentist_remove_date, { actions.onDentistDate(null) })
        }
        val confirmation = when (state.dentistConfirmation) {
            DentistConfirmation.REWARDED ->
                pluralStringResource(R.plurals.dentist_rewarded, RewardRules.DENTIST_VISIT, RewardRules.DENTIST_VISIT)
            DentistConfirmation.CONFIRMED -> stringResource(R.string.dentist_confirmed)
            else -> null
        }
        confirmation?.let {
            RowDivider()
            Text(it, style = BrushyType.Body, modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp))
        }
    }

    if (confirming && date != null) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { ProtectParentDialog(); Text(stringResource(R.string.dentist_confirm)) },
            text = { Text(stringResource(R.string.dentist_confirm_hint)) },
            confirmButton = {
                HapticTextButton(onClick = {
                    confirming = false
                    actions.onDentistConfirm(date)
                }, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.dentist_confirm_action)) }
            },
            dismissButton = {
                HapticTextButton(onClick = { confirming = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.parent_cancel))
                }
            },
            properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
        )
    }
}

@Composable
internal fun DentistSummaryScreen(summary: DentistSummary?, onBack: () -> Unit) {
    TextScreen(R.string.dentist_summary_title, onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.dentist_summary_period), style = BrushyType.Title)
            if (summary != null) {
                Text(pluralStringResource(R.plurals.dentist_brushings, summary.total, summary.total), style = BrushyType.Body)
                Text(stringResource(R.string.dentist_summary_split, summary.morning, summary.evening), style = BrushyType.Body)
                Text(
                    stringResource(R.string.parent_week_average, summary.averageSeconds?.let(::durationText) ?: stringResource(R.string.stored_empty)),
                    style = BrushyType.Body,
                )
                Text(pluralStringResource(R.plurals.parent_week_abandoned, summary.interrupted, summary.interrupted), style = BrushyType.Body)
            }
            Text(stringResource(R.string.dentist_summary_scope), style = BrushyType.Body)
        }
    }
}
