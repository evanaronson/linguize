package com.evanaronson.linguize.ui.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.ui.components.ChartAxis
import com.evanaronson.linguize.ui.components.DayCount
import com.evanaronson.linguize.ui.components.StepLine
import com.evanaronson.linguize.ui.components.StepLines
import com.evanaronson.linguize.ui.components.grouped
import com.evanaronson.linguize.ui.components.shortDate
import com.evanaronson.linguize.ui.components.uiLocale
import com.evanaronson.linguize.ui.language.LanguageIcon
import com.evanaronson.linguize.ui.language.LanguageOption
import com.evanaronson.linguize.ui.language.scopeLanguageName
import com.evanaronson.linguize.ui.theme.Sizes
import java.time.LocalDate
import java.time.ZoneId

/** Where a line ends: its flag and number. */
private val EndWidth = 64.dp
private val EndHeight = 28.dp
private val EndGap = 2.dp

/** The room over the highest line, for its end. */
private val HeadRoom = 12.dp

/** The words used in one language, by the day they were first used right. */
class LanguageGrowth(val option: LanguageOption, val points: List<DayCount>) {
    val words: Int get() = points.lastOrNull()?.count ?: 0
}

/** How the words of each language grew, on one scale. A line ends in its flag and how many words that is. */
@Composable
fun WordLines(languages: List<LanguageGrowth>, today: LocalDate = LocalDate.now()) {
    val lines = languages.filter { it.points.isNotEmpty() }.ifEmpty { return }
    val height = Sizes.weeklyChartHeight
    val ends = endsOf(lines.map { it.words }, height)
    val spoken = stringResource(R.string.progress_words_description,
        lines.map { "${scopeLanguageName(it.option.code)} ${it.words.grouped()}" }.joinToString(", "))
    // Under one another when the lines end close together, so three languages may need more room than the chart.
    Box(Modifier.fillMaxWidth().height(maxOf(height, ends.max() + EndHeight))) {
        StepLines(
            lines.map { StepLine(languageColor(it.option.code), it.points) }, today, spoken,
            Modifier.padding(end = EndWidth + 8.dp), filled = false, height = height, headRoom = HeadRoom,
        )
        lines.forEachIndexed { index, line ->
            Row(
                Modifier.align(Alignment.TopEnd).offset(y = ends[index]).width(EndWidth).height(EndHeight).clearAndSetSemantics { },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LanguageIcon(line.option)
                Text(line.words.grouped(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, softWrap = false)
            }
        }
    }
    val locale = LocalResources.current.uiLocale
    fun date(day: LocalDate) = shortDate(day.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(), locale = locale)
    Box(Modifier.padding(end = EndWidth + 8.dp)) { ChartAxis(date(lines.minOf { it.points.first().day }), date(today)) }
}

/** How far down each end goes: level with its line, or as near as the ones above it leave room for. */
internal fun endsOf(counts: List<Int>, height: Dp): List<Dp> {
    val most = counts.max().coerceAtLeast(1)
    val ends = MutableList(counts.size) { 0.dp }
    var free = -EndHeight
    counts.indices.sortedByDescending { counts[it] }.forEach { index ->
        val line = height - (height - HeadRoom) * (counts[index].toFloat() / most)
        ends[index] = maxOf(line - EndHeight / 2, free)
        free = ends[index] + EndHeight + EndGap
    }
    return ends
}
