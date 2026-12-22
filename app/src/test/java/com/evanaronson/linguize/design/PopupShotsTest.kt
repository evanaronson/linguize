package com.evanaronson.linguize.design

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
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
import androidx.test.core.app.ApplicationProvider
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.AppRule
import com.evanaronson.linguize.core.Judgments
import com.evanaronson.linguize.core.Language
import com.evanaronson.linguize.core.Understood
import com.evanaronson.linguize.core.UnderstandingNote
import com.evanaronson.linguize.core.WritingRegister
import com.evanaronson.linguize.data.PopupPosition
import com.evanaronson.linguize.data.appvoice.AppRules
import com.evanaronson.linguize.data.lab.TypeToAcceptPreferences
import com.evanaronson.linguize.design.CardSamples.deletion
import com.evanaronson.linguize.design.CardSamples.fix
import com.evanaronson.linguize.design.CardSamples.request
import com.evanaronson.linguize.design.CardSamples.reviewed
import com.evanaronson.linguize.design.CardSamples.rewording
import com.evanaronson.linguize.llm.CheckFailure
import com.evanaronson.linguize.menu.ChooseClipboardJobCard
import com.evanaronson.linguize.menu.ClipboardMessageCard
import com.evanaronson.linguize.menu.Copied
import com.evanaronson.linguize.menu.ReadingClipboardCard
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.appvoice.AppVoiceChip
import com.evanaronson.linguize.ui.appvoice.CardVoiceViewModel
import com.evanaronson.linguize.ui.card.CardState
import com.evanaronson.linguize.ui.card.FloatingCard
import com.evanaronson.linguize.ui.card.FloatingPopup
import com.evanaronson.linguize.ui.card.LocalFeedbackOutput
import com.evanaronson.linguize.ui.card.ResultCard
import com.evanaronson.linguize.ui.card.UnderstandCard
import com.evanaronson.linguize.ui.components.LanguagePicker
import com.evanaronson.linguize.ui.understand.UnderstandState
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The cards over other apps: the popup around them, the clipboard's and Understand's. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PopupShotsTest {
    private val typeToAccept = TypeToAcceptPreferences(ApplicationProvider.getApplicationContext<Context>())

    @get:Rule val names: TestRule = CatalogNames()

    @After fun tearDown() { typeToAccept.enabled = false }

    private val languages = listOf(Language.Catalan, Language.Spanish)

    @Composable
    private fun RowScope.Picker(selected: Language?) {
        var language by remember { mutableStateOf(selected) }
        LanguagePicker(language, { language = it }, Modifier.weight(1f, fill = false), languages)
    }

    @Composable
    private fun Popup(
        position: PopupPosition = PopupPosition.Bottom,
        header: @Composable RowScope.() -> Unit = {},
        card: () -> LiveCard = { LiveCard(CardState.Done(reviewed(deletion, fix))) },
    ) = CompositionLocalProvider(LocalFeedbackOutput provides SilentFeedback) {
        val live = remember { card() }
        FloatingCard(live.state, live.actions, {}, {}, position, header)
    }

    @Test fun atTheBottom() = ScreenShots.draw("popup-bottom") { Popup(header = { Picker(null) }) }
    @Test fun inTheMiddle() = ScreenShots.draw("popup-middle") { Popup(PopupPosition.Middle, { Picker(Language.Catalan) }) }
    @Test fun atTheTop() = ScreenShots.draw("popup-top") { Popup(PopupPosition.Top, { Picker(Language.Spanish) }) }

    @Test fun loading() = ScreenShots.draw("popup-loading", frames = 80) {
        Popup(header = { Picker(null) }) { LiveCard(CardState.Loading(CardSamples.TEXT)) }
    }

    @Test fun longCard() = ScreenShots.draw("popup-long-card", after = { it.pressLabelled(it.string(R.string.lab_meaning_lands_show)) }) {
        Popup(header = { Picker(null) }) { LiveCard(CardState.Done(request)) }
    }

    @Test fun pickingALanguage() = ScreenShots.draw("popup-language-menu", after = { it.pressPicker() }) {
        Popup(PopupPosition.Middle, { Picker(null) })
    }

    @Test fun anotherLanguagePicked() = ScreenShots.draw("popup-language-picked", after = { it.pressPicker(); it.press("Catalan") }) {
        Popup(PopupPosition.Middle, { Picker(null) })
    }

    /** The picker says which language it is on only through its description. */
    private fun OwnComposition.pressPicker() =
        press(string(R.string.language_accessibility, string(R.string.auto_detect), string(R.string.detect_language)))

    // The app's own voice, from its rule.

    private object Rules : AppRules {
        private val gmail = AppRule("com.google.android.gm", register = WritingRegister.Formal, judgments = Judgments.FixOnly)
        override fun rule(app: String?) = gmail.takeIf { it.app == app }
        override fun all() = listOf(gmail)
        override fun save(rule: AppRule) = Unit
        override fun reset(app: String) = Unit
        override fun resetAll() = Unit
    }

    @Composable
    private fun RowScope.Voice() {
        // No label to look up: the chip names the package, the same at every frame.
        val voice = remember { CardVoiceViewModel(Rules).apply { start("com.google.android.gm", null) } }
        AppVoiceChip(voice, {}, Modifier.weight(1f, fill = false))
    }

    private fun OwnComposition.pressVoice() = pressEnding(string(R.string.lab_app_voice_chip_description, ""))

    @Test fun voiceOfTheApp() = ScreenShots.draw("popup-voice") { Popup(header = { Picker(null); Voice() }) }

    @Test fun voiceMenu() = ScreenShots.draw("popup-voice-menu", after = { it.pressVoice() }) {
        Popup(PopupPosition.Top, { Picker(null); Voice() })
    }

    @Test fun voiceChosen() = ScreenShots.draw("popup-voice-chosen",
        after = { it.pressVoice(); it.press(R.string.writing_register_casual); it.pressVoice() }) {
        Popup(PopupPosition.Top, { Picker(null); Voice() })
    }

    // Typing a change with the keyboard up: the card takes the room above it.

    @Test fun typing() {
        typeToAccept.enabled = true
        ScreenShots.draw("popup-typing", after = { it.focus(); it.keyboard(); it.type("cin") }) {
            Popup(header = { Picker(null) }) { LiveCard(CardState.Done(reviewed(rewording, fix))) }
        }
    }

    // Copied text.

    @Composable
    private fun Stack(content: @Composable (Modifier) -> Unit) =
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp)) { content(Modifier.fillMaxWidth()) }

    private val copied = "Et va bé si quedem dissabte a les cinc a la plaça de la Vila? Porto el pastís."

    @Test fun clipboard() = ScreenShots.draw("clipboard-cards", height = 1300, frames = 80) {
        Stack { modifier ->
            ReadingClipboardCard(modifier)
            ChooseClipboardJobCard(copied, {}, {}, modifier)
            ChooseClipboardJobCard("$copied ".repeat(6).trim(), {}, {}, modifier)
            for (message in listOf(Copied.Empty, Copied.NotText, Copied.Unavailable)) ClipboardMessageCard(message, {}, modifier)
        }
    }

    @Test fun clipboardPopup() = ScreenShots.draw("clipboard-popup") {
        FloatingPopup({}, {}) { modifier -> ChooseClipboardJobCard(copied, {}, {}, modifier) }
    }

    // Understand.

    private val understood = Understood("Is it OK if we meet on Saturday at five in the main square? I'm bringing the cake.", listOf(
        UnderstandingNote("Et va bé", "A light way to propose something."),
        UnderstandingNote("la plaça de la Vila", "The square by the town hall."),
    ))

    @Test fun understandWaiting() = ScreenShots.draw("understand-waiting", frames = 80) {
        Stack { modifier ->
            UnderstandCard(UnderstandState.ReadingClipboard, {}, modifier)
            UnderstandCard(UnderstandState.Loading(copied), {}, modifier)
            UnderstandCard(UnderstandState.Message(unavailable = false), {}, modifier)
            UnderstandCard(UnderstandState.Message(unavailable = true), {}, modifier)
        }
    }

    @Test fun understandDone() = ScreenShots.draw("understand-done", height = 1100) {
        Stack { modifier ->
            UnderstandCard(UnderstandState.Done(copied, understood), {}, modifier)
            UnderstandCard(UnderstandState.Done(copied, understood.copy(notes = emptyList())), {}, modifier, onBackToCheck = {})
        }
    }

    @Test fun understandFailed() = ScreenShots.draw("understand-failed") {
        Stack { modifier ->
            UnderstandCard(UnderstandState.Failed(copied, CheckFailure(CheckFailure.Reason.Offline)), {}, modifier)
            UnderstandCard(UnderstandState.Failed(copied, CheckFailure(CheckFailure.Reason.NoKey)), {}, modifier, onOpenSettings = {}, onBackToCheck = {})
        }
    }

    @Test fun understandPopup() = ScreenShots.draw("understand-popup") {
        FloatingPopup({}, {}) { modifier -> UnderstandCard(UnderstandState.Done(copied, understood), {}, modifier, onBackToCheck = {}) }
    }

    @Test fun copiedTextOffered() = ScreenShots.draw("popup-understand-copied") {
        val live = remember { LiveCard(CardState.Done(reviewed(fix))) }
        FloatingPopup({}, {}) { modifier -> ResultCard(live.state, live.actions, modifier, onUnderstandCopiedText = {}) }
    }
}
