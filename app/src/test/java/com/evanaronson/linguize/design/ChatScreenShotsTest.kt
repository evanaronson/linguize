package com.evanaronson.linguize.design

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.test.core.app.ApplicationProvider
import com.evanaronson.linguize.App
import com.evanaronson.linguize.ChatPartner
import com.evanaronson.linguize.Checker
import com.evanaronson.linguize.FakeClient
import com.evanaronson.linguize.FakePreferences
import com.evanaronson.linguize.QUESTION
import com.evanaronson.linguize.QUESTION_JSON
import com.evanaronson.linguize.QUESTION_VERDICT
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.Understood
import com.evanaronson.linguize.core.Verdict
import com.evanaronson.linguize.core.chat.ChatMessage
import com.evanaronson.linguize.core.chat.Conversation
import com.evanaronson.linguize.core.chat.SendState
import com.evanaronson.linguize.core.memory.MemoryMessage
import com.evanaronson.linguize.core.memory.UserMemory
import com.evanaronson.linguize.core.time.MessageTime
import com.evanaronson.linguize.data.ProviderKeys
import com.evanaronson.linguize.data.chat.ChatPreferences
import com.evanaronson.linguize.data.chat.ChatStore
import com.evanaronson.linguize.data.lab.TypeToAcceptPreferences
import com.evanaronson.linguize.history.CheckHistory
import com.evanaronson.linguize.history.HistoryEnvironment
import com.evanaronson.linguize.history.SqliteHistoryStore
import com.evanaronson.linguize.llm.CheckFailure
import com.evanaronson.linguize.llm.GenerationRequest
import com.evanaronson.linguize.llm.ModelAnswer
import com.evanaronson.linguize.llm.Prompt
import com.evanaronson.linguize.llm.Provider
import com.evanaronson.linguize.llm.ProviderClient
import com.evanaronson.linguize.llm.chat.ChatPrompt
import com.evanaronson.linguize.llm.lab.ReplyPrompt
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.testing.finishFrames
import com.evanaronson.linguize.ui.card.CardState
import com.evanaronson.linguize.ui.card.CheckViewModel
import com.evanaronson.linguize.ui.card.LocalFeedbackOutput
import com.evanaronson.linguize.ui.chat.ChatListScreen
import com.evanaronson.linguize.ui.chat.ChatThreadScreen
import com.evanaronson.linguize.ui.chat.ChatViewModel
import com.evanaronson.linguize.ui.time.LocalMessageTimes
import com.evanaronson.linguize.ui.time.MessageTimes
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Whole chat screens on the real view models and database, with a fake provider and a fixed clock. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = App::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChatScreenShotsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val chats = mutableListOf<Chat>()
    private val typeToAccept = TypeToAcceptPreferences(context)
    private val times = MessageTimes { MessageTime(80_000, writingEstimated = false, reviewMs = 35_000) }

    @After fun tearDown() {
        chats.forEach(Chat::close)
        typeToAccept.enabled = false
        ChatPreferences(context).translateHintSeen = false
        finishFrames()
    }

    /** Storage that answers at once, or not at all while it is [held]. */
    private class Storage : CoroutineDispatcher() {
        var held = false
        override fun dispatch(context: CoroutineContext, block: Runnable) { if (!held) block.run() }
    }

    /** What the partner answers. */
    private val answered: suspend () -> String = { """{"reply":"Genial, quedem a les cinc.","title":"Plans","translation":"Great, let's meet at five."}""" }

    /** The chat's two view models, as its screens find them, on a database of their own. */
    private inner class Chat(
        messages: List<ChatMessage>?,
        conversation: Conversation = ChatSamples.conversation,
        key: String? = "key",
        answer: suspend () -> String = answered,
        check: suspend () -> ModelAnswer = { ModelAnswer(QUESTION_VERDICT, QUESTION_JSON) },
    ) : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
        private val name = "chat-shots-${chats.size}"
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val storage = Storage()
        private val store = run { context.deleteDatabase(name); ChatStore(context, name, storage) }
        private val nothingRemembered = object : UserMemory {
            override suspend fun forPrompt() = ""
            override suspend fun learnFrom(source: String, messages: List<MemoryMessage>) = true
            override suspend fun forget(source: String) = Unit
        }
        private val client = object : ProviderClient {
            override suspend fun generate(key: String, model: String, request: GenerationRequest) = answer()
            override suspend fun models(key: String): List<String> = emptyList()
        }
        private val checking = FakeClient { check() }
        // The chat sends the partner's last message with each check, so its checker has the reply prompt too.
        private val checker = Checker(FakePreferences(), { "key" }, Prompt("instructions", "{}"), mapOf(Provider.Gemini to checking),
            replyPrompt = { ReplyPrompt("reply rules") })

        init {
            chats += this
            runBlocking {
                // Makes the database, for [sql] to find, even with nothing in it.
                store.readConversations()
                if (messages != null) check(store.create(conversation))
                messages?.forEach { check(store.add(it)) }
            }
        }

        private val models = ViewModelProvider(this, viewModelFactory {
            initializer {
                ChatViewModel(store, ChatPartner(FakePreferences(), ProviderKeys { key }, mapOf(Provider.Gemini to client), { nothingRemembered },
                    dispatcher = Dispatchers.Unconfined) { ChatPrompt("chat", "{}") }, ChatPreferences(context), { nothingRemembered },
                    startLanguage = { "ca" }, drainDeletions = {}, people = { emptyList() },
                    translate = { Understood("What shall we do?", emptyList()) }, warmTargets = {}, appScope = scope,
                    clock = { ChatSamples.AT + 60_000 }, monotonic = { 0 })
            }
            initializer {
                CheckViewModel({ checker }, CheckHistory(SqliteHistoryStore(context), object : HistoryEnvironment {
                    override val enabled = false
                    override val deviceId = "device"
                    override val appVersion = "1"
                }, scope))
            }
        })
        val chat = models[ChatViewModel::class.java]
        // The key ChatThreadScreen looks it up by.
        val check = models["lab_chat_check", CheckViewModel::class.java]

        /** Makes writing to a table fail, as ChatBehaviorContractTest does. */
        fun fail(table: String) = sql("CREATE TRIGGER fail_$table BEFORE INSERT ON $table BEGIN SELECT RAISE(ABORT, 'forced write failure'); END")

        fun sql(command: String) =
            SQLiteDatabase.openDatabase(context.getDatabasePath(name).path, null, SQLiteDatabase.OPEN_READWRITE).use { it.execSQL(command) }

        fun close() {
            viewModelStore.clear()
            scope.cancel()
            store.close()
            context.deleteDatabase(name)
        }
    }

    /** The chat drawn now: `after` acts on it. */
    private val now get() = chats.last()

    @Composable
    private fun Screen(create: () -> Chat, content: @Composable () -> Unit) {
        val owner = remember { create() }
        CompositionLocalProvider(LocalViewModelStoreOwner provides owner, LocalMessageTimes provides times,
            LocalFeedbackOutput provides SilentFeedback, content = content)
    }

    private fun thread(name: String, windows: Int = 0, hint: Boolean = false, frames: Int = 40, id: () -> String = { ChatSamples.ID },
        after: (OwnComposition) -> Unit = {}, create: () -> Chat = { Chat(ChatSamples.messages) }) {
        ChatPreferences(context).translateHintSeen = !hint
        ScreenShots.draw(name, windows = windows, frames = frames, after = after) { Screen(create) { ChatThreadScreen(id(), null, {}, {}, {}) } }
    }

    private fun OwnComposition.write(text: String = QUESTION) {
        now.chat.onDraftChange(TextFieldValue(text))
        play()
    }

    /** Sends [QUESTION] and waits for its check. */
    private fun OwnComposition.review() {
        write()
        press(R.string.lab_chat_send_checked)
        await("the check") { now.check.state.let { it is CardState.Done || it is CardState.Failed } }
        play()
    }

    // Conversations.

    @Test fun conversation() = thread("chat-thread") { Chat(ChatSamples.messages + ChatSamples.lastReply) }

    @Test fun noReplyYet() = thread("chat-thread-no-reply")

    @Test fun longConversation() = thread("chat-thread-long") {
        Chat((0..5).flatMap { turn -> ChatSamples.messages.map { it.copy(id = it.id + turn, at = it.at + turn * 10) } },
            ChatSamples.conversation.copy(title = "The contract", persona = "Jordi, my landlord, formal"))
    }

    @Test fun translateHint() = thread("chat-thread-hint", hint = true, after = { it.await("the hint") { now.chat.translateHint } }) {
        Chat(ChatSamples.messages.take(1))
    }

    @Test fun startingConversation() = thread("chat-thread-starting") { Chat(emptyList(), answer = { awaitCancellation() }) }

    @Test fun startedConversation() = thread("chat-thread-started") { Chat(emptyList()) }

    @Test fun flipped() = thread("chat-thread-flipped", after = { it.pressLabelled(it.string(R.string.lab_chat_show_translation), index = 1) })

    @Test fun correctionsOpen() = thread("chat-thread-corrections", after = {
        it.pressLabelled(it.string(R.string.lab_chat_corrections_show))
        it.act(it.string(R.string.change_why_replace, "estas", "estàs"))
    })

    @Test fun withoutAKey() = thread("chat-thread-no-key", after = { it.await("the key") { now.chat.needsKey } }) { Chat(ChatSamples.messages.take(3), key = null) }

    @Test fun waitingForAReply() = thread("chat-thread-waiting", after = { now.chat.retryReply(); it.play() }) { Chat(ChatSamples.messages, answer = { awaitCancellation() }) }

    @Test fun replyFailed() = thread("chat-thread-reply-failed", after = { now.chat.retryReply(); it.play() }) {
        Chat(ChatSamples.messages, answer = { throw CheckFailure(CheckFailure.Reason.Timeout) })
    }

    @Test fun replyNotSaved() = thread("chat-thread-reply-not-saved", after = { now.fail("messages"); now.chat.retryReply(); it.play() })

    // Editing a sent message.

    @Test fun editing() = thread("chat-thread-editing", after = { now.chat.edit("w2"); it.play() })

    /** Something was typed, and not sent, before the message was edited. */
    private fun OwnComposition.editOverADraft() {
        write("Em sembla molt bé, quedem a les cinc")
        now.chat.edit("w2")
        play()
    }

    @Test fun editingOverADraft() = thread("chat-thread-editing-kept", after = { it.editOverADraft() })

    @Test fun editingOverADraftCleared() = thread("chat-thread-editing-cleared", after = { it.editOverADraft(); it.write("") })

    @Test fun editingAnEarlierOne() = thread("chat-thread-edit-confirm", windows = 1, after = { now.chat.edit("w1"); it.play() })

    @Test fun editNotSaved() = thread("chat-thread-edit-failed", after = {
        now.sql("CREATE TRIGGER fail_delete BEFORE DELETE ON messages BEGIN SELECT RAISE(ABORT, 'forced write failure'); END")
        now.chat.edit("w2")
        it.play()
    })

    // Writing, checking and sending.

    @Test fun draft() = thread("chat-thread-draft", after = { it.write("Em sembla molt bé, quedem a les cinc") })

    @Test fun checking() = thread("chat-thread-checking", frames = 80, after = { it.write(); it.press(R.string.lab_chat_send_checked) }) {
        Chat(ChatSamples.messages.take(3), check = { awaitCancellation() })
    }

    @Test fun reviewing() = thread("chat-thread-review", after = { it.review() }) { Chat(ChatSamples.messages.take(3)) }

    @Test fun reviewAccepted() = thread("chat-thread-review-accepted", after = { it.review(); it.press(R.string.accept) }) { Chat(ChatSamples.messages.take(3)) }

    @Test fun reviewFailed() = thread("chat-thread-review-failed", after = { it.review() }) {
        Chat(ChatSamples.messages.take(3), check = { throw CheckFailure(CheckFailure.Reason.Offline) })
    }

    @Test fun reviewUnclear() = thread("chat-thread-review-unclear", after = { it.review() }) {
        Chat(ChatSamples.messages.take(3), check = { ModelAnswer(Verdict(Verdict.Status.Unclear), """{"status":"unclear"}""") })
    }

    @Test fun reviewTyping() {
        typeToAccept.enabled = true
        thread("chat-thread-review-typing", after = { it.review(); it.focus(); it.keyboard(); it.type("est") }) { Chat(ChatSamples.messages.take(3)) }
    }

    @Test fun sent() = thread("chat-thread-sent", after = {
        it.review()
        it.press(R.string.accept)
        it.press(R.string.lab_chat_send)
        it.await("the reply") { now.chat.send == SendState.Composing && !now.chat.replying }
    }) { Chat(ChatSamples.messages.take(3)) }

    @Test fun savingAMessage() = thread("chat-thread-saving", frames = 80, after = { it.review(); now.storage.held = true; it.press(R.string.lab_chat_send_as_written) }) {
        Chat(ChatSamples.messages.take(3))
    }

    @Test fun messageNotSaved() = thread("chat-thread-not-saved", after = { it.review(); now.fail("messages"); it.press(R.string.lab_chat_send_as_written) }) {
        Chat(ChatSamples.messages.take(3))
    }

    // Making a conversation, and storage that fails.

    /** A new conversation as the list starts one: made first, then opened. */
    private fun starting(name: String, frames: Int = 40, prepare: (Chat) -> Unit) {
        var id = ""
        thread(name, frames = frames, id = { id }) { Chat(null).also { prepare(it); id = it.chat.newConversation("My kid's teacher", "ca") } }
    }

    @Test fun making() = starting("chat-thread-making", frames = 80) { it.storage.held = true }

    @Test fun notMade() = starting("chat-thread-not-made") { it.fail("conversations") }

    @Test fun notLoaded() = thread("chat-thread-not-loaded") {
        Chat(ChatSamples.messages).also { it.sql("ALTER TABLE conversations RENAME TO unavailable_conversations") }
    }

    // The list on its view model.

    private fun list(name: String, after: (OwnComposition) -> Unit = {}, create: () -> Chat = { Chat(ChatSamples.messages) }) {
        ChatPreferences(context).translateHintSeen = true
        ScreenShots.draw(name, after = after) { Screen(create) { ChatListScreen(null, {}, {}) } }
    }

    @Test fun conversations() = list("chat-tab")

    @Test fun conversationsNotLoaded() = list("chat-tab-not-loaded") {
        Chat(ChatSamples.messages).also { it.sql("ALTER TABLE conversations RENAME TO unavailable_conversations") }
    }

    @Test fun conversationNotDeleted() = list("chat-tab-not-deleted", after = {
        now.sql("CREATE TRIGGER fail_delete BEFORE DELETE ON conversations BEGIN SELECT RAISE(ABORT, 'forced write failure'); END")
        now.chat.delete(ChatSamples.ID)
        it.play()
    })
}
