package com.evanaronson.linguize.ui.conjugations

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.conjugations.Cell
import com.evanaronson.linguize.core.conjugations.CellStats
import com.evanaronson.linguize.core.conjugations.ConjugationMap
import com.evanaronson.linguize.core.conjugations.ConjugationReport
import com.evanaronson.linguize.core.conjugations.MonthPoint
import com.evanaronson.linguize.core.conjugations.VerbList
import com.evanaronson.linguize.core.morphology.Person
import com.evanaronson.linguize.ui.components.CardNote
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.CountedPageMenu
import com.evanaronson.linguize.ui.components.EmptyCard
import com.evanaronson.linguize.ui.components.EvidenceFailureNotice
import com.evanaronson.linguize.ui.components.ListRow
import com.evanaronson.linguize.ui.components.MoreStats
import com.evanaronson.linguize.ui.components.MoreStatsCardPadding
import com.evanaronson.linguize.ui.components.NumberChart
import com.evanaronson.linguize.ui.components.PageLoading
import com.evanaronson.linguize.ui.components.RowDivider
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.StatGroup
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.TimeBars
import com.evanaronson.linguize.ui.components.grouped
import com.evanaronson.linguize.ui.components.uiLocale
import com.evanaronson.linguize.ui.language.scopeLanguageName
import com.evanaronson.linguize.ui.progress.languageColor
import com.evanaronson.linguize.ui.theme.Alphas
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Radii
import com.evanaronson.linguize.ui.theme.Strokes
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters

/** The tense column's share of a grid row; each person column is 1. */
private const val LABEL_WEIGHT = 2.2f
/** Three Other forms cells span the six person columns. */
private const val OTHER_CELL_WEIGHT = 2f
private const val TRIED_SHOWN = 10
private const val TREND_MONTHS = 6

/**
 * Conjugations: how many verb forms the writer has used, this week and in all, and how that grew. Then a grid of
 * the tenses and persons they have used, counted from their own text, the verbs they use, and forms Linguize
 * flagged as wrong.
 */
@Composable
fun ConjugationsScreen(
    model: ConjugationsViewModel,
    language: String?,
    onOpenCell: (language: String, cell: Cell) -> Unit,
    /** "Show all N verbs": the full list, or a cell's ([cell] non-null). */
    onOpenVerbs: (language: String, cell: Cell?) -> Unit = { _, _ -> },
    /** A verb's page in Words, for its counts and sentences. */
    onOpenVerb: (language: String, lemma: String) -> Unit = { _, _ -> },
) {
    val state by model.state.collectAsState()
    LaunchedEffect(model, language) {
        language?.let(model::select)
        model.refresh()
    }
    ScreenColumn {
        // Lab, Language scope: the language is the app's, switched in the top bar.
        val report = state.report
        // Lab, Progress IA: the language, then a summary, as on every page Progress opens.
        if (state.failed) EvidenceFailureNotice(report != null, model::refresh)
        when {
            state.shown !in CONJUGATION_LANGUAGES -> EmptyCard(stringResource(R.string.lab_lang_generic_conjugations_unavailable, scopeLanguageName(state.shown)), null)
            report == null && state.loading -> PageLoading(stringResource(R.string.lab_conjugations_loading))
            report == null -> Unit
            report.isEmpty -> EmptyCard(stringResource(R.string.lab_ia_progress_conjugations_empty), stringResource(R.string.lab_conjugations_empty_hint))
            else -> Report(
                report,
                onOpenCell = { onOpenCell(report.language, it) },
                onOpenVerbs = { onOpenVerbs(report.language, null) },
                onOpenVerb = { onOpenVerb(report.language, it) },
            )
        }
        CountedPageMenu(
            listOf(
                stringResource(R.string.progress_how_conjugations_yours),
                stringResource(R.string.progress_how_conjugations_compound),
                stringResource(R.string.progress_how_conjugations_two),
                stringResource(R.string.progress_how_conjugations_misread),
                stringResource(R.string.progress_how_conjugations_phone),
            ),
        )
    }
}

@Composable
private fun Report(report: ConjugationReport, onOpenCell: (Cell) -> Unit, onOpenVerbs: () -> Unit, onOpenVerb: (String) -> Unit) {
    Numbers(report)
    SectionHeader(stringResource(R.string.lab_conjugations_grid))
    SectionCard(contentPadding = GridPadding) {
        Grid(report, onOpenCell)
        Spacer(Modifier.height(12.dp))
        OtherForms(report, onOpenCell)
    }
    CardNote(stringResource(R.string.lab_conjugations_grid_note))
    if (report.verbs.isNotEmpty()) {
        SectionHeader(stringResource(R.string.lab_conjugations_verbs), stringResource(R.string.progress_times_used))
        VerbPreviewCard(VerbList.preview(VerbList.rows(report)), report.language, cell = null, onOpenVerb = onOpenVerb, onShowAll = onOpenVerbs)
    }
    if (report.tried.isNotEmpty()) Tried(report)
}

private val CellHeight = 44.dp
private val GridPadding = PaddingValues(12.dp)

/** The forms used this week, then all of them, of those the language has, by the end of each month. */
@Composable
private fun Numbers(report: ConjugationReport) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val label = stringResource(R.string.progress_verb_forms)
    SectionHeader(stringResource(R.string.progress_this_week))
    SectionCard(contentPadding = CardTextPadding) {
        Stats(listOf(Stat(report.gridCellsUsedSince(monday.atStartOfDay(zone).toInstant().toEpochMilli()).grouped(), label)))
    }

    val locale = LocalResources.current.uiLocale
    val months = report.trend.takeLast(TREND_MONTHS)
    fun name(point: MonthPoint) = point.month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
    var more by rememberSaveable { mutableStateOf(false) }
    SectionHeader(stringResource(R.string.progress_all_time))
    SectionCard(contentPadding = if (months.isEmpty()) CardTextPadding else MoreStatsCardPadding) {
        val used = listOf(Stat(stringResource(R.string.progress_of, report.usedGridCells.grouped(), report.gridCells.size.grouped()), label))
        if (months.size < 2) Stats(used) else NumberChart(used, name(months.first()), name(months.last())) {
            val most = months.maxOf { it.cumulative }.coerceAtLeast(1)
            TimeBars(
                months.map { it.cumulative.toFloat() / most }, languageColor(report.language),
                stringResource(R.string.progress_forms_description, months.map { "${name(it)} ${it.cumulative.grouped()}" }.joinToString(", ")),
            )
        }
        if (months.isEmpty()) return@SectionCard
        val fresh = if (months.last().month == YearMonth.from(today)) months.last().cumulative - (months.getOrNull(months.size - 2)?.cumulative ?: 0) else 0
        MoreStats(
            listOfNotNull(
                Stat(report.verbs.size.grouped(), pluralStringResource(R.plurals.progress_verbs, report.verbs.size)),
                if (months.size > 1) Stat(fresh.grouped(), stringResource(R.string.progress_new_forms_month)) else null,
            ),
            more, { more = it },
            listOf(StatGroup(stringResource(R.string.progress_forms_by_month), months.map { Stat(it.cells.grouped(), name(it)) })),
        )
    }
}

/**
 * The infinitive, gerund and participle as one more row of the grid, under its own short
 * headers ("Inf.", "Ger.", "Part."), with the same cells. Screen readers hear the full names.
 */
@Composable
private fun OtherForms(report: ConjugationReport, onOpenCell: (Cell) -> Unit) {
    val language = report.language
    val cells = otherFormCells()
    Row(Modifier.fillMaxWidth().clearAndSetSemantics { }, verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.weight(LABEL_WEIGHT))
        cells.forEach { cell ->
            Text(
                stringResource(cell.tense.abbreviationResource()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(OTHER_CELL_WEIGHT),
            )
        }
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.lab_conjugations_other_forms),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(LABEL_WEIGHT).padding(start = 8.dp, end = 4.dp).clearAndSetSemantics { },
        )
        cells.forEach { cell ->
            Box(Modifier.weight(OTHER_CELL_WEIGHT).padding(2.dp)) {
                val stats = report.stats(cell)
                val description = stringResource(R.string.lab_conjugations_page_other_cell, stringResource(cell.tense.labelResource(language)), usesSummary(stats))
                GridCell(cell, stats, description, onOpenCell)
            }
        }
    }
}

@Composable
private fun Grid(report: ConjugationReport, onOpenCell: (Cell) -> Unit) {
    val language = report.language
    Row(Modifier.fillMaxWidth().clearAndSetSemantics { }, verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.lab_conjugations_tense_column),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(LABEL_WEIGHT).padding(start = 8.dp),
        )
        Person.entries.forEach { person ->
            Text(
                person.pronoun(language),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
        }
    }
    report.rows.forEach { tense ->
        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(tense.labelResource(language)),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(LABEL_WEIGHT).padding(start = 8.dp, end = 4.dp).clearAndSetSemantics { },
            )
            Person.entries.forEach { person ->
                Box(Modifier.weight(1f).padding(2.dp)) {
                    if (ConjugationMap.applies(tense, person)) {
                        val cell = Cell(tense, person)
                        val stats = report.stats(cell)
                        val description = stringResource(
                            R.string.lab_conjugations_cell_description,
                            stringResource(tense.labelResource(language)), stringResource(person.labelResource), usesSummary(stats),
                        )
                        GridCell(cell, stats, description, onOpenCell)
                    } else {
                        val none = stringResource(R.string.lab_conjugations_not_a_form)
                        Box(Modifier.fillMaxWidth().height(CellHeight).semantics { contentDescription = none })
                    }
                }
            }
        }
    }
}

@Composable
private fun GridCell(cell: Cell, stats: CellStats?, description: String, onOpenCell: (Cell) -> Unit) {
    val locale = LocalResources.current.uiLocale
    val shape = RoundedCornerShape(Radii.cell)
    val colors = MaterialTheme.colorScheme
    val base = Modifier
        .fillMaxWidth()
        .heightIn(min = CellHeight)
        .clip(shape)
        .clickable(onClickLabel = stringResource(R.string.lab_conjugations_cell_examples), role = Role.Button) { onOpenCell(cell) }
        .semantics { contentDescription = description }
    if (stats == null) {
        // Never used: an outlined, empty cell, so gaps stand out.
        Box(base.border(Strokes.hairline, Linguize.colors.proof.copy(alpha = Alphas.emptyCellOutline), shape), contentAlignment = Alignment.Center) {}
    } else {
        Box(base.background(colors.secondaryContainer), contentAlignment = Alignment.Center) {
            Text(
                formatUses(stats.weight, locale),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSecondaryContainer,
                maxLines = 1,
                modifier = Modifier.clearAndSetSemantics { },
            )
        }
    }
}

@Composable
internal fun usesSummary(stats: CellStats?): String {
    if (stats == null) return stringResource(R.string.lab_conjugations_never_used)
    val locale = LocalResources.current.uiLocale
    val uses = pluralStringResource(R.plurals.lab_conjugations_uses, usesQuantity(stats.weight), formatUses(stats.weight, locale))
    val verbs = pluralStringResource(R.plurals.lab_conjugations_verb_count, stats.verbs.size, stats.verbs.size)
    return stringResource(R.string.lab_conjugations_cell_summary, uses, verbs)
}

@Composable
private fun Tried(report: ConjugationReport) {
    SectionHeader(stringResource(R.string.lab_conjugations_tried))
    SectionCard {
        report.tried.take(TRIED_SHOWN).forEachIndexed { index, tried ->
            if (index > 0) RowDivider()
            ListRow(title = tried.form, summary = tried.example.sentence)
        }
    }
    CardNote(stringResource(R.string.lab_conjugations_tried_note))
}
