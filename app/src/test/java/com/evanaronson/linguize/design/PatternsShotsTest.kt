package com.evanaronson.linguize.design

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.evanaronson.linguize.R
import com.evanaronson.linguize.history.HistoryEvidenceResult
import com.evanaronson.linguize.history.HistoryStore
import com.evanaronson.linguize.history.SessionDetail
import com.evanaronson.linguize.history.patterns.FakePatternHistory
import com.evanaronson.linguize.history.patterns.PatternFixtures.check
import com.evanaronson.linguize.history.patterns.PatternFixtures.fix
import com.evanaronson.linguize.history.patterns.PatternKind
import com.evanaronson.linguize.llm.CheckFailure
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.patterns.PatternDetailScreen
import com.evanaronson.linguize.ui.patterns.PatternsScreen
import com.evanaronson.linguize.ui.patterns.PatternsViewModel
import kotlinx.coroutines.awaitCancellation
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Your patterns and a pattern's page, in their states. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PatternsShotsTest {
    @get:Rule internal val names = CatalogNames()
    @get:Rule internal val models = ProgressModels()

    /** [history] while it is still being read. */
    private class Unread(history: HistoryStore) : HistoryStore by history {
        override suspend fun evidence(limit: Int): HistoryEvidenceResult = awaitCancellation()
    }

    private class Drawn(val compose: OwnComposition, val history: FakePatternHistory, val model: PatternsViewModel) {
        /** Asks for an explanation, and waits for the answer. */
        fun explain() {
            model.explain()
            compose.settle(10)
        }
    }

    private fun draw(
        name: String,
        height: Int,
        checks: List<SessionDetail>,
        key: String? = "key",
        reply: suspend () -> String = { REPLY },
        history: (List<SessionDetail>) -> FakePatternHistory = ::FakePatternHistory,
        unread: Boolean = false,
        after: Drawn.() -> Unit = {},
        content: @Composable (PatternsViewModel) -> Unit,
    ) {
        lateinit var fake: FakePatternHistory
        lateinit var model: PatternsViewModel
        ScreenShots.draw(name, height, after = { Drawn(it, fake, model).after() }) {
            content(remember {
                fake = history(checks)
                models.patterns(if (unread) Unread(fake) else fake, key, reply).also { model = it }
            })
        }
    }

    private fun page(
        name: String,
        height: Int = ScreenShots.PHONE,
        checks: List<SessionDetail> = Writing.checks(),
        language: String? = "es",
        historyOn: Boolean = true,
        key: String? = "key",
        reply: suspend () -> String = { REPLY },
        history: (List<SessionDetail>) -> FakePatternHistory = ::FakePatternHistory,
        unread: Boolean = false,
        after: Drawn.() -> Unit = {},
    ) = draw(name, height, checks, key, reply, history, unread, after) { PatternsScreen(it, historyOn, language, {}, {}) }

    private fun detail(
        name: String,
        kind: PatternKind,
        height: Int = ScreenShots.PHONE,
        checks: List<SessionDetail> = Writing.checks(),
        history: (List<SessionDetail>) -> FakePatternHistory = ::FakePatternHistory,
        unread: Boolean = false,
    ) = draw(name, height, checks, history = history, unread = unread) { PatternDetailScreen(it, kind, "es") {} }

    @Test fun loading() = page("patterns-loading", unread = true)

    @Test fun failed() = page("patterns-failed", history = { FakePatternHistory(it).apply { failPage = true } })

    @Test fun failedAfterALoad() = page("patterns-failed-kept", 1900) {
        history.failPage = true
        model.refresh()
    }

    @Test fun empty() = page("patterns-empty", checks = emptyList())

    @Test fun historyOff() = page("patterns-history-off", checks = emptyList(), historyOn = false)

    /** Fixes, but none seen twice. */
    @Test fun nothingRecurring() = page("patterns-none-recurring", checks = listOf(
        check("a", 20_300, fix("coger el bus", "tomar el bus")), check("b", 20_310, fix("esta", "está")),
    ))

    @Test fun recurring() = page("patterns-ask", 1900)

    @Test fun moreStats() = page("patterns-more-stats", 1900) { compose.press(R.string.progress_more_stats) }

    /** Enough written over the last months for a rate, and for a change. */
    @Test fun fixesOverTime() = page("patterns-fixes", 1900, checks = List(24) {
        check("a$it", 20_250 + it * 3, *Array(if (it < 12) 2 else 1) { fix("esta", "está") }, text = "Hoy esta lloviendo mucho y no quiero salir de casa $it")
    })

    @Test fun everyLanguage() = page("patterns-all-languages", 1900, language = null)

    @Test fun nothingInferred() = page("patterns-exact-only", 1200, checks = List(3) { check("a$it", 20_300 + it, fix("esta", "está")) })

    @Test fun noKey() = page("patterns-no-key", 1900, key = null)

    @Test fun explaining() = page("patterns-explaining", 1900, reply = { awaitCancellation() }) { explain() }

    @Test fun explained() = page("patterns-explained", 2100) { explain() }

    @Test fun explainedBeforeANewCheck() = page("patterns-explained-outdated", 2100) {
        explain()
        check("new", 20_420, fix("mas", "más"), text = "Mensaje nuevo").let { history.sessions[it.session.id] = it }
        history.revisions.value++
    }

    @Test fun explainingFailed() = page("patterns-explain-failed", 1900, reply = { throw CheckFailure(CheckFailure.Reason.Timeout) }) { explain() }

    @Test fun explainingFailedWithAReason() = page("patterns-explain-failed-reason", 1900,
        reply = { throw CheckFailure(CheckFailure.Reason.BadResponse, userMessage = CheckFailure.Message.InvalidReply) }) { explain() }

    @Test fun exact() = detail("pattern-exact", PatternKind.Accents, 1700)

    @Test fun inferred() = detail("pattern-inferred", PatternKind.SerEstar, 1400)

    @Test fun severalBases() = detail("pattern-several-bases", PatternKind.Gender)

    @Test fun fromTheReason() = detail("pattern-from-reason", PatternKind.Subjunctive)

    @Test fun deletedText() = detail("pattern-deleted-text", PatternKind.Punctuation)

    @Test fun ungrouped() = detail("pattern-other", PatternKind.Other)

    @Test fun ungroupedEmpty() = detail("pattern-other-empty", PatternKind.Other, checks = emptyList())

    @Test fun gone() = detail("pattern-missing", PatternKind.Elision)

    @Test fun detailLoading() = detail("pattern-loading", PatternKind.Accents, unread = true)

    @Test fun detailFailed() = detail("pattern-failed", PatternKind.Accents, history = { FakePatternHistory(it).apply { failPage = true } })

    private companion object {
        const val REPLY = """{"summary":"You often leave out written accents, and mix up ser and estar for feelings.",
            "tips":[{"pattern":"accents","tip":"Read también, está and más aloud: the stressed vowel carries the accent."},
            {"pattern":"ser_estar","tip":"Use estar for how someone feels right now: está cansado."}]}"""
    }
}
