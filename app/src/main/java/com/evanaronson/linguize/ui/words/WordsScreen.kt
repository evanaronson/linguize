package com.evanaronson.linguize.ui.words

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.vocab.VocabSuggestions
import com.evanaronson.linguize.core.words.CoveragePoint
import com.evanaronson.linguize.core.words.DeckCoverage
import com.evanaronson.linguize.core.words.LanguageWords
import com.evanaronson.linguize.core.words.WordFilter
import com.evanaronson.linguize.core.words.WordLevel
import com.evanaronson.linguize.core.words.WordList
import com.evanaronson.linguize.core.words.WordRow
import com.evanaronson.linguize.core.words.WordSort
import com.evanaronson.linguize.data.vocabgaps.BundledDecks
import com.evanaronson.linguize.ui.components.CardLabel
import com.evanaronson.linguize.ui.components.CardNote
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.ColumnName
import com.evanaronson.linguize.ui.components.CountedPageMenu
import com.evanaronson.linguize.ui.components.DayCount
import com.evanaronson.linguize.ui.components.EmptyCard
import com.evanaronson.linguize.ui.components.EmptyMessage
import com.evanaronson.linguize.ui.components.EvidenceFailureNotice
import com.evanaronson.linguize.ui.components.FilterDropdown
import com.evanaronson.linguize.ui.components.LinguizeTextField
import com.evanaronson.linguize.ui.components.MoreStats
import com.evanaronson.linguize.ui.components.MoreStatsCardPadding
import com.evanaronson.linguize.ui.components.NumberChart
import com.evanaronson.linguize.ui.components.NumberRow
import com.evanaronson.linguize.ui.components.PageAction
import com.evanaronson.linguize.ui.components.PageLoading
import com.evanaronson.linguize.ui.components.Quiet
import com.evanaronson.linguize.ui.components.RowDivider
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.ShowAll
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.StepLine
import com.evanaronson.linguize.ui.components.StepLines
import com.evanaronson.linguize.ui.components.cardSegment
import com.evanaronson.linguize.ui.components.dayLabel
import com.evanaronson.linguize.ui.components.grouped
import com.evanaronson.linguize.ui.components.rememberMyLanguages
import com.evanaronson.linguize.ui.components.uiLocale
import com.evanaronson.linguize.ui.openExternal
import com.evanaronson.linguize.ui.progress.languageColor
import com.evanaronson.linguize.ui.text.labelResource
import com.evanaronson.linguize.ui.theme.Linguize
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlinx.coroutines.launch

private const val FIRST_ROWS = 20
private const val WRONG_ROWS = 3

/** The groups of the most common words that show before More stats. */
private val MAIN_GROUPS = setOf(100, 1_000)

/** What the page's menu has open. */
private enum class WordsDialog { Decks, CountBy }

/**
 * Words, in one language: how many the writer uses, this week and in all, with the rest of the numbers behind More
 * stats. Then the words that go wrong, common words not used yet, and one list that starts on the words used,
 * newest first. A word opens its page. Decks, what counts as a word, Export and how it's counted are in the
 * page's menu.
 */
@Composable
fun WordsScreen(words: WordsViewModel, historyOn: Boolean?, language: String?, onOpenWord: (language: String?, key: String, level: WordLevel) -> Unit) {
    val state by words.state.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(words, language) { words.enter(language) }
    WordsExportEffect(words)
    val defaultName = stringResource(R.string.lab_vocab_gaps_default_name)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) words.pick(context.contentResolver, uri, defaultName)
    }
    var dialog by rememberSaveable { mutableStateOf<WordsDialog?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    val mine = com.evanaronson.linguize.ui.components.rememberMyLanguages().map { it.code }
    val shown = state.shown

    CountedPageMenu(
        listOf(
            stringResource(R.string.progress_how_words_yours),
            stringResource(R.string.progress_how_words_wrong),
            stringResource(R.string.progress_how_words_two),
            stringResource(R.string.progress_how_words_delete),
            stringResource(R.string.progress_how_words_source),
        ),
        if (shown == null) emptyList() else listOfNotNull(
            PageAction(stringResource(R.string.progress_decks)) { dialog = WordsDialog.Decks },
            if (shown.morphology) PageAction(stringResource(R.string.lab_words_levels)) { dialog = WordsDialog.CountBy } else null,
            PageAction(stringResource(R.string.lab_words_export), enabled = state.exportReady && shown.words.isNotEmpty(), onClick = words::exportCsv),
        ),
    )
    if (state.index == null || shown == null) {
        ScreenColumn {
            if (state.evidenceFailed) EvidenceFailureNotice(state.index != null, words::refresh)
            else if (state.index == null) PageLoading(stringResource(R.string.lab_vocab_gaps_loading))
            else EmptyCard(stringResource(R.string.lab_words_empty_title), stringResource(R.string.lab_words_empty))
            state.storageFailure?.let { StorageFailureNotice(it, words::retryStorage) }
            if (historyOn == false) CardNote(stringResource(R.string.history_off))
        }
        return
    }
    WordsPage(state, shown, words, historyOn) { row -> onOpenWord(shown.language, row.key, state.shownLevel) }

    val pending = state.pendingImport
    val delete = deleting
    when {
        pending != null -> ImportDialog(
            pending = pending,
            // Lab, language-generic: the writer's languages too, so a deck can be imported for any of them.
            languages = (listOfNotNull(shown.language) + mine + BundledDecks.languages + state.languages).distinct(),
            onImport = words::confirmImport,
            onCancel = words::cancelImport,
            saving = state.importing,
            saveFailed = state.importMessage == ImportMessage.SaveFailed,
        )
        delete != null -> DeleteDeckDialog(onDelete = { deleting = null; words.deleteDeck(delete) }, onCancel = { deleting = null })
        dialog == WordsDialog.Decks -> DecksDialog(state, onChoose = { dialog = null; words.selectDeck(it) }, onDelete = { deleting = it },
            onImport = { picker.launch(DECK_MIME_TYPES) }, onClose = { dialog = null })
        dialog == WordsDialog.CountBy -> CountByDialog(state.shownLevel, onChoose = { dialog = null; words.countBy(it) }, onClose = { dialog = null })
    }
}

@Composable
private fun WordsPage(state: WordsState, shown: LanguageWords, words: WordsViewModel, historyOn: Boolean?, onOpen: (WordRow) -> Unit) {
    val level = state.shownLevel
    val coverage = state.coverage
    val filter = state.shownFilter
    val sort = state.shownSort
    val searching = state.query.isNotBlank()
    val locale = LocalResources.current.uiLocale
    val rows = remember(shown, coverage, level) { WordList.rows(shown, coverage, level) }
    val arranged = remember(rows, filter, sort, state.query) {
        val collation = Locale.forLanguageTag(shown.language ?: locale.toLanguageTag())
        // A search is for one word, so it looks through every one.
        if (searching) WordList.arrange(rows, WordFilter.All, if (coverage != null) WordSort.Rank else WordSort.MostUsed, state.query, collation)
        else WordList.arrange(if (filter == WordFilter.Used) WordList.usedRows(shown, coverage, level) else rows, filter, sort, "", collation)
    }
    var all by rememberSaveable(shown.language, filter, sort, state.query) { mutableStateOf(false) }
    val listed = if (all) arranged else arranged.take(FIRST_ROWS)
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    fun show(only: WordFilter) {
        words.search("")
        words.filter(only)
        scope.launch { list.animateScrollToItem(LIST_ITEM) }
    }

    LazyColumn(state = list, contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
        item(key = "numbers") {
            Column {
                if (state.evidenceFailed) EvidenceFailureNotice(true, words::refresh)
                Numbers(shown, coverage, state.deckFailed, level)
                state.storageFailure?.let { StorageFailureNotice(it, words::retryStorage) }
                WrongWords(rows, onOpen) { show(WordFilter.Tried) }
                if (coverage != null && shown.known(level) > 0) UnusedWords(coverage, rows) { show(WordFilter.NotYet) }
            }
        }
        item(key = "controls") { Controls(state.query, searching, filter, sort, coverage != null, words) }
        if (arranged.isEmpty()) {
            item(key = "none") { SectionCard(contentPadding = CardTextPadding) { Quiet(stringResource(R.string.lab_words_no_match)) } }
        }
        itemsIndexed(listed, key = { _, row -> row.key }, contentType = { _, _ -> "word" }) { position, row ->
            Column(Modifier.cardSegment(first = position == 0, last = position == listed.lastIndex)) {
                if (position > 0) RowDivider()
                WordRowItem(row, wrongly = !searching && filter == WordFilter.Tried, onOpen)
            }
        }
        item(key = "footer") {
            Column {
                if (listed.size < arranged.size) ShowAll(arranged.size, stringResource(R.string.progress_spoken_words)) { all = true }
                if (historyOn == false) CardNote(stringResource(R.string.history_off))
            }
        }
    }
}

/** Where the list's controls are among the page's items. */
private const val LIST_ITEM = 1

/** The words this week, then all of them: how many, how that grew, and how many of the most common ones. */
@Composable
private fun Numbers(words: LanguageWords, coverage: DeckCoverage?, deckFailed: Boolean, level: WordLevel) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    fun since(day: LocalDate) = day.atStartOfDay(zone).toInstant().toEpochMilli()
    val total = remember(words, level) { words.known(level) }
    if (words.words.isNotEmpty()) {
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val fresh = remember(words, monday, level) { words.newSince(since(monday), level) }
        SectionHeader(stringResource(R.string.progress_this_week))
        SectionCard(contentPadding = CardTextPadding) { Stats(listOf(Stat(fresh.grouped(), stringResource(R.string.progress_new_words)))) }
        SectionHeader(stringResource(R.string.progress_all_time))
    } else Spacer(Modifier.height(8.dp))

    var more by rememberSaveable { mutableStateOf(false) }
    SectionCard(contentPadding = if (words.words.isEmpty()) CardTextPadding else MoreStatsCardPadding) {
        if (words.words.isEmpty()) {
            EmptyMessage(stringResource(R.string.progress_no_words, languageLabel(words.language)), stringResource(R.string.lab_vocab_gaps_empty))
        } else {
            val growth = remember(words, coverage, level) { WordList.growth(words.rows(level), coverage) }
            Growth(Stat(total.grouped(), stringResource(R.string.progress_total_words)), growth, words.language, coverage.takeIf { more }, today)
        }
        if (deckFailed) Quiet(stringResource(R.string.lab_vocab_gaps_failed), Modifier.padding(top = 16.dp))
        if (words.words.isEmpty()) return@SectionCard
        // A short deck of common words has only its whole to show, with the rest of the numbers.
        val milestones = coverage?.milestones.orEmpty().filter { more || coverage?.deck?.bundled == false || it.top in MAIN_GROUPS }
        if (coverage != null && milestones.isNotEmpty()) {
            CardLabel(
                if (coverage.deck.bundled) stringResource(R.string.progress_of_common) else stringResource(R.string.progress_of_deck, coverage.deck.name),
                Modifier.padding(top = 16.dp),
            )
            milestones.forEach {
                Box(Modifier.padding(top = 12.dp)) { MilestoneBar(it, isAll = it.top == coverage.deck.size) }
            }
        }
        val month = today.withDayOfMonth(1)
        MoreStats(
            buildList {
                add(Stat(words.newSince(since(month), level).grouped(), stringResource(R.string.progress_new_words_month)))
                add(Stat(words.totalWords.grouped(), stringResource(R.string.lab_words_stat_total)))
                add(Stat(words.wordsThisMonth.grouped(), stringResource(R.string.progress_written_month)))
                if (words.morphology) {
                    listOf(WordLevel.Lexemes, WordLevel.Forms, WordLevel.Lemmas).filter { it != level }.forEach {
                        add(Stat(words.known(it).grouped(), if (it == WordLevel.Lexemes) stringResource(R.string.progress_forms_once) else levelLabel(it)))
                    }
                }
                if (coverage != null && coverage.bySpelling > 0) add(Stat(coverage.bySpelling.grouped(), stringResource(R.string.progress_by_spelling)))
            },
            more, { more = it },
        )
    }
}

/** [total] and how it grew, with the most common words among them ([top]) once More stats is open. */
@Composable
private fun Growth(total: Stat, points: List<CoveragePoint>, language: String?, top: DeckCoverage?, today: LocalDate) {
    // A line needs two days.
    if (points.isEmpty() || points.first().day >= maxOf(today, points.last().day)) {
        Stats(listOf(total))
        return
    }
    val color = languageColor(language)
    val topColor = if (color == MaterialTheme.colorScheme.onSurface) Linguize.colors.proof else MaterialTheme.colorScheme.onSurface
    val lines = listOfNotNull(
        StepLine(color, points.map { DayCount(it.day, it.words) }),
        top?.let { StepLine(topColor, points.map { DayCount(it.day, it.top) }) },
    )
    val legend = if (top == null) emptyList() else listOf(
        color to stringResource(R.string.progress_all_your_words),
        topColor to if (top.deck.bundled || top.trendTop < top.deck.size) stringResource(R.string.progress_of_top, top.trendTop.grouped())
            else stringResource(R.string.progress_of_deck, top.deck.name),
    )
    val end = maxOf(today, points.last().day)
    val from = dayLabel(points.first().day)
    val description = stringResource(R.string.progress_growth_description, from, total.value)
    NumberChart(listOf(total), from, dayLabel(end), legend) { StepLines(lines, end, description) }
}

/** The few words that go wrong most. */
@Composable
private fun WrongWords(rows: List<WordRow>, onOpen: (WordRow) -> Unit, onShowAll: () -> Unit) {
    val often = remember(rows) { WordList.oftenWrong(rows) }
    if (often.isEmpty()) return
    SectionHeader(stringResource(R.string.progress_wrong_words), stringResource(R.string.progress_times_wrong))
    SectionCard {
        often.take(WRONG_ROWS).forEachIndexed { index, row ->
            if (index > 0) RowDivider()
            WordRowItem(row, wrongly = true, onOpen)
        }
    }
    ShowAll(rows.count { it.wrong }, stringResource(R.string.progress_spoken_wrong), onShowAll)
}

/** The next few common words that the writer hasn't used. */
@Composable
private fun UnusedWords(coverage: DeckCoverage, rows: List<WordRow>, onShowAll: () -> Unit) {
    val next = remember(coverage) { VocabSuggestions.targets(coverage.deck, coverage.used) }
    if (next.isEmpty()) return
    val title = if (coverage.deck.bundled) stringResource(R.string.progress_unused_words) else stringResource(R.string.progress_unused_in_deck, coverage.deck.name)
    SectionHeader(title)
    SectionCard(contentPadding = CardTextPadding) { Text(next.joinToString(", ") { it.lemma }, style = MaterialTheme.typography.bodyLarge) }
    ShowAll(rows.count { WordList.matches(it, WordFilter.NotYet) }, title, onShowAll)
}

/** Search, then what the list shows and in which order, with what its numbers are at the end. */
@Composable
private fun Controls(query: String, searching: Boolean, filter: WordFilter, sort: WordSort, hasDeck: Boolean, words: WordsViewModel) {
    Column {
        SectionHeader(stringResource(R.string.progress_word_list))
        LinguizeTextField(query, words::search, placeholder = stringResource(R.string.lab_words_search), singleLine = true)
        if (searching) {
            Spacer(Modifier.height(12.dp))
            return@Column
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            FlowRow(Modifier.weight(1f)) {
                FilterDropdown(
                    selected = filter,
                    options = listOf(WordFilter.Used, WordFilter.Tried, WordFilter.NotYet, WordFilter.All).filter { hasDeck || it != WordFilter.NotYet },
                    label = { filterLabel(it) },
                    description = stringResource(R.string.lab_words_filter),
                    onSelect = words::filter,
                    labelled = true,
                )
                // Words not used yet have only how common they are.
                if (filter != WordFilter.NotYet) FilterDropdown(
                    selected = sort,
                    options = listOf(WordSort.Newest, WordSort.MostUsed, WordSort.MostMisused, WordSort.Rank, WordSort.Alphabetical)
                        .filter { hasDeck || it != WordSort.Rank },
                    label = { sortLabel(it) },
                    description = stringResource(R.string.lab_words_sort),
                    onSelect = words::sortBy,
                    labelled = true,
                )
            }
            if (filter != WordFilter.NotYet) ColumnName(
                stringResource(if (filter == WordFilter.Tried) R.string.progress_times_wrong else R.string.progress_uses), Modifier.padding(end = 20.dp, bottom = 14.dp),
            )
        }
    }
}

@Composable
private fun filterLabel(filter: WordFilter): String = stringResource(
    when (filter) {
        WordFilter.All -> R.string.lab_vocab_gaps_filter_all
        WordFilter.Used -> R.string.lab_vocab_gaps_filter_used
        WordFilter.NotYet -> R.string.lab_vocab_gaps_not_yet
        WordFilter.Tried -> R.string.lab_words_filter_tried
    },
)

@Composable
private fun sortLabel(sort: WordSort): String = stringResource(
    when (sort) {
        WordSort.Rank -> R.string.progress_sort_common
        WordSort.MostUsed -> R.string.lab_words_sort_most_used
        WordSort.MostMisused -> R.string.lab_words_sort_most_misused
        WordSort.Newest -> R.string.lab_words_sort_newest
        WordSort.Alphabetical -> R.string.lab_words_sort_az
    },
)

/** A word, what it is, and how often it was used, or with [wrongly] how often of those it was wrong. */
@Composable
private fun WordRowItem(row: WordRow, wrongly: Boolean, onOpen: (WordRow) -> Unit) {
    val counts = row.counts
    NumberRow(
        row.label,
        about = listOfNotNull(row.pos?.labelResource?.let { stringResource(it) }, row.gloss).joinToString(", ").ifEmpty { null },
        value = counts?.let { if (wrongly) stringResource(R.string.progress_of, it.wrong.grouped(), it.uses.grouped()) else it.uses.grouped() },
        onOpenLabel = stringResource(R.string.lab_words_open_word),
        onOpen = counts?.let { { onOpen(row) } },
    )
}

/** Hands a finished CSV to the share sheet, once. */
@Composable
private fun WordsExportEffect(words: WordsViewModel) {
    val context = LocalContext.current
    val export by words.export.collectAsState()
    LaunchedEffect(export) {
        export?.let {
            if (it !is WordsExport.Ready || words.isExportCurrent(it)) share(context, it)
            words.exportHandled()
        }
    }
}

private fun share(context: Context, export: WordsExport) {
    val uri = when (export) {
        is WordsExport.Ready -> export.uri
        WordsExport.Failed -> {
            Toast.makeText(context, R.string.lab_words_export_failed, Toast.LENGTH_LONG).show()
            return
        }
    }
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/csv")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri("", uri)
    context.openExternal(Intent.createChooser(send, context.getString(R.string.lab_words_export_chooser)))
}
