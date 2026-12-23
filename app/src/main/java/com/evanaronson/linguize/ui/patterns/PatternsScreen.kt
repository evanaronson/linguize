package com.evanaronson.linguize.ui.patterns

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.ExplanationStatus
import com.evanaronson.linguize.R
import com.evanaronson.linguize.data.lab.SavedExplanation
import com.evanaronson.linguize.history.patterns.FixRate
import com.evanaronson.linguize.history.patterns.MAX_CHECKS
import com.evanaronson.linguize.history.patterns.Pattern
import com.evanaronson.linguize.history.patterns.PatternKind
import com.evanaronson.linguize.history.patterns.PatternReport
import com.evanaronson.linguize.llm.Provider
import com.evanaronson.linguize.ui.components.ButtonKind
import com.evanaronson.linguize.ui.components.CardNote
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.CountedPageMenu
import com.evanaronson.linguize.ui.components.EmptyCard
import com.evanaronson.linguize.ui.components.LinguizeButton
import com.evanaronson.linguize.ui.components.ListCard
import com.evanaronson.linguize.ui.components.MoreStats
import com.evanaronson.linguize.ui.components.MoreStatsCardPadding
import com.evanaronson.linguize.ui.components.NumberChart
import com.evanaronson.linguize.ui.components.NumberRow
import com.evanaronson.linguize.ui.components.PageLoading
import com.evanaronson.linguize.ui.components.Quiet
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
import com.evanaronson.linguize.ui.text.localizedText
import com.evanaronson.linguize.ui.text.titleResource
import com.evanaronson.linguize.ui.theme.Sizes
import com.evanaronson.linguize.ui.theme.Strokes
import java.time.Instant
import java.time.ZoneId
import java.time.format.TextStyle

/**
 * Your patterns: recurring groups of fixes from saved checks, an optional explanation, and
 * how the counting works. Tap a group for its examples; tap an example for its saved check.
 */
@Composable
fun PatternsScreen(
    patterns: PatternsViewModel,
    historyOn: Boolean?,
    language: String?,
    onOpenPattern: (PatternKind) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by patterns.state.collectAsState()
    LaunchedEffect(patterns, language) { patterns.enter(language) }
    val report = state.snapshot?.report
    ScreenColumn {
        when {
            report == null && state.loading -> Loading()
            report == null -> Failed(patterns::refresh)
            else -> {
                if (report.patterns.isEmpty()) {
                    EmptyCard(stringResource(R.string.lab_patterns_empty_title), stringResource(R.string.lab_patterns_empty))
                } else {
                    Numbers(report, FixRate.of(report.written, state.now), language)
                    SectionHeader(stringResource(R.string.progress_patterns_about), stringResource(R.string.progress_times))
                    ListCard(*report.patterns.map { pattern -> @Composable { PatternRow(pattern) { onOpenPattern(pattern.kind) } } }.toTypedArray())
                    SectionHeader(stringResource(R.string.lab_patterns_explain_header))
                    ExplainCard(state, patterns::explain, patterns::deleteExplanation, onOpenSettings)
                }
                if (report.unpatterned.isNotEmpty()) {
                    SectionHeader(stringResource(R.string.lab_patterns_not_grouped), stringResource(R.string.progress_times))
                    SectionCard {
                        NumberRow(
                            stringResource(R.string.progress_other_fixes),
                            about = stringResource(R.string.lab_patterns_not_grouped_summary),
                            value = report.unpatterned.size.grouped(),
                            onOpenLabel = stringResource(R.string.lab_patterns_open_pattern),
                            onOpen = { onOpenPattern(PatternKind.Other) },
                        )
                    }
                }
                if (state.failed) Failed(patterns::refresh)
                CountedPageMenu(
                    listOf(
                        stringResource(R.string.progress_how_patterns_fixes),
                        stringResource(R.string.progress_how_patterns_twice),
                        stringResource(R.string.progress_how_patterns_guess),
                        stringResource(R.string.progress_how_patterns_newest, MAX_CHECKS),
                        stringResource(R.string.progress_how_patterns_delete),
                    ),
                )
            }
        }
        if (historyOn == false) CardNote(stringResource(R.string.history_off))
    }
}

/** How much of what is written gets fixed, and how that changed. */
@Composable
private fun Numbers(report: PatternReport, fixes: FixRate, language: String?) {
    val locale = LocalResources.current.uiLocale
    SectionHeader(stringResource(R.string.progress_fixes))
    var more by rememberSaveable { mutableStateOf(false) }
    SectionCard(contentPadding = MoreStatsCardPadding) {
        val now = fixes.now
        val before = fixes.before
        val stats = listOfNotNull(
            Stat(now?.grouped() ?: stringResource(R.string.progress_not_yet), stringResource(R.string.progress_last_4_weeks)),
            fixes.beforeAt?.takeIf { now != null && before != null }?.let { at ->
                val moved = checkNotNull(now) - checkNotNull(before)
                val month = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
                Stat(
                    when {
                        moved == 0 -> stringResource(R.string.progress_same)
                        moved > 0 -> stringResource(R.string.progress_up, moved.grouped())
                        else -> stringResource(R.string.progress_down, (-moved).grouped())
                    },
                    stringResource(R.string.progress_since, month),
                )
            },
        )
        val from = shortDate(fixes.start, locale = locale)
        val tooFew = stringResource(R.string.progress_too_few_words)
        val description = stringResource(R.string.progress_fixes_description, from, fixes.rates.map { it?.grouped() ?: tooFew }.joinToString(", "))
        if (fixes.rates.all { it == null }) Stats(stats) else NumberChart(stats, from, shortDate(fixes.start + FixRate.PERIODS * FixRate.PERIOD_MS, locale = locale)) {
            val most = fixes.rates.maxOf { it ?: 0 }.coerceAtLeast(1)
            TimeBars(fixes.rates.map { rate -> rate?.let { it.toFloat() / most } }, languageColor(language), description)
        }
        MoreStats(
            listOfNotNull(
                Stat(report.patterns.size.grouped(), pluralStringResource(R.plurals.progress_patterns, report.patterns.size)),
                Stat(report.checksCounted.grouped(), stringResource(R.string.progress_checks_counted)),
                report.firstAt?.let { Stat(shortDate(it, locale = locale), stringResource(R.string.progress_counted_since)) },
            ),
            more, { more = it },
        )
    }
}

@Composable
private fun PatternRow(pattern: Pattern, onOpen: () -> Unit) {
    NumberRow(
        stringResource(pattern.kind.labelResource),
        about = pattern.trend.labelResource?.let { stringResource(R.string.progress_lately_row, stringResource(it)) } ?: stringResource(R.string.progress_lately_unknown),
        value = pattern.occurrences.grouped(),
        onOpenLabel = stringResource(R.string.lab_patterns_open_pattern),
        onOpen = onOpen,
    )
}

@Composable
private fun ExplainCard(
    state: PatternsState,
    onExplain: () -> Unit,
    onDelete: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val snapshot = state.snapshot ?: return
    val explanation = snapshot.explanation
    SectionCard(contentPadding = CardTextPadding) {
        if (explanation != null) {
            Explanation(explanation, snapshot.status)
            Spacer(Modifier.height(8.dp))
        }
        state.explainFailure?.let { failure ->
            Text(stringResource(failure.reason.titleResource), style = MaterialTheme.typography.titleSmall)
            failure.message?.let { Quiet(it.localizedText()) }
            Spacer(Modifier.height(8.dp))
        }
        when {
            state.explaining -> {
                val label = stringResource(R.string.lab_patterns_explaining)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(Modifier.size(Sizes.iconInControl).clearAndSetSemantics { }, strokeWidth = Strokes.strong,
                        color = MaterialTheme.colorScheme.onSurface)
                    Quiet(label)
                }
            }
            !state.canExplain -> {
                Quiet(stringResource(R.string.lab_patterns_explain_no_key))
                LinguizeButton(stringResource(R.string.open_settings), onOpenSettings, ButtonKind.Text)
            }
            else -> {
                if (explanation == null) {
                    Quiet(stringResource(R.string.lab_patterns_explain_sends, providerName(state.provider)))
                    Spacer(Modifier.height(8.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinguizeButton(
                        stringResource(if (explanation == null) R.string.lab_patterns_explain else R.string.lab_patterns_explain_again),
                        onExplain,
                        if (explanation == null) ButtonKind.Tonal else ButtonKind.Text,
                        enabled = !state.loading && !state.failed,
                    )
                    if (explanation != null) {
                        LinguizeButton(stringResource(R.string.lab_patterns_delete_explanation), onDelete, ButtonKind.Destructive)
                    }
                }
            }
        }
    }
}

@Composable
private fun providerName(provider: Provider?): String =
    provider?.let { stringResource(it.labelResource) } ?: stringResource(R.string.lab_patterns_title)

@Composable
private fun Explanation(explanation: SavedExplanation, status: ExplanationStatus?) {
    val resources = LocalResources.current
    Text(explanation.summary, style = MaterialTheme.typography.bodyLarge)
    explanation.tips.forEach { tip ->
        val kind = PatternKind.read(tip.pattern) ?: return@forEach
        Spacer(Modifier.height(12.dp))
        Text(stringResource(kind.labelResource), style = MaterialTheme.typography.titleSmall)
        Text(tip.tip, style = MaterialTheme.typography.bodyMedium)
    }
    Spacer(Modifier.height(12.dp))
    val by = Provider.tokens.decode(explanation.provider)?.let { stringResource(it.labelResource) } ?: explanation.provider
    Quiet(
        stringResource(R.string.progress_explained_by, by, shortDate(explanation.createdAt, locale = resources.uiLocale)),
    )
    if (status == ExplanationStatus.Outdated) Quiet(stringResource(R.string.lab_patterns_explained_outdated))
}

@Composable
internal fun Loading() {
    PageLoading(stringResource(R.string.lab_patterns_loading))
}

@Composable
internal fun Failed(onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 20.dp)) {
        Quiet(stringResource(R.string.history_load_failed))
        LinguizeButton(stringResource(R.string.retry), onRetry, ButtonKind.Text)
    }
}
