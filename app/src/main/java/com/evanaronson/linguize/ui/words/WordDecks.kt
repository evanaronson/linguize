package com.evanaronson.linguize.ui.words

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.DeckChoice
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.vocab.DeckParse
import com.evanaronson.linguize.core.vocab.Milestone
import com.evanaronson.linguize.core.words.WordLevel
import com.evanaronson.linguize.ui.components.ButtonKind
import com.evanaronson.linguize.ui.components.ChoiceRow
import com.evanaronson.linguize.ui.components.LinguizeButton
import com.evanaronson.linguize.ui.components.LinguizeTextField
import com.evanaronson.linguize.ui.components.Quiet
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.grouped
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Sizes

/*
 * The frequency decks Words measures against: choosing one, the coverage bars, and importing
 * or deleting the writer's own decks. Moved here from Vocabulary gaps.
 */

internal val cardPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)

/** File types the import picker offers. */
internal val DECK_MIME_TYPES = arrayOf(
    "text/*", "text/csv", "text/comma-separated-values", "text/tab-separated-values",
    "application/csv", "application/vnd.ms-excel", "application/octet-stream",
)

@Composable
internal fun deckName(deck: DeckChoice): String =
    if (deck.bundled) stringResource(R.string.lab_vocab_gaps_bundled_deck) else deck.name

@Composable
internal fun MilestoneBar(milestone: Milestone, isAll: Boolean) {
    val label = stringResource(if (isAll) R.string.lab_vocab_gaps_all else R.string.lab_vocab_gaps_top, milestone.top.grouped())
    val description = stringResource(R.string.lab_vocab_gaps_bar_description, label, milestone.used, milestone.top)
    Column(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }) {
        Row(Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(
                stringResource(R.string.lab_vocab_gaps_used_of, milestone.used.grouped(), milestone.top.grouped()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(Sizes.barHeight).clip(CircleShape).background(Linguize.colors.rowDivider)) {
            val fraction = if (milestone.top == 0) 0f else milestone.used.toFloat() / milestone.top
            if (fraction > 0f) {
                Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface))
            }
        }
    }
}

/** The decks the writer's words can be compared with: choosing one, deleting an imported one, and importing another. */
@Composable
internal fun DecksDialog(state: WordsState, onChoose: (String) -> Unit, onDelete: (String) -> Unit, onImport: () -> Unit, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.progress_decks)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Quiet(stringResource(if (state.decks.isEmpty()) R.string.lab_vocab_gaps_no_decks else R.string.progress_decks_about))
                Column(Modifier.selectableGroup()) {
                    state.decks.forEach { deck -> DeckRow(deck, deck.id == state.deckId, { onChoose(deck.id) }) { onDelete(deck.id) } }
                }
                if (state.imported.isEmpty()) Quiet(stringResource(R.string.lab_vocab_gaps_import_caption), Modifier.padding(top = 8.dp))
                state.importMessage?.let { Quiet(importMessage(it), Modifier.padding(top = 8.dp)) }
            }
        },
        confirmButton = { LinguizeButton(stringResource(R.string.progress_close), onClose, ButtonKind.Text) },
        dismissButton = { LinguizeButton(stringResource(R.string.lab_vocab_gaps_import), onImport, ButtonKind.Text) },
    )
}

@Composable
private fun DeckRow(deck: DeckChoice, chosen: Boolean, onChoose: () -> Unit, onDelete: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) {
            ChoiceRow(deckName(deck), pluralStringResource(R.plurals.lab_vocab_gaps_deck_size, deck.size, deck.size.grouped()), chosen, onChoose)
        }
        if (!deck.bundled) {
            val description = stringResource(R.string.lab_vocab_gaps_delete_deck_description, deck.name)
            LinguizeButton(stringResource(R.string.lab_vocab_gaps_delete_deck), onDelete, ButtonKind.Destructive,
                Modifier.semantics { contentDescription = description })
        }
    }
}

/** What counts as one word. */
@Composable
internal fun CountByDialog(level: WordLevel, onChoose: (WordLevel) -> Unit, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.lab_words_levels)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
                listOf(WordLevel.Lexemes, WordLevel.Forms, WordLevel.Lemmas).forEach {
                    ChoiceRow(levelLabel(it), levelAbout(it), it == level, { onChoose(it) })
                }
            }
        },
        confirmButton = { LinguizeButton(stringResource(R.string.progress_close), onClose, ButtonKind.Text) },
    )
}

@Composable
private fun importMessage(message: ImportMessage): String = when (message) {
    is ImportMessage.Imported -> pluralStringResource(R.plurals.lab_vocab_gaps_imported, message.words, message.words.grouped())
    is ImportMessage.Failed -> stringResource(
        if (message.reason == DeckParse.Reason.Empty) R.string.lab_vocab_gaps_import_empty else R.string.lab_vocab_gaps_import_no_words,
    )
    ImportMessage.Unreadable -> stringResource(R.string.lab_vocab_gaps_import_unreadable)
    ImportMessage.TooLarge -> stringResource(R.string.lab_vocab_gaps_import_too_large)
    ImportMessage.SaveFailed -> stringResource(R.string.lab_vocab_gaps_save_failed)
}

@Composable
internal fun StorageFailureNotice(failure: WordsStorageFailure, onRetry: () -> Unit) {
    SectionCard(contentPadding = cardPadding) {
        Quiet(stringResource(when (failure) {
            WordsStorageFailure.ReadDecks -> R.string.lab_vocab_gaps_read_failed
            WordsStorageFailure.ReadSelection -> R.string.lab_vocab_gaps_selection_read_failed
            WordsStorageFailure.SaveSelection -> R.string.lab_vocab_gaps_selection_save_failed
            is WordsStorageFailure.DeleteDeck -> R.string.lab_vocab_gaps_delete_failed
        }))
        LinguizeButton(stringResource(R.string.retry), onRetry, ButtonKind.Text)
    }
}

/** Names a picked file and chooses the language of its words. */
@Composable
internal fun ImportDialog(
    pending: PendingImport,
    languages: List<String>,
    onImport: (name: String, language: String) -> Unit,
    onCancel: () -> Unit,
    saving: Boolean = false,
    saveFailed: Boolean = false,
) {
    var name by rememberSaveable(pending) { mutableStateOf(pending.suggestedName) }
    var language by rememberSaveable(pending) { mutableStateOf(languages.firstOrNull() ?: "es") }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.lab_vocab_gaps_import_title)) },
        text = {
            // A dialog is its own window: Back with the keyboard up closes the keyboard, not the dialog.
            com.evanaronson.linguize.ui.components.KeyboardBackHandler(fieldCounts = true)
            Column(Modifier.verticalScroll(rememberScrollState())) {
                LinguizeTextField(name, { name = it }, label = stringResource(R.string.lab_vocab_gaps_import_name), singleLine = true)
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.lab_vocab_gaps_import_language), style = MaterialTheme.typography.labelMedium)
                Column(Modifier.selectableGroup()) {
                    languages.forEach { code ->
                        ChoiceRow(languageLabel(code), null, selected = code == language, onClick = { language = code })
                    }
                }
                if (saveFailed) {
                    Spacer(Modifier.height(12.dp))
                    Quiet(stringResource(R.string.lab_vocab_gaps_save_failed))
                }
            }
        },
        confirmButton = {
            LinguizeButton(stringResource(R.string.lab_vocab_gaps_import_confirm), { onImport(name, language) }, ButtonKind.Filled,
                enabled = !saving)
        },
        dismissButton = { TextButton(onClick = onCancel, enabled = !saving) { Text(stringResource(R.string.lab_vocab_gaps_cancel)) } },
    )
}

@Composable
internal fun DeleteDeckDialog(onDelete: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.lab_vocab_gaps_delete_question)) },
        text = { Text(stringResource(R.string.lab_vocab_gaps_delete_explanation)) },
        confirmButton = { LinguizeButton(stringResource(R.string.lab_vocab_gaps_delete_deck), onDelete, ButtonKind.Destructive) },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.lab_vocab_gaps_cancel)) } },
    )
}
