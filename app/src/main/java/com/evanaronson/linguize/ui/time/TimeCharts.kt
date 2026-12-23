package com.evanaronson.linguize.ui.time

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.time.TimeReport
import com.evanaronson.linguize.core.time.TimeTotals
import com.evanaronson.linguize.core.time.WeekTime
import com.evanaronson.linguize.ui.components.ChartAxis
import com.evanaronson.linguize.ui.components.ChartDot
import com.evanaronson.linguize.ui.components.ChartLegend
import com.evanaronson.linguize.ui.components.Meta
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.grouped
import com.evanaronson.linguize.ui.components.shortDate
import com.evanaronson.linguize.ui.components.uiLocale
import com.evanaronson.linguize.ui.theme.Alphas
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Radii
import com.evanaronson.linguize.ui.theme.Sizes
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.ceil

private const val WEEKS_SHOWN = 26
private const val DAYS = 7
private const val LEVELS = 4

/** Weeks a month's name needs before the next one. */
private const val MONTH_ROOM = 3

private val DayGap = 2.dp
private val DayRadius = 2.dp
private val WeekMarkRadius = 3.dp
private val WeekMarkStroke = 1.5.dp
private val MonthsHeight = 22.dp
private val SwatchSize = 9.dp
private val SplitHeight = 12.dp
private val SplitRowHeight = 36.dp

/** Time is in greys, because each language has a colour of its own: writing, what of it is estimated, and reviewing. */
internal class TimeColors(val writing: Color, val estimated: Color, val reviewing: Color)

@Composable
internal fun timeColors(): TimeColors = MaterialTheme.colorScheme.onSurfaceVariant.let {
    TimeColors(it, it.copy(alpha = Alphas.timeEstimated), it.copy(alpha = Alphas.timeReviewing))
}

@Composable
internal fun dayColors(): List<Color> = MaterialTheme.colorScheme.onSurfaceVariant.let {
    listOf(Linguize.colors.rowDivider, it.copy(alpha = Alphas.dayLittle), it.copy(alpha = Alphas.dayMore), it.copy(alpha = Alphas.dayLot), it)
}

/** How dark a day with [ms] is, from 0 for none to 4, where the most of any day shown is [most]. */
internal fun dayLevel(ms: Long, most: Long): Int =
    if (ms <= 0L) 0 else ceil(ms.toDouble() / most.coerceAtLeast(1L) * LEVELS).toInt().coerceIn(1, LEVELS)

/** The weeks, of those starting on [first], that say their month: where one starts, if its name has room. */
internal fun monthWeeks(first: LocalDate, weeks: Int = WEEKS_SHOWN): List<Int> {
    fun month(week: Int) = first.plusDays(week * DAYS + DAYS - 1L).month
    val starts = (0 until weeks).filter { it == 0 || month(it) != month(it - 1) }
    return starts.filterIndexed { index, week -> (starts.getOrNull(index + 1) ?: (weeks + 1)) - week >= MONTH_ROOM }
}

/**
 * A square for each day of the last 26 weeks, Monday at the top: a darker one is more time, and this week has a
 * line around it. A longer history keeps to 26 weeks, so a square is always the same size.
 */
@Composable
fun TimeDays(report: TimeReport, modifier: Modifier = Modifier) {
    val locale = LocalResources.current.uiLocale
    val first = report.monday.minusWeeks(WEEKS_SHOWN - 1L)
    val shown = (0..ChronoUnit.DAYS.between(first, report.today).toInt()).map { report.days[first.plusDays(it.toLong())] ?: 0L }
    val most = shown.max()
    val colors = dayColors()
    val mark = MaterialTheme.colorScheme.onSurface
    val measurer = rememberTextMeasurer()
    val label = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val month = DateTimeFormatter.ofPattern("LLL", locale)
    val description = stringResource(R.string.progress_days_description, dayLabel(first), shown.count { it > 0 }, shown.size)
    Column(modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val step = maxWidth / WEEKS_SHOWN
            Canvas(Modifier.fillMaxWidth().height(step * DAYS + MonthsHeight).semantics { contentDescription = description }) {
                val side = step.toPx()
                val gap = DayGap.toPx()
                val square = Size(side - gap, side - gap)
                shown.forEachIndexed { at, ms ->
                    drawRoundRect(colors[dayLevel(ms, most)], Offset(at / DAYS * side + gap / 2, at % DAYS * side + gap), square, CornerRadius(DayRadius.toPx()))
                }
                val line = WeekMarkStroke.toPx()
                drawRoundRect(
                    mark, Offset(size.width - side - line / 2, line / 2), Size(side, side * DAYS + gap / 2), CornerRadius(WeekMarkRadius.toPx()), Stroke(line),
                )
                monthWeeks(first).forEach { week ->
                    drawText(measurer, month.format(first.plusDays(week * DAYS + DAYS - 1L)), Offset(week * side + gap / 2, side * DAYS + 6.dp.toPx()), label, softWrap = false)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp).clearAndSetSemantics { },
            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Meta(stringResource(R.string.progress_less), Modifier.padding(end = 4.dp))
            colors.forEach { Spacer(Modifier.size(SwatchSize).clip(RoundedCornerShape(DayRadius)).background(it)) }
            Meta(stringResource(R.string.progress_more), Modifier.padding(start = 4.dp))
        }
    }
}

/** Time over one period: how long and how many messages, then what it was, as one bar and a row for each part. */
@Composable
internal fun TimeSplit(totals: TimeTotals, more: Stat? = null) {
    val colors = timeColors()
    Column(Modifier.fillMaxWidth()) {
        Stats(
            listOfNotNull(
                Stat(duration(totals.totalMs), stringResource(R.string.progress_time_spent)),
                Stat(totals.messages.grouped(), pluralStringResource(R.plurals.progress_messages, totals.messages)),
                more,
            ),
        )
        val parts = listOf(totals.measuredWritingMs to colors.writing, totals.estimatedWritingMs to colors.estimated, totals.reviewMs to colors.reviewing)
            .filter { it.first > 0 }
        val spoken = stringResource(R.string.progress_split_description,
            duration(totals.writingMs), duration(totals.estimatedWritingMs), duration(totals.reviewMs))
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp).height(SplitHeight).clip(RoundedCornerShape(Radii.bar))
                .then(if (parts.isEmpty()) Modifier.background(Linguize.colors.rowDivider) else Modifier)
                .semantics { contentDescription = spoken },
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            parts.forEach { (ms, color) -> Box(Modifier.weight(ms.toFloat()).fillMaxHeight().background(color)) }
        }
        SplitRow(colors.writing, stringResource(R.string.progress_writing), totals.writingMs)
        // A part of the writing above it, so it's set in.
        SplitRow(colors.estimated, stringResource(R.string.progress_estimated_writing), totals.estimatedWritingMs, Modifier.padding(start = 16.dp))
        SplitRow(colors.reviewing, stringResource(R.string.progress_reviewing), totals.reviewMs)
    }
}

@Composable
private fun SplitRow(color: Color, name: String, ms: Long, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().heightIn(min = SplitRowHeight).semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChartDot(color)
        Spacer(Modifier.width(8.dp))
        Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(duration(ms), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
    }
}

/** The last weeks, each split as [TimeSplit] splits one period. */
@Composable
internal fun TimeWeeks(weeks: List<WeekTime>) {
    val colors = timeColors()
    val spoken = stringResource(R.string.progress_weeks_description, dayLabel(weeks.first().start),
        weeks.map { duration(it.totals.totalMs) }.joinToString(", "))
    Canvas(Modifier.fillMaxWidth().height(Sizes.weeklyChartHeight).semantics { contentDescription = spoken }) {
        val most = weeks.maxOf { it.totals.totalMs }.coerceAtLeast(1L)
        val gap = 2.dp.toPx()
        val step = size.width / weeks.size
        weeks.forEachIndexed { index, (_, totals) ->
            val parts = listOf(totals.measuredWritingMs to colors.writing, totals.estimatedWritingMs to colors.estimated, totals.reviewMs to colors.reviewing)
                .filter { it.first > 0 }
            var bottom = size.height
            val left = step * index + 3.dp.toPx()
            parts.forEachIndexed { part, (ms, color) ->
                val height = (ms.toFloat() / most * (size.height - 2 * gap)).coerceAtLeast(Sizes.emptyBar.toPx())
                val corner = if (part == parts.lastIndex) CornerRadius(Radii.bar.toPx().coerceAtMost(height)) else CornerRadius.Zero
                val bar = RoundRect(Rect(left, bottom - height, left + step - 6.dp.toPx(), bottom), topLeft = corner, topRight = corner)
                drawPath(Path().apply { addRoundRect(bar) }, color)
                bottom -= height + gap
            }
        }
    }
    ChartAxis(dayLabel(weeks.first().start), stringResource(R.string.progress_this_week))
    FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        ChartLegend(colors.writing, stringResource(R.string.progress_writing))
        ChartLegend(colors.estimated, stringResource(R.string.progress_estimated_writing))
        ChartLegend(colors.reviewing, stringResource(R.string.progress_reviewing))
    }
}

@Composable
internal fun dayLabel(day: LocalDate): String =
    shortDate(day.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(), locale = LocalResources.current.uiLocale)
