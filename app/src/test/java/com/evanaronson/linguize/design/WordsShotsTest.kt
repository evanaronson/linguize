package com.evanaronson.linguize.design

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.evanaronson.linguize.core.corpus.Lemmatizer
import com.evanaronson.linguize.core.corpus.Utterance
import com.evanaronson.linguize.core.vocab.DeckEntry
import com.evanaronson.linguize.core.vocab.DeckParse
import com.evanaronson.linguize.core.vocab.Milestone
import com.evanaronson.linguize.core.words.WordFilter
import com.evanaronson.linguize.core.words.WordLevel
import com.evanaronson.linguize.core.words.WordSort
import com.evanaronson.linguize.data.vocabgaps.VocabGapsStore
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.words.DeleteDeckDialog
import com.evanaronson.linguize.ui.words.ImportDialog
import com.evanaronson.linguize.ui.words.ImportMessage
import com.evanaronson.linguize.ui.words.MilestoneBar
import com.evanaronson.linguize.ui.words.PendingImport
import com.evanaronson.linguize.ui.words.StorageFailureNotice
import com.evanaronson.linguize.ui.words.WordDetailScreen
import com.evanaronson.linguize.ui.words.WordsScreen
import com.evanaronson.linguize.ui.words.WordsState
import com.evanaronson.linguize.ui.words.WordsStorageFailure
import com.evanaronson.linguize.ui.words.WordsViewModel
import com.evanaronson.linguize.ui.words.YourDecks
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.awaitCancellation
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Words, a word's page, and the deck dialogs, in their states. See [ScreenShots].
 *
 * The chart of words over time runs to today, which nothing can set. So the sample writing is
 * dated after today: on one day, which draws no chart, or over several for the pictures of the
 * chart, where the only thing left that changes, today's date under it, is covered.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WordsShotsTest {
    @get:Rule internal val names = CatalogNames()
    @get:Rule internal val models = ProgressModels()

    private val context get() = ApplicationProvider.getApplicationContext<Context>()
    private val spanish = Writing.spanish(Writing.LATER, Writing.MINUTE)

    /** Draws [WordsScreen] over a new model from [words], for each theme. */
    private fun page(
        name: String,
        height: Int = 1500,
        language: String? = "es",
        historyOn: Boolean = true,
        windows: Int = 0,
        after: (OwnComposition, WordsViewModel) -> Unit = { _, _ -> },
        words: () -> WordsViewModel = { models.words { spanish } },
    ) {
        lateinit var model: WordsViewModel
        ScreenShots.draw(name, height, windows = windows, after = { after(it, model) }) {
            WordsScreen(remember { words().also { model = it } }, historyOn, language) { _, _, _ -> }
        }
    }

    /** A page over the short [DECK], so its end is in the picture. */
    private fun shortPage(name: String, height: Int = 2600, after: (OwnComposition, WordsViewModel) -> Unit) =
        page(name, height, after = after) { models.words(deck = { DECK }) { spanish.take(4) } }

    // Nothing to list.

    @Test fun loading() = page("words-loading", ScreenShots.PHONE) { models.words { awaitCancellation() } }

    @Test fun failed() = page("words-failed", ScreenShots.PHONE, historyOn = false) { models.words { throw IOException("Unreadable") } }

    @Test fun nothingAtAll() = page("words-empty", ScreenShots.PHONE, language = null) { models.words(decks = false) { emptyList() } }

    @Test fun nothingWritten() = page("words-empty-deck") { models.words { emptyList() } }

    @Test fun nothingWrittenWithoutADeck() = page("words-empty-french", 1700, "fr", historyOn = false) { models.words { emptyList() } }

    // The list.

    @Test fun lexemes() = page("words-lexemes", 2400)

    @Test fun forms() = page("words-forms", 2400, after = { _, words -> words.countBy(WordLevel.Forms) })

    @Test fun lemmas() = page("words-lemmas", 2400, after = { _, words -> words.countBy(WordLevel.Lemmas) })

    @Test fun catalan() = page("words-catalan", 2000, "ca") { models.words { Writing.catalan(Writing.LATER, Writing.MINUTE) } }

    /** Nothing groups Catalan's written forms without a morphology. */
    @Test fun formsOnlyDeck() = page("words-forms-only", 2000, "ca") {
        models.words(Lemmatizer.Identity) { Writing.catalan(Writing.LATER, Writing.MINUTE) }
    }

    @Test fun languageWithoutADeck() = page("words-french", 2600, "fr") { models.words { Writing.french(Writing.LATER, Writing.MINUTE) } }

    @Test fun languageUnknown() = page("words-language-unknown", 2000, null) {
        models.words(decks = false) { listOf(Writing.said("a", null, "Bon dia, how are you?", Writing.LATER)) }
    }

    @Test fun historyOff() = page("words-history-off", 2600, "fr", historyOn = false) { models.words { Writing.french(Writing.LATER, Writing.MINUTE) } }

    @Test fun failedAfterALoad() {
        var broken = false
        page("words-failed-kept", after = { compose, words ->
            broken = true
            words.refresh()
            compose.play()
            broken = false
            // The notice goes in above what's in view.
            checkNotNull(compose.allNodes().firstNotNullOf { it.config.getOrNull(SemanticsActions.ScrollToIndex) }.action).invoke(0)
        }) { models.words { if (broken) throw IOException("Unreadable") else spanish } }
    }

    /** Written minutes ago, so new this month; the search leaves out the rows, which would say today's date. */
    @Test fun newThisMonth() = page("words-new-this-month", after = { _, words -> words.search("xyz") }) {
        models.words { Writing.spanish(System.currentTimeMillis(), step = 0) }
    }

    @Test fun shortDeck() = shortPage("words-short-deck", 4200) { _, _ -> }

    @Test fun used() = page("words-used", 2400, after = { _, words -> words.filter(WordFilter.Used) })

    @Test fun notYet() = page("words-not-yet", 2000, after = { _, words -> words.filter(WordFilter.NotYet) })

    @Test fun notYetInAShortDeck() = shortPage("words-not-yet-short") { _, words -> words.filter(WordFilter.NotYet) }

    @Test fun allUsed() = page("words-all-used", 2600, after = { _, words -> words.filter(WordFilter.NotYet) }) {
        models.words(deck = { "word,pos\ncasa,n\nhermana,n\nser,v\n" }) { spanish }
    }

    @Test fun usedWrong() = page("words-used-wrong", 2600, after = { _, words -> words.filter(WordFilter.Tried) })

    @Test fun search() = page("words-search", 2600, after = { _, words -> words.search("herman") })

    @Test fun mostUsed() = page("words-sort-most-used", 1700, after = { _, words -> words.sortBy(WordSort.MostUsed) })

    @Test fun mostMisused() = page("words-sort-most-misused", 1700, after = { _, words -> words.sortBy(WordSort.MostMisused) })

    @Test fun newest() = page("words-sort-newest", 1700, after = { _, words -> words.sortBy(WordSort.Newest) })

    @Test fun byName() = page("words-sort-az", 1700, after = { _, words -> words.sortBy(WordSort.Alphabetical) })

    private fun menu(name: String, control: String) = page(name, windows = 1, after = { compose, _ -> compose.pressStarting(control) })

    @Test fun showMenu() = menu("words-menu-show", "Show: ")

    @Test fun sortMenu() = menu("words-menu-sort", "Sort: ")

    @Test fun levelMenu() = menu("words-menu-count-by", "Count by: ")

    // The chart.

    @Test fun chart() = charted("words-chart") { models.words { Writing.spanish(Writing.LATER) } }

    @Test fun chartWithoutADeck() = charted("words-chart-no-deck") { models.words(decks = false) { Writing.spanish(Writing.LATER) } }

    private fun charted(name: String, words: () -> WordsViewModel) {
        var today by mutableStateOf<Rect?>(null)
        ScreenShots.draw(name, 1500, after = { compose ->
            val chart = compose.nodes().single { node ->
                node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.startsWith("Words you've used grew from ") }
            }
            today = chart.boundsInRoot
        }) {
            WordsScreen(remember { today = null; words() }, true, "es") { _, _, _ -> }
            today?.let { chart ->
                // The label under the chart's right-hand end.
                Box(Modifier.offset((chart.right / 3).dp - 100.dp, (chart.bottom / 3).dp + 4.dp).size(100.dp, 18.dp)
                    .background(MaterialTheme.colorScheme.outline))
            }
        }
    }

    // Decks.

    private fun imported(): VocabGapsStore = VocabGapsStore(models.folder()).apply {
        import("Travel phrases", "es", listOf(DeckEntry(1, "mercado", "n"), DeckEntry(2, "playa", "n"), DeckEntry(3, "maleta", "n")), now = Writing.START)
        import("Mots de cuina", "ca", listOf(DeckEntry(1, "forn", "n")), now = Writing.START)
    }

    /** Few rows, so the imported decks further down are in the picture. */
    private fun decksPage(name: String, height: Int = 2600, windows: Int = 0, after: (OwnComposition, WordsViewModel) -> Unit = { _, _ -> }) =
        page(name, height, windows = windows, after = { compose, words ->
            words.filter(WordFilter.Tried)
            compose.settle()
            after(compose, words)
        }) { models.words(store = imported()) { spanish } }

    @Test fun importedDecks() = decksPage("words-imported-decks")

    @Test fun deckMenu() = decksPage("words-menu-deck", 1500, windows = 1) { compose, _ -> compose.pressStarting("Deck: ") }

    @Test fun importedDeckChosen() = page("words-imported-chosen", 1700, after = { _, words ->
        words.selectDeck(words.state.value.decks.last().id)
    }) { models.words(store = imported()) { spanish } }

    /** The chosen deck is deleted while it's being opened. */
    @Test fun deckGone() = page("words-deck-failed", 1700, "fr", after = { _, words ->
        assertTrue(words.state.value.deckFailed)
    }) {
        val store = VocabGapsStore(models.folder())
        val deck = store.import("Mots de cuisine", "fr", listOf(DeckEntry(1, "four", "n")))
        val reads = object : CoroutineDispatcher() {
            private var count = 0

            override fun dispatch(context: CoroutineContext, block: Runnable) {
                block.run()
                // The selection, the languages, the decks and the imported decks; the deck itself is next.
                if (++count == 4) store.delete(deck.id)
            }
        }
        models.words(store = store, library = reads) { Writing.french(Writing.LATER, Writing.MINUTE) }
    }

    @Test fun unreadableDecks() = page("words-decks-unreadable") {
        val folder = models.folder()
        File(folder, "decks").mkdirs()
        File(folder, "decks/index.json").writeText("not an index")
        models.words(store = VocabGapsStore(folder)) { spanish }
    }

    @Test fun storageNotices() = ScreenShots.draw("words-storage-notices") {
        ScreenColumn {
            for (failure in listOf(WordsStorageFailure.ReadDecks, WordsStorageFailure.ReadSelection, WordsStorageFailure.SaveSelection,
                WordsStorageFailure.DeleteDeck("a"))) StorageFailureNotice(failure) {}
        }
    }

    @Test fun importResults() = ScreenShots.draw("words-import-results", 1800) {
        ScreenColumn {
            for (message in listOf(ImportMessage.Imported(1), ImportMessage.Imported(1_250), ImportMessage.Failed(DeckParse.Reason.Empty),
                ImportMessage.Failed(DeckParse.Reason.NoWords), ImportMessage.Unreadable, ImportMessage.TooLarge, ImportMessage.SaveFailed,
            )) YourDecks(WordsState(importMessage = message), {}, {})
        }
    }

    @Test fun milestones() = ScreenShots.draw("words-milestones") {
        ScreenColumn {
            SectionCard {
                for (used in listOf(0, 1, 50, 99, 100)) MilestoneBar(Milestone(100, used), isAll = false)
                MilestoneBar(Milestone(1_250, 312), isAll = true)
                MilestoneBar(Milestone(0, 0), isAll = true)
            }
        }
    }

    // Dialogs. A dialog is a window of its own, so its picture is that window alone.

    @Test fun importingAFile() = dialog("words-import", { compose ->
        val uri = Uri.parse("content://test/deck.csv")
        shadowOf(context.contentResolver).registerInputStream(uri, ByteArrayInputStream("word\nmercado\n".toByteArray()))
        opened.pick(context.contentResolver, uri, "My deck")
        compose.settle()
    }) { WordsScreen(remember { models.words { spanish }.also { opened = it } }, true, "es") { _, _, _ -> } }

    @Test fun importingAFileSaving() = importDialog("words-import-saving", saving = true)

    @Test fun importingAFileFailed() = importDialog("words-import-failed", failed = true)

    @Test fun deletingADeck() = dialog("words-delete-deck", { compose ->
        opened.filter(WordFilter.Tried)
        compose.play()
        compose.press("Delete deck Travel phrases")
    }, height = 2600) { WordsScreen(remember { models.words(store = imported()) { spanish }.also { opened = it } }, true, "es") { _, _, _ -> } }

    @Test fun deletingADeckAlone() = dialog("words-delete-deck-alone") { DeleteDeckDialog({}, {}) }

    private lateinit var opened: WordsViewModel

    private fun importDialog(name: String, saving: Boolean = false, failed: Boolean = false) = dialog(name) {
        ImportDialog(remember { PendingImport("word\nmercado\n", "A deck with quite a long name of its own") }, listOf("es", "ca", "fr"), { _, _ -> }, {},
            saving = saving, saveFailed = failed)
    }

    private fun dialog(name: String, open: (OwnComposition) -> Unit = {}, height: Int = ScreenShots.PHONE, content: @Composable () -> Unit) {
        val pictures = mutableListOf<Bitmap>()
        ScreenShots.draw(name, height, windows = 1, after = { compose ->
            open(compose)
            compose.play()
            pictures += ScreenShots.pixels(compose.windows().single())
        }, content = content)
        // In place of the screen behind it, which has pictures of its own.
        listOf("light", "dark").zip(pictures) { theme, picture ->
            File("build/screens/$name-$theme.png").outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    // A word's page.

    private fun detail(
        name: String,
        key: String,
        level: WordLevel = WordLevel.Lexemes,
        height: Int = 1000,
        language: String? = "es",
        words: () -> WordsViewModel = { models.words(decks = false) { Writing.spanish() } },
    ) = ScreenShots.draw(name, height) { WordDetailScreen(remember { words() }, language, key, level.token) {} }

    @Test fun deckWord() = detail("word-deck", "casa/n", height = 1200) { models.words(deck = { DECK }) { Writing.spanish() } }

    @Test fun deckWordNotUsed() = detail("word-deck-unused", "ventana/n") { models.words(deck = { DECK }) { Writing.spanish() } }

    /** Hermana is a form of hermano to the morphology, so only its spelling matches the deck's word. */
    @Test fun deckWordBySpelling() = detail("word-by-spelling", "hermana/n", height = 1200) {
        models.words(deck = { "word,pos\ncasa,n\nhermana,n\n" }) { Writing.spanish() }
    }

    @Test fun form() = detail("word-form", "hermana", WordLevel.Forms)

    @Test fun formAmbiguous() = detail("word-form-ambiguous", "la", WordLevel.Forms, 1700)

    @Test fun formAlwaysWrong() = detail("word-tried", "sabo", WordLevel.Forms)

    @Test fun lexeme() = detail("word-lexeme", "casa/n", height = 1200)

    @Test fun lexemeAmbiguous() = detail("word-lexeme-ambiguous", "ir/v", height = 1400)

    @Test fun lemma() = detail("word-lemma", "ser", WordLevel.Lemmas, 1700)

    /** From Chat, from another source, with the sentence cut at both ends. */
    @Test fun contexts() = detail("word-contexts", "gracias", WordLevel.Forms, 1200) {
        val long = "y luego seguimos hablando de todo lo que pasó durante el viaje "
        models.words(decks = false) {
            listOf(
                Writing.said("a", "es", "Gracias por la cena de ayer.", Writing.START),
                Writing.said("b", "es", "Muchas gracias por ayudarme con la mudanza.", Writing.START + Writing.DAY, source = "chat", origin = "chat"),
                Writing.said("c", "es", "Mil gracias, de verdad.", Writing.START + 2 * Writing.DAY, "gracias", source = "notes"),
                Writing.said("d", "es", long.repeat(3) + "gracias " + long.repeat(3), Writing.START + 3 * Writing.DAY),
            )
        }
    }

    @Test fun manyContexts() = detail("word-many-contexts", "gracias", WordLevel.Forms, 3000) {
        models.words(decks = false) { List(35) { Writing.said("$it", "es", "Gracias por el mensaje $it.", Writing.START + it * Writing.DAY) } }
    }

    @Test fun wordGone() = detail("word-gone", "maleta/n", height = ScreenShots.PHONE)

    @Test fun wordFailed() = detail("word-failed", "casa/n", height = ScreenShots.PHONE) { models.words { throw IOException("Unreadable") } }

    private companion object {
        /** Used and unused words of every part of speech, one with an English meaning, and a phrase. */
        val DECK = """
            rank,lemma,pos,gloss_en,forms
            1,ser,v,to be,es;era;fui;será
            2,casa,n,house,casa;casas
            3,y,conj,and,y
            4,hermana,n,sister,hermana;hermanas
            5,trabajar,v,to work,trabajo
            6,ventana,n,window,ventana;ventanas
            7,olvidar,v,to forget,
            8,rápido,adj,fast,
            9,además,adv,besides,
            10,grande,adj,big,grande;grandes
            11,a menudo,,often,
            12,ojalá,intj,hopefully,
            13,llave,n,key,
            14,cerrar,v,to close,
        """.trimIndent() + "\n"
    }
}
