package com.evanaronson.linguize.design

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.evanaronson.linguize.App
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.chat.ReplyRead
import com.evanaronson.linguize.core.corpus.Utterance
import com.evanaronson.linguize.core.time.TimeRecord
import com.evanaronson.linguize.data.phrasebook.PhraseDraft
import com.evanaronson.linguize.data.phrasebook.PhrasebookStore
import com.evanaronson.linguize.history.SessionText
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.components.EmptyCard
import com.evanaronson.linguize.ui.components.PageLoading
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.conjugations.ConjugationsViewModel
import com.evanaronson.linguize.ui.language.LanguageOption
import com.evanaronson.linguize.ui.progress.Place
import com.evanaronson.linguize.ui.progress.Places
import com.evanaronson.linguize.ui.progress.ProgressScreen
import com.evanaronson.linguize.ui.progress.ProvideLanguageOrder
import com.evanaronson.linguize.ui.progress.ScopeHeading
import com.evanaronson.linguize.ui.words.WordsViewModel
import java.io.File
import java.io.IOException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Progress, and the pieces its pages are built from, in their states. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = App::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ProgressShotsTest {
    @get:Rule internal val names = CatalogNames()
    @get:Rule internal val models = ProgressModels()
    @get:Rule internal val time = TimeModels()

    /** The one Phrasebook the process shares; the page has no other way to be given one. */
    private val shared = PhrasebookStore::class.java.getDeclaredField("shared").apply { isAccessible = true }
    private var before: Any? = null

    @Before fun ownPhrasebook() {
        before = shared.get(null)
        phrasebook()
    }

    @After fun restorePhrasebook() = shared.set(null, before)

    private fun phrasebook(vararg phrases: PhraseDraft) {
        val store = PhrasebookStore(File(models.folder(), "phrases.json"), clock = { Writing.START })
        store.load()
        phrases.forEach(store::save)
        shared.set(null, store)
    }

    private val phrases = arrayOf(
        PhraseDraft("está cansado", "es cansado", "How someone feels now", "es"),
        PhraseDraft("para ti", "por ti", null, "es"),
        PhraseDraft("he de marxar", "tinc que marxar", null, "ca"),
    )

    private class Shown(val words: WordsViewModel, val conjugations: ConjugationsViewModel)

    private fun draw(
        name: String,
        language: String?,
        height: Int = ScreenShots.PHONE,
        source: () -> (suspend () -> List<Utterance>) = { { emptyList() } },
        inside: Boolean = false,
        records: List<TimeRecord> = emptyList(),
        history: suspend () -> List<SessionText>? = { null },
        reads: suspend () -> List<ReplyRead> = { emptyList() },
        options: List<LanguageOption> = listOf(LanguageOption("es", "es-ES"), LanguageOption("ca"), LanguageOption("fr")),
        after: (OwnComposition, Shown) -> Unit = { _, _ -> },
    ) {
        lateinit var shown: Shown
        ScreenShots.draw(name, height, after = { after(it, shown) }) {
            val read = remember { source() }
            val words = remember { models.words(source = read) }
            val conjugations = remember { models.conjugations(read).also { shown = Shown(words, it) } }
            CompositionLocalProvider(LocalViewModelStoreOwner provides remember { time.owner(records, history, reads) }) {
                val choices = remember { MutableStateFlow(options) }
                ProvideLanguageOrder(words, choices) { ProgressScreen(words, conjugations, language, choices, inside) { _, _ -> } }
            }
        }
    }

    private val all = Writing.spanish() + Writing.catalan() + Writing.french()

    @Test fun empty() = draw("progress-empty", "es")

    @Test fun emptyWithoutConjugations() = draw("progress-empty-french", "fr")

    @Test fun emptyEveryLanguage() = draw("progress-empty-all-languages", null, 1300)

    @Test fun loading() = draw("progress-loading", "es", source = { { awaitCancellation() } },
        history = { awaitCancellation() }, reads = { awaitCancellation() })

    @Test fun oneLanguage() {
        phrasebook(*phrases)
        draw("progress-spanish", "es", 1200, source = { { all } }, records = TimeModels.records,
            history = { TimeModels.older }, reads = { TimeModels.replies(1, 2, 2, 3, 5, 6, 6, 7) })
    }

    /** The page a language's card opens: the top bar names it. */
    @Test fun aLanguagesPage() = draw("progress-catalan-page", "ca", 1200, source = { { all } }, records = TimeModels.records,
        history = { TimeModels.older }, inside = true)

    /** Phrases but no writing: a page all the same, or its Phrasebook couldn't be reached. */
    @Test fun onlyPhrases() {
        phrasebook(PhraseDraft("ça va", "ça marche", null, "fr"))
        draw("progress-only-phrases", null)
    }

    @Test fun everyLanguage() {
        phrasebook(*phrases)
        draw("progress-all-languages", null, 1500, source = { { all } }, records = TimeModels.records,
            history = { TimeModels.older },
            reads = { TimeModels.replies(1, 2, 2, 3, 5, 6, 6, 7) + TimeModels.replies(2, each = 4, language = "ca") })
    }

    /** Writing from the last minutes: words are new this month. No date is drawn. */
    @Test fun newWords() = draw("progress-new-words", "es",
        source = { { Writing.spanish(System.currentTimeMillis(), step = 0) } })

    @Test fun failed() = draw("progress-failed", "es", source = { { throw IOException("Unreadable") } })

    @Test fun failedAfterALoad() = draw("progress-failed-kept", "es", 900, source = {
        var broken = false
        val reads = intArrayOf(0)
        val read: suspend () -> List<Utterance> = {
            // Words and conjugations each read once; what they read again is unreadable.
            broken = broken || reads[0]++ >= 2
            if (broken) throw IOException("Unreadable") else all
        }
        read
    }, after = { compose, shown ->
        compose.settle()
        shown.words.refresh()
        shown.conjugations.refresh()
    })

    /** A folder where the file should be: the row can't say how many phrases there are. */
    @Test fun unreadablePhrasebook() {
        shared.set(null, PhrasebookStore(models.folder()))
        draw("progress-phrasebook-unread", "es")
    }

    @Test fun pieces() = ScreenShots.draw("progress-pieces", 1000) {
        ScreenColumn {
            ScopeHeading("Progress of every language", first = true)
            EmptyCard("Nothing yet", "How it fills.")
            EmptyCard("Not for this language", null)
            ScopeHeading("French", LanguageOption("fr"))
            Places(listOf(Place(R.drawable.ic_progress_words, "One place", "A line about it that takes up more than the width it has") {}))
            PageLoading("Reading your writing…")
        }
    }
}
