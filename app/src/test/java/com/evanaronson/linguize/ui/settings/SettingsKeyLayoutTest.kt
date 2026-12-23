package com.evanaronson.linguize.ui.settings

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import com.evanaronson.linguize.App
import com.evanaronson.linguize.R
import com.evanaronson.linguize.data.KeyStatus
import com.evanaronson.linguize.llm.Provider
import com.evanaronson.linguize.design.windows
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.theme.LinguizeTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = App::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsKeyLayoutTest {
    private val controller = Robolectric.buildActivity(ComponentActivity::class.java)
        .setup().visible().windowFocusChanged(true)
    private val activity = controller.get()
    private val settings = SettingsViewModel(RuntimeEnvironment.getApplication() as App)
    private val store = ViewModelStore().apply { put("settings", settings) }
    private val compose = OwnComposition(activity, width = 600, height = 1800, exactHeight = true)

    @After fun tearDown() {
        compose.dispose()
        store.clear()
        controller.pause().stop().destroy()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
    }

    @Test fun deletingTheKeyAsksFirst() {
        compose.show { LinguizeTheme(dark = false) { ModelCard(SettingsState(keys = mapOf(Provider.Gemini to KeyStatus.Saved("a1b2"))), settings, onOpen = {}) } }
        assertEquals(0, compose.windows().size)
        val delete = compose.nodes().single {
            it.config.getOrNull(SemanticsActions.OnClick) != null &&
                it.config.getOrNull(SemanticsProperties.Text).orEmpty().any { text -> text.text == activity.getString(R.string.delete_key) }
        }
        assertTrue(delete.config[SemanticsActions.OnClick].action!!.invoke())
        compose.settle()
        assertEquals("Delete this key?", 1, compose.windows().size)
    }

    @Test fun allKeyActionsKeepVisibleTextInsideANarrowCardAtDoubleFontSize() {
        settings.setKeyDraft(Provider.Gemini, "replacement-key")
        val state = SettingsState(provider = Provider.Gemini, keys = mapOf(Provider.Gemini to KeyStatus.Unreadable))
        compose.show {
            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale = 2f)) {
                LinguizeTheme(dark = false) {
                    // The view root is measured exactly; Box releases that minimum so
                    // the card can be 288dp, leaving 248dp after its two 20dp insets.
                    Box {
                        Column(Modifier.width(288.dp).semantics { contentDescription = CARD }) {
                            ModelCard(state, settings, onOpen = {})
                        }
                    }
                }
            }
        }

        val nodes = compose.nodes()
        val card = nodes.single { it.config.getOrNull(SemanticsProperties.ContentDescription) == listOf(CARD) }
        assertEquals(288f, card.boundsInRoot.width, 0.5f)
        val actions = listOf(R.string.save, R.string.get_key, R.string.delete_key).map { resource ->
            val label = activity.getString(resource)
            nodes.single {
                it.config.getOrNull(SemanticsActions.OnClick) != null &&
                    it.config.getOrNull(SemanticsProperties.Text).orEmpty().any { text -> text.text == label }
            }.also { action ->
                val bounds = action.boundsInRoot
                assertTrue("$label has a visible button", bounds.width > 0f && bounds.height > 0f)
                assertTrue("$label fits the card's left inset", bounds.left >= card.boundsInRoot.left + 20f - 0.5f)
                assertTrue("$label fits the card's right inset", bounds.right <= card.boundsInRoot.right - 20f + 0.5f)
                assertTrue("$label fits the card vertically", bounds.top >= card.boundsInRoot.top && bounds.bottom <= card.boundsInRoot.bottom)
                val layouts = mutableListOf<TextLayoutResult>()
                assertTrue(action.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts))
                val layout = layouts.single()
                val lines = (0 until layout.lineCount).map { layout.getLineLeft(it) to layout.getLineRight(it) }
                val geometry = "button=$bounds, card=${card.boundsInRoot}, text=${layout.size}, " +
                    "paragraphWidth=${layout.multiParagraph.width}, constraints=${layout.layoutInput.constraints}, lines=$lines"
                assertTrue("$label keeps positive text width: $geometry", layout.size.width > 0)
                // String Text's semantics rebuilds a paragraph at the parent's maximum
                // width while retaining the text's natural measured size. Compare visible
                // line extents, not didOverflowWidth's synthetic paragraph-container width.
                assertTrue("$label does not overflow horizontally: $geometry",
                    lines.isNotEmpty() && lines.all { (left, right) -> left >= 0f && right <= layout.size.width })
                assertEquals("$label is fully laid out: $geometry", label.length, layout.getLineEnd(layout.lineCount - 1))
                assertTrue("$label text fits its button: $geometry", layout.size.width <= bounds.width + 0.5f)
            }
        }
        actions.forEachIndexed { index, action ->
            actions.drop(index + 1).forEach { other ->
                assertFalse("Key actions remain separate targets", action.boundsInRoot.overlaps(other.boundsInRoot))
            }
        }
    }

    private companion object {
        const val CARD = "API key card"
    }
}
