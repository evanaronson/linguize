package com.evanaronson.linguize.ui.home

import com.evanaronson.linguize.ui.progress.ProgressView
import com.evanaronson.linguize.ui.settings.SettingsPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The four top-level destinations in the bottom bar, and how Back and restoring treat them. */
class TabNavigationTest {
    private val starts = listOf(Navigation(Screen.Chat), Navigation())

    @Test fun theBottomBarHasFourDestinationsInOrder() {
        assertEquals(listOf(Screen.Chat, Screen.Notes, Screen.Progress, Screen.History), Screen.tabs)
        assertTrue(Screen.tabs.all { it.isTab })
        assertFalse(Screen.Settings.isTab)
        assertFalse(Screen.Words.isTab)
        assertFalse(Screen.Detail("a").isTab)
    }

    @Test fun everyTabSitsRightAboveTheStartAndBackReturnsThere() {
        for (start in starts) {
            for (tab in Screen.tabs) {
                val opened = start.open(tab)
                assertEquals(tab, opened.current)
                assertEquals(tab, opened.tab)
                if (tab == start.current) {
                    assertEquals(start, opened)
                    assertNull(opened.parent)
                } else {
                    assertEquals(start.current, opened.parent)
                    assertEquals(start, opened.back())
                }
            }
        }
    }

    @Test fun switchingTabsReplacesThePathInsteadOfStackingIt() {
        val deep = Navigation(Screen.Chat).open(Screen.Progress).open(Screen.Words).open(Screen.WordDetail("ca", "casa", "f"))
        val history = deep.open(Screen.History)
        assertEquals(listOf("lab_chat", "history"), history.saved)
        assertEquals(Navigation(Screen.Chat), history.back())
        // The same tab again from inside it returns to its top.
        assertEquals(Navigation(Screen.Chat).open(Screen.Progress), deep.open(Screen.Progress))
    }

    @Test fun theSelectedTabFollowsTheScreensOpenedFromIt() {
        val path = Navigation().open(Screen.Progress).open(Screen.Patterns).open(Screen.PatternDetail("accents"))
        assertEquals(Screen.Progress, path.tab)
        assertEquals(Screen.Notes, Navigation().open(Screen.Settings).tab)
        assertEquals(Screen.Chat, Navigation(Screen.Chat).open(Screen.Settings).tab)
    }

    @Test fun progressAndItsViewsRestore() {
        for (start in starts) {
            listOf(Screen.Words, Screen.Conjugations, Screen.Patterns, Screen.Phrasebook).forEach { view ->
                val path = start.open(Screen.Progress).open(view)
                assertEquals(path, Navigation.restore(path.saved))
                assertEquals(Screen.Progress, path.back().current)
                assertEquals(start, path.back().back())
            }
        }
        assertEquals("progress", Screen.Progress.saved)
        assertEquals(Screen.Progress, Screen.restore("progress"))
    }

    @Test fun retiredPracticeRoutesRestoreToProgressAndPreserveBackBehavior() {
        for (token in listOf("practice", "scoped:ca:practice")) {
            assertEquals(Screen.Progress, Screen.restore(token))
            for (start in Screen.tabs) {
                val restored = Navigation.restore(listOf(start.saved, "progress", token))
                assertEquals(Navigation(start).open(Screen.Progress), restored)
                assertEquals(Screen.Progress, restored.current)
                assertEquals(RouteScope.FollowApp, restored.current.scope)
                if (start == Screen.Progress) assertNull(restored.parent)
                else assertEquals(start, restored.back().current)
            }
            assertEquals(listOf("notes", "progress"), Navigation.restore(listOf("notes", token)).saved)
        }
        // Compatibility does not make malformed scopes or other scoped tabs valid destinations.
        for (token in listOf("scoped::practice", "scoped:not-a-language:practice", "scoped:ca:", "scoped:ca:lab_chat")) {
            assertNull(Screen.restore(token))
        }
    }

    @Test fun aLanguagesProgressOpensOverTheTabAndLeavesWithTheLanguageChange() {
        val tab = Navigation(Screen.Chat).open(Screen.Progress)
        val page = tab.open(progressDestination(ProgressView.Language, null, "ca"))
        assertEquals(listOf("lab_chat", "progress", "scoped:ca:progress"), page.saved)
        assertEquals(page, Navigation.restore(page.saved))
        assertEquals("It is no tab, so it has Back", false, page.current.isTab)
        assertEquals("ca", page.current.effectiveLanguage(null))
        assertEquals(tab, page.back())
        assertEquals("The tab shows the language chosen", tab, page.afterLanguageChange())
        val words = page.open(progressDestination(ProgressView.Words, null, "ca"))
        assertEquals(listOf("lab_chat", "progress", "words"), words.afterLanguageChange().saved)
    }

    @Test fun writeToolsAndSettingsPagesRestore() {
        val setup = Navigation(Screen.Chat).open(Screen.Settings).open(Screen.AccessibilitySetup)
        assertEquals(setup, Navigation.restore(setup.saved))
        val memory = Navigation().open(Screen.Settings).open(Screen.Memory)
        assertEquals(memory, Navigation.restore(memory.saved))
        val choice = Navigation().open(Screen.Settings).open(Screen.SettingsChoice(SettingsPage.Menu))
        assertEquals(Screen.Settings, Navigation.restore(choice.saved).back().current)
    }

    @Test fun removedWriteToolsRestoreToNotes() {
        // Fill the gaps ("lab_gap_filler") became part of every check; Help me reply
        // ("lab_reply") and Understand a photo ("photo") were removed.
        listOf("lab_gap_filler", "lab_reply", "photo").forEach { removed ->
            assertEquals(Screen.Notes, Screen.restore(removed))
            val restored = Navigation.restore(listOf("lab_chat", "home", removed))
            assertEquals(Screen.Notes, restored.current)
            assertEquals(Screen.Chat, restored.back().current)
        }
    }
}
