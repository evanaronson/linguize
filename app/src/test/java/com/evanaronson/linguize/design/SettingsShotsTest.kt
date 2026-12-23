package com.evanaronson.linguize.design

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import com.evanaronson.linguize.App
import com.evanaronson.linguize.core.AppRule
import com.evanaronson.linguize.core.Language
import com.evanaronson.linguize.core.WritingProfile
import com.evanaronson.linguize.core.WritingRegister
import com.evanaronson.linguize.core.language.MyLanguages
import com.evanaronson.linguize.core.memory.FactCategory
import com.evanaronson.linguize.data.KeyStatus
import com.evanaronson.linguize.data.MenuEntry
import com.evanaronson.linguize.data.appvoice.SharedPreferencesAppRules
import com.evanaronson.linguize.data.lab.TypeToAcceptPreferences
import com.evanaronson.linguize.data.language.LanguageChoice
import com.evanaronson.linguize.data.language.LanguageList
import com.evanaronson.linguize.design.ScreenShots.PHONE
import com.evanaronson.linguize.history.SqliteHistoryStore
import com.evanaronson.linguize.llm.CheckFailure
import com.evanaronson.linguize.llm.Provider
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.appvoice.AppVoiceSettingsRow
import com.evanaronson.linguize.ui.appvoice.AppVoiceSettingsViewModel
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.language.AppLanguage
import com.evanaronson.linguize.ui.language.LanguagesScreen
import com.evanaronson.linguize.ui.language.LanguagesSettingsRow
import com.evanaronson.linguize.ui.memory.MemorySettingsRow
import com.evanaronson.linguize.ui.settings.AboutSection
import com.evanaronson.linguize.ui.settings.HistoryDataCard
import com.evanaronson.linguize.ui.settings.ModelCard
import com.evanaronson.linguize.ui.settings.ModelList
import com.evanaronson.linguize.ui.settings.ModelPage
import com.evanaronson.linguize.ui.settings.ModelTest
import com.evanaronson.linguize.ui.settings.OpenSourceNoticesScreen
import com.evanaronson.linguize.ui.settings.SettingsChoiceScreen
import com.evanaronson.linguize.ui.settings.SettingsPage
import com.evanaronson.linguize.ui.settings.SettingsScreen
import com.evanaronson.linguize.ui.settings.SettingsState
import com.evanaronson.linguize.ui.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Settings, the pages it opens, and Languages. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = App::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsShotsTest {
    private val app = RuntimeEnvironment.getApplication() as App
    private val models = ViewModelStore()
    private var made = 0

    private fun <T : ViewModel> keep(model: T): T = model.also { models.put("${made++}", it) }

    @After fun close() = models.clear()

    /** Settings with [key] saved for Gemini, on this app's own preferences. */
    private fun settings(key: KeyStatus = KeyStatus.None) = keep(SettingsViewModel(app, settingsIo = Dispatchers.Unconfined,
        keyStatus = { if (it == Provider.Gemini) key else KeyStatus.None }, fetchModels = { MODELS }))

    /** The whole page, with every row the app adds to it. */
    private fun page(name: String, key: KeyStatus = KeyStatus.None, rules: List<AppRule> = emptyList(), facts: List<String> = emptyList(),
        remembers: Boolean = true, height: Int = 2000, windows: Int = 0, after: (OwnComposition) -> Unit = {}) {
        app.memoryStore.setEnabled(remembers)
        facts.forEach { app.memoryStore.add(it, FactCategory.About) }
        val appRules = SharedPreferencesAppRules(app).also { saved -> rules.forEach(saved::save) }
        val shown = PerTheme {
            val voice = keep(AppVoiceSettingsViewModel(appRules, SqliteHistoryStore(app, "unused"), app.packageName, { it }, emptyList()))
            until("the app rules") { voice.entries != null }
            settings(key) to voice
        }
        ScreenShots.draw(name, height, windows = windows, after = after) {
            val (settings, voice) = shown.take()
            val language = remember { languages(listOf("ca", "es")) }
            SettingsScreen(
                settings, onOpen = {},
                appVoiceRow = { AppVoiceSettingsRow(voice) {} },
                memoryRow = { MemorySettingsRow {} },
                onSetUpAccessibility = {},
                languagesRow = { LanguagesSettingsRow(language) {} },
                aboutSection = { AboutSection {} },
            )
        }
    }

    @Test fun firstRun() = page("settings-first-run")

    @Test fun setUp() {
        TypeToAcceptPreferences(app).enabled = true
        app.menu.setEnabled(MenuEntry.Catalan, true)
        app.menu.setEnabled(MenuEntry.Castilian, true)
        page("settings-set-up", KeyStatus.Saved("a1b2"),
            rules = listOf(AppRule("com.whatsapp", register = WritingRegister.Casual), AppRule("com.google.android.gm", register = WritingRegister.Formal)),
            facts = listOf("Lives in Barcelona", "Has a dog"))
    }

    @Test fun deleteKeyDialog() = page("settings-delete-key", KeyStatus.Saved("a1b2"), height = ScreenShots.PHONE, windows = 1,
        after = { it.press("Delete key") })

    @Test fun thingsOff() {
        app.settings.historyEnabled = false
        TypeToAcceptPreferences(app).run { enabled = true; vibrate = false; sound = true }
        page("settings-things-off", remembers = false)
    }

    @Test fun keyStates() {
        val drafted = settings().apply { setKeyDraft(Provider.Gemini, "a-draft-key") }
        val plain = settings()
        ScreenShots.draw("settings-key", height = 1900) {
            ScreenColumn {
                ModelCard(SettingsState(), plain) {}
                Spacer(Modifier.height(16.dp))
                ModelCard(SettingsState(provider = Provider.OpenAI), plain) {}
                Spacer(Modifier.height(16.dp))
                ModelCard(SettingsState(keys = mapOf(Provider.Gemini to KeyStatus.None), keySaveFailed = true), drafted) {}
                Spacer(Modifier.height(16.dp))
                ModelCard(SettingsState(keys = mapOf(Provider.Gemini to KeyStatus.Unreadable)), plain) {}
            }
        }
    }

    @Test fun connectionStates() {
        val settings = settings()
        val saved = SettingsState(keys = mapOf(Provider.Gemini to KeyStatus.Saved("a1b2")))
        ScreenShots.draw("settings-connection", height = 1900) {
            ScreenColumn {
                for (test in listOf(null, ModelTest.Testing, ModelTest.Works(1_340),
                    ModelTest.Failed(CheckFailure.Reason.Offline, null),
                    ModelTest.Failed(CheckFailure.Reason.BadKey, "API key not valid. Please pass a valid API key.", CheckFailure.Message.InvalidKey))) {
                    ModelCard(saved.copy(model = MODELS[1], modelTest = test), settings) {}
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    // The choice pages.

    @Test fun choicePages() {
        app.menu.setEnabled(MenuEntry.Catalan, true)
        for (page in SettingsPage.entries - SettingsPage.Model) {
            val shown = PerTheme { settings() }
            ScreenShots.draw("settings-page-${page.token}") { SettingsChoiceScreen(shown.take(), page) }
        }
    }

    private fun models(name: String, state: SettingsState) {
        val settings = settings()
        ScreenShots.draw("settings-page-model-$name") { ModelPage(state, settings) }
    }

    private val withKey = SettingsState(keys = mapOf(Provider.Gemini to KeyStatus.Saved("a1b2")))

    @Test fun modelsWithoutAKey() = models("no-key", SettingsState())

    @Test fun modelsLoading() = models("loading", withKey.copy(models = ModelList.Loading))

    @Test fun modelsFailed() = models("failed", withKey.copy(models = ModelList.Failed))

    @Test fun modelsLoaded() = models("loaded", withKey.copy(model = MODELS[1], models = ModelList.Loaded(MODELS)))

    @Test fun nothingToExport() {
        val shown = PerTheme { settings() }
        ScreenShots.draw("settings-history-data-none", height = 300) { ScreenColumn { HistoryDataCard(shown.take()) } }
    }

    @Test fun notices() = ScreenShots.draw("settings-notices", height = 1600, after = { it.await("Languages") }) {
        OpenSourceNoticesScreen()
    }

    // Languages.

    private class Codes(private var list: List<String>) : LanguageList {
        override val codes get() = list
        override fun add(code: String) = MyLanguages.add(list, code).also { list = it }
        override fun remove(code: String) = MyLanguages.remove(list, code).also { list = it }
        override fun move(code: String, index: Int) = MyLanguages.move(list, code, index).also { list = it }
    }

    private class Choice(override var current: String? = null) : LanguageChoice

    /** The writer's languages, read before they're drawn; [history] is what they've written in, most used first. */
    private fun languages(mine: List<String>, history: List<String> = emptyList()): AppLanguage {
        val profiles = listOf(WritingProfile.defaultFor(Language.Spanish).copy(variety = "Mexican"))
        return AppLanguage(Choice(), { profiles }, { history }, Codes(mine)).also { runBlocking { it.load() } }
    }

    private fun languages(name: String, mine: List<String>, history: List<String> = emptyList(), height: Int = PHONE, search: String? = null) =
        ScreenShots.draw(name, height, after = { compose -> search?.let { compose.type(it) } }) {
            LanguagesScreen(remember { languages(mine, history) })
        }

    @Test fun languages() = languages("languages", listOf("ca", "es", "fr"), listOf("es", "de", "pt"), height = 1600)

    @Test fun oneLanguage() = languages("languages-one", listOf("ca"))

    @Test fun languageSearch() = languages("languages-search", listOf("ca", "es"), search = "an")

    @Test fun languageSearchWithoutResults() = languages("languages-search-none", listOf("ca", "es"), search = "qqq")

    private companion object {
        val MODELS = listOf(Provider.Gemini.recommendedModel, "gemini-3.5-flash", "gemini-3.5-pro")
    }
}
