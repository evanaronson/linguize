package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Sizes

/*
 * Figures and the parts charts share. A page draws its own chart, says it in words in the
 * chart's contentDescription, and puts [ChartAxis] and [ChartLegend] under it.
 */

private val LegendDot = 10.dp

/** A figure and what it counts: "312" over "words". Read as one ("312 words"). */
@Composable
fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier.semantics(mergeDescendants = true) { }) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Medium)
        Quiet(label)
    }
}

/** [StatTile]s side by side, each an equal share of the width. */
@Composable
fun StatRow(vararg tiles: Pair<String, String>) {
    Row(Modifier.fillMaxWidth()) {
        tiles.forEach { (value, label) -> StatTile(value, label, Modifier.weight(1f)) }
    }
}

/** Small bars, one per equal span of time; decorative where the numbers are also in words. */
@Composable
internal fun Sparkline(values: List<Int>, modifier: Modifier = Modifier, barGap: Dp = 3.dp) {
    val bar = Linguize.colors.proof
    val empty = Linguize.colors.rowDivider
    Canvas(modifier) {
        if (values.isEmpty()) return@Canvas
        val max = values.max().coerceAtLeast(1)
        val gap = barGap.toPx()
        val width = (size.width - gap * (values.size - 1)) / values.size
        val radius = CornerRadius(width / 4, width / 4)
        values.forEachIndexed { index, value ->
            val left = index * (width + gap)
            val height = if (value == 0) Sizes.emptyBar.toPx() else size.height * value / max
            drawRoundRect(
                color = if (value == 0) empty else bar,
                topLeft = Offset(left, size.height - height),
                size = Size(width, height),
                cornerRadius = radius,
            )
        }
    }
}

/** The two ends of a chart, under it: its first and last date. Silent, as the chart says them. */
@Composable
fun ChartAxis(start: String, end: String) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp).clearAndSetSemantics { }) {
        Meta(start, Modifier.weight(1f))
        Meta(end)
    }
}

/** A chart's key: a dot of the series' colour and its name. The dot is decoration. */
@Composable
fun ChartLegend(color: Color, text: String) {
    Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        ChartDot(color)
        Spacer(Modifier.width(8.dp))
        Quiet(text)
    }
}

/** The dot of a series' colour, beside its name. Decoration. */
@Composable
fun ChartDot(color: Color) = Box(Modifier.size(LegendDot).background(color, CircleShape).clearAndSetSemantics { })
