package com.evanaronson.linguize.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.App
import com.evanaronson.linguize.core.Language
import com.evanaronson.linguize.core.WritingProfile
import com.evanaronson.linguize.data.language.LanguageChoice
import com.evanaronson.linguize.data.language.LanguageList
import com.evanaronson.linguize.design.ShotTools.press
import com.evanaronson.linguize.design.ShotTools.showWindows
import com.evanaronson.linguize.ui.components.AppNavigation
import com.evanaronson.linguize.ui.components.ButtonKind
import com.evanaronson.linguize.ui.components.Chevron
import com.evanaronson.linguize.ui.components.ChoicePage
import com.evanaronson.linguize.ui.components.ClarifyLink
import com.evanaronson.linguize.ui.components.DisclosureChevron
import com.evanaronson.linguize.ui.components.EvidenceFailureNotice
import com.evanaronson.linguize.ui.components.FilterDropdown
import com.evanaronson.linguize.ui.components.FooterRow
import com.evanaronson.linguize.ui.components.LanguagePicker
import com.evanaronson.linguize.ui.components.LinguizeButton
import com.evanaronson.linguize.ui.components.ListRow
import com.evanaronson.linguize.ui.components.Quiet
import com.evanaronson.linguize.ui.components.RowDivider
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.TextBlock
import com.evanaronson.linguize.ui.components.TopBar
import com.evanaronson.linguize.ui.components.cardSegment
import com.evanaronson.linguize.ui.home.AccessibilitySetupScreen
import com.evanaronson.linguize.ui.home.AppTabs
import com.evanaronson.linguize.ui.home.Screen
import com.evanaronson.linguize.ui.language.AppLanguage
import com.evanaronson.linguize.ui.language.LanguageSwitch
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** What surrounds the screens: the bars, the language choices and the parts screens share. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = App::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomeShotsTest {
    @Test fun tabs() = ScreenShots.draw("home-tabs", height = 480) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { Screen.tabs.forEach { AppTabs(it) {} } }
    }

    @Test fun accessibilitySetup() = ScreenShots.draw("home-accessibility-setup") { AccessibilitySetupScreen() }

    @Test fun topBars() = ScreenShots.draw("home-top-bars", height = 560) {
        val selector: @Composable () -> Unit = { LanguageSwitch(remember { language("ca") }) {} }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (bar in listOf(
                TopBar.Root,
                TopBar.Page("Settings"),
                TopBar.Page("Note", languageSelector = true),
                TopBar.Page("Weekend plans", subtitle = "Spanish, with Marta"),
                TopBar.Page("A title much too long to fit on one line of a phone",
                    subtitle = "And a subtitle that is every bit as long as the title is", languageSelector = true),
            )) AppNavigation(bar, onBack = {}, backLabel = "Chat", onOpenSettings = {}, languageSelector = selector)
        }
    }

    // Choosing a language.

    private class Choice(override var current: String?) : LanguageChoice

    private class Codes(override val codes: List<String>) : LanguageList {
        override fun add(code: String) = codes
        override fun remove(code: String) = codes
        override fun move(code: String, index: Int) = codes
    }

    private fun language(current: String?, mine: List<String> = listOf("ca", "es", "fr")): AppLanguage {
        val profiles = listOf(WritingProfile.defaultFor(Language.Spanish).copy(variety = "Mexican"))
        return AppLanguage(Choice(current), { profiles }, { emptyList() }, Codes(mine)).also { runBlocking { it.load() } }
    }

    @Test fun languageSwitches() = ScreenShots.draw("language-switch", height = 200) {
        Row(Modifier.padding(16.dp)) {
            for (code in listOf(null, "ca", "es", "fr", "cr", "sr")) LanguageSwitch(remember { language(code) }) {}
        }
    }

    private fun languageMenu(name: String, current: String?) = ScreenShots.draw(name, height = 480, after = {
        it.press("Language: ")
        it.showWindows()
    }) {
        Row(Modifier.padding(start = 200.dp)) { LanguageSwitch(remember { language(current) }, onAddLanguages = {}) {} }
    }

    @Test fun languageMenu() = languageMenu("language-switch-menu", null)

    @Test fun languageMenuChosen() = languageMenu("language-switch-menu-chosen", "es")

    @Test fun languagePickers() = ScreenShots.draw("language-picker", height = 300) {
        ScreenColumn {
            for (selected in listOf(null, Language.Catalan, Language.forCode("fr"))) LanguagePicker(selected, {}, Modifier.padding(top = 8.dp))
        }
    }

    @Test fun languagePickerOpen() = ScreenShots.draw("language-picker-open", height = 480, after = { it.press("Language: ") }) {
        ScreenColumn { LanguagePicker(Language.Catalan, {}, Modifier.padding(top = 8.dp)) }
    }

    @Test fun languagePickerOpenAbove() = ScreenShots.draw("language-picker-open-above", height = 480, after = { it.press("Language: ") }) {
        Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.BottomEnd) { LanguagePicker(null, {}) }
    }

    // Shared parts.

    private val orders = listOf("Newest", "Most used", "Alphabetical")

    @Test fun filters() = ScreenShots.draw("components-filter", height = 200) {
        ScreenColumn {
            FilterDropdown("Newest", orders, { it }, "Sort", {})
            FilterDropdown("Most used", orders, { it }, "Sort", {}, labelled = true)
        }
    }

    @Test fun filterOpen() = ScreenShots.draw("components-filter-open", height = 400, after = {
        it.press("Sort: ")
        it.showWindows()
    }) {
        ScreenColumn {
            FilterDropdown("Most used", orders, { it }, "Sort", {}, labelled = true, detail = { "What it means".takeIf { _ -> it == "Newest" } })
        }
    }

    @Test fun choicePages() {
        ScreenShots.draw("components-choice-page", height = 560) {
            ChoicePage(orders, { it == "Newest" }, { it }, { "$it first".takeIf { _ -> it != "Alphabetical" } }, {}, note = "A note under the choices.") {
                LinguizeButton("Refresh", {}, ButtonKind.Text)
            }
        }
        ScreenShots.draw("components-choice-page-multiple", height = 560) {
            ChoicePage(orders, { it != "Newest" }, { it }, { null }, {}, multiple = true)
        }
    }

    @Composable private fun Parts() = ScreenColumn {
        SectionHeader("A header with an action") { LinguizeButton("Add", {}, ButtonKind.Text) }
        SectionCard(contentPadding = PaddingValues(20.dp)) {
            TextBlock("A block of the writer's text, long enough to take up more than one line.")
            ClarifyLink("Clarify what you mean", {})
            Quiet("Quiet text, for what's worth saying but not reading first.")
        }
        FooterRow("A footer row", "And what it opens", {})
        SectionHeader("Chevrons")
        SectionCard {
            Row(Modifier.padding(vertical = 12.dp), Arrangement.spacedBy(24.dp), Alignment.CenterVertically) {
                Chevron()
                Chevron(size = 32)
                DisclosureChevron(false)
                DisclosureChevron(true)
            }
        }
        SectionHeader("A card in lazy pieces")
        for ((first, last) in listOf(true to false, false to false, false to true)) {
            Column(Modifier.cardSegment(first, last)) {
                if (!first) RowDivider()
                ListRow(if (first) "First" else if (last) "Last" else "Middle")
            }
        }
        Spacer(Modifier.height(16.dp))
        Column(Modifier.cardSegment(first = true, last = true)) { ListRow("Only") }
        EvidenceFailureNotice(retained = false) {}
        EvidenceFailureNotice(retained = true) {}
    }

    @Test fun parts() = ScreenShots.draw("components-parts", height = 1000) { Parts() }

    @Test fun partsRightToLeft() = ScreenShots.draw("components-parts-rtl", height = 1000) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Parts() }
    }
}
