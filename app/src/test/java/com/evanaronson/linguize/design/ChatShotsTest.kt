package com.evanaronson.linguize.design

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.chat.ChatMessage
import com.evanaronson.linguize.core.chat.ConversationSummary
import com.evanaronson.linguize.core.time.MessageTime
import com.evanaronson.linguize.design.ChatSamples.asWritten
import com.evanaronson.linguize.design.ChatSamples.clean
import com.evanaronson.linguize.design.ChatSamples.corrected
import com.evanaronson.linguize.design.ChatSamples.many
import com.evanaronson.linguize.design.ChatSamples.opener
import com.evanaronson.linguize.design.ChatSamples.overlapping
import com.evanaronson.linguize.design.ChatSamples.reply
import com.evanaronson.linguize.design.ChatSamples.reworded
import com.evanaronson.linguize.design.ChatSamples.unchecked
import com.evanaronson.linguize.llm.CheckFailure
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.chat.BackToDraft
import com.evanaronson.linguize.ui.chat.ChatCorrections
import com.evanaronson.linguize.ui.chat.ChatSaveFailure
import com.evanaronson.linguize.ui.chat.ChatTopBar
import com.evanaronson.linguize.ui.chat.Composer
import com.evanaronson.linguize.ui.chat.ConversationList
import com.evanaronson.linguize.ui.chat.EditConfirmation
import com.evanaronson.linguize.ui.chat.EditConfirmationDialog
import com.evanaronson.linguize.ui.chat.Flipped
import com.evanaronson.linguize.ui.chat.MessageBubble
import com.evanaronson.linguize.ui.chat.NoKeyStrip
import com.evanaronson.linguize.ui.chat.ReplyMissing
import com.evanaronson.linguize.ui.chat.TypingBubble
import com.evanaronson.linguize.ui.language.LanguageOption
import com.evanaronson.linguize.ui.time.LocalMessageTimes
import com.evanaronson.linguize.ui.time.MessageTimes
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The chat's list, messages and composer in every state. Whole conversations: ChatScreenShotsTest. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChatShotsTest {
    @get:Rule val names: TestRule = CatalogNames()

    // The list.

    @Composable
    private fun Conversations(conversations: List<ConversationSummary> = ChatSamples.list, language: String? = null,
        people: List<String> = emptyList(), needsKey: Boolean = false) =
        ConversationList(conversations, language, listOf(LanguageOption("ca"), LanguageOption("es", "Mexican")), people, {}, { _, _ -> }, {},
            { _, _ -> }, {}, needsKey)

    @Test fun list() = ScreenShots.draw("chat-list") { Conversations() }
    @Test fun listInOneLanguage() = ScreenShots.draw("chat-list-one-language") { Conversations(ChatSamples.list.take(1), "ca") }
    @Test fun listEmpty() = ScreenShots.draw("chat-list-empty") { Conversations(emptyList()) }
    @Test fun listEmptyInOneLanguage() = ScreenShots.draw("chat-list-empty-language") { Conversations(emptyList(), "ca") }
    @Test fun listWithoutAKey() = ScreenShots.draw("chat-list-no-key") { Conversations(ChatSamples.list.take(2), needsKey = true) }

    private fun OwnComposition.pressMore() = press(R.string.lab_chat_more, "Plans for Saturday")

    @Test fun rowMenu() = ScreenShots.draw("chat-list-menu", windows = 1, after = { it.pressMore() }) { Conversations() }

    @Test fun rename() = ScreenShots.draw("chat-list-rename", windows = 1, after = { it.pressMore(); it.press(R.string.lab_chat_rename) }) {
        Conversations()
    }

    @Test fun delete() = ScreenShots.draw("chat-list-delete", windows = 1, after = { it.pressMore(); it.press(R.string.lab_chat_delete) }) {
        Conversations()
    }

    // The new conversation button says nothing a screen reader could find it by.
    @Test fun newConversation() = ScreenShots.draw("chat-new", windows = 1, after = { it.pressLast() }) { Conversations() }

    @Test fun newConversationWithPeople() = ScreenShots.draw("chat-new-people", height = 1100, windows = 1, after = { it.pressLast(); it.press("Jordi, my landlord") }) {
        Conversations(language = "ca", people = listOf("Jordi, my landlord", "Marta", "My kid's teacher", "The neighbours upstairs"))
    }

    // Messages.

    private val times = MessageTimes { session -> MessageTime(80_000, writingEstimated = session == "s5", reviewMs = if (session == "s5") null else 35_000) }

    @Composable
    private fun Bubble(message: ChatMessage, expanded: Boolean = false, flipped: Flipped? = null, hint: Boolean = false, canEdit: Boolean = true) {
        var open by remember { mutableStateOf(expanded) }
        CompositionLocalProvider(LocalMessageTimes provides times) {
            MessageBubble(message, open, { open = !open }, flipped, {}, hint, "ca", {}, canEdit)
        }
    }

    @Composable
    private fun Thread(content: @Composable () -> Unit) = Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) { content() }

    @Test fun messages() = ScreenShots.draw("chat-messages", height = 1000) {
        Thread {
            Bubble(opener)
            Bubble(clean)
            Bubble(reply)
            Bubble(corrected)
            Bubble(asWritten)
            Bubble(reworded)
            Bubble(unchecked)
            Bubble(many)
            Bubble(opener.copy(text = "Sí!"), hint = true)
        }
    }

    @Test fun translations() = ScreenShots.draw("chat-translations") {
        Thread {
            Bubble(reply, flipped = Flipped.Text(reply.translation!!))
            Bubble(reply, flipped = Flipped.Text("Is that all right?", listOf("Et va bé: a light way to propose something.", "Oi que sí: seeks a yes.")))
            Bubble(reply, flipped = Flipped.Loading)
            Bubble(reply, flipped = Flipped.Failed(CheckFailure(CheckFailure.Reason.Offline)))
            Bubble(reply, flipped = Flipped.Failed(CheckFailure(CheckFailure.Reason.RateLimited)))
        }
    }

    @Test fun corrections() = ScreenShots.draw("chat-corrections", height = 1100) {
        Thread {
            Bubble(corrected, expanded = true)
            Bubble(many, expanded = true)
            Bubble(overlapping, expanded = true)
            Bubble(reworded, expanded = true)
        }
    }

    @Test fun correctionsPressedOpen() = ScreenShots.draw("chat-corrections-reason",
        after = { it.pressLabelled(it.string(R.string.lab_chat_corrections_show)); it.act(it.string(R.string.change_why_replace, "estas", "estàs")) }) {
        Thread { Bubble(corrected) }
    }

    @Test fun oneOfManyCorrections() = ScreenShots.draw("chat-corrections-many-reason",
        after = { it.act(it.string(R.string.change_why_replace, "la meva amiga", "una amiga")) }) {
        Thread { ChatCorrections(many, "ca") }
    }

    // Held, a message's own menu. Its time is there when it has no corrections to end.

    @Test fun menuOfMine() = ScreenShots.draw("chat-menu-mine", windows = 1, after = { it.holdMine() }) { Thread { Bubble(opener); Bubble(clean) } }

    @Test fun menuMidTurn() = ScreenShots.draw("chat-menu-mid-turn", windows = 1, after = { it.holdMine() }) {
        Thread { Bubble(opener); Bubble(clean, canEdit = false) }
    }

    @Test fun menuOfTheirs() = ScreenShots.draw("chat-menu-theirs", windows = 1,
        after = { it.hold(it.string(R.string.lab_chat_partner_said, opener.text)) }) { Thread { Bubble(opener); Bubble(clean) } }

    @Test fun menuOfATranslation() = ScreenShots.draw("chat-menu-translated", windows = 1,
        after = { it.hold(it.string(R.string.lab_chat_translation_said, opener.translation!!)) }) {
        Thread { Bubble(opener, flipped = Flipped.Text(opener.translation!!)); Bubble(clean) }
    }

    private fun OwnComposition.holdMine() =
        hold(string(R.string.lab_chat_you_said, clean.text) + ". " + string(R.string.lab_chat_looks_good))

    @Test fun editConfirmation() = ScreenShots.draw("chat-edit-confirm", windows = 1) {
        Thread { Bubble(opener); Bubble(clean) }
        EditConfirmationDialog(EditConfirmation(ChatSamples.ID, "w1", 3), {}, {})
    }

    // What stands in for a reply, and what failed.

    @Test fun waitingAndMissing() = ScreenShots.draw("chat-reply-missing", height = 1300) {
        Thread {
            TypingBubble()
            ReplyMissing(null, {}, {})
            for (reason in listOf(CheckFailure.Reason.Offline, CheckFailure.Reason.NoKey, CheckFailure.Reason.TooLong)) {
                ReplyMissing(CheckFailure(reason), {}, {})
            }
            ReplyMissing(CheckFailure(CheckFailure.Reason.BadKey, userMessage = CheckFailure.Message.InvalidKey), {}, {})
            for (message in listOf(R.string.lab_chat_message_save_failed, R.string.lab_chat_reply_save_failed, R.string.lab_chat_create_failed,
                R.string.lab_chat_rename_failed, R.string.lab_chat_delete_failed, R.string.lab_chat_load_failed, R.string.lab_chat_edit_failed)) {
                ChatSaveFailure(message, {})
            }
        }
    }

    @Test fun bars() = ScreenShots.draw("chat-bars") {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ChatTopBar("Plans for Saturday", null, {})
            ChatTopBar("", null, {})
            ChatTopBar("The contract", "Jordi, my landlord, formal", {})
            ChatTopBar("My kid's teacher, about the school trip in May", "My kid's teacher, about the school trip in May and what to bring", {})
            NoKeyStrip {}
            BackToDraft({})
        }
    }

    // The composer.

    @Composable
    private fun Draft(text: String, language: String?) {
        var draft by remember { mutableStateOf(TextFieldValue(text)) }
        Composer(draft, { draft = it }, language, draft.text.isNotBlank(), {})
    }

    @Test fun composers() = ScreenShots.draw("chat-composer", height = 1000) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (language in listOf(null, "ca", "es", "ja", "ar")) Draft("", language)
            Draft("Em sembla bé", "ca")
            Draft("Primera línia\nsegona línia\ntercera línia", "ca")
            Draft((1..14).joinToString("\n") { "Línia $it" }, "ca")
            Draft("مرحبا، كيف حالك؟", "ar")
        }
    }

    @Test fun composerTyped() = ScreenShots.draw("chat-composer-typed", after = { it.focus(); it.type("Em sembla bé") }) { Draft("", "ca") }
}
