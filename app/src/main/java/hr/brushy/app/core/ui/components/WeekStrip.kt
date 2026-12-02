package hr.brushy.app.core.ui.components

import java.time.DayOfWeek
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.streak.DayMark

/**
 * Mon..Sun streak strip. [withLetters] = dashboard "Tjedni niz" card style (letters P U S Č P S N
 * over a blue line); otherwise the compact pill used on the streak screens.
 */
@Composable
fun WeekStrip(days: List<DayMark>, modifier: Modifier = Modifier, withLetters: Boolean = true, circle: Dp = 38.dp, today: DayOfWeek? = null) {
    if (withLetters) {
        val letters = stringResource(R.string.week_letters)
        Column(modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                letters.forEach { Text(it.toString(), Modifier.width(circle).clearAndSetSemantics {}, style = BrushyType.Caption, textAlign = TextAlign.Center) }
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(Modifier.fillMaxWidth().padding(horizontal = 6.dp).height(5.dp).background(BrushyColors.BrushyBlue.copy(alpha = 0.75f), CircleShape))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { WeekDayCircles(days, circle, today) }
            }
        }
    } else {
        Row(
            modifier
                .fillMaxWidth()
                .background(BrushyColors.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) { WeekDayCircles(days, circle, today) }
    }
}

@Composable
internal fun WeekDayCircles(days: List<DayMark>, circle: Dp, today: DayOfWeek?) {
    val weekdays = stringArrayResource(R.array.cd_weekdays)
    days.forEachIndexed { index, mark ->
        DayCircle(mark, circle, weekday = weekdays[index], isToday = today?.value == index + 1)
    }
}

/** One day: green ✓ / grey — / empty grey / yellow chest. */
@Composable
fun DayCircle(mark: DayMark, size: Dp = 38.dp, modifier: Modifier = Modifier, weekday: String? = null, isToday: Boolean = false) {
    val status = stringResource(
        when (mark) {
            DayMark.DONE -> R.string.cd_day_done
            DayMark.MISSED -> R.string.cd_day_missed
            DayMark.EMPTY -> R.string.cd_day_empty
            DayMark.CHEST -> R.string.cd_day_chest
        },
    )
    val today = if (isToday) stringResource(R.string.cd_week_today) else null
    val description = listOfNotNull(weekday, today, status).joinToString(", ")
    val (face, edge) = when (mark) {
        DayMark.DONE -> BrushyColors.Green to BrushyColors.GreenShadow
        DayMark.CHEST -> BrushyColors.Yellow to BrushyColors.YellowShadow
        DayMark.MISSED, DayMark.EMPTY -> BrushyColors.DayEmpty to BrushyColors.DayEmptyShadow
    }
    Box(
        modifier.size(size).semantics { contentDescription = description }
            .background(edge, CircleShape)
            .padding(bottom = 3.dp).background(face, CircleShape)
            .then(if (isToday) Modifier.border(2.dp, BrushyColors.BrushyBlue, CircleShape) else Modifier)
            .then(if (mark == DayMark.DONE || mark == DayMark.MISSED) Modifier.padding(1.dp) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        when (mark) {
            DayMark.DONE -> CheckMark(Modifier.size(size * 0.55f), Color.White)
            DayMark.MISSED -> Box(Modifier.size(width = size * 0.45f, height = 3.dp).background(BrushyColors.TextPrimary, CircleShape))
            DayMark.CHEST -> BrushyIcon(AssetKeys.CHEST, Modifier.size(size * 0.75f))
            DayMark.EMPTY -> Unit
        }
    }
}

/** Bold rounded check glyph drawn in code (week strip, task rows, quiz result). */
@Composable
fun CheckMark(modifier: Modifier = Modifier, color: Color = BrushyColors.Green, strokeFraction: Float = 0.16f) {
    Canvas(modifier) {
        val w = size.minDimension
        val path = Path().apply {
            moveTo(w * 0.18f, w * 0.52f)
            lineTo(w * 0.42f, w * 0.75f)
            lineTo(w * 0.84f, w * 0.28f)
        }
        drawPath(path, color, style = Stroke(width = w * strokeFraction, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

