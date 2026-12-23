package com.evanaronson.linguize.design

import android.app.Application
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.components.ButtonKind
import com.evanaronson.linguize.ui.components.Caption
import com.evanaronson.linguize.ui.components.CardLabel
import com.evanaronson.linguize.ui.components.CardMessage
import com.evanaronson.linguize.ui.components.CardNote
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.ChartAxis
import com.evanaronson.linguize.ui.components.ChartLegend
import com.evanaronson.linguize.ui.components.ChoiceCard
import com.evanaronson.linguize.ui.components.ChoiceRow
import com.evanaronson.linguize.ui.components.Disclosure
import com.evanaronson.linguize.ui.components.EmptyCard
import com.evanaronson.linguize.ui.components.FinePrint
import com.evanaronson.linguize.ui.components.FooterRow
import com.evanaronson.linguize.ui.components.FormActions
import com.evanaronson.linguize.ui.components.Hairline
import com.evanaronson.linguize.ui.components.LinguizeButton
import com.evanaronson.linguize.ui.components.LinguizeIconButton
import com.evanaronson.linguize.ui.components.LinguizeTextField
import com.evanaronson.linguize.ui.components.ListCard
import com.evanaronson.linguize.ui.components.ListRow
import com.evanaronson.linguize.ui.components.MenuButton
import com.evanaronson.linguize.ui.components.Meta
import com.evanaronson.linguize.ui.components.MoreStats
import com.evanaronson.linguize.ui.components.MoreStatsCardPadding
import com.evanaronson.linguize.ui.components.NoticeStrip
import com.evanaronson.linguize.ui.components.NumberChart
import com.evanaronson.linguize.ui.components.NumberRow
import com.evanaronson.linguize.ui.components.PageLoading
import com.evanaronson.linguize.ui.components.ProgressBar
import com.evanaronson.linguize.ui.components.Quiet
import com.evanaronson.linguize.ui.components.ResultSurface
import com.evanaronson.linguize.ui.components.RetryNotice
import com.evanaronson.linguize.ui.components.RowDivider
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SearchField
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.ShowAll
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.StatGroup
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.SuccessLine
import com.evanaronson.linguize.ui.components.SwipeRow
import com.evanaronson.linguize.ui.components.SwitchRow
import com.evanaronson.linguize.ui.components.TextBlock
import com.evanaronson.linguize.ui.components.TimeBars
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Sizes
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
    @Test fun components() = ScreenShots.draw("components", height = 3900, after = ::comparePositions) {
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
            // New ones go below, so the ones above keep their place.
            SectionHeader("Text")
            SectionCard(contentPadding = CardTextPadding) {
                CardLabel("Card label")
                Quiet("Quiet")
                Caption("Caption")
                Meta("Meta")
                FinePrint("Fine print")
                Hairline(Modifier.padding(vertical = 8.dp))
                TextBlock("On the inset")
            }
            SectionHeader("Icon and menu buttons, forms")
            SectionCard {
                Row {
                    LinguizeIconButton(R.drawable.ic_copy, "Copy", {})
                    LinguizeIconButton(R.drawable.ic_copy, "Copy", {}, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    MenuButton(ButtonKind.Tonal, "Menu", menu = {}) { Text("Menu") }
                }
                SearchField("", {}, "Search")
                FormActions("Save", {}, "Cancel", {}, Modifier.padding(top = 8.dp))
                FormActions("Save off", {}, "Cancel", {}, enabled = false)
            }
            SectionHeader("Choices, deleting, swiping")
            ChoiceCard(listOf("One", "Another"), { it == "One" }, { it }, { null }, {})
            CardNote("Error in a note.", MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
            ListCard(
                { ListRow("Delete", "Summary", onClick = {}, destructive = true) },
                // SwipeToDelete lies under it, and shows only while swiping.
                { SwipeRow({}, "Open", emptyList()) { Meta("14:02"); Text("A row to swipe") } },
            )
            SectionHeader("Status")
            NoticeStrip("Notice", "What is missing", "Add", {})
            PageLoading("Loading")
            EmptyCard("Nothing yet", "How it fills")
            RetryNotice("Couldn't read it", {}, Modifier.padding(vertical = 12.dp))
            ResultSurface(scrollable = false, footer = { FooterRow("Footer", "Subtitle", {}) }) {
                CardMessage("Something is right", "Detail", success = true)
                CardMessage("Something went wrong", "Detail")
                SuccessLine("Accepted")
                SuccessLine("Accepted, quietly", quiet = true)
                ProgressBar("Checking")
            }
            SectionHeader("Numbers and charts")
            SectionCard(contentPadding = MoreStatsCardPadding) {
                Stats(listOf(Stat("312", "Words"), Stat("48", "Checks"), Stat("7 min", "Time spent")))
                NumberChart(
                    listOf(Stat("1,204", "Dictionary entries")), "First", "Last",
                    listOf(Linguize.colors.proof to "Words", MaterialTheme.colorScheme.onSurface to "Checks"),
                ) { TimeBars(listOf(0.2f, 0.5f, null, 0.3f, 1f), Linguize.colors.proof, "Bars") }
                MoreStats(listOf(Stat("6", "Small"), Stat("2", "Beside it")), true, {}, listOf(StatGroup("A group", listOf(Stat("4", "By itself")))))
            }
            SectionHeader("A list of numbers", "Uses")
            SectionCard {
                NumberRow("A row with a number", about = "What it is", value = "12", onOpen = {})
                RowDivider()
                NumberRow("One that stays", value = "3 of 8")
            }
            ShowAll(1_204, "rows") {}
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
