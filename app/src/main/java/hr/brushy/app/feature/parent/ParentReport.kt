package hr.brushy.app.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Text
import hr.brushy.app.core.haptics.HapticTextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.SecureFlagPolicy
import hr.brushy.app.BrushyLocale
import hr.brushy.app.R
import hr.brushy.app.core.time.Slot
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.model.BrushingRecord
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

internal fun weekStart(date: LocalDate): LocalDate = date.minusDays(date.dayOfWeek.value - 1L)

data class ParentWeek(
    val morning: Int,
    val evening: Int,
    val previous: Int,
    val averageSeconds: Int?,
    val abandoned: Int,
) {
    val total get() = morning + evening

    companion object {
        fun from(today: LocalDate, records: List<BrushingRecord>): ParentWeek {
            val start = weekStart(today)
            val (completed, abandoned) = records.filter { it.localDate in start..today }.partition { it.completed }
            val slots = completed.distinctBy { it.localDate to it.slot }
            val previous = records.filter { it.completed && it.localDate in start.minusWeeks(1)..today.minusWeeks(1) }
                .distinctBy { it.localDate to it.slot }.size
            return ParentWeek(
                morning = slots.count { it.slot == Slot.MORNING },
                evening = slots.count { it.slot == Slot.EVENING },
                previous = previous,
                averageSeconds = completed.takeIf { it.isNotEmpty() }?.map { it.durationSec }?.average()?.roundToInt(),
                abandoned = abandoned.size,
            )
        }
    }
}

data class DayDetail(val date: LocalDate, val sessions: List<BrushingRecord>)

@Composable
internal fun ParentWeekCard(week: ParentWeek) {
    BrushyCard(Modifier.fillMaxWidth().padding(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.parent_week), style = BrushyType.Title)
            Text(stringResource(R.string.parent_week_total, week.total), style = BrushyType.Body)
            Text(stringResource(R.string.parent_week_slots, week.morning, week.evening), style = BrushyType.Body)
            val difference = week.total - week.previous
            Text(
                if (difference == 0) stringResource(R.string.parent_week_same) else {
                    val resource = if (difference > 0) R.plurals.parent_week_more else R.plurals.parent_week_less
                    pluralStringResource(resource, abs(difference), abs(difference))
                },
                style = BrushyType.Body,
            )
            Text(
                stringResource(R.string.parent_week_average, week.averageSeconds?.let(::durationText) ?: stringResource(R.string.stored_empty)),
                style = BrushyType.Body,
            )
            Text(pluralStringResource(R.plurals.parent_week_abandoned, week.abandoned, week.abandoned), style = BrushyType.Body)
            when {
                week.morning < week.evening -> Text(stringResource(R.string.parent_week_tip_morning), style = BrushyType.Body)
                week.evening < week.morning -> Text(stringResource(R.string.parent_week_tip_evening), style = BrushyType.Body)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DayDetailSheet(detail: DayDetail, onClose: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = BrushyColors.White,
        properties = ModalBottomSheetProperties(securePolicy = SecureFlagPolicy.SecureOn),
    ) {
        ProtectParentDialog()
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val date = detail.date.format(DateTimeFormatter.ofPattern("d. MMMM yyyy.", BrushyLocale))
            Text(date, style = BrushyType.Title)
            if (detail.sessions.isEmpty()) Text(stringResource(R.string.parent_day_empty), style = BrushyType.Body)
            detail.sessions.forEach { session ->
                val time = session.startedAt.atZone(session.zoneId).format(DateTimeFormatter.ofPattern("HH:mm", BrushyLocale))
                val slot = stringResource(if (session.slot == Slot.MORNING) R.string.parent_day_morning else R.string.parent_day_evening)
                val status = stringResource(if (session.completed) R.string.parent_day_completed else R.string.parent_day_abandoned)
                Text(stringResource(R.string.parent_day_session, time, slot, durationText(session.durationSec), status), style = BrushyType.Body)
            }
            HapticTextButton(onClick = onClose, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.parent_close))
            }
        }
    }
}

internal fun durationText(seconds: Int): String = "%d:%02d".format(BrushyLocale, seconds / 60, seconds % 60)
