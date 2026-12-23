package com.evanaronson.linguize.design

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.CheckResult
import com.evanaronson.linguize.core.Edit
import com.evanaronson.linguize.core.EditKind
import com.evanaronson.linguize.core.Revision
import com.evanaronson.linguize.core.Settled
import com.evanaronson.linguize.core.Verdict
import com.evanaronson.linguize.core.interpret
import com.evanaronson.linguize.core.lab.Landing
import com.evanaronson.linguize.core.lab.LandingOverall
import com.evanaronson.linguize.core.teachme.Lesson
import com.evanaronson.linguize.core.teachme.LessonTopic
import com.evanaronson.linguize.data.lab.TypeToAcceptPreferences
import com.evanaronson.linguize.design.CardSamples.TEXT
import com.evanaronson.linguize.design.CardSamples.accent
import com.evanaronson.linguize.design.CardSamples.contract
import com.evanaronson.linguize.design.CardSamples.covering
import com.evanaronson.linguize.design.CardSamples.deletion
import com.evanaronson.linguize.design.CardSamples.edit
import com.evanaronson.linguize.design.CardSamples.fix
import com.evanaronson.linguize.design.CardSamples.landing
import com.evanaronson.linguize.design.CardSamples.request
import com.evanaronson.linguize.design.CardSamples.reviewed
import com.evanaronson.linguize.design.CardSamples.rewording
import com.evanaronson.linguize.design.CardSamples.sender
import com.evanaronson.linguize.llm.CheckFailure
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.card.CardState
import com.evanaronson.linguize.ui.card.LanguageHint
import com.evanaronson.linguize.ui.card.LocalLanguageHint
import com.evanaronson.linguize.ui.card.ReplyContextActions
import com.evanaronson.linguize.ui.card.ReplyPickState
import com.evanaronson.linguize.ui.card.ReplyStep
import com.evanaronson.linguize.ui.card.ReplyingToSection
import com.evanaronson.linguize.ui.phrasebook.PhraseOrigin
import com.evanaronson.linguize.ui.teachme.LocalLessonTeacher
import com.evanaronson.linguize.ui.teachme.SAMPLE_LESSON
import com.evanaronson.linguize.ui.tonecheck.LandingDetails
import kotlinx.coroutines.awaitCancellation
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The check card in every state it has, drawn before and after a change meant to be invisible. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CardShotsTest {
    private val typeToAccept = TypeToAcceptPreferences(ApplicationProvider.getApplicationContext<Context>())

    @get:Rule val names: TestRule = CatalogNames()

    @After fun tearDown() { typeToAccept.enabled = false }

    private fun done(result: CheckResult, settled: List<Settled> = emptyList(), sourceText: String? = null, retained: Revision? = null) =
        CardState.Done(result, settled, retained, sourceText)

    private val accepted = Revision(TEXT, listOf(deletion, fix)).accept(fix.id)

    // Waiting and failing.

    @Test fun loading() = ScreenShots.draw("card-loading", frames = 80) {
        Cards({ LiveCard(CardState.Loading(TEXT)) }, { LiveCard(CardState.Loading((TEXT + ". ").repeat(20).trim())) })
    }

    @Test fun loadingAgain() = ScreenShots.draw("card-loading-retained", frames = 80) {
        Cards({ LiveCard(CardState.Loading(TEXT, accepted)) })
    }

    @Test fun failures() = ScreenShots.draw("card-failures", height = 1900) {
        Cards(*CheckFailure.Reason.entries.map { reason -> { LiveCard(CardState.Failed(reason, null)) } }.toTypedArray())
    }

    @Test fun failureMessages() = ScreenShots.draw("card-failure-messages", height = 2200) {
        Cards(*CheckFailure.Message.entries.map { message ->
            { LiveCard(CardState.Failed(CheckFailure.Reason.BadResponse, "HTTP 400: the provider's own words about it.", message)) }
        }.toTypedArray())
    }

    @Test fun failureDetails() = ScreenShots.draw("card-failure-details", height = 1200) {
        Cards({ LiveCard(CardState.Failed(CheckFailure.Reason.Server, "The provider said something long. ".repeat(12))) },
            { LiveCard(CardState.Failed(CheckFailure.Reason.NoKey, null), openSettings = false) },
            { LiveCard(CardState.Failed(CheckFailure.Reason.Offline, null, null, accepted)) })
    }

    // Reviewing.

    @Test fun oneFix() = ScreenShots.draw("card-one-fix") { Cards({ LiveCard(done(reviewed(fix))) }) }

    @Test fun severalFixes() = ScreenShots.draw("card-several-fixes") { Cards({ LiveCard(done(reviewed(deletion, fix))) }) }

    @Test fun oneRewording() = ScreenShots.draw("card-one-rewording") { Cards({ LiveCard(done(reviewed(rewording))) }) }

    @Test fun fixesAndRewordings() = ScreenShots.draw("card-fixes-and-rewordings", height = 1000) {
        Cards({ LiveCard(done(reviewed(deletion, fix, rewording))) })
    }

    @Test fun onlyOneKindAsked() = ScreenShots.draw("card-one-kind", height = 1000) {
        Cards({ LiveCard(done(reviewed(fix, kinds = listOf(EditKind.Fix)))) },
            { LiveCard(done(reviewed(rewording, kinds = listOf(EditKind.Natural)))) })
    }

    @Test fun anotherFixOpened() = ScreenShots.draw("card-fix-opened", height = 1000,
        after = { it.act(it.string(R.string.change_why_replace, "amigo", "amigos")) }) {
        Cards({ LiveCard(done(reviewed(deletion, fix, rewording))) })
    }

    @Test fun theOpenFixClosed() = ScreenShots.draw("card-fix-closed", after = { it.pressLink("amigo amigos") }) { Cards({ LiveCard(done(reviewed(fix))) }) }

    @Test fun kindsOfChange() {
        // Added words, a doubled space, a line break and a change with neither reason nor weight.
        val text = "Voy la playa  mañana\ny luego a casa de Ana"
        ScreenShots.draw("card-kinds-of-change", height = 1000, after = { it.press(R.string.lab_review_flow_skip) }) {
            Cards({ LiveCard(done(reviewed(
                Edit(1, EditKind.Fix, 4, 4, "", "a ", "Ir takes a before a place."),
                edit(2, EditKind.Fix, text, "  ", " ", "One space is enough."),
                edit(3, EditKind.Fix, text, "\n", " ", null),
                edit(4, EditKind.Fix, text, "Ana", "Ana.", null),
                text = text,
            ))) })
        }
    }

    @Test fun lineBreakChange() {
        val text = "Voy a la playa mañana\ny luego a casa"
        ScreenShots.draw("card-line-break") {
            Cards({ LiveCard(done(reviewed(edit(1, EditKind.Fix, text, "\n", " ", "The sentence goes on."), text = text))) })
        }
    }

    @Test fun changeOnAnAssumption() {
        val linked = accent.copy(assumptionIndices = listOf(0))
        val result = request.copy(revision = Revision(CardSamples.REQUEST, listOf(linked)))
        ScreenShots.draw("card-fix-assumes", height = 1000) {
            Cards({ LiveCard(done(result)) }, { LiveCard(done(result, listOf(Settled(sender.about, "Your colleague")))) })
        }
    }

    @Test fun clarifyingFromAFix() {
        val linked = accent.copy(assumptionIndices = listOf(0))
        ScreenShots.draw("card-fix-clarifying", height = 1000,
            after = { it.pressLabelled(it.string(R.string.clarify_about, sender.about)) }) {
            Cards({ LiveCard(done(request.copy(revision = Revision(CardSamples.REQUEST, listOf(linked))))) })
        }
    }

    @Test fun oneAccepted() = ScreenShots.draw("card-one-accepted", height = 1000, after = { it.press(R.string.accept) }) {
        Cards({ LiveCard(done(reviewed(deletion, fix, rewording))) })
    }

    @Test fun oneAcceptedOneSkipped() = ScreenShots.draw("card-accepted-and-skipped", height = 1000,
        after = { it.press(R.string.accept); it.press(R.string.lab_review_flow_skip); it.press(R.string.lab_review_flow_skip) }) {
        Cards({ LiveCard(done(reviewed(deletion, fix, rewording))) })
    }

    @Test fun aFixCoveredByARewording() = ScreenShots.draw("card-fix-covered", height = 1000,
        after = { it.press(R.string.accept); it.press(R.string.accept, index = 1) }) {
        Cards({ LiveCard(done(reviewed(deletion, fix, covering))) }, { LiveCard(done(reviewed(fix, covering, rewording))) })
    }

    @Test fun allAccepted() = ScreenShots.draw("card-all-accepted",
        after = { it.press(R.string.accept_all); it.press(R.string.accept_all) }) {
        Cards({ LiveCard(done(reviewed(deletion, fix, rewording))) })
    }

    @Test fun allAcceptedInChat() = ScreenShots.draw("card-all-accepted-send", after = { it.press(R.string.accept) }) {
        Cards({ LiveCard(done(reviewed(fix)), applyLabel = R.string.lab_chat_send) })
    }

    @Test fun allSkipped() = ScreenShots.draw("card-all-skipped", height = 1000,
        after = { it.press(R.string.lab_review_flow_skip); it.press(R.string.lab_review_flow_skip) }) {
        Cards({ LiveCard(done(reviewed(fix))) }, { LiveCard(done(reviewed(rewording)), saves = false) })
    }

    @Test fun readOnly() = ScreenShots.draw("card-read-only", height = 1000) {
        Cards({ LiveCard(done(reviewed(deletion, fix, rewording)), canReplace = false) })
    }

    @Test fun longText() {
        val text = (1..60).joinToString(" ") { "Frase numero $it amb unes quantes paraules per omplir la linia." }
        ScreenShots.draw("card-long-text") {
            Cards({ LiveCard(done(reviewed(edit(1, EditKind.Fix, text, "numero 2 ", "número 2 ", "It takes an accent."), text = text))) })
        }
    }

    @Test fun phraseToSave() = ScreenShots.draw("card-phrase-to-save", after = { compose ->
        // The phrasebook is read off the main thread: the star waits for it.
        compose.await("the phrasebook") { compose.allNodes().any { it.isStar() } }
    }) { Cards({ LiveCard(done(reviewed(rewording)), phrases = PhraseOrigin(language = { "es" }, app = { null })) }) }

    /** The control that saves a phrase, once it can. */
    private fun SemanticsNode.isStar() = SemanticsProperties.ToggleableState in config && SemanticsProperties.Disabled !in config

    // Finished and withheld.

    @Test fun clean() = ScreenShots.draw("card-clean", height = 1100) {
        Cards({ LiveCard(done(reviewed(text = "Bon dia"))) },
            { LiveCard(done(reviewed(text = "Bon dia")), saves = false) },
            { LiveCard(done(reviewed(text = "Bon dia", kinds = listOf(EditKind.Fix))), leaveAsWritten = false) },
            { LiveCard(done(reviewed(text = "Bon dia", kinds = listOf(EditKind.Natural))), leaveAsWritten = false) })
    }

    @Test fun withheld() {
        val bon = interpret("Bon dia", Verdict(Verdict.Status.Ok)) as CheckResult.Reviewed
        ScreenShots.draw("card-withheld", height = 1200) {
            Cards({ LiveCard(done(interpret("haurem de experimentat", Verdict(Verdict.Status.Ok, hasErrors = true, corrected = "haurem d'experimentar")))) },
                { LiveCard(done(bon.copy(withheld = setOf(EditKind.Natural)))) },
                { LiveCard(done(bon.copy(withheld = setOf(EditKind.Fix, EditKind.Natural)))) })
        }
    }

    private val partial = reviewed(fix).copy(withheld = setOf(EditKind.Fix))

    @Test fun withheldWithSuggestions() = ScreenShots.draw("card-withheld-suggestions") { Cards({ LiveCard(done(partial)) }) }

    @Test fun withheldFinished() = ScreenShots.draw("card-withheld-accepted", after = { it.press(R.string.accept) }) { Cards({ LiveCard(done(partial)) }) }

    // Another language.

    @Test fun wrongLanguage() = ScreenShots.draw("card-wrong-language", height = 1200) {
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            for (hint in LanguageHint.entries) CompositionLocalProvider(LocalLanguageHint provides hint) {
                Cards({ LiveCard(done(CheckResult.WrongLanguage("ca", "fr"))) }, { LiveCard(done(CheckResult.WrongLanguage("ca"))) })
            }
        }
    }

    @Test fun wrongLanguageAfterAccepting() = ScreenShots.draw("card-wrong-language-retained") {
        Cards({ LiveCard(done(CheckResult.WrongLanguage("ca", "fr"), retained = accepted)) })
    }

    // Unclear.

    private val unclearText = "  Jo demà això…\nperò ell?  "

    @Test fun unclear() = ScreenShots.draw("card-unclear", height = 1000) {
        Cards({ LiveCard(done(CheckResult.Unclear, sourceText = unclearText)) },
            { LiveCard(done(CheckResult.Unclear, sourceText = unclearText), clarify = false) },
            { LiveCard(done(CheckResult.Unclear, listOf(Settled.meaning("I meant that he will bring it tomorrow.")), unclearText)) })
    }

    @Test fun unclearClarifying() = ScreenShots.draw("card-unclear-clarifying",
        after = { it.pressLabelled(it.string(R.string.clarify_meaning)) }) {
        Cards({ LiveCard(done(CheckResult.Unclear, sourceText = unclearText)) })
    }

    @Test fun unclearAnswered() = ScreenShots.draw("card-unclear-clarifying-filled",
        after = { it.pressLabelled(it.string(R.string.clarify_meaning)); it.type("He will bring it tomorrow.") }) {
        Cards({ LiveCard(done(CheckResult.Unclear, sourceText = unclearText)) })
    }

    @Test fun unclearAfterAccepting() = ScreenShots.draw("card-unclear-retained") {
        Cards({ LiveCard(done(CheckResult.Unclear, sourceText = TEXT, retained = accepted)) })
    }

    private val messages = listOf("Com va?", "Vens dissabte?", "A quina hora?", "On quedem? Jo puc portar el cotxe si ve també la teva germana.")
    private fun reply(pick: Boolean = true) = ReplyContextActions(if (pick) ({ messages }) else null, { null }, {})

    @Test fun whatAreYouReplyingTo() = ScreenShots.draw("card-replying-to") {
        Cards({ LiveCard(done(CheckResult.Unclear, sourceText = "a les 5"), reply = reply()) })
    }

    @Test fun replyPicking() = ScreenShots.draw("card-replying-to-picking", after = { it.press(R.string.replying_to_pick) }) {
        Cards({ LiveCard(done(CheckResult.Unclear, sourceText = "a les 5"), reply = reply()) })
    }

    @Test fun replyPicked() = ScreenShots.draw("card-replying-to-picked",
        after = { it.press(R.string.replying_to_pick); it.press(messages[1]) }) {
        Cards({ LiveCard(done(CheckResult.Unclear, sourceText = "a les 5"), reply = reply()) })
    }

    @Test fun replySteps() = ScreenShots.draw("card-replying-to-steps", height = 1000) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(24.dp)) {
            for (step in listOf(ReplyStep.Choose, ReplyStep.NoneFound, ReplyStep.EmptyClipboard, ReplyStep.Picking(messages),
                ReplyStep.Chosen("Vens dissabte?"))) ReplyingToSection(reply(pick = step != ReplyStep.Choose), remember { ReplyPickState(step) })
        }
    }

    // Meaning and how it lands.

    private val show = { compose: OwnComposition -> compose.pressLabelled(compose.string(R.string.lab_meaning_lands_show)) }

    @Test fun meaningClosed() = ScreenShots.draw("card-meaning-closed", height = 1900) {
        val clean = reviewed(text = CardSamples.REQUEST)
        Cards({ LiveCard(done(request)) },
            { LiveCard(done(clean.copy(meaning = request.meaning))) },
            { LiveCard(done(clean.copy(meaning = request.meaning, assumptions = listOf(contract)))) },
            { LiveCard(done(clean.copy(meaning = request.meaning, landing = landing))) },
            { LiveCard(done(clean.copy(meaning = request.meaning, assumptions = listOf(sender, contract), landing = landing),
                listOf(Settled(sender.about, "Your colleague")))) })
    }

    @Test fun meaningOpen() = ScreenShots.draw("card-meaning-open", height = 1500, after = show) { Cards({ LiveCard(done(request)) }) }

    @Test fun meaningSettled() = ScreenShots.draw("card-meaning-settled", height = 1600, after = show) {
        Cards({ LiveCard(done(request, listOf(Settled.meaning("Only the signed copy."), Settled(sender.about, "Your colleague")))) })
    }

    @Test fun meaningReadOnly() = ScreenShots.draw("card-meaning-only", after = show) {
        Cards({ LiveCard(done(reviewed(text = CardSamples.REQUEST).copy(meaning = request.meaning)), clarify = false) })
    }

    @Test fun clarifyingAnAssumption() = ScreenShots.draw("card-clarify-assumption", height = 1700,
        after = { show(it); it.pressLabelled(it.string(R.string.clarify_about, sender.about)); it.press("Your colleague") }) {
        Cards({ LiveCard(done(request)) })
    }

    @Test fun clarifyingInTheirOwnWords() = ScreenShots.draw("card-clarify-something-else", height = 1700, after = {
        show(it); it.pressLabelled(it.string(R.string.clarify_about, sender.about)); it.press(R.string.something_else)
        it.type("The estate agent, by Friday")
    }) { Cards({ LiveCard(done(request)) }) }

    @Test fun clarifyingTheMeaning() = ScreenShots.draw("card-clarify-meaning", height = 1700,
        after = { show(it); it.pressLabelled(it.string(R.string.clarify_meaning)) }) { Cards({ LiveCard(done(request)) }) }

    @Test fun clarifyingAtTooGreatLength() = ScreenShots.draw("card-clarify-too-long", height = 900, after = {
        show(it); it.pressLabelled(it.string(R.string.clarify_meaning)); it.type("Too long. ".repeat(1200))
    }) { Cards({ LiveCard(done(request.copy(assumptions = emptyList(), landing = null))) }) }

    @Test fun toneDetails() = ScreenShots.draw("card-tone-details", height = 1500) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(32.dp)) {
            LandingDetails(landing)
            LandingDetails(Landing("Gràcies per tot!", LandingOverall.LandsWell, "warm and friendly", 5, 1, 1))
            LandingDetails(Landing("Envia'm això ja. No ho repetiré.", LandingOverall.CouldLandBadly, "an order", 1, 5, 5,
                listOf("Envia'm això ja", "No ho repetiré"), listOf("Ja reads as impatience.")))
        }
    }

    @Test fun tones() = ScreenShots.draw("card-tones", height = 1000) {
        Cards(*LandingOverall.entries.map { overall ->
            { LiveCard(done(reviewed(text = "Bon dia").copy(meaning = "Good morning.", landing = landing.copy(overall = overall))), leaveAsWritten = false) }
        }.toTypedArray())
    }

    // Type to accept.

    private val typed = reviewed(rewording, fix)

    private fun typing(name: String, frames: Int = 40, height: Int = 1000, after: (OwnComposition) -> Unit = {}) {
        typeToAccept.enabled = true
        ScreenShots.draw(name, height, frames, after = after) { Cards({ LiveCard(done(typed)) }) }
    }

    @Test fun typeToAcceptEmpty() = typing("card-type-to-accept")
    @Test fun typeToAcceptOnTheWay() = typing("card-type-to-accept-typing") { it.type("cin") }
    @Test fun typeToAcceptOff() = typing("card-type-to-accept-off") { it.type("cix") }
    // Correct is shown for 700 ms before the change is accepted: few frames, to be inside it.
    @Test fun typeToAcceptCorrect() = typing("card-type-to-accept-correct", frames = 6) { it.play(30); it.type("cinema", frames = 12) }
    @Test fun typeToAcceptAccepted() = typing("card-type-to-accept-accepted") { it.type("cinema", frames = 120) }
    @Test fun typeToAcceptAllAccepted() = typing("card-type-to-accept-finished") { it.type("cinema", frames = 120); it.type("amigos", frames = 120) }

    @Test fun typeToAcceptRemoval() {
        // Nothing to type for words that go: Accept stays.
        typeToAccept.enabled = true
        ScreenShots.draw("card-type-to-accept-removal") { Cards({ LiveCard(done(reviewed(deletion, fix))) }) }
    }

    // Teach me.

    private val taught = SAMPLE_LESSON.copy(yours = "Cine is what most people say; you wrote it once already.")

    private fun teaching(name: String, height: Int = 900, frames: Int = 40, teach: suspend (LessonTopic) -> Lesson = { taught },
        after: (OwnComposition) -> Unit = {}) =
        ScreenShots.draw(name, height, frames, after = after) {
            CompositionLocalProvider(LocalLessonTeacher provides teach) { Cards({ LiveCard(done(reviewed(rewording))) }) }
        }

    private val learn = { compose: OwnComposition -> compose.pressLabelled(compose.string(R.string.lab_teach_me_open_action)) }

    @Test fun teachMeOffered() = teaching("card-teach-me")
    @Test fun teachMeLoading() = teaching("card-teach-me-loading", frames = 80, teach = { awaitCancellation() }, after = learn)
    @Test fun teachMeFailed() = teaching("card-teach-me-failed", teach = { throw CheckFailure(CheckFailure.Reason.Offline) }, after = learn)
    @Test fun teachMeLesson() = teaching("card-teach-me-lesson", height = 1900, after = learn)
    @Test fun teachMeHalfAnswered() = teaching("card-teach-me-answered", height = 1900) { learn(it); it.press("a") }
    @Test fun teachMeFinished() = teaching("card-teach-me-finished", height = 2000) { learn(it); it.press("b"); it.press("d") }
}
