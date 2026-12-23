package com.evanaronson.linguize.ui.time

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.evanaronson.linguize.core.EditKind
import com.evanaronson.linguize.core.chat.ChatChange
import com.evanaronson.linguize.core.chat.ChatMessage
import com.evanaronson.linguize.core.chat.SentCheck
import com.evanaronson.linguize.core.time.MessageTime
import com.evanaronson.linguize.core.time.TimeTotals
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.chat.ChatCorrections
import com.evanaronson.linguize.ui.theme.LinguizeTheme
import com.evanaronson.linguize.ui.time.MessageTimes
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Lab, Time spent: a check saved before Time spent shows its writing estimated and says its review
 * wasn't timed; the totals say how many messages review doesn't cover. On [OwnComposition]'s frame clock.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class OlderChecksLineTest {
    private val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup().visible()
    private val activity = controller.get()
    private val compose = OwnComposition(activity)

    private val times = MessageTimes { id ->
        when (id) {
            "old" -> MessageTime(40_000, writingEstimated = true, reviewMs = null)
            "menu" -> MessageTime(40_000, writingEstimated = true, reviewMs = 35_000)
            else -> null
        }
    }

    @After fun tearDown() {
        compose.dispose()
        controller.pause().stop().destroy()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
    }

    private fun show(content: @Composable () -> Unit) = compose.show(40) {
        LinguizeTheme(dark = false) { CompositionLocalProvider(LocalMessageTimes provides times) { content() } }
    }

    private fun texts() = compose.nodes().flatMap { node -> node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }

    @Test fun anOlderCheckSaysItsWritingIsEstimatedAndItsReviewWasntTimed() {
        show { Text(messageTimeLine("old") ?: "none") }
        assertTrue(texts().toString(), texts().contains("Writing about 40 s (estimated), review not timed"))
        show { Text(messageTimeLine("menu") ?: "none") }
        assertTrue(texts().toString(), texts().contains("Writing about 40 s (estimated), reviewing 35 s"))
    }

    @Test fun anOlderChatMessagesCorrectionsEndWithTheLine() {
        val message = ChatMessage(
            "w1", "c1", fromWriter = true, raw = "Com estas?", text = "Com estàs?",
            changes = listOf(ChatChange(EditKind.Fix, 4, 9, "estas", "estàs", "Accent marks the verb.")),
            check = SentCheck.Corrected, at = 1, sessionId = "old",
        )
        show { Column { ChatCorrections(message, "ca") } }
        assertTrue(texts().toString(), texts().contains("Writing about 40 s (estimated), review not timed"))
    }

    @Test fun aPeriodSaysItsTimeItsMessagesAndWhatItWas() {
        val totals = TimeTotals(messages = 8, measuredWritingMs = 60_000, estimatedWritingMs = 120_000, reviewMs = 30_000, estimatedMessages = 3)
        show { TimeSplit(totals) }
        assertEquals(
            listOf("4 min", "Time spent", "8", "Messages", "Writing", "3 min", "Estimated writing", "2 min", "Reviewing", "30 s"),
            texts(),
        )
        show { TimeSplit(totals.copy(messages = 1)) }
        assertTrue(texts().toString(), "Message" in texts())
    }
}
