package com.evanaronson.linguize.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.Assumption
import com.evanaronson.linguize.core.CheckResult
import com.evanaronson.linguize.core.Edit
import com.evanaronson.linguize.core.EditKind
import com.evanaronson.linguize.core.Revision
import com.evanaronson.linguize.core.Settled
import com.evanaronson.linguize.core.SuggestionAssessment
import com.evanaronson.linguize.core.lab.Landing
import com.evanaronson.linguize.core.lab.LandingOverall
import com.evanaronson.linguize.ui.card.CardActions
import com.evanaronson.linguize.ui.card.CardState
import com.evanaronson.linguize.ui.card.FeedbackOutput
import com.evanaronson.linguize.ui.card.LocalFeedbackOutput
import com.evanaronson.linguize.ui.card.ReplyContextActions
import com.evanaronson.linguize.ui.card.ResultCard
import com.evanaronson.linguize.ui.card.ReviewActions
import com.evanaronson.linguize.ui.phrasebook.PhraseOrigin

/** Checks to draw: the ones the card's own tests use, with reasons and weights as a model gives them. */
internal object CardSamples {
    val both = listOf(EditKind.Fix, EditKind.Natural)

    /** ReviewFlowCardTest's text and changes. */
    const val TEXT = "Ayer yo fui al cine con mis amigo"
    val deletion = edit(1, EditKind.Fix, TEXT, "yo ", "", "Spanish leaves out the subject when the verb already says who.",
        SuggestionAssessment(confidence = 6, impact = 2))
    val fix = edit(2, EditKind.Fix, TEXT, "amigo", "amigos", "Mis is plural, so the noun is too.",
        SuggestionAssessment(confidence = 10, impact = 8))
    val rewording = edit(3, EditKind.Natural, TEXT, "cine", "cinema", "More common in what you usually write.",
        SuggestionAssessment(confidence = 4, impact = 5))
    /** Covers [fix]: taking it takes the fix with it. */
    val covering = Edit(4, EditKind.Natural, TEXT.indexOf("con mis"), TEXT.length, "con mis amigo", "con unos amigos",
        "It hasn't been said which friends.", includes = setOf(fix.id), assessment = SuggestionAssessment(8, 5))

    /** MeaningLandsTest's text, with a reading, assumptions and how it lands. */
    const val REQUEST = "Quiero que me envies el contrato."
    val accent = edit(0, EditKind.Fix, REQUEST, "envies", "envíes", "The accent keeps the í and e apart.", SuggestionAssessment(9, 3))
    val sender = Assumption("Who sends it?", "You", words = "me envies", alternatives = listOf("Your colleague", "The agency"))
    val contract = Assumption("Which contract?", "The rental one")
    val landing = Landing("Quiero que me envíes el contrato.", LandingOverall.CouldLandDifferently, "polite but cold", 2, 4, 3,
        listOf("Quiero que"), listOf("Requests are often softened with podrías.", "Usted would be safer with someone you haven't met."))

    fun edit(id: Int, kind: EditKind, text: String, from: String, to: String, why: String?, assessment: SuggestionAssessment? = null,
        assumptionIndices: List<Int> = emptyList()): Edit {
        val start = text.indexOf(from).also { require(it >= 0) { from } }
        return Edit(id, kind, start, start + from.length, from, to, why, assessment = assessment, assumptionIndices = assumptionIndices)
    }

    fun reviewed(vararg edits: Edit, text: String = TEXT, kinds: List<EditKind> = both) =
        CheckResult.Reviewed(Revision(text, edits.toList()), kinds)

    val request = CheckResult.Reviewed(Revision(REQUEST, listOf(accent)), both, assumptions = listOf(sender, contract),
        meaning = "I want you to send me the contract.", landing = landing)
}

/** A card as a host keeps it: what is pressed on it changes it as the app's view model does. */
internal class LiveCard(
    initial: CardState,
    canReplace: Boolean = true,
    applyLabel: Int = R.string.apply,
    leaveAsWritten: Boolean = true,
    saves: Boolean = true,
    clarify: Boolean = true,
    reply: ReplyContextActions? = null,
    phrases: PhraseOrigin? = null,
    openSettings: Boolean = true,
) {
    var state by mutableStateOf(initial)

    private fun revise(change: (Revision) -> Revision) {
        val done = state as CardState.Done
        val reviewed = done.result as CheckResult.Reviewed
        state = done.copy(result = reviewed.copy(revision = change(reviewed.revision)))
    }

    val actions = CardActions(
        onCopy = { _, _ -> },
        review = if (canReplace) ReviewActions({ id -> revise { it.accept(id) } }, { kind -> revise { it.acceptAll(kind) } },
            { revise(Revision::undo) }, {}, applyLabel) else null,
        onRetry = {},
        onOpenSettings = if (openSettings) ({}) else null,
        onSettle = { about, answer -> settle(Settled(about, answer)) },
        onRemoveChoice = {},
        onClarify = if (clarify) ({ settle(Settled.meaning(it)) }) else null,
        onRemoveClarification = {},
        phraseOrigin = phrases,
        replyContext = reply,
        onLeaveAsWritten = if (leaveAsWritten) ({}) else null,
        leaveAsWrittenSaves = { saves },
    )

    private fun settle(answer: Settled) {
        (state as? CardState.Done)?.let { state = it.copy(settled = it.settled + answer) }
    }
}

/** Cards one under another on the app's ground. The view models' part is played by [LiveCard]. */
@Composable
internal fun Cards(vararg cards: () -> LiveCard) = Column(Modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(16.dp)) {
    // Nothing buzzes or beeps in a picture.
    CompositionLocalProvider(LocalFeedbackOutput provides SilentFeedback) {
        for (create in cards) {
            val card = remember { create() }
            ResultCard(card.state, card.actions, Modifier.fillMaxWidth())
        }
    }
}

internal object SilentFeedback : FeedbackOutput {
    override fun haptic() = Unit
    override fun sound() = Unit
}
