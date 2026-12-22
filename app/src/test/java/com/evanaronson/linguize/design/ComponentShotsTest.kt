package com.evanaronson.linguize.design

import android.app.Application
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.components.ButtonKind
import com.evanaronson.linguize.ui.components.CardNote
import com.evanaronson.linguize.ui.components.ChoiceRow
import com.evanaronson.linguize.ui.components.Disclosure
import com.evanaronson.linguize.ui.components.FooterRow
import com.evanaronson.linguize.ui.components.LinguizeButton
import com.evanaronson.linguize.ui.components.LinguizeTextField
import com.evanaronson.linguize.ui.components.ListCard
import com.evanaronson.linguize.ui.components.ListRow
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.SwitchRow
import java.io.File
import java.util.Locale
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The shared components, drawn in their states (see [ScreenShots]), with where each text sits compared
 * to `design/components.json`. The prototypes' web copies are compared to that same file, so a change
 * here that doesn't reach them fails the build. docs/testing.md says how to record a new one.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComponentShotsTest {
    @Test fun components() = ScreenShots.draw("components", height = 1800, after = ::comparePositions) {
        ScreenColumn {
            SectionHeader("Buttons and fields")
            SectionCard {
                for (kind in ButtonKind.entries) {
                    LinguizeButton(kind.name, {}, kind)
                    LinguizeButton("${kind.name} off", {}, kind, enabled = false)
                }
                LinguizeTextField("Una frase", {}, label = "Label", supporting = "Supporting text")
                LinguizeTextField("", {}, label = "Label", placeholder = "Placeholder")
                LinguizeTextField("Wrong", {}, label = "Label", isError = true, supporting = "What's wrong",
                    keyboardOptions = KeyboardOptions.Default)
            }
            SectionHeader("Rows")
            ListCard(
                { ListRow("Title", "Summary", onClick = {}) },
                { ListRow("Title only") },
                { SwitchRow("On", "Summary", true) {} },
                { SwitchRow("Off", null, false) {} },
                { ChoiceRow("Chosen", "Description", true, {}) },
                { ChoiceRow("Not chosen", null, false, {}) },
                { ChoiceRow("Checked", "Description", true, {}, multiple = true) },
            )
            CardNote("A note under a card.")
            SectionHeader("Disclosure")
            SectionCard {
                Disclosure("Closed", summary = "Summary") { Text("Hidden") }
                Disclosure(true, {}, header = { Text("Open") }) { Text("Shown") }
                FooterRow("Footer", "Subtitle", {})
            }
        }
    }

    private fun comparePositions(compose: OwnComposition) {
        val lines = compose.nodes(unmerged = true).mapNotNull { node ->
            val text = node.config.getOrNull(SemanticsProperties.EditableText)?.text?.ifEmpty { null }
                ?: node.config.getOrNull(SemanticsProperties.Text)?.joinToString()
            text?.let {
                val bounds = node.boundsInRoot
                fun dp(pixels: Float) = "%.1f".format(Locale.US, pixels / 3)
                """{"text": ${JSONObject.quote(it)}, "left": ${dp(bounds.left)}, "middle": ${dp(bounds.center.y)}}"""
            }
        }
        val drawn = "[\n" + lines.joinToString(",\n") + "\n]\n"
        File("build/components.json").writeText(drawn)
        assertEquals("Components moved. If that's meant, see \"Shared components\" in docs/testing.md.",
            File("../design/components.json").takeIf { it.exists() }?.readText().orEmpty(), drawn)
    }
}
