package com.evanaronson.linguize.design

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import com.evanaronson.linguize.core.conjugations.Cell
import com.evanaronson.linguize.core.corpus.Utterance
import com.evanaronson.linguize.core.morphology.Person
import com.evanaronson.linguize.core.morphology.Tense
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.conjugations.ConjugationCellScreen
import com.evanaronson.linguize.ui.conjugations.ConjugationVerbsScreen
import com.evanaronson.linguize.ui.conjugations.ConjugationsScreen
import com.evanaronson.linguize.ui.conjugations.ConjugationsViewModel
import com.evanaronson.linguize.ui.conjugations.conjugationCellTitle
import com.evanaronson.linguize.ui.conjugations.conjugationVerbsTitle
import java.io.IOException
import kotlinx.coroutines.awaitCancellation
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Your conjugations, one form's page and the list of verbs, in their states. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ConjugationsShotsTest {
    @get:Rule internal val names = CatalogNames()
    @get:Rule internal val models = ProgressModels()

    private fun draw(
        name: String,
        height: Int = ScreenShots.PHONE,
        source: () -> (suspend () -> List<Utterance>),
        after: (OwnComposition, ConjugationsViewModel) -> Unit = { _, _ -> },
        content: @Composable (ConjugationsViewModel) -> Unit,
    ) {
        lateinit var model: ConjugationsViewModel
        ScreenShots.draw(name, height, after = { after(it, model) }) {
            content(remember { models.conjugations(source()).also { model = it } })
        }
    }

    private fun page(
        name: String,
        language: String? = "es",
        height: Int = ScreenShots.PHONE,
        after: (OwnComposition, ConjugationsViewModel) -> Unit = { _, _ -> },
        source: () -> (suspend () -> List<Utterance>),
    ) = draw(name, height, source, after) { ConjugationsScreen(it, language, { _, _ -> }) }

    private fun cell(name: String, cell: Cell, height: Int = ScreenShots.PHONE, language: String = "es", source: suspend () -> List<Utterance> = { all }) =
        draw(name, height, { source }) { ConjugationCellScreen(it, language, cell) }

    private fun verbs(
        name: String,
        cell: Cell? = null,
        height: Int = ScreenShots.PHONE,
        after: (OwnComposition) -> Unit = {},
        source: suspend () -> List<Utterance> = { all },
    ) = draw(name, height, { source }, { compose, _ -> after(compose) }) { ConjugationVerbsScreen(it, "es", cell) { _, _ -> } }

    private val all = Writing.spanish() + Writing.catalan()

    @Test fun loading() = page("conjugations-loading") { { awaitCancellation() } }

    @Test fun failed() = page("conjugations-failed") { { throw IOException("Unreadable") } }

    @Test fun failedAfterALoad() = page("conjugations-failed-kept", height = 1600, after = { compose, model ->
        compose.settle()
        model.refresh()
    }) {
        var reads = 0
        { if (reads++ == 0) all else throw IOException("Unreadable") }
    }

    @Test fun empty() = page("conjugations-empty") { { emptyList() } }

    @Test fun languageWithout() = page("conjugations-unavailable", "fr") { { Writing.french() } }

    @Test fun spanish() = page("conjugations-spanish", height = 2500) { { all } }

    @Test fun catalan() = page("conjugations-catalan", "ca", height = 2400) { { all } }

    @Test fun oneMessage() = page("conjugations-one-message", height = 2100) { { all.take(1) } }

    @Test fun formUsed() = cell("conjugations-cell-used", Cell(Tense.Present, Person.S1), 1400)

    @Test fun formShared() = cell("conjugations-cell-shared", Cell(Tense.Present, Person.P1), 1000)

    /** One form, fui, of two verbs. */
    @Test fun formOfTwoVerbs() = cell("conjugations-cell-two-verbs", Cell(Tense.Preterite, Person.S1), 1000)

    @Test fun formNeverUsed() = cell("conjugations-cell-unused", Cell(Tense.Conditional, Person.P2))

    @Test fun formWithoutAPerson() = cell("conjugations-cell-infinitive", Cell(Tense.Infinitive, null), 1600)

    @Test fun formInCatalan() = cell("conjugations-cell-catalan", Cell(Tense.Present, Person.S1), 1000, "ca")

    @Test fun formLoading() = cell("conjugations-cell-loading", Cell(Tense.Present, Person.S1)) { awaitCancellation() }

    @Test fun formFailed() = cell("conjugations-cell-failed", Cell(Tense.Present, Person.S1)) { throw IOException("Unreadable") }

    @Test fun allVerbs() = verbs("conjugations-verbs", height = 2600)

    @Test fun verbsOfAForm() = verbs("conjugations-verbs-cell", Cell(Tense.Present, Person.S1), 1200)

    @Test fun verbsLoading() = verbs("conjugations-verbs-loading") { awaitCancellation() }

    @Test fun verbsFailed() = verbs("conjugations-verbs-failed") { throw IOException("Unreadable") }

    @Test fun verbsSortMenu() = withMenu("conjugations-verbs-menu") { opened ->
        verbs("conjugations-verbs-menu", after = {
            it.press("Sort: ")
            opened(it)
        })
    }

    @Test fun verbsByName() = verbs("conjugations-verbs-az", after = {
        it.press("Sort: ")
        it.press("A–Z")
    })

    @Test fun verbsSearch() = verbs("conjugations-verbs-search", after = { it.type("com") })

    @Test fun verbsNoMatch() = verbs("conjugations-verbs-no-match", after = { it.type("xyz") })

    @Test fun titles() = ScreenShots.draw("conjugations-titles") {
        ScreenColumn {
            for (title in listOf(
                conjugationCellTitle("es", Cell(Tense.Present, Person.S1)),
                conjugationCellTitle("ca", Cell(Tense.PeriphrasticPast, Person.P3)),
                conjugationCellTitle("es", Cell(Tense.Gerund, null)),
                conjugationVerbsTitle("es", null),
                conjugationVerbsTitle("es", Cell(Tense.Present, Person.S1)),
            )) Text(title, style = MaterialTheme.typography.titleMedium)
        }
    }

    private fun OwnComposition.type(text: String) {
        layOut()
        nodes().first { it.config.getOrNull(SemanticsActions.SetText) != null }
            .config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text))
    }
}
