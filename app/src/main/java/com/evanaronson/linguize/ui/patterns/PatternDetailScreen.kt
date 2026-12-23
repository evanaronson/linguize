package com.evanaronson.linguize.ui.patterns

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.history.Origin
import com.evanaronson.linguize.history.patterns.PairCount
import com.evanaronson.linguize.history.patterns.Pattern
import com.evanaronson.linguize.history.patterns.PatternExample
import com.evanaronson.linguize.history.patterns.PatternKind
import com.evanaronson.linguize.history.patterns.PatternReport
import com.evanaronson.linguize.ui.components.CardNote
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.Chevron
import com.evanaronson.linguize.ui.components.ListCard
import com.evanaronson.linguize.ui.components.NumberChart
import com.evanaronson.linguize.ui.components.NumberRow
import com.evanaronson.linguize.ui.components.RowDivider
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.TimeBars
import com.evanaronson.linguize.ui.components.grouped
import com.evanaronson.linguize.ui.components.shortDate
import com.evanaronson.linguize.ui.components.uiLocale
import com.evanaronson.linguize.ui.progress.languageColor
import com.evanaronson.linguize.ui.text.labelResource
import com.evanaronson.linguize.ui.theme.Sizes

/** One group: how often, over time, its most common changes, and every example with its saved check. */
@Composable
fun PatternDetailScreen(patterns: PatternsViewModel, kind: PatternKind, language: String?, onOpenCheck: (String) -> Unit) {
    val state by patterns.state.collectAsState()
    LaunchedEffect(patterns, language) { patterns.enter(language) }
    val report = state.snapshot?.report
    ScreenColumn {
        when {
            report == null && state.loading -> Loading()
            report == null -> Failed(patterns::refresh)
            kind == PatternKind.Other -> Ungrouped(report, onOpenCheck)
            else -> {
                val pattern = report.pattern(kind)
                if (pattern == null) {
                    CardNote(stringResource(R.string.lab_patterns_missing))
                } else {
                    Numbers(pattern, report, language)
                    if (pattern.pairs.any { it.count > 1 }) MostCommon(pattern.pairs.filter { it.count > 1 })
                    SectionHeader(stringResource(R.string.lab_patterns_examples))
                    Examples(pattern.examples, showBasis = pattern.bases.size > 1, onOpenCheck)
                }
            }
        }
    }
}

@Composable
private fun Numbers(pattern: Pattern, report: PatternReport, language: String?) {
    val locale = LocalResources.current.uiLocale
    val first = report.firstAt ?: return
    val last = report.lastAt ?: return
    val from = shortDate(first, locale = locale)
    val to = shortDate(last, locale = locale)
    val stats = listOfNotNull(
        Stat(pattern.occurrences.grouped(), pluralStringResource(R.plurals.progress_times_fixed, pattern.occurrences)),
        pattern.trend.labelResource?.let { Stat(stringResource(it), stringResource(R.string.progress_lately)) },
    )
    SectionHeader(stringResource(R.string.progress_since, from))
    SectionCard(contentPadding = CardTextPadding) {
        if (last > first) NumberChart(stats, from, to) {
            val most = (pattern.buckets.maxOrNull() ?: 0).coerceAtLeast(1)
            TimeBars(
                pattern.buckets.map { count -> if (count == 0) null else count.toFloat() / most }, languageColor(language),
                stringResource(R.string.lab_patterns_chart_description, from, to, pattern.buckets.joinToString(", ")),
            )
        } else Stats(stats)
    }
    CardNote(stringResource(pattern.kind.aboutResource))
}

@Composable
private fun MostCommon(pairs: List<PairCount>) {
    SectionHeader(stringResource(R.string.lab_patterns_most_common), stringResource(R.string.progress_times))
    ListCard(*pairs.take(5).map { pair ->
        @Composable {
            val spoken = stringResource(R.string.lab_patterns_change_spoken, pair.from.orDeleted(), pair.to.orDeleted())
            NumberRow(
                stringResource(R.string.lab_patterns_change, pair.from.orDeleted(), pair.to.orDeleted()),
                Modifier.clearAndSetSemantics { contentDescription = "$spoken, ${pair.count}" },
                value = pair.count.grouped(),
            )
        }
    }.toTypedArray())
}

@Composable
private fun String.orDeleted(): String = ifBlank { stringResource(R.string.lab_patterns_deleted_text) }

@Composable
private fun Examples(examples: List<PatternExample>, showBasis: Boolean, onOpenCheck: (String) -> Unit, showKind: Boolean = false) {
    val resources = LocalResources.current
    val openLabel = stringResource(R.string.open_check)
    SectionCard {
        examples.forEachIndexed { index, example ->
            if (index > 0) RowDivider()
            val change = stringResource(R.string.lab_patterns_change, example.from.trim().orDeleted(), example.to.trim().orDeleted())
            val spoken = stringResource(R.string.lab_patterns_change_spoken, example.from.trim().orDeleted(), example.to.trim().orDeleted())
            val date = shortDate(example.at, locale = resources.uiLocale)
            val basis = if (showBasis) stringResource(example.basis.labelResource) else null
            val group = if (showKind && example.kind != PatternKind.Other) stringResource(example.kind.labelResource) else null
            Row(
                Modifier.fillMaxWidth()
                    .clickable(onClickLabel = openLabel) { onOpenCheck(example.sessionId) }
                    .heightIn(min = Sizes.touchTarget)
                    .padding(vertical = 12.dp)
                    .semantics(mergeDescendants = true) { },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    val from = stringResource(
                        if (example.origin == Origin.Chat.token) R.string.lab_chat_origin_chat else R.string.lab_chat_origin_app,
                    )
                    Text(listOfNotNull(date, from, group, basis).joinToString(stringResource(R.string.status_separator)),
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(change, style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.semantics { contentDescription = spoken })
                    example.why?.takeIf { it.isNotBlank() }?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                }
                Chevron()
            }
        }
    }
}

@Composable
private fun Ungrouped(report: PatternReport, onOpenCheck: (String) -> Unit) {
    CardNote(stringResource(PatternKind.Other.aboutResource))
    Spacer(Modifier.height(4.dp))
    if (report.unpatterned.isEmpty()) return
    SectionHeader(stringResource(R.string.lab_patterns_examples))
    Examples(report.unpatterned, showBasis = false, onOpenCheck, showKind = true)
}
