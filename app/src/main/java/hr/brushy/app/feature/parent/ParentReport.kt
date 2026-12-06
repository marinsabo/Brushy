package hr.brushy.app.feature.parent

import androidx.compose.foundation.layout.Arrangement
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.assets.AssetKeys
import androidx.annotation.StringRes
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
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

/** Pregled header: the numbers a parent checks first, then the week in more detail. */
@Composable
internal fun ParentWeekOverview(week: ParentWeek, streak: Int) {
    val heroes = listOf(
        Hero(AssetKeys.STREAK, AnnotatedString(streak.toString()), pluralStringResource(R.plurals.parent_hero_streak, streak), BrushyColors.DashboardMorning),
        Hero(
            AssetKeys.CALENDAR,
            buildAnnotatedString {
                append(week.total.toString())
                withStyle(SpanStyle(fontSize = 18.sp, color = BrushyColors.TextSecondary)) { append(stringResource(R.string.parent_hero_week_of)) }
            },
            stringResource(R.string.parent_hero_week),
            BrushyColors.CyanLight.copy(alpha = 0.5f),
        ),
        Hero(
            AssetKeys.NAV_TIMER,
            AnnotatedString(week.averageSeconds?.let(::durationText) ?: "–"),
            stringResource(R.string.parent_hero_average),
            BrushyColors.GreenLight.copy(alpha = 0.5f),
        ),
    )
    // Three tiles side by side stop fitting at large font sizes; there each tile gets its own row.
    val wide = LocalDensity.current.fontScale >= 1.3f
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 16.dp)) {
        if (wide) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { heroes.forEach { HeroTile(it, wide = true, Modifier.fillMaxWidth()) } }
        } else {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                heroes.forEach { HeroTile(it, wide = false, Modifier.weight(1f).fillMaxHeight()) }
            }
        }
        val difference = week.total - week.previous
        Text(
            if (difference == 0) stringResource(R.string.parent_week_same) else {
                val resource = if (difference > 0) R.plurals.parent_week_more else R.plurals.parent_week_less
                pluralStringResource(resource, abs(difference), abs(difference))
            },
            style = BrushyType.Caption.copy(fontWeight = FontWeight.Bold, lineHeight = 18.sp),
            color = BrushyColors.TextPrimary,
            modifier = Modifier.padding(start = 4.dp, top = 10.dp),
        )
        BrushyCard(Modifier.fillMaxWidth().padding(top = 14.dp), shape = BrushyShapes.Bubble, elevation = 4.dp) {
            Text(stringResource(R.string.parent_week), style = BrushyType.Title.copy(fontSize = 19.sp), modifier = Modifier.semantics { heading() })
            SlotBar(R.string.parent_week_morning, week.morning, BrushyColors.Yellow)
            SlotBar(R.string.parent_week_evening, week.evening, BrushyColors.BrushyBlue)
            Text(
                pluralStringResource(R.plurals.parent_week_abandoned, week.abandoned, week.abandoned),
                style = BrushyType.Caption.copy(lineHeight = 18.sp),
                color = BrushyColors.TextSecondary,
                modifier = Modifier.padding(top = 12.dp),
            )
            val tip = when {
                week.morning < week.evening -> R.string.parent_week_tip_morning
                week.evening < week.morning -> R.string.parent_week_tip_evening
                else -> null
            }
            tip?.let {
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp).background(BrushyColors.DashboardMorning, BrushyShapes.Card).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrushyIcon(AssetKeys.BULB, Modifier.size(24.dp))
                    Text(stringResource(it), style = BrushyType.Body.copy(fontWeight = FontWeight.SemiBold, lineHeight = 20.sp), modifier = Modifier.padding(start = 10.dp))
                }
            }
        }
    }
}

private class Hero(val icon: String, val value: AnnotatedString, val label: String, val color: Color)

@Composable
private fun HeroTile(hero: Hero, wide: Boolean, modifier: Modifier) {
    val value = @Composable {
        Text(hero.value, style = BrushyType.Display.copy(fontSize = 30.sp, lineHeight = 34.sp), color = BrushyColors.TextPrimary, maxLines = 1)
    }
    val label = @Composable { m: Modifier ->
        Text(hero.label, style = BrushyType.Caption.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 16.sp), color = BrushyColors.TextPrimary, modifier = m)
    }
    val base = modifier.clip(BrushyShapes.Bubble).background(hero.color).semantics(mergeDescendants = true) {}
    if (wide) {
        Row(base.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            BrushyIcon(hero.icon, Modifier.size(28.dp))
            Box(Modifier.padding(horizontal = 12.dp)) { value() }
            label(Modifier.weight(1f))
        }
    } else {
        Column(base.padding(horizontal = 12.dp, vertical = 12.dp)) {
            BrushyIcon(hero.icon, Modifier.size(26.dp))
            Box(Modifier.padding(top = 6.dp)) { value() }
            label(Modifier)
        }
    }
}

/** "Jutro 4/7" with a bar, one per daily slot. */
@Composable
private fun SlotBar(@StringRes label: Int, count: Int, color: Color) {
    val name = stringResource(label)
    val description = stringResource(R.string.parent_week_slot_cd, name, count)
    Column(Modifier.padding(top = 12.dp).clearAndSetSemantics { contentDescription = description }) {
        Row(Modifier.fillMaxWidth()) {
            Text(name, style = BrushyType.Body, modifier = Modifier.weight(1f))
            Text("$count/7", style = BrushyType.Label)
        }
        Box(Modifier.padding(top = 6.dp).fillMaxWidth().height(10.dp).clip(BrushyShapes.Pill).background(BrushyColors.DayEmpty)) {
            if (count > 0) Box(Modifier.fillMaxWidth(count.coerceAtMost(7) / 7f).fillMaxHeight().clip(BrushyShapes.Pill).background(color))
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
