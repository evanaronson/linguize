package com.evanaronson.linguize.design

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Looper
import android.view.PixelCopy
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inspector.WindowInspector
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsOwner
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.core.view.children
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.evanaronson.linguize.DeckLibrary
import com.evanaronson.linguize.FakePreferences
import com.evanaronson.linguize.PatternsLab
import com.evanaronson.linguize.core.corpus.Corpus
import com.evanaronson.linguize.core.corpus.CorpusSource
import com.evanaronson.linguize.core.corpus.Lemmatizer
import com.evanaronson.linguize.core.corpus.Span
import com.evanaronson.linguize.core.corpus.Utterance
import com.evanaronson.linguize.core.language.LanguageNames
import com.evanaronson.linguize.core.language.Languages
import com.evanaronson.linguize.core.morphology.Morphology
import com.evanaronson.linguize.core.morphology.MorphologyLemmatizer
import com.evanaronson.linguize.data.lab.ExplanationStore
import com.evanaronson.linguize.data.lab.SavedExplanation
import com.evanaronson.linguize.data.language.CatalogLanguageNames
import com.evanaronson.linguize.data.language.LanguageCatalogAsset
import com.evanaronson.linguize.data.vocabgaps.BundledDecks
import com.evanaronson.linguize.data.vocabgaps.VocabGapsStore
import com.evanaronson.linguize.history.HistoryStore
import com.evanaronson.linguize.history.Origin
import com.evanaronson.linguize.history.SessionDetail
import com.evanaronson.linguize.history.patterns.PatternFixtures.check
import com.evanaronson.linguize.history.patterns.PatternFixtures.fix
import com.evanaronson.linguize.llm.GenerationRequest
import com.evanaronson.linguize.llm.Provider
import com.evanaronson.linguize.llm.ProviderClient
import com.evanaronson.linguize.llm.lab.PatternsPrompt
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.conjugations.ConjugationsViewModel
import com.evanaronson.linguize.ui.patterns.PatternsViewModel
import com.evanaronson.linguize.ui.words.WordsViewModel
import java.io.File
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.rules.ExternalResource
import org.junit.rules.TemporaryFolder
import org.robolectric.Shadows.shadowOf

/**
 * What the pictures of Progress and the pages it opens have in common: one writer's sample
 * messages, and the real view models over them. Dates are fixed and never in the current year,
 * since a date in it is drawn without the year.
 */
internal object Writing {
    const val DAY = 86_400_000L

    /** Close together, so Words has one day of writing and no chart. */
    const val MINUTE = 60_000L

    val START: Long = Instant.parse("2025-01-06T10:00:00Z").toEpochMilli()

    /** For Words, whose chart runs to today: with every date after today, it ends at the last message. */
    val LATER: Long = Instant.parse("2050-03-01T10:00:00Z").toEpochMilli()

    /** One message; each of [wrong] is a part of [text] that its check corrected. */
    fun said(
        id: String, language: String?, text: String, at: Long, vararg wrong: String, source: String = "check", origin: String? = "menu",
    ) = Utterance("$source:$id", source, language, text, wrong.map { part ->
        val start = text.indexOf(part)
        require(start >= 0) { "$part isn't in $text" }
        Span(start, start + part.length)
    }, at, origin)

    private fun messages(language: String, start: Long, step: Long, texts: List<Pair<String, String?>>) =
        texts.mapIndexed { index, (text, wrong) ->
            said("$language-$index", language, text, start + index * step, *listOfNotNull(wrong).toTypedArray())
        }

    /** Eighteen Spanish messages, [step] apart. */
    fun spanish(start: Long = START, step: Long = 14 * DAY) = messages("es", start, step, listOf(
        "Ayer fui al mercado con mi hermana y compramos pan, queso y fruta." to null,
        "Hoy trabajo en casa porque está lloviendo mucho." to null,
        "Me gusta la casa de mis abuelos, es muy grande y tiene un jardín." to null,
        "¿Vienes a cenar con nosotros el viernes? Cocinamos pasta." to null,
        "Quiero aprender a cocinar, pero nunca tengo tiempo." to null,
        "Ayer hablé con Marta en Barcelona y me dijo que vendrá en verano." to null,
        "No sabo la respuesta, pero puedo preguntar a mi jefe." to "sabo",
        "Estoy feliz porque mañana vamos a la playa." to null,
        "El problema es que la gente no escucha." to null,
        "Si tuviera más dinero, viajaría por todo el mundo." to null,
        "Cuando era niño, vivíamos cerca del mar y jugábamos en la calle." to null,
        "Espero que puedas venir, será una fiesta muy divertido." to "divertido",
        "He comido demasiado, necesito caminar un poco." to null,
        "Mi hermana ha comprado una casa nueva en el centro." to null,
        "¿Qué piensas hacer este fin de semana? Yo quiero dormir." to null,
        "Ponió la mesa y se fue sin decir nada." to "Ponió",
        "Dime la verdad: ¿te gusta la ciudad?" to null,
        "Estaba leyendo un libro cuando me llamaste." to null,
    ))

    /** Eight Catalan messages, [step] apart. */
    fun catalan(start: Long = START, step: Long = 14 * DAY) = messages("ca", start, step, listOf(
        "Avui treballo a casa perquè plou molt." to null,
        "Ahir vaig anar al mercat amb la meva germana." to null,
        "M'agrada molt la platja." to null,
        "Vols venir a sopar amb nosaltres?" to null,
        "No sé què fer aquest cap de setmana." to null,
        "Quan era petit vivíem a prop del mar." to null,
        "Espero que puguis venir demà." to null,
        "Tinc que marxar d'hora." to "que",
    ))

    /** Two French messages: a language with no deck and no morphology. */
    fun french(start: Long = START, step: Long = 14 * DAY) = messages("fr", start, step, listOf(
        "Je voudrais un café, s'il vous plaît." to null,
        "Nous allons au marché demain matin." to null,
    ))

    /** 31 July 2025; [PatternChecks] are ten days apart from it. */
    const val FIRST_CHECK_DAY = 20_300

    /**
     * Twelve Spanish checks whose fixes make groups of every kind: fewer, more, steady and too
     * few to compare; proved by the text, inferred from the words, from the reason, and both;
     * with a repeated change, a deleted one, chat checks, and fixes in no group.
     */
    fun checks(): List<SessionDetail> = List(12) { n ->
        val fixes = listOfNotNull(
            fix("tambien", "también").takeIf { n < 6 },
            fix("esta", "está", "The verb takes an accent; esta without one means this.").takeIf { n < 4 },
            fix("es cansado", "está cansado", "Use estar for how someone feels now.").takeIf { n >= 6 },
            fix("por ti", "para ti", "Para says who something is for.").takeIf { n % 2 == 0 },
            fix("bonito", "bonita").takeIf { n == 3 },
            fix("un ciudad grande", "aquella ciudad", "Ciudad is feminine.").takeIf { n == 8 },
            fix("vienes", "vengas", "After espero que, Spanish uses the subjunctive.").takeIf { n == 2 || n == 9 },
            fix(",", "").takeIf { n == 1 || n == 10 },
            fix("coger el bus", "tomar el bus", "Tomar is safer in Latin America.").takeIf { n == 5 },
            fix("madrid", "Madrid").takeIf { n == 7 },
        )
        check("es-$n", FIRST_CHECK_DAY + n * 10, *fixes.toTypedArray(), text = "Mensaje $n", language = "es")
            .let { if (n % 3 == 0) it.copy(session = it.session.copy(origin = Origin.Chat)) else it }
    }
}

/** Names languages from the bundled catalog, as the app does, whatever an earlier test left. */
internal class CatalogNames : ExternalResource() {
    private lateinit var previous: LanguageNames

    override fun before() {
        previous = Languages.names
        Languages.names = CatalogLanguageNames { LanguageCatalogAsset.get(ApplicationProvider.getApplicationContext()) }
    }

    override fun after() {
        Languages.names = previous
    }
}

/**
 * The real view models over sample data. Their background work runs in place, so what is drawn
 * depends only on the frames sent. Everything made here is cleared when the test ends.
 */
internal class ProgressModels : ExternalResource() {
    private val folder = TemporaryFolder()
    private val made = mutableListOf<ViewModelStore>()

    override fun before() = folder.create()

    override fun after() {
        made.forEach { it.clear() }
        folder.delete()
    }

    fun folder(): File = folder.newFolder()

    fun <T : ViewModel> own(model: T): T = model.also { made += ViewModelStore().apply { put("model", it) } }

    /**
     * Words over [source]. [deck] is what the bundled Spanish and Catalan lists hold (the real
     * ones by default); with [decks] false there are no decks at all.
     */
    fun words(
        lemmatizer: Lemmatizer = MorphologyLemmatizer(morphology),
        decks: Boolean = true,
        deck: (String) -> String = ::bundled,
        store: VocabGapsStore = VocabGapsStore(folder()),
        library: CoroutineDispatcher = Dispatchers.Unconfined,
        source: suspend () -> List<Utterance>,
    ): WordsViewModel {
        val corpus = Corpus(listOf(object : CorpusSource {
            override val name = "check"
            override suspend fun utterances() = source()
        }))
        val lists = if (decks) DeckLibrary({ lemmatizer }, store, BundledDecks(deck), io = library, compute = Dispatchers.Unconfined) else null
        return own(WordsViewModel(corpus, lemmatizer, lists, MutableStateFlow(0L),
            compute = Dispatchers.Unconfined, io = Dispatchers.Unconfined))
    }

    fun conjugations(source: suspend () -> List<Utterance>): ConjugationsViewModel =
        own(ConjugationsViewModel(source, { morphology }, { ZoneOffset.UTC }, Dispatchers.Unconfined))

    /** Your patterns over [history]. Without a [key] nothing can be explained; [reply] answers when asked to. */
    fun patterns(
        history: HistoryStore,
        key: String? = "key",
        reply: suspend () -> String = { error("Not asked") },
    ): PatternsViewModel {
        val client = object : ProviderClient {
            override suspend fun generate(key: String, model: String, request: GenerationRequest) = reply()
            override suspend fun models(key: String) = emptyList<String>()
        }
        val notes = object : ExplanationStore {
            private var saved: SavedExplanation? = null
            override fun read() = saved
            override fun write(explanation: SavedExplanation) { saved = explanation }
            override fun delete() { saved = null }
        }
        val lab = PatternsLab(history, notes, FakePreferences(), { key }, mapOf(Provider.Gemini to client),
            { PatternsPrompt("Explain recurring patterns") }, now = { EXPLAINED }, io = Dispatchers.Unconfined)
        return own(PatternsViewModel(lab, history.revisions()))
    }

    companion object {
        val EXPLAINED: Long = Instant.parse("2025-11-20T12:00:00Z").toEpochMilli()

        /** Its tables take a moment to build, so every test in a class shares them. */
        val morphology by lazy { Morphology() }

        private fun bundled(asset: String) =
            ApplicationProvider.getApplicationContext<Context>().assets.open(asset).bufferedReader().use { it.readText() }
    }
}

/**
 * Lays the content out again, which [OwnComposition.settle] leaves until something is drawn.
 * Until then a lazy list has no rows to find, and a menu, not knowing where to open, is invisible.
 */
internal fun OwnComposition.layOut() {
    view.getChildAt(0).requestLayout()
    settle(2)
}

/** The window open over the activity's, a menu's or a dialog's, if there is one. */
internal fun OwnComposition.windowAbove(): View? = WindowInspector.getGlobalWindowViews().lastOrNull { it !== view.rootView }

/** A picture of [window] alone; [ScreenShots] takes only the activity's. */
internal fun pictureOf(window: View): Bitmap {
    val picture = Bitmap.createBitmap(window.width, window.height, Bitmap.Config.ARGB_8888)
    var result = -1
    val request = PixelCopy.Request.Builder.ofWindow(window).setDestinationBitmap(picture)
        .setSourceRect(Rect(0, 0, window.width, window.height)).build()
    PixelCopy.request(request, { it.run() }) { result = it.status }
    shadowOf(Looper.getMainLooper()).idle()
    check(result == PixelCopy.SUCCESS) { "PixelCopy failed: $result" }
    return picture
}

/**
 * Has [draw] draw the picture called [name] with a menu open, and paints the menu's own window
 * over it, where it sits. [draw] calls what it is given once the menu is open.
 */
internal fun withMenu(name: String, draw: (opened: (OwnComposition) -> Unit) -> Unit) {
    val menus = mutableListOf<Pair<Bitmap, WindowManager.LayoutParams>>()
    draw { compose ->
        val window = checkNotNull(compose.windowAbove()) { "No menu" }
        menus += pictureOf(window) to window.layoutParams as WindowManager.LayoutParams
    }
    for ((theme, menu) in listOf("light", "dark").zip(menus)) {
        val file = File("build/screens/$name-$theme.png")
        val screen = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inMutable = true })
        Canvas(screen).drawBitmap(menu.first, menu.second.x.toFloat(), menu.second.y.toFloat(), null)
        file.outputStream().use { screen.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}

/** Presses the control whose text or spoken label starts with [label], in the open menu if there is one. */
internal fun OwnComposition.press(label: String) {
    layOut()
    fun flatten(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::flatten)
    fun owner(view: View): SemanticsOwner? = (view as? RootForTest)?.semanticsOwner
        ?: (view as? ViewGroup)?.children?.firstNotNullOfOrNull(::owner)
    val shown = windowAbove()?.let { flatten(checkNotNull(owner(it)).rootSemanticsNode) } ?: nodes()
    val node = shown.firstOrNull { node ->
        val said = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
            node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
        said.any { it.startsWith(label) } && node.config.getOrNull(SemanticsActions.OnClick) != null
    }
    checkNotNull(node) { "Nothing to press called $label" }.config[SemanticsActions.OnClick].action!!.invoke()
    settle(2)
    layOut()
    settle(40)
}
