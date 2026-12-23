package com.evanaronson.linguize.ui.words

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.words.DeckUse
import com.evanaronson.linguize.core.words.LemmaEntry
import com.evanaronson.linguize.core.words.LexemeEntry
import com.evanaronson.linguize.core.words.WordContext
import com.evanaronson.linguize.core.words.WordEntry
import com.evanaronson.linguize.core.words.WordLevel
import com.evanaronson.linguize.core.words.WordList
import com.evanaronson.linguize.core.words.WordRow
import com.evanaronson.linguize.core.words.WordViews
import com.evanaronson.linguize.history.corpus.CheckUtterances
import com.evanaronson.linguize.ui.components.CardNote
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.Chevron
import com.evanaronson.linguize.ui.components.EvidenceFailureNotice
import com.evanaronson.linguize.ui.components.ListCard
import com.evanaronson.linguize.ui.components.NumberRow
import com.evanaronson.linguize.ui.components.Quiet
import com.evanaronson.linguize.ui.components.RowDivider
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.grouped
import com.evanaronson.linguize.ui.components.shortDate
import com.evanaronson.linguize.ui.components.uiLocale
import com.evanaronson.linguize.ui.text.labelResource
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Sizes

/**
 * One word: what the writer has done with it, what it is, and the sentences it appears in, newest first. A sentence from a saved check opens that check. [key] is the
 * row's key in the list ("d:" for a deck row, "w:" for a word of the writer's).
 */
@Composable
fun WordDetailScreen(
    words: WordsViewModel,
    language: String?,
    key: String,
    /** The `WordLevel` token. */
    level: String,
    onOpenCheck: (sessionId: String) -> Unit,
) {
    val state by words.state.collectAsState()
    val wanted = WordLevel.read(level) ?: WordLevel.Forms
    LaunchedEffect(words, language, wanted) {
        // After the process was gone, the list is rebuilt on this row's language and level.
        // Record route intent even when the fresh model's defaults happen to match:
        // its later saved-selection read must not replace the route's language or level.
        words.enter(language, wanted)
    }
    val shown = state.shown?.takeIf { it.language == language }
    val row = remember(shown, state.coverage, state.shownLevel) {
        shown?.let {
            val rows = WordList.rows(it, state.coverage, state.shownLevel)
            // Pages saved before the merge named a word without "d:" or "w:".
            // The list of words used names one by the writer's own key, whether or not the deck has it.
            val used by lazy { WordList.usedRows(it, state.coverage, state.shownLevel) }
            listOf(key, "d:$key", "w:$key").firstNotNullOfOrNull { candidate ->
                rows.firstOrNull { row -> row.key == candidate } ?: used.firstOrNull { row -> row.key == candidate }
            }
        }
    }
    ScreenColumn {
        if (state.evidenceFailed) EvidenceFailureNotice(state.index != null, words::refresh)
        if (shown == null || row == null) {
            if (state.index != null && !state.loading && !state.evidenceFailed) CardNote(stringResource(R.string.lab_words_gone))
            return@ScreenColumn
        }
        val locale = LocalResources.current.uiLocale
        val date = { at: Long -> shortDate(at, locale = locale) }
        val entry = row.counts
        if (entry != null) {
            SectionHeader(stringResource(R.string.progress_all_time))
            SectionCard(contentPadding = CardTextPadding) {
                // Right and wrong never overlap: together they are every use, so either can be larger.
                Stats(listOfNotNull(
                    Stat(entry.right.grouped(), stringResource(R.string.lab_words_detail_right)),
                    Stat(entry.wrong.grouped(), stringResource(R.string.lab_words_detail_tried)),
                    entry.accuracy?.let { Stat(stringResource(R.string.lab_words_percent, it), stringResource(R.string.lab_words_detail_accuracy)) },
                    Stat(entry.messages.grouped(), pluralStringResource(R.plurals.progress_messages, entry.messages)),
                    Stat(date(entry.firstAt), stringResource(R.string.lab_words_detail_first)),
                    Stat(date(entry.lastAt), stringResource(R.string.lab_words_detail_last)),
                ))
            }
        }
        val facts = facts(row, shown.morphology, state)
        if (facts.isNotEmpty()) {
            SectionHeader(stringResource(R.string.progress_about_word))
            ListCard(*facts.map { fact -> @Composable { NumberRow(fact.name, about = fact.about, value = fact.value) } }.toTypedArray())
        }
        if (entry == null) return@ScreenColumn
        val ambiguous = entry is LexemeEntry && entry.ambiguousForms.isNotEmpty() ||
            entry is WordEntry && entry.ambiguous && shown.morphology ||
            entry is DeckUse && entry.forms.any { form -> (state.coverage?.formRows?.get(form)?.size ?: 0) > 1 }
        if (ambiguous) CardNote(stringResource(R.string.lab_words_how_ambiguous))
        SectionHeader(stringResource(R.string.lab_words_contexts))
        val contexts = entry.recent.mapNotNull { WordViews.context(it, shown.texts) }
        SectionCard {
            contexts.forEachIndexed { index, context ->
                if (index > 0) RowDivider()
                ContextRow(context, date(context.use.at), onOpenCheck)
            }
        }
        if (entry.uses > contexts.size) {
            CardNote(pluralStringResource(R.plurals.lab_words_contexts_newest, contexts.size, contexts.size, entry.uses))
        }
    }
}

/** The navigation bar's title for a row key: the word without its prefix or part of speech. */
fun wordTitle(key: String): String = key.removePrefix("d:").removePrefix("w:").let { if ('/' in it) it.substringBeforeLast('/') else it }

/** Something that is true of the word: in words under its name, or a number at the end of the row. */
private class Fact(val name: String, val about: String? = null, val value: String? = null)

@Composable
private fun facts(row: WordRow, morphology: Boolean, state: WordsState): List<Fact> {
    val coverage = state.coverage
    val deck = state.decks.firstOrNull { it.id == state.deckId }
    fun forms(name: String, forms: List<String>) = if (forms.isEmpty()) null else Fact(name, forms.joinToString(", "))
    val formsUsed = stringResource(R.string.lab_words_detail_forms)
    return listOfNotNull(
        row.pos?.labelResource?.let { Fact(stringResource(R.string.progress_part_of_speech), stringResource(it)) },
        row.gloss?.let { Fact(stringResource(R.string.progress_meaning), it) },
        if (row.rank != null && coverage != null) {
            Fact(stringResource(R.string.lab_words_detail_rank, deck?.let { deckName(it) } ?: coverage.deck.name), value = row.rank.grouped())
        } else null,
    ) + when (val entry = row.counts) {
        null -> listOf(Fact(stringResource(R.string.lab_words_detail_not_used)))
        is WordEntry -> listOfNotNull(if (morphology) Fact(stringResource(R.string.lab_words_detail_lexemes), entry.lexemes.map { lexemeTitle(it) }.joinToString(", ")) else null)
        is LexemeEntry -> listOfNotNull(forms(formsUsed, entry.forms), forms(stringResource(R.string.lab_words_detail_ambiguous), entry.ambiguousForms.toList()))
        is LemmaEntry -> listOfNotNull(
            if (morphology) Fact(stringResource(R.string.progress_words), entry.lexemes.map { lexemeTitle(it) }.joinToString(", ")) else null,
            forms(formsUsed, entry.forms),
        )
        is DeckUse -> listOfNotNull(forms(formsUsed, entry.forms), if (entry.bySpelling) Fact(stringResource(R.string.lab_vocab_gaps_matched_by_spelling)) else null)
        else -> emptyList()
    }
}

@Composable
private fun ContextRow(context: WordContext, date: String, onOpenCheck: (String) -> Unit) {
    val session = CheckUtterances.sessionOf(context.use.utteranceId)
    val source = when (context.use.source) {
        "check" -> stringResource(R.string.lab_words_source_check)
        else -> context.use.source
    }
    val caption = stringResource(if (context.use.tried) R.string.lab_words_context_tried else R.string.lab_words_context_caption, date, source)
    val proof = Linguize.colors.proof
    val sentence = buildAnnotatedString {
        if (context.cutBefore) append("… ")
        append(context.sentence.substring(0, context.start))
        val style = if (context.use.tried) {
            SpanStyle(fontWeight = FontWeight.SemiBold, color = proof, textDecoration = TextDecoration.LineThrough)
        } else {
            SpanStyle(fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline)
        }
        withStyle(style) { append(context.sentence.substring(context.start, context.end)) }
        append(context.sentence.substring(context.end))
        if (context.cutAfter) append(" …")
    }
    val openLabel = stringResource(R.string.lab_words_open_check)
    Row(
        Modifier.fillMaxWidth()
            .then(if (session != null) Modifier.clickable(onClickLabel = openLabel) { onOpenCheck(session) } else Modifier)
            .heightIn(min = Sizes.rowHeight)
            .padding(PaddingValues(vertical = 12.dp))
            .semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(sentence, style = MaterialTheme.typography.bodyLarge)
            Quiet(caption)
        }
        if (session != null) Chevron()
    }
}
