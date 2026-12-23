package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp

/*
 * The parts charts share. A chart says itself in words in its contentDescription. [NumberChart] puts
 * [ChartAxis] and [ChartLegend] under it.
 */

private val LegendDot = 10.dp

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
