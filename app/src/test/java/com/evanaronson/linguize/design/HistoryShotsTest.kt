package com.evanaronson.linguize.design

import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import com.evanaronson.linguize.App
import com.evanaronson.linguize.core.CheckResult
import com.evanaronson.linguize.core.EditKind
import com.evanaronson.linguize.core.Revision
import com.evanaronson.linguize.core.Settled
import com.evanaronson.linguize.core.Verdict
import com.evanaronson.linguize.core.chat.ChatThreadInfo
import com.evanaronson.linguize.core.interpret
import com.evanaronson.linguize.core.time.MessageTime
import com.evanaronson.linguize.data.KeyStatus
import com.evanaronson.linguize.data.phrasebook.PhrasebookStore
import com.evanaronson.linguize.design.ScreenShots.PHONE
import com.evanaronson.linguize.design.ShotTools.PerTheme
import com.evanaronson.linguize.design.ShotTools.act
import com.evanaronson.linguize.design.ShotTools.press
import com.evanaronson.linguize.design.ShotTools.showWindows
import com.evanaronson.linguize.design.ShotTools.until
import com.evanaronson.linguize.history.Decision
import com.evanaronson.linguize.history.HistoryCursor
import com.evanaronson.linguize.history.HistoryPage
import com.evanaronson.linguize.history.HistoryStore
import com.evanaronson.linguize.history.Opening
import com.evanaronson.linguize.history.Origin
import com.evanaronson.linguize.history.Outcome
import com.evanaronson.linguize.history.SessionContext
import com.evanaronson.linguize.history.SessionDetail
import com.evanaronson.linguize.history.SessionDetailResult
import com.evanaronson.linguize.history.SessionRecording
import com.evanaronson.linguize.history.SessionSettings
import com.evanaronson.linguize.history.SessionSummary
import com.evanaronson.linguize.history.SqliteHistoryStore
import com.evanaronson.linguize.llm.CheckFailure
import com.evanaronson.linguize.llm.Prompt
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.history.AppLabels
import com.evanaronson.linguize.ui.history.HistoryScreen
import com.evanaronson.linguize.ui.history.HistoryViewModel
import com.evanaronson.linguize.ui.history.SessionDeletion
import com.evanaronson.linguize.ui.history.SessionPage
import com.evanaronson.linguize.ui.history.SessionScreen
import com.evanaronson.linguize.ui.history.SessionViewModel
import com.evanaronson.linguize.ui.settings.SettingsViewModel
import com.evanaronson.linguize.ui.time.LocalMessageTimes
import com.evanaronson.linguize.ui.time.MessageTimes
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** History: the list, and a saved check's page, in their states. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = App::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HistoryShotsTest {
    private val app = RuntimeEnvironment.getApplication() as App
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val models = ViewModelStore()
    private var made = 0

    private fun <T : ViewModel> keep(model: T): T = model.also { models.put("${made++}", it) }

    @Before fun install() {
        // A saved change offers to go in the phrasebook, which is read off the main thread.
        PhrasebookStore.of(app).load()
        for ((name, label) in listOf(WHATSAPP to "WhatsApp", GMAIL to "Gmail")) {
            shadowOf(app.packageManager).installPackage(PackageInfo().apply {
                packageName = name
                applicationInfo = ApplicationInfo().apply { packageName = name; nonLocalizedLabel = label }
            })
        }
    }

    @After fun close() {
        models.clear()
        scope.cancel()
    }

    // The list.

    /** Saved checks: newest first, over three days, from two apps and Chat, ending in every way a check can. */
    private val messages = listOf(
        row(0, "Ens veiem demà a les nou?", WHATSAPP, fixes = 2, rewordings = 1, taken = 2),
        row(35, "Me puedes mandar el informe cuando lo tienes?", GMAIL, language = "es", fixes = 1, outcome = Outcome.Copied),
        row(90, "Ayer yo fui al cine con mis amigo", null, language = "es", origin = Origin.Chat, fixes = 2, taken = 1),
        row(1_500, "Bon dia! Com estàs amb la pluja?", WHATSAPP, detected = true),
        row(1_560, "Could you look at this before the meeting tomorrow? It should not take more than ten minutes, I think.",
            GMAIL, language = "en", detected = true, rewordings = 1),
        row(1_600, "asdf qwer", WHATSAPP, language = null, status = Verdict.Status.Unclear),
        row(1_640, "Bonjour tout le monde", null, status = Verdict.Status.WrongLanguage),
        row(2_900, "Una frase sense connexió", WHATSAPP, outcome = Outcome.Failed, status = null),
        row(2_950, "Una frase a mitges", GMAIL, outcome = Outcome.Abandoned, status = null),
        row(2_990, "Sense resultat", null, origin = Origin.Chat, status = null),
    )

    private fun row(
        minutesBefore: Long, text: String, app: String?, language: String? = "ca", detected: Boolean = false,
        origin: Origin = Origin.Menu, outcome: Outcome = Outcome.Applied, status: Verdict.Status? = Verdict.Status.Ok,
        fixes: Int = 0, rewordings: Int = 0, taken: Int = 0,
    ) = SessionSummary("row$minutesBefore", NOON - minutesBefore * 60_000, origin, app, text, outcome, fixes, rewordings, taken,
        status, requestedLanguage = language.takeUnless { detected }, targetLanguage = language)

    /** History as [first] gives it, then, near the end of the list, [more]. */
    private open inner class Saved(
        private val first: suspend () -> HistoryPage?,
        private val more: suspend () -> HistoryPage? = { null },
        private val deletes: Boolean = true,
    ) : HistoryStore by SqliteHistoryStore(app, "unused") {
        override fun revisions(): Flow<Long> = flowOf(0L)
        override suspend fun page(before: HistoryCursor?, limit: Int): HistoryPage? = if (before == null) first() else more()
        override suspend fun delete(id: String) = deletes
    }

    /** [stall] keeps the list as it is: what comes next waits for the chats' names. */
    private class Shown(val history: HistoryViewModel, val settings: SettingsViewModel, val stall: () -> Unit)

    private fun list(
        name: String,
        store: HistoryStore = Saved({ HistoryPage(messages, null) }),
        height: Int = 1100,
        historyOn: Boolean = true,
        language: () -> String? = { null },
        /** How many checks are kept, for the card at the end; it isn't there without any. */
        kept: Int = 0,
        loads: Boolean = true,
        before: (Shown) -> Unit = {},
        after: OwnComposition.(Shown) -> Unit = {},
    ) {
        repeat(kept) { index ->
            val detail = recording("Un missatge", at = NOON - index * 86_400_000L, id = "kept$index").close(NOON, "Un missatge nou")
            runBlocking { app.history.close(detail.session, detail.suggestions) }
        }
        val shown = PerTheme {
            val chats = mapOf("row90" to ChatThreadInfo("c1", "Weekend plans", null, "es", messages = 3, corrected = 1))
            val stalled = AtomicBoolean()
            Shown(
                keep(HistoryViewModel(app, store, threads = { if (stalled.get()) awaitCancellation() else chats })),
                keep(SettingsViewModel(app, settingsIo = Dispatchers.Unconfined, keyStatus = { KeyStatus.None })),
                stall = { stalled.set(true) },
            ).also {
                scope.launch { it.settings.history.collect {} }
                until("the number of checks kept") { it.settings.history.value?.count == kept }
                it.history.showHistory(25)
                if (loads) until("the list") { it.history.historyList.value.run { rows.isNotEmpty() || !loading } }
                before(it)
            }
        }
        ScreenShots.draw(name, height, after = { it.after(shown.now) }) {
            val now = shown.take()
            HistoryScreen(now.history, now.settings, historyOn, onOpen = {}, onOpenSettings = {}, language = language())
        }
    }

    @Test fun empty() = list("history-empty", Saved({ HistoryPage(emptyList(), null) }), PHONE)

    @Test fun emptyAndOff() = list("history-empty-off", Saved({ HistoryPage(emptyList(), null) }), PHONE, historyOn = false)

    @Test fun loading() = list("history-loading", Saved({ awaitCancellation() }), PHONE, loads = false)

    @Test fun loadFailed() = list("history-load-failed", Saved({ null }), PHONE, kept = 2)

    @Test fun everyMessage() = list("history-list", height = 1500, kept = 12)

    @Test fun off() = list("history-list-off", height = PHONE, historyOn = false)

    @Test fun oneLanguage() = list("history-list-language", language = { "es" }, height = PHONE)

    @Test fun nothingInTheLanguage() = list("history-list-language-empty", language = { "fr" }, height = PHONE, kept = 1)

    @Test fun sourceMenu() = list("history-source-menu", height = PHONE) {
        press(ALL_SOURCES)
        showWindows()
    }

    @Test fun oneApp() = list("history-source-app", height = PHONE) {
        press(ALL_SOURCES)
        press("Gmail")
    }

    @Test fun chatOnly() = list("history-source-chat", height = PHONE) {
        press(ALL_SOURCES)
        press("Chat")
    }

    @Test fun nothingFromTheApp() {
        var language by mutableStateOf<String?>(null)
        list("history-source-empty", height = PHONE, language = { language }, before = { language = null }) {
            language = null
            settle(40)
            press(ALL_SOURCES)
            press("WhatsApp")
            language = "es"
        }
    }

    /** A list with more to load, which [more] answers. The screen asks for it by itself. */
    private fun longList(name: String, more: suspend () -> HistoryPage?, before: (Shown) -> Unit) =
        list(name, Saved({ HistoryPage(messages, HistoryCursor(1, "row2990")) }, more), height = 1300, before = before)

    @Test fun moreToLoad() = longList("history-more", { awaitCancellation() }) { it.stall() }

    // Loaded before the screen asks: the list hears of it from another thread, at no certain frame.

    @Test fun loadingMore() = longList("history-more-loading", { awaitCancellation() }) {
        it.history.loadMore()
        until("more to be loading") { it.history.historyList.value.loading }
    }

    @Test fun loadingMoreFailed() = longList("history-more-failed", { null }) {
        it.history.loadMore()
        until("loading more to fail") { it.history.historyList.value.failed }
    }

    @Test fun deleted() = list("history-deleted", height = PHONE) {
        it.history.delete("row35")
        until("the row to go") { it.history.historyList.value.rows.none { row -> row.key == "row35" } }
    }

    @Test fun deletionIncomplete() = list("history-delete-incomplete", Saved({ HistoryPage(messages, null) }, deletes = false), PHONE,
        before = {
            it.history.delete("row35")
            it.history.commitDelete("row35")
            until("the deletion to fail") { it.history.failedDeletes.value.isNotEmpty() }
            until("the row to go") { it.history.historyList.value.rows.none { row -> row.key == "row35" } }
        })

    @Test fun swiping() = list("history-swipe", height = PHONE) { _ ->
        // Held part of the way, so the Delete behind the row shows.
        val start = SystemClock.uptimeMillis()
        for (step in 0..12) {
            val event = MotionEvent.obtain(start, start + step * 16L, if (step == 0) MotionEvent.ACTION_DOWN else MotionEvent.ACTION_MOVE,
                960f - step * 40, 450f, 0).apply { source = InputDevice.SOURCE_TOUCHSCREEN }
            view.dispatchTouchEvent(event)
            event.recycle()
            settle(1)
        }
    }

    @Test fun deleteAllDialog() = list("history-delete-all-dialog", Saved({ HistoryPage(messages.take(3), null) }), PHONE, kept = 3) {
        press("Delete all")
        showWindows()
    }

    @Test fun exporting() {
        // Exports are written one at a time: one that never ends keeps this one waiting.
        scope.launch { app.exports.write(LocalDate.of(2024, 3, 3)) { awaitCancellation() } }
        list("history-exporting", Saved({ HistoryPage(messages.take(3), null) }), PHONE, kept = 3) { press("Export") }
    }

    // A saved check's page.

    private val settings = SessionSettings("English", "moderate", "both", "gemini", "m", "p")

    private fun recording(text: String, at: Long = NOON, id: String = "check", origin: Origin = Origin.Menu, app: String? = WHATSAPP,
        language: String? = "es"): SessionRecording {
        var next = 0
        return SessionRecording(text, SessionContext(Opening(origin, app, language, settings), "1", "device"), at,
            newId = { if (next++ == 0) id else "$id-$next" })
    }

    private fun reviewed(raw: String, text: String = CINEMA) =
        interpret(text, Prompt("", "{}").parseVerdict(raw)) as CheckResult.Reviewed

    /** A check of [CINEMA] that found two fixes and a rewording, up to its last answer. */
    private fun cinema(origin: Origin = Origin.Menu, app: String? = WHATSAPP, language: String? = "es", raw: String = CINEMA_JSON,
        settled: List<Settled> = emptyList()): Pair<SessionRecording, Revision> {
        val answer = reviewed(raw)
        return recording(CINEMA, origin = origin, app = app, language = language).also {
            it.attempt(NOON + 2_000, settled, raw, null, null, answer.revision, answer.meaning, Verdict.Status.Ok)
        } to answer.revision
    }

    private fun accepted(origin: Origin = Origin.Menu, app: String? = WHATSAPP, language: String? = "es", raw: String = CINEMA_JSON,
        settled: List<Settled> = emptyList()): SessionDetail {
        val (recording, revision) = cinema(origin, app, language, raw, settled)
        val after = revision.accept(revision.edits.first { it.kind == EditKind.Fix }.id)
        recording.changed(after)
        return recording.close(NOON + 9_000, after.workingText)
    }

    private fun page(
        name: String,
        detail: SessionDetailResult?,
        height: Int = 1100,
        chat: ChatThreadInfo? = null,
        time: MessageTime? = null,
        delete: suspend () -> Boolean = { true },
        after: OwnComposition.(SessionViewModel) -> Unit = {},
    ) {
        val history = object : HistoryStore by SqliteHistoryStore(app, "unused") {
            override suspend fun detail(id: String): SessionDetailResult = detail ?: awaitCancellation()
            override suspend fun delete(id: String) = delete()
        }
        val shown = PerTheme {
            keep(SessionViewModel(history, { Prompt("", "{}") }, AppLabels(app.packageManager), scope, {}, chatOf = { chat })).also {
                it.load("check")
                if (detail != null) until("the check") { it.page != SessionPage.Loading }
            }
        }
        ScreenShots.draw(name, height, after = { it.after(shown.now) }) {
            CompositionLocalProvider(LocalMessageTimes provides MessageTimes { time }) {
                SessionScreen(shown.take(), onDeleted = {}, onOpenConversation = {})
            }
        }
    }

    private fun page(name: String, detail: SessionDetail, height: Int = 1100, chat: ChatThreadInfo? = null, time: MessageTime? = null,
        delete: suspend () -> Boolean = { true }, after: OwnComposition.(SessionViewModel) -> Unit = {}) =
        page(name, SessionDetailResult.Found(detail), height, chat, time, delete, after)

    @Test fun pageLoading() = page("history-check-loading", null as SessionDetailResult?, PHONE)

    @Test fun pageMissing() = page("history-check-missing", SessionDetailResult.Missing, PHONE)

    @Test fun pageFailed() = page("history-check-failed", SessionDetailResult.Failed, PHONE)

    @Test fun pageAccepted() = page("history-check-accepted", accepted(),
        time = MessageTime(80_000, writingEstimated = false, reviewMs = 35_000))

    @Test fun pageFixOpen() = page("history-check-fix-open", accepted(), 1400) { act("Why amigo") }

    @Test fun pageRewordingOpen() = page("history-check-rewording-open", accepted(), 1400) { act("Why al cine") }

    @Test fun pageMeaningOpen() = page("history-check-meaning-open",
        accepted(settled = listOf(Settled("When", "Yesterday evening"), Settled.meaning("We watched a film together."))), 1800) {
        press("Meaning")
    }

    @Test fun pageCopied() = page("history-check-copied", cinema().first.run { copied(EditKind.Fix); close(NOON + 9_000, null) })

    @Test fun pageClosed() = page("history-check-nothing-accepted", cinema().first.close(NOON + 9_000, null))

    @Test fun pageAsWritten() = page("history-check-as-written", recording("Bon dia a tothom", language = "ca").run {
        val clean = """{"status":"ok","language":"Catalan","has_errors":false,"corrected":"Bon dia a tothom"}"""
        val answer = reviewed(clean, "Bon dia a tothom")
        attempt(NOON + 2_000, emptyList(), clean, null, null, answer.revision, null, Verdict.Status.Ok)
        close(NOON + 9_000, "Bon dia a tothom", asWritten = true)
    }, PHONE)

    @Test fun pageAbandoned() = accepted().let {
        page("history-check-abandoned", it.copy(session = it.session.copy(outcome = Outcome.Abandoned, finalText = null)))
    }

    @Test fun pageAttemptFailed() = page("history-check-attempt-failed", recording("Una frase", language = null, app = null).run {
        attempt(NOON + 2_000, emptyList(), null, CheckFailure.Reason.Offline.token, null, null, null)
        close(NOON + 9_000, null)
    }, PHONE)

    @Test fun pageUnclear() = page("history-check-unclear", recording("asdf qwer", language = null).run {
        attempt(NOON + 2_000, emptyList(), """{"status":"unclear"}""", null, null, null, null, Verdict.Status.Unclear)
        close(NOON + 9_000, null)
    }, PHONE)

    @Test fun pageWrongLanguage() = page("history-check-wrong-language", recording("Bonjour tout le monde", language = "ca").run {
        attempt(NOON + 2_000, emptyList(), """{"status":"wrong_language","language":"French"}""", null, null, null, null,
            Verdict.Status.WrongLanguage)
        close(NOON + 9_000, null)
    }, PHONE)

    @Test fun pageFromChat() = page("history-check-chat", accepted(Origin.Chat, app = null),
        chat = ChatThreadInfo("c1", "Weekend plans", null, "es", messages = 3, corrected = 1),
        time = MessageTime(40_000, writingEstimated = true, reviewMs = 35_000))

    @Test fun pageFromADeletedChat() = page("history-check-chat-gone", accepted(Origin.Chat, app = null, language = null))

    /** Rows whose places no longer fit the text are listed instead of drawn in it. */
    private fun damaged() = accepted().let { detail ->
        val rows = detail.suggestions.mapIndexed { index, row ->
            row.copy(start = -20, end = 999, fromText = if (index == 1) "" else row.fromText,
                decision = listOf(Decision.Accepted, Decision.Ignored, Decision.Retired)[index % 3])
        }
        detail.copy(suggestions = rows + rows.first().copy(id = "removed", toText = "", why = null, decision = Decision.Copied))
    }

    @Test fun pageListed() = page("history-check-listed", damaged())

    @Test fun pageListedOpen() = page("history-check-listed-open", damaged(), 1400) { press("Remove yo") }

    @Test fun pageDeleteDialog() = page("history-check-delete-dialog", accepted()) {
        press("Delete this check")
        showWindows()
    }

    @Test fun pageDeleting() = page("history-check-deleting", accepted(), delete = { awaitCancellation() }) { it.delete() }

    @Test fun pageDeleteFailed() = page("history-check-delete-failed", accepted(), delete = { false }) {
        it.delete()
        until("the deletion to fail") { it.deletion == SessionDeletion.Failed }
    }

    private companion object {
        /** March 3, 2024: another year than today's, so a date is always written the same. */
        const val NOON = 1_709_467_200_000L
        const val WHATSAPP = "com.whatsapp"
        const val GMAIL = "com.google.android.gm"
        const val ALL_SOURCES = "Show messages from: All sources"
        const val CINEMA = "Ayer yo fui al cine con mis amigo"
        const val CINEMA_JSON = """{"status":"ok","language":"Spanish","has_errors":true,
            "meaning":"You went to the cinema with your friends yesterday.",
            "corrected":"Ayer fui al cine con mis amigos",
            "fixes":[{"from":"yo fui","to":"fui","why":"Spanish leaves the subject out when the verb already says it.","confidence":9,"impact":4},
                {"from":"amigo","to":"amigos","why":"Plural, to agree with mis.","confidence":10,"impact":7}],
            "more_natural":true,"natural":"Ayer fui a ver una película con mis amigos",
            "natural_changes":[{"from":"al cine","to":"a ver una película","why":"It says what you did there.","confidence":6,"impact":3}],
            "assumptions":[{"about":"When","assumed":"Yesterday"},{"about":"Who","assumed":"Several friends"}],
            "landing":{"overall":"could_land_differently","summary":"Friendly and plain.","warmth":4,"directness":3,"formality":2,
                "drivers":["mis amigo"],"notes":["Nothing says how it was."]}}"""
    }
}
