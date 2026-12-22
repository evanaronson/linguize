package com.evanaronson.linguize.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.evanaronson.linguize.App
import com.evanaronson.linguize.core.chat.ReplyRead
import com.evanaronson.linguize.core.corpus.Utterance
import com.evanaronson.linguize.core.time.TimeRecord
import com.evanaronson.linguize.data.phrasebook.PhraseDraft
import com.evanaronson.linguize.data.phrasebook.PhrasebookStore
import com.evanaronson.linguize.history.SessionDetail
import com.evanaronson.linguize.history.SessionText
import com.evanaronson.linguize.history.patterns.FakePatternHistory
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.ChartLegend
import com.evanaronson.linguize.ui.components.EmptyCard
import com.evanaronson.linguize.ui.components.PageLoading
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.StatRow
import com.evanaronson.linguize.ui.components.StatTile
import com.evanaronson.linguize.ui.conjugations.ConjugationsViewModel
import com.evanaronson.linguize.ui.language.LanguageOption
import com.evanaronson.linguize.ui.progress.HowItsCounted
import com.evanaronson.linguize.ui.progress.ProgressScreen
import com.evanaronson.linguize.ui.progress.ScopeHeader
import com.evanaronson.linguize.ui.theme.Linguize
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
        checks: List<SessionDetail> = emptyList(),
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
            val patterns = remember { models.patterns(FakePatternHistory(checks)) }
            CompositionLocalProvider(LocalViewModelStoreOwner provides remember { time.owner(records, history, reads) }) {
                ProgressScreen(patterns, words, conjugations, language, remember { MutableStateFlow(options) }) { _, _ -> }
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
        draw("progress-spanish", "es", source = { { all } }, checks = Writing.checks(), records = TimeModels.records,
            history = { TimeModels.older }, reads = { TimeModels.replies(1, 2, 2, 3, 5, 6, 6, 7) })
    }

    @Test fun everyLanguage() {
        phrasebook(*phrases)
        draw("progress-all-languages", null, 1300, source = { { all } }, checks = Writing.checks(), records = TimeModels.records,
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
            ScopeHeader("es")
            SectionCard(contentPadding = CardTextPadding) {
                StatRow("312" to "words", "1,204" to "dictionary words", "18" to "a label long enough to wrap")
                StatTile("7", "days", Modifier)
                ChartLegend(Linguize.colors.proof, "All your words: 312")
                ChartLegend(MaterialTheme.colorScheme.onSurface, "Of the top 1,000: 118")
            }
            ScopeHeader(null)
            EmptyCard("Nothing yet", "How it fills.")
            EmptyCard("Not for this language", null)
            PageLoading("Reading your writing…")
            HowItsCounted(listOf("One short paragraph.", "And another, long enough that it takes up more than one line of the card."))
        }
    }
}
