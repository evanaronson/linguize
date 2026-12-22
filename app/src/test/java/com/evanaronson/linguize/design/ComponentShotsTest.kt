package com.evanaronson.linguize.design

import android.app.Application
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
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
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The shared components, drawn in their states. See [ScreenShots]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComponentShotsTest {
    @Test fun components() = ScreenShots.draw("components", height = 1800) {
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
}
