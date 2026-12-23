package com.evanaronson.linguize.ui.history

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.Assumption
import com.evanaronson.linguize.core.CheckResult
import com.evanaronson.linguize.core.Settled
import com.evanaronson.linguize.core.Verdict
import com.evanaronson.linguize.history.Origin
import com.evanaronson.linguize.history.Outcome
import com.evanaronson.linguize.history.SessionRecord
import com.evanaronson.linguize.ui.card.MeaningLandsSection
import com.evanaronson.linguize.ui.card.meaningOutline
import com.evanaronson.linguize.ui.components.ButtonKind
import com.evanaronson.linguize.ui.components.CardNote
import com.evanaronson.linguize.ui.components.LinguizeButton
import com.evanaronson.linguize.ui.components.ListCard
import com.evanaronson.linguize.ui.components.ListRow
import com.evanaronson.linguize.ui.components.Quiet
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.TextBlock
import com.evanaronson.linguize.ui.components.rememberDisclosureState
import com.evanaronson.linguize.ui.phrasebook.PhraseOrigin
import com.evanaronson.linguize.ui.phrasebook.ProvidePhraseOrigin
import com.evanaronson.linguize.ui.teachme.LessonSource
import com.evanaronson.linguize.ui.teachme.LocalLessonSource
import com.evanaronson.linguize.ui.text.titleResource
import com.evanaronson.linguize.ui.theme.Alphas
import com.evanaronson.linguize.ui.time.messageTimeStats

private val BlockPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)

/** Exact saved text and decisions; inspecting a past check cannot change it. */
@Composable
fun SessionScreen(
    session: SessionViewModel,
    onDeleted: () -> Unit,
    /** Lab Chat: opens a chat message's conversation; offered only on chat messages. */
    onOpenConversation: ((String) -> Unit)? = null,
) {
    val deletion = session.deletion
    val page = session.page
    LaunchedEffect(deletion) {
        if (deletion == SessionDeletion.Deleted) onDeleted()
    }
    ScreenColumn {
        SavedSessionContent(page, session::retry) { Shown(it, onOpenConversation) }
        if (deletion == SessionDeletion.Failed) {
            CardNote(stringResource(R.string.delete_check_failed), color = MaterialTheme.colorScheme.error)
        }
        // A refresh may remove the row before a failed checkpoint has been retried.
        if (page is SessionPage.Shown || deletion == SessionDeletion.Failed) {
            Spacer(Modifier.height(16.dp))
            DeleteRow(session::delete, deleting = deletion == SessionDeletion.Deleting)
        }
    }
}

/** Every page of a saved check keeps storage recovery visible after a refresh. */
@Composable
private fun SavedSessionContent(
    page: SessionPage,
    onRetry: () -> Unit,
    shown: @Composable (SessionPage.Shown) -> Unit,
) {
    when (page) {
        SessionPage.Loading -> LoadingHistory()
        SessionPage.Missing -> CardNote(stringResource(R.string.check_was_deleted))
        SessionPage.Failed -> {
            CardNote(stringResource(R.string.history_load_failed))
            LinguizeButton(stringResource(R.string.retry), onRetry, ButtonKind.Text,
                modifier = Modifier.padding(start = 8.dp))
        }
        is SessionPage.Shown -> shown(page)
    }
}

/** These are the rows shown in the drilldown, with an answer replacing its original reading. */
internal data class SavedAssumptions(val open: List<Assumption>, val settled: List<Settled>) {
    val count: Int get() = open.size + settled.size
    val first: Pair<String, String>?
        get() = settled.firstOrNull()?.let { it.about to it.answer }
            ?: open.firstOrNull()?.let { it.about to it.assumed }
}

internal fun savedAssumptions(assumptions: List<Assumption>, settled: List<Settled>): SavedAssumptions {
    val answers = settled.filterNot { it.isMeaning }
    // Matching follows the saved answer's label, just as the read-only list does. Keep
    // unanswered assumptions with repeated labels: each can hold different evidence.
    return SavedAssumptions(assumptions.filterNot { a -> answers.any { it.answers(a.about) } }, answers)
}

@Composable
private fun Shown(page: SessionPage.Shown, onOpenConversation: ((String) -> Unit)?) {
    val session = page.session
    val reviewed = page.card?.result as? CheckResult.Reviewed
    val settled = page.card?.settled.orEmpty()
    val resources = LocalResources.current
    val chat = page.chat
    val source = if (session.origin == Origin.Chat) chatSourceLabel(resources, chat) else page.appLabel
    val openChat = if (chat != null && onOpenConversation != null) ({ onOpenConversation(chat.conversationId) }) else null
    SessionDetails(session, source, openChat)

    SavedBefore(session.text) {
        page.failure?.let {
            Quiet(stringResource(R.string.check_failed_reason, stringResource(it.titleResource)),
                Modifier.padding(top = 12.dp))
        }
        when (page.warning) {
            Verdict.Status.Unclear -> Quiet(stringResource(R.string.meaning_unclear), Modifier.padding(top = 12.dp))
            Verdict.Status.WrongLanguage -> Quiet(stringResource(R.string.wrong_language_status), Modifier.padding(top = 12.dp))
            else -> Unit
        }
    }

    // Lab, IA History: what you wrote, what was put back and what changed come first, together;
    // the reading of it (Meaning, with how it landed) follows as context.
    // Every check History shows has one (HistorySchema.VISIBLE_HISTORY).
    session.finalText?.let { final ->
        SectionHeader(stringResource(R.string.history_after))
        SectionCard(contentPadding = BlockPadding) {
            TextBlock(final)
            // Lab, Leave as written: nothing went back; the writer confirmed the text as it was.
            if (session.outcome == Outcome.AsWritten) Quiet(stringResource(R.string.lab_left_as_written), Modifier.padding(top = 8.dp))
        }
    }

    CompositionLocalProvider(LocalLessonSource provides LessonSource(session.targetLanguage ?: session.detectedLanguage, session.text)) {
        ProvidePhraseOrigin(PhraseOrigin.of(session)) {
            SavedSuggestions(session.id, page.suggestions,
                reviewed = reviewed, settled = settled, text = session.text)
        }
    }

    // Lab, Meaning: the card's one Meaning section (meaning, clarification, assumptions, how it
    // landed), read-only, in the place the readings already had here.
    if (reviewed != null) SavedMeaning(session.id, reviewed, settled)
}

/** "Before": the text exactly as written; [notes] go under the text. */
@Composable
internal fun SavedBefore(text: String, notes: @Composable ColumnScope.() -> Unit = {}) {
    SectionHeader(stringResource(R.string.history_before))
    SectionCard(contentPadding = BlockPadding) {
        TextBlock(text)
        notes()
    }
}

/** The saved check's Meaning section: the card's, with nothing to clarify or remove. */
@Composable
private fun SavedMeaning(sessionId: String, reviewed: CheckResult.Reviewed, settled: List<Settled>) {
    val outline = meaningOutline(reviewed.meaning, reviewed.assumptions, settled, reviewed.landing)
    if (outline.parts(canClarify = false).isEmpty()) return
    var expanded by rememberDisclosureState(sessionId)
    SectionCard(Modifier.padding(top = 16.dp), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)) {
        MeaningLandsSection(outline, expanded, { expanded = it },
            onSettle = null, onRemoveChoice = null, onClarify = null, onRemoveClarification = null)
    }
}

@Composable
private fun SessionDetails(session: SessionRecord, appLabel: String?, onOpenConversation: (() -> Unit)? = null) {
    val resources = LocalResources.current
    SectionHeader(relativeDate(resources, session.startedAt, System.currentTimeMillis(), rememberTimeFormat(), alwaysTime = true))
    val target = stringResource(R.string.history_target_language,
        targetLanguageLabel(resources, session.targetLanguage, session.requestedLanguage))
    val detected = session.detectedLanguage?.takeIf { it != session.targetLanguage }?.let {
        stringResource(R.string.history_detected_language, detectedLanguageLabel(resources, it))
    }
    val details = listOfNotNull(target, detected).joinToString("\n")
    // Lab, Time spent: what the message took; nothing when none was recorded.
    val time = messageTimeStats(session.id)
    // A chat message also offers its conversation: an extra, not a different kind of page.
    ListCard(
        { ListRow(appLabel ?: details, details.takeIf { appLabel != null }) },
        time?.let { stats -> { Stats(stats, Modifier.padding(vertical = 14.dp)) } },
        onOpenConversation?.let { open ->
            {
                ListRow(stringResource(R.string.lab_chat_open_conversation), onClick = open,
                    onClickLabel = stringResource(R.string.lab_chat_open_conversation))
            }
        },
    )
}

@Composable
private fun DeleteRow(onDelete: () -> Unit, deleting: Boolean) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    ListCard({
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.error) {
            ListRow(
                stringResource(if (deleting) R.string.deleting_check else R.string.delete_this_check),
                stringResource(R.string.delete_this_check_summary),
                modifier = if (deleting) Modifier.alpha(Alphas.disabled) else Modifier,
                onClick = if (deleting) null else ({ confirming = true }),
                onClickLabel = stringResource(R.string.delete),
            )
        }
    })
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.delete_check_question)) },
            text = { Text(stringResource(R.string.delete_check_description)) },
            confirmButton = {
                LinguizeButton(stringResource(R.string.delete), onClick = {
                    confirming = false
                    onDelete()
                }, kind = ButtonKind.Destructive)
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
