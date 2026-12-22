package com.evanaronson.linguize.ui.components

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.evanaronson.linguize.core.Language
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.theme.LinguizeTheme
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LanguagePickerTest {
    private val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup().visible()
    private val compose = OwnComposition(controller.get())

    @After fun close() {
        compose.dispose()
        controller.pause().stop().destroy()
        // What Compose still has posted runs before the looper is reset, or later tests' activities never recompose.
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
    }

    private fun rows() = compose.nodes().filter { it.config.getOrNull(SemanticsProperties.Role) == Role.RadioButton }

    private fun press(node: SemanticsNode) {
        checkNotNull(node.config[SemanticsActions.OnClick].action).invoke()
        compose.settle()
    }

    private fun pressPicker() =
        press(compose.nodes().first { it.config.getOrNull(SemanticsProperties.Role) == Role.Button })

    /** The writer's languages are read off the main thread, and may arrive while the menu is open. */
    @Test fun anOpenMenuKeepsTheLanguagesItOpenedWith() {
        var options by mutableStateOf(listOf(Language.Catalan, Language.Spanish))
        val picked = mutableListOf<Language?>()
        compose.show {
            LinguizeTheme(false) {
                MenuHost(remember { MenuState() }) { LanguagePicker(null, { picked += it }, options = options) }
            }
        }
        pressPicker()
        assertEquals("Auto-detect, Catalan, Spanish", 3, rows().size)

        options = listOf(Language.Spanish)
        compose.settle()
        assertEquals(3, rows().size)

        press(rows()[1])
        assertEquals(listOf<Language?>(Language.Catalan), picked)
        assertEquals("Closed", 0, rows().size)

        pressPicker()
        assertEquals("Auto-detect, Spanish", 2, rows().size)
    }
}
