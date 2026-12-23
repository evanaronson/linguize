package com.evanaronson.linguize.ui.conjugations

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.conjugations.Cell
import com.evanaronson.linguize.core.conjugations.VerbList
import com.evanaronson.linguize.ui.components.CardLabel
import com.evanaronson.linguize.ui.components.CardNote
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.EvidenceFailureNotice
import com.evanaronson.linguize.ui.components.ListCard
import com.evanaronson.linguize.ui.components.ListRow
import com.evanaronson.linguize.ui.components.PageLoading
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.shortDate
import com.evanaronson.linguize.ui.components.uiLocale

/** The page title for a cell: "Present, vosotros" or "Gerund". */
@Composable
fun conjugationCellTitle(language: String, cell: Cell): String {
    val tense = stringResource(cell.tense.labelResource(language))
    return cell.person?.let { stringResource(R.string.lab_conjugations_cell_summary, tense, it.pronouns(language).substringBefore(',')) } ?: tense
}

/** One cell of the grid: how often, which verbs, and the writer's own sentences. */
@Composable
fun ConjugationCellScreen(
    model: ConjugationsViewModel,
    language: String,
    cell: Cell,
    onOpenVerbs: (language: String, cell: Cell) -> Unit = { _, _ -> },
    onOpenVerb: (language: String, lemma: String) -> Unit = { _, _ -> },
) {
    val state by model.state.collectAsState()
    LaunchedEffect(model) { if (state.reports.isEmpty()) model.refresh() }
    val report = state.reports[language]
    val stats = report?.stats(cell)
    val locale = LocalResources.current.uiLocale
    ScreenColumn {
        if (state.failed) EvidenceFailureNotice(report != null, model::refresh)
        if (report == null) {
            if (state.loading) PageLoading(stringResource(R.string.lab_conjugations_loading))
            return@ScreenColumn
        }
        SectionHeader(stringResource(R.string.progress_all_time))
        SectionCard(contentPadding = CardTextPadding) {
            cell.person?.let {
                CardLabel(stringResource(R.string.lab_conjugations_person_line, stringResource(it.labelResource), it.pronouns(language)), Modifier.padding(bottom = 12.dp))
            }
            if (stats == null) Text(stringResource(R.string.lab_conjugations_cell_empty), style = MaterialTheme.typography.bodyLarge)
            else Stats(listOf(
                Stat(formatUses(stats.weight, locale), pluralStringResource(R.plurals.progress_times_used_count, usesQuantity(stats.weight))),
                Stat(shortDate(stats.lastUsed, locale = locale), stringResource(R.string.lab_words_detail_last)),
            ))
        }
        if (stats == null) return@ScreenColumn
        if (stats.sure < Math.round(stats.weight)) CardNote(stringResource(R.string.lab_conjugations_cell_shared))

        SectionHeader(stringResource(R.string.lab_conjugations_cell_verbs), stringResource(R.string.progress_times_used))
        VerbPreviewCard(
            VerbList.preview(VerbList.rows(report, cell)), language, cell,
            onOpenVerb = { onOpenVerb(language, it) },
            onShowAll = { onOpenVerbs(language, cell) },
        )

        SectionHeader(stringResource(R.string.lab_conjugations_cell_examples))
        ListCard(*stats.examples.map { example ->
            @Composable { ListRow(example.sentence, stringResource(R.string.lab_conjugations_example_form, example.form, shortDate(example.at, locale = locale))) }
        }.toTypedArray())
    }
}
