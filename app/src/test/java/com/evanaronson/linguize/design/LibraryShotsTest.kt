package com.evanaronson.linguize.design

import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import com.evanaronson.linguize.App
import com.evanaronson.linguize.core.AppRule
import com.evanaronson.linguize.core.Judgments
import com.evanaronson.linguize.core.Language
import com.evanaronson.linguize.core.WritingRegister
import com.evanaronson.linguize.core.memory.Fact
import com.evanaronson.linguize.core.memory.FactCategory
import com.evanaronson.linguize.core.teachme.Lesson
import com.evanaronson.linguize.core.teachme.LessonTopic
import com.evanaronson.linguize.data.appvoice.SharedPreferencesAppRules
import com.evanaronson.linguize.data.memory.MemoryStore
import com.evanaronson.linguize.data.phrasebook.PhraseDraft
import com.evanaronson.linguize.data.phrasebook.PhraseSource
import com.evanaronson.linguize.data.phrasebook.PhrasebookStore
import com.evanaronson.linguize.design.ScreenShots.PHONE
import com.evanaronson.linguize.design.ShotTools.PerTheme
import com.evanaronson.linguize.design.ShotTools.press
import com.evanaronson.linguize.design.ShotTools.showWindows
import com.evanaronson.linguize.design.ShotTools.type
import com.evanaronson.linguize.design.ShotTools.until
import com.evanaronson.linguize.design.ShotTools.untilShown
import com.evanaronson.linguize.history.HistoryStore
import com.evanaronson.linguize.history.Origin
import com.evanaronson.linguize.history.SessionSummary
import com.evanaronson.linguize.history.SqliteHistoryStore
import com.evanaronson.linguize.history.patterns.PatternFixtures.check
import com.evanaronson.linguize.llm.CheckFailure
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.appvoice.AppVoiceChip
import com.evanaronson.linguize.ui.appvoice.AppVoiceListScreen
import com.evanaronson.linguize.ui.appvoice.AppVoiceRuleScreen
import com.evanaronson.linguize.ui.appvoice.AppVoiceSettingsViewModel
import com.evanaronson.linguize.ui.appvoice.CardVoiceViewModel
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.memory.MemoryScreen
import com.evanaronson.linguize.ui.memory.MemoryViewModel
import com.evanaronson.linguize.ui.phrasebook.PhrasebookScreen
import com.evanaronson.linguize.ui.phrasebook.PhrasebookViewModel
import com.evanaronson.linguize.ui.phrasebook.SavePhraseButton
import com.evanaronson.linguize.ui.teachme.LessonController
import com.evanaronson.linguize.ui.teachme.SAMPLE_LESSON
import com.evanaronson.linguize.ui.teachme.TeachMeContent
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** What Linguize keeps for the writer: Phrasebook, memory, lessons and per-app voice. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = App::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LibraryShotsTest {
    @get:Rule val folder = TemporaryFolder()

    private val app = RuntimeEnvironment.getApplication() as App
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val models = ViewModelStore()
    private var made = 0

    private fun <T : ViewModel> keep(model: T): T = model.also { models.put("${made++}", it) }

    @Before fun install() {
        shadowOf(app.packageManager).installPackage(PackageInfo().apply {
            packageName = WHATSAPP
            applicationInfo = ApplicationInfo().apply { packageName = WHATSAPP; nonLocalizedLabel = "WhatsApp" }
        })
    }

    @After fun close() {
        models.clear()
        scope.cancel()
    }

    /** From now on [file] can't be written: its temporary copy is in the way. */
    private fun block(file: File) {
        val blocked = File(file.parentFile, "${file.name}.tmp")
        check(blocked.mkdir() && File(blocked, "keep").createNewFile())
    }

    // Phrasebook.

    private class Phrases(val file: File, val model: PhrasebookViewModel)

    private val phrases = listOf(
        PhraseDraft("fins ara", language = "ca", meaning = "See you soon"),
        PhraseDraft("ça marche", replaced = "ça va bien", language = "fr", source = PhraseSource.Rewording),
        PhraseDraft("a hunch", source = PhraseSource.Manual),
        PhraseDraft("me va bien", replaced = "está bien para mí", meaning = "That works for me: how a plan is accepted", language = "es",
            source = PhraseSource.Rewording, app = WHATSAPP, sessionId = "check"),
        PhraseDraft("estàs", replaced = "estas", meaning = "The verb takes an accent.", language = "ca", source = PhraseSource.Fix, sessionId = "check"),
    )

    private fun phrasebook(
        name: String,
        saved: List<PhraseDraft> = phrases,
        height: Int = PHONE,
        language: String? = null,
        prepare: Phrases.() -> Unit = {},
        after: OwnComposition.(Phrases) -> Unit = {},
    ) {
        val shown = PerTheme {
            var days = 0
            val file = File(folder.newFolder(), "phrases.json")
            val store = PhrasebookStore(file, clock = { MARCH_3 + days++ * DAY }, newId = { "phrase$days" })
            saved.forEach(store::save)
            Phrases(file, keep(PhrasebookViewModel(store, Dispatchers.Unconfined))).apply(prepare)
        }
        val named = saved.any { it.app != null && (language == null || it.language == language) }
        ScreenShots.draw(name, height, after = {
            // The app's name is looked up off the main thread.
            if (named) it.untilShown("From a rewording, WhatsApp")
            it.after(shown.now)
        }) { PhrasebookScreen(shown.take().model, language, onOpenCheck = {}) }
    }

    @Test fun phrasebookEmpty() = phrasebook("phrasebook-empty", emptyList())

    @Test fun phrasebookList() = phrasebook("phrasebook-list", height = 1100)

    @Test fun phrasebookInOneLanguage() = phrasebook("phrasebook-language", language = "ca")

    @Test fun phraseOpen() = phrasebook("phrasebook-open", height = 1100) { press("me va bien") }

    @Test fun phraseOpenAddedByHand() = phrasebook("phrasebook-open-manual") { press("fins ara") }

    @Test fun phraseSearch() = phrasebook("phrasebook-search", phrases.filter { it.app == null }) { type("esta") }

    @Test fun phraseSearchWithoutResults() = phrasebook("phrasebook-search-none", phrases.filter { it.app == null }) { type("zzz") }

    @Test fun phraseAdding() = phrasebook("phrasebook-adding", emptyList(), 900) { press("Add phrase") }

    @Test fun phraseAdded() = phrasebook("phrasebook-adding-filled", height = 1500) {
        press("Add phrase")
        type("ens veiem", field = 1)
        type("fins després", field = 2)
        type("See you", field = 3)
        press("Spanish")
    }

    @Test fun phraseSaveFailed() = phrasebook("phrasebook-save-failed", emptyList(), 1000) {
        press("Add phrase")
        type("ens veiem")
        block(it.file)
        press("Save phrase")
    }

    @Test fun phraseDeleteFailed() = phrasebook("phrasebook-delete-failed", prepare = { block(file); model.delete("phrase1") })

    @Test fun phraseRestoreFailed() = phrasebook("phrasebook-restore-failed", prepare = {
        model.delete("phrase1")
        block(file)
        model.undoDelete()
    })

    @Test fun phraseDeleted() = phrasebook("phrasebook-deleted") { it.model.delete("phrase1") }

    @Test fun phrasebookLoadFailed() {
        val model = keep(PhrasebookViewModel(PhrasebookStore(folder.newFolder()), Dispatchers.Unconfined))
        ScreenShots.draw("phrasebook-load-failed") { PhrasebookScreen(model, null, onOpenCheck = {}) }
    }

    @Test fun savePhraseButtons() {
        val store = PhrasebookStore.of(app)
        val saved = PhraseDraft("a phrase only this test saves")
        val kept = checkNotNull(store.save(saved))
        try {
            ScreenShots.draw("phrasebook-save-buttons", height = 200) {
                ScreenColumn {
                    SectionHeader("Not saved, saved")
                    SectionCard { Row { SavePhraseButton(PhraseDraft("not saved")); SavePhraseButton(saved) } }
                }
            }
        } finally {
            store.delete(kept.id)
        }
    }

    // What Linguize knows.

    private class Memory(val file: File, val model: MemoryViewModel)

    private val facts = listOf(
        Fact("typed", "Moved to Barcelona for work last year", FactCategory.About, createdAt = MARCH_3, byWriter = true),
        Fact("edited", "Has a dog called Trufa", FactCategory.About, createdAt = MARCH_3 + 1, updatedAt = MARCH_3 + DAY, byWriter = true),
        Fact("chat", "Writes to Marta, a neighbour, about the building", FactCategory.People, listOf("chat:1"), MARCH_3),
        Fact("chat-edited", "The landlord is Mr. Puig", FactCategory.People, listOf("chat:1"), MARCH_3 + 1, MARCH_3 + DAY, byWriter = true),
        Fact("chats", "Taking the B2 Catalan exam in June", FactCategory.Goals, listOf("chat:1", "chat:2"), MARCH_3),
        Fact("chats-edited", "Wants to sound less formal", FactCategory.Goals, listOf("chat:1", "chat:2"), MARCH_3 + 1, MARCH_3 + DAY, byWriter = true),
        Fact("check", "Prefers short sentences", FactCategory.Preferences, listOf("check:1"), MARCH_3),
        Fact("check-edited", "Signs with first name only", FactCategory.Preferences, listOf("check:1"), MARCH_3 + 1, MARCH_3 + DAY, byWriter = true),
    )

    private fun memory(
        name: String,
        facts: List<Fact> = this.facts.take(3),
        on: Boolean = true,
        height: Int = PHONE,
        prepare: Memory.() -> Unit = {},
        after: OwnComposition.(Memory) -> Unit = {},
    ) {
        val shown = PerTheme {
            val file = File(folder.newFolder(), "memory.json")
            val store = MemoryStore(file, clock = { MARCH_3 }, newId = { "new" })
            store.update { state, _, _ ->
                state.copy(enabled = on, facts = facts, sources = mapOf("chat:1" to MARCH_3, "chat:2" to MARCH_3 + DAY, "check:1" to MARCH_3))
            }
            Memory(file, keep(MemoryViewModel(store, Dispatchers.Unconfined))).apply(prepare)
        }
        ScreenShots.draw(name, height, after = { it.after(shown.now) }) { MemoryScreen(shown.take().model) }
    }

    @Test fun memoryEmpty() = memory("memory-empty", emptyList())

    @Test fun memoryOff() = memory("memory-off", on = false)

    @Test fun memoryList() = memory("memory-list", facts, height = 1400)

    @Test fun factOpen() = memory("memory-open") { press("Has a dog") }

    @Test fun factEditing() = memory("memory-editing", height = 1200) {
        press("Has a dog")
        press("Edit")
    }

    @Test fun factAdding() = memory("memory-adding", emptyList()) { press("Add note") }

    @Test fun factAddingFilled() = memory("memory-adding-filled", height = 1300) {
        press("Add note")
        type("Learning to cook")
        press("Preferences")
    }

    @Test fun factSaveFailed() = memory("memory-editor-failed", emptyList(), height = 900) {
        press("Add note")
        type("Learning to cook")
        block(it.file)
        press("Save")
    }

    @Test fun memoryChangeFailed() = memory("memory-save-failed", height = 900, prepare = { block(file); model.setEnabled(false) })

    @Test fun factRestoreFailed() = memory("memory-restore-failed", prepare = {
        model.delete("typed")
        block(file)
        model.undoDelete()
    })

    @Test fun factDeleted() = memory("memory-deleted") { it.model.delete("typed") }

    @Test fun memoryForgetDialog() = memory("memory-forget-dialog") {
        press("Forget everything")
        showWindows()
    }

    @Test fun memoryLoadFailed() {
        val model = keep(MemoryViewModel(MemoryStore(folder.newFolder()), Dispatchers.Unconfined))
        ScreenShots.draw("memory-load-failed") { MemoryScreen(model) }
    }

    // Teach me.

    private fun lesson(name: String, height: Int = PHONE, teach: suspend () -> Lesson = { SAMPLE_LESSON }, open: Boolean = true,
        then: LessonController.() -> Unit = {}) {
        val topic = LessonTopic("podré", "vaig poder", "Past, not future.")
        val shown = PerTheme { LessonController(topic, scope) { teach() }.apply { if (open) open(); then() } }
        ScreenShots.draw("lesson-$name", height) {
            ScreenColumn {
                Spacer(Modifier.height(16.dp))
                SectionCard { TeachMeContent(shown.take()) }
            }
        }
    }

    @Test fun lessonClosed() = lesson("closed", 200, open = false)

    @Test fun lessonLoading() = lesson("loading", 300, teach = { awaitCancellation() })

    @Test fun lessonFailed() = lesson("failed", 400, teach = { throw CheckFailure(CheckFailure.Reason.Offline) })

    @Test fun lessonFailedWithAMessage() = lesson("failed-message", 400,
        teach = { throw CheckFailure(CheckFailure.Reason.BadKey, userMessage = CheckFailure.Message.InvalidKey) })

    @Test fun lessonReady() = lesson("ready", 1100)

    @Test fun lessonHalfAnswered() = lesson("half-answered", 1100) { choose(0, 1) }

    @Test fun lessonFinished() = lesson("finished", 1200) { choose(0, 0); choose(1, 0) }

    // Per-app voice.

    private val rules = SharedPreferencesAppRules(app)

    private fun voice(
        recent: List<String> = emptyList(),
        messaging: List<String> = emptyList(),
        saved: List<AppRule> = emptyList(),
    ): PerTheme<AppVoiceSettingsViewModel> {
        saved.forEach(rules::save)
        val names = mapOf(WHATSAPP to "WhatsApp", "com.google.android.gm" to "Gmail", "org.telegram.messenger" to "Telegram", "com.example.notes" to "Notepad")
        val history = object : HistoryStore by SqliteHistoryStore(app, "unused") {
            override fun recent(limit: Int): Flow<List<SessionSummary>> = flowOf(recent.mapIndexed { index, app ->
                SessionSummary("s$index", startedAt = MARCH_3, origin = Origin.Menu, hostApp = app, text = "", outcome = null,
                    fixes = 0, rewordings = 0, taken = 0)
            })
        }
        return PerTheme {
            keep(AppVoiceSettingsViewModel(rules, history, "own", names::get, messaging)).also { until("the apps") { it.entries != null } }
        }
    }

    private val rule = AppRule(WHATSAPP, Language.Catalan, WritingRegister.Casual, Judgments.FixOnly)

    @Test fun appVoiceEmpty() = voice().let { voice -> ScreenShots.draw("app-voice-empty") { AppVoiceListScreen(voice.take()) {} } }

    private fun appsWithRules() = voice(listOf("com.example.notes", "com.unknown"), listOf("org.telegram.messenger"),
        listOf(rule, AppRule("com.google.android.gm", register = WritingRegister.Formal)))

    @Test fun appVoiceList() = appsWithRules().let { voice -> ScreenShots.draw("app-voice-list") { AppVoiceListScreen(voice.take()) {} } }

    @Test fun appVoiceResetDialog() = appsWithRules().let { voice ->
        ScreenShots.draw("app-voice-reset-dialog", after = { it.press("Reset all rules"); it.showWindows() }) { AppVoiceListScreen(voice.take()) {} }
    }

    @Test fun appVoiceWithoutARule() = voice(listOf(WHATSAPP)).let { voice ->
        ScreenShots.draw("app-voice-page", height = 1200) { AppVoiceRuleScreen(voice.take(), WHATSAPP) }
    }

    @Test fun appVoiceWithARule() = voice(saved = listOf(rule)).let { voice ->
        ScreenShots.draw("app-voice-page-rule", height = 1200) { AppVoiceRuleScreen(voice.take(), WHATSAPP) }
    }

    /** A card's voice chip, for text from WhatsApp, which has a rule. */
    private fun chip(name: String, choose: CardVoiceViewModel.() -> Unit = {}, after: OwnComposition.() -> Unit = {}) {
        rules.save(rule)
        val shown = PerTheme {
            keep(CardVoiceViewModel(rules) { "WhatsApp" }).also {
                it.start(WHATSAPP, null)
                until("the app's name") { it.appName != null }
                it.choose()
            }
        }
        ScreenShots.draw("app-voice-chip-$name", height = 600, after = { it.after() }) {
            ScreenColumn {
                Spacer(Modifier.height(16.dp))
                SectionCard { AppVoiceChip(shown.take(), onChanged = {}) }
            }
        }
    }

    @Test fun chipWithTheRule() = chip("rule")

    @Test fun chipForThisCheck() = chip("this-check", { chooseRegister(WritingRegister.Formal) })

    @Test fun chipMenu() = chip("menu") { press("Casual, WhatsApp rule") }

    @Test fun chipMenuForThisCheck() = chip("menu-this-check", { chooseRegister(WritingRegister.Formal) }) { press("Formal, this check") }

    private companion object {
        /** March 3, 2024: another year than today's, so a date is always written the same. */
        const val MARCH_3 = 1_709_467_200_000L
        const val DAY = 86_400_000L
        const val WHATSAPP = "com.whatsapp"
    }
}
