package com.evanaronson.linguize.design

import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.evanaronson.linguize.App
import com.evanaronson.linguize.FakeClient
import com.evanaronson.linguize.FakePreferences
import com.evanaronson.linguize.QUESTION
import com.evanaronson.linguize.QUESTION_JSON
import com.evanaronson.linguize.QUESTION_VERDICT
import com.evanaronson.linguize.data.write.WriteDraft
import com.evanaronson.linguize.data.write.WriteDraftStore
import com.evanaronson.linguize.design.ScreenShots.PHONE
import com.evanaronson.linguize.design.ShotTools.PerTheme
import com.evanaronson.linguize.design.ShotTools.press
import com.evanaronson.linguize.design.ShotTools.until
import com.evanaronson.linguize.fakeChecker
import com.evanaronson.linguize.history.CheckHistory
import com.evanaronson.linguize.history.HistoryEnvironment
import com.evanaronson.linguize.history.Origin
import com.evanaronson.linguize.history.SqliteHistoryStore
import com.evanaronson.linguize.llm.CheckFailure
import com.evanaronson.linguize.llm.ModelAnswer
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.card.CardState
import com.evanaronson.linguize.ui.card.CheckViewModel
import com.evanaronson.linguize.ui.home.NotePage
import com.evanaronson.linguize.ui.home.NotesScreen
import com.evanaronson.linguize.ui.notes.NotesStorageFailure
import com.evanaronson.linguize.ui.notes.NotesViewModel
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The Notes tab and a note's page, in their states. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = App::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NotesShotsTest {
    @get:Rule val folder = TemporaryFolder()

    private val app = RuntimeEnvironment.getApplication() as App
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val owners = mutableListOf<Owner>()

    /** Holds the notes where the screens look for them. */
    private class Owner : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }

    /** Notes in a file of their own, and the check a note's page runs. */
    private inner class Notes(drafts: List<WriteDraft>, answer: suspend () -> ModelAnswer) {
        private val file = File(folder.newFolder(), "notes.json")
        val owner = Owner().also(owners::add)
        val write: NotesViewModel
        val check: CheckViewModel

        init {
            val store = WriteDraftStore(file)
            drafts.forEach(store::saveCurrent)
            write = ViewModelProvider(owner, viewModelFactory {
                initializer { NotesViewModel(store, { SAMPLE }, clock = { MARCH_3 }, io = Dispatchers.Unconfined, newId = { "new" }) }
            })[NotesViewModel::class.java]
            val history = CheckHistory(SqliteHistoryStore(app, "unused"), object : HistoryEnvironment {
                override val enabled = false
                override val deviceId = "device"
                override val appVersion = "1"
            }, scope)
            check = ViewModelProvider(owner, viewModelFactory {
                initializer { CheckViewModel({ fakeChecker(FakePreferences(), FakeClient { answer() }) }, history) }
            })[CheckViewModel::class.java]
        }

        /** From now on nothing can be written: the file's temporary copy is in the way. */
        fun blockWrites() {
            val blocked = File(file.parentFile, "${file.name}.tmp")
            check(blocked.mkdir() && File(blocked, "keep").createNewFile())
        }

        fun failed(failure: NotesStorageFailure) = until("$failure to fail") { write.storageFailure == failure }
    }

    @After fun close() {
        owners.forEach { it.viewModelStore.clear() }
        scope.cancel()
    }

    // The list.

    private val drafts = listOf(
        WriteDraft("1", "Bon dia! Com estàs amb la pluja?", "ca", updatedAt = MARCH_3),
        WriteDraft("2", "Benvolguda senyora Puig,\n\nLi escric per la reunió.", "ca", title = "To the school", updatedAt = MARCH_3 - DAY),
        WriteDraft("3", "Could you look at this before the meeting tomorrow? It should not take more than ten minutes.", updatedAt = MARCH_3 - 9 * DAY),
        WriteDraft("4", "\n\nHola\nQue tal?", "es", updatedAt = MARCH_3 - 40 * DAY),
    )

    private fun list(name: String, drafts: List<WriteDraft> = this.drafts, prepare: Notes.() -> Unit = {}) {
        val shown = PerTheme { Notes(drafts) { ModelAnswer(QUESTION_VERDICT, QUESTION_JSON) }.apply(prepare) }
        ScreenShots.draw(name) {
            CompositionLocalProvider(LocalViewModelStoreOwner provides shown.take().owner) { NotesScreen {} }
        }
    }

    @Test fun empty() = list("notes-empty", emptyList())

    @Test fun notes() = list("notes-list")

    @Test fun deleted() = list("notes-deleted") {
        write.delete("2")
        until("the deletion") { write.deleted != null }
    }

    @Test fun lastDeleted() = list("notes-deleted-last", drafts.take(1)) {
        write.delete("1")
        until("the deletion") { write.deleted != null }
    }

    @Test fun deleteFailed() = list("notes-delete-failed") {
        blockWrites()
        write.delete("2")
        failed(NotesStorageFailure.Delete)
    }

    @Test fun restoreFailed() = list("notes-restore-failed") {
        write.delete("2")
        until("the deletion") { write.deleted != null }
        blockWrites()
        write.undoDelete()
        failed(NotesStorageFailure.Restore)
    }

    @Test fun readFailed() {
        // A folder where the notes' file should be.
        val unreadable = PerTheme {
            Owner().also(owners::add).also {
                val write = ViewModelProvider(it, viewModelFactory {
                    initializer { NotesViewModel(WriteDraftStore(folder.newFolder()), { SAMPLE }, io = Dispatchers.Unconfined) }
                })[NotesViewModel::class.java]
                until("the read to fail") { write.storageFailure == NotesStorageFailure.Read }
            }
        }
        ScreenShots.draw("notes-read-failed") {
            CompositionLocalProvider(LocalViewModelStoreOwner provides unreadable.take()) { NotesScreen {} }
        }
    }

    // A note's page.

    private fun note(
        name: String,
        id: String? = "1",
        drafts: List<WriteDraft> = this.drafts,
        needsKey: Boolean = false,
        height: Int = PHONE,
        answer: suspend () -> ModelAnswer = { ModelAnswer(QUESTION_VERDICT, QUESTION_JSON) },
        prepare: Notes.() -> Unit = {},
        after: OwnComposition.(Notes) -> Unit = {},
    ) {
        val shown = PerTheme { Notes(drafts, answer).apply(prepare) }
        ScreenShots.draw(name, height, after = { it.after(shown.now) }) {
            val notes = shown.take()
            CompositionLocalProvider(LocalViewModelStoreOwner provides notes.owner) {
                NotePage(id, notes.check, needsKey, onOpenSettings = {}, onResolved = {})
            }
        }
    }

    @Test fun newNote() = note("note-new", id = "new")

    @Test fun savedNote() = note("note-saved")

    @Test fun longNote() = note("note-long", id = "long",
        height = 900,
        drafts = listOf(WriteDraft("long", "Una frase llarga que ocupa més d'una línia a la pantalla.\n".repeat(12).trim(), "ca", updatedAt = MARCH_3)))

    @Test fun sample() = note("note-sample", id = null, drafts = emptyList())

    @Test fun nothingToCheck() = note("note-nothing-to-check", id = "new") { press("Check") }

    @Test fun needsAKey() = note("note-needs-key", needsKey = true)

    @Test fun openFailed() = note("note-open-failed", prepare = { blockWrites() }) { it.failed(NotesStorageFailure.Open) }

    @Test fun saveFailed() = note("note-save-failed", id = "4", prepare = {
        write.open("4")
        until("the note") { !write.loading }
        blockWrites()
        write.edit("Hola, què tal?")
        write.flush()
        failed(NotesStorageFailure.Save)
    })

    /** Opens the note before its page does, which would close the card, and checks it. */
    private fun Notes.checkFirst() {
        write.open("1")
        until("the note") { !write.loading }
        check.check(QUESTION, null, Origin.Tester)
    }

    @Test fun checking() = note("note-checking", answer = { awaitCancellation() }, prepare = { checkFirst() })

    @Test fun checked() = note("note-checked", height = 1100, prepare = {
        checkFirst()
        until("the check") { check.state is CardState.Done }
    })

    @Test fun checkFailed() = note("note-check-failed", answer = { throw CheckFailure(CheckFailure.Reason.Offline) }, prepare = {
        checkFirst()
        until("the check to fail") { check.state is CardState.Failed }
    })

    private companion object {
        /** March 3, 2024: another year than today's, so a date is always written the same. */
        const val MARCH_3 = 1_709_467_200_000L
        const val DAY = 86_400_000L
        const val SAMPLE = "Bon dia! Com estas amb la pluja?"
    }
}
