package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.ui.theme.Alphas
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Sizes
import com.evanaronson.linguize.ui.theme.Strokes
import java.time.LocalDate

/*
 * The charts of the pages of numbers. Each is said in words in [description], and has its dates under it
 * ([ChartAxis]). Numbers with a chart under them: [NumberChart].
 */

private val DotRadius = 3.dp
private val BarGap = 6.dp

/** What had been counted by a day. */
@Immutable
data class DayCount(val day: LocalDate, val count: Int)

/** Counts that only grow, by the day they did, oldest first. */
@Immutable
data class StepLine(val color: Color, val points: List<DayCount>)

/** Numbers and, under them, how they have changed: a [chart] with its first and last dates, and a [legend] if it has more than one thing in it. */
@Composable
fun NumberChart(stats: List<Stat>, from: String, to: String, legend: List<Pair<Color, String>> = emptyList(), chart: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        if (stats.isNotEmpty()) Stats(stats, Modifier.padding(bottom = 16.dp))
        chart()
        ChartAxis(from, to)
        if (legend.size > 1) {
            FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                legend.forEach { (color, name) -> ChartLegend(color, name) }
            }
        }
    }
}

/** [lines] on one scale, from the first day of any to [end]. With [filled], the first has its colour under it. */
@Composable
fun StepLines(
    lines: List<StepLine>,
    end: LocalDate,
    description: String,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    height: Dp = Sizes.numberChartHeight,
    /** The room over the highest line. */
    headRoom: Dp = 4.dp,
) {
    val grid = Linguize.colors.rowDivider
    Canvas(modifier.fillMaxWidth().height(height).semantics { contentDescription = description }) {
        drawLine(grid, Offset(0f, size.height), Offset(size.width, size.height), Strokes.hairline.toPx())
        val shown = lines.filter { it.points.isNotEmpty() }.ifEmpty { return@Canvas }
        val first = shown.minOf { it.points.first().day.toEpochDay() }
        val last = maxOf(end.toEpochDay(), shown.maxOf { it.points.last().day.toEpochDay() }, first + 1)
        val most = shown.maxOf { it.points.last().count }.coerceAtLeast(1)
        fun x(day: LocalDate) = (day.toEpochDay() - first).toFloat() / (last - first) * size.width
        fun y(count: Int) = size.height - count.toFloat() / most * (size.height - headRoom.toPx())
        shown.forEachIndexed { index, line ->
            val path = Path()
            var before = size.height
            path.moveTo(x(line.points.first().day), before)
            line.points.forEach { (day, count) ->
                path.lineTo(x(day), before)
                before = y(count)
                path.lineTo(x(day), before)
            }
            path.lineTo(size.width, y(line.points.last().count))
            if (filled && index == 0) {
                val area = Path().apply { addPath(path); lineTo(size.width, size.height); lineTo(x(line.points.first().day), size.height); close() }
                drawPath(area, line.color.copy(alpha = Alphas.chartArea))
            }
            drawPath(path, line.color, style = Stroke(width = Strokes.strong.toPx()))
        }
    }
}

/** A value for each week or so, on a line from zero, joined to a neighbour that has one. A null one is left out. */
@Composable
fun WeekDots(values: List<Long?>, color: Color, description: String, modifier: Modifier = Modifier) {
    val grid = Linguize.colors.rowDivider
    Canvas(modifier.fillMaxWidth().height(Sizes.numberChartHeight).semantics { contentDescription = description }) {
        // Starting at zero keeps a change looking as big as it is.
        val most = (values.filterNotNull().maxOrNull() ?: 1L).coerceAtLeast(1L) * 1.15f
        fun at(index: Int, value: Long) = Offset(size.width / values.size * (index + 0.5f), size.height - value / most * size.height)
        drawLine(grid, Offset(0f, size.height), Offset(size.width, size.height), Strokes.hairline.toPx())
        values.forEachIndexed { index, value ->
            if (value == null) return@forEachIndexed
            values.getOrNull(index + 1)?.let {
                drawLine(color, at(index, value), at(index + 1, it), Strokes.strong.toPx(), StrokeCap.Round)
            }
            drawCircle(color, DotRadius.toPx(), at(index, value))
        }
    }
}

/** A bar for each equal span of time, its height from 0 to 1. Null is a time with too little to count: a short grey line. */
@Composable
fun TimeBars(values: List<Float?>, color: Color, description: String, modifier: Modifier = Modifier) {
    val empty = Linguize.colors.rowDivider
    Canvas(modifier.fillMaxWidth().height(Sizes.numberChartHeight).semantics { contentDescription = description }) {
        if (values.isEmpty()) return@Canvas
        val width = (size.width - BarGap.toPx() * (values.size - 1)) / values.size
        val least = Sizes.emptyBar.toPx()
        values.forEachIndexed { index, value ->
            val height = ((value ?: 0f) * size.height).coerceAtLeast(least)
            drawRoundRect(
                if (value == null) empty else color,
                Offset(index * (width + BarGap.toPx()), size.height - height),
                Size(width, height),
                CornerRadius(width / 6, width / 6),
            )
        }
    }
}
