package com.evanaronson.linguize.design

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.evanaronson.linguize.App
import com.evanaronson.linguize.core.chat.ReplyRead
import com.evanaronson.linguize.core.time.MessageTime
import com.evanaronson.linguize.core.time.SpeedTrend
import com.evanaronson.linguize.core.time.TimeRecord
import com.evanaronson.linguize.core.time.TimeTotals
import com.evanaronson.linguize.history.SessionText
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.ListCard
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.reliance.TranslationRelianceScreen
import com.evanaronson.linguize.ui.time.LocalMessageTimes
import com.evanaronson.linguize.ui.time.MessageTimes
import com.evanaronson.linguize.ui.time.SpeedOverTime
import com.evanaronson.linguize.ui.time.TimeSpentScreen
import com.evanaronson.linguize.ui.time.TimeSplit
import com.evanaronson.linguize.ui.time.messageTimeStats
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.awaitCancellation
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Time spent with its Speed over time, and Translations, in their states. See [ScreenShots].
 * These screens find their view models through [App]; [TimeModels] puts ones on sample data
 * where they look.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = App::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TimeShotsTest {
    @get:Rule internal val names = CatalogNames()
    @get:Rule internal val models = TimeModels()

    private fun time(
        name: String,
        height: Int = ScreenShots.PHONE,
        language: String? = null,
        historyOn: Boolean = true,
        records: List<TimeRecord> = emptyList(),
        history: suspend () -> List<SessionText>? = { null },
    ) = ScreenShots.draw(name, height) {
        CompositionLocalProvider(LocalViewModelStoreOwner provides remember { models.owner(records, history) }) {
            TimeSpentScreen(historyOn, language)
        }
    }

    @Test fun loading() = time("time-loading", 1000) { awaitCancellation() }

    @Test fun empty() = time("time-empty", 1000)

    @Test fun historyOff() = time("time-history-off", 1100, historyOn = false)

    @Test fun everyLanguage() = time("time-all-languages", 3000, records = TimeModels.records, history = { TimeModels.older })

    @Test fun oneLanguage() = time("time-one-language", 2700, "es", records = TimeModels.records, history = { TimeModels.older })

    /** One message in another app: its writing is estimated from no measured speed, and there are no averages to show. */
    @Test fun oneMessage() = time("time-one-message", 2500, records = listOf(TimeModels.elsewhere("only", "fr", 0)))

    /** Checks from before Time spent only: nothing measured. */
    @Test fun olderOnly() = time("time-older-only", 2500) { TimeModels.older }

    @Test fun totals() = ScreenShots.draw("time-totals", 1300) {
        ScreenColumn {
            for ((title, totals) in listOf(
                "Nothing" to TimeTotals(),
                "Measured" to TimeTotals(messages = 3, measuredWritingMs = 95_000, reviewMs = 40_000),
                "Estimated" to TimeTotals(messages = 1, estimatedWritingMs = 25_000, reviewMs = 5_000, estimatedMessages = 1),
                "Hours of both" to TimeTotals(messages = 1_412, measuredWritingMs = 9_000_000, estimatedWritingMs = 1_200_000, reviewMs = 3_900_000),
            )) {
                SectionHeader(title)
                SectionCard(contentPadding = CardTextPadding) { TimeSplit(totals) }
            }
        }
    }

    @Test fun speed() = speeds("time-speed", 1900,
        "Faster" to speed(week(7, 4_000) + week(5, 3_900) + week(4, 3_700) + week(2, 3_500) + week(1, 3_300) + week(0, 3_200)),
        "Slower" to speed(week(4, 4_000) + week(0, 5_000)),
        "The same" to speed(week(4, 4_000) + week(0, 4_200)),
        "One week" to speed(week(0, 4_000)),
    )

    @Test fun speedThin() = speeds("time-speed-thin", 1900,
        "Nothing" to speed(emptyList()),
        "Older rules only" to speed(week(3, 4_000, rules = 1)),
        "Older rules left out" to speed(week(3, 4_000, rules = 1) + week(1, 4_000) + week(0, 3_900)),
        "Two weeks a point" to speed((0..7).flatMap { week(it, 3_000L + it * 100, count = 3) }),
        "No reviews" to speed(week(2, 4_000, changes = 0) + week(0, 3_000, changes = 0)),
    )

    private fun speeds(name: String, height: Int, vararg trends: Pair<String, SpeedTrend>) = ScreenShots.draw(name, height) {
        ScreenColumn {
            for ((title, trend) in trends) {
                SectionHeader(title)
                SpeedOverTime(trend, LocalDate.of(2025, 11, 20))
            }
        }
    }

    private fun speed(records: List<TimeRecord>, language: String? = "es") = SpeedTrend.of(records, TimeModels.NOW, ZoneOffset.UTC, language)

    private var ids = 0

    private fun week(weeksAgo: Int, msPerWord: Long, language: String = "es", rules: Int = 2, count: Int = 5, changes: Int = 2) = List(count) {
        TimeRecord("c${ids++}", "chat", language, msPerWord * 10, 12_000, 10, changes, changes / 2,
            TimeModels.NOW - weeksAgo * TimeModels.WEEK, rules)
    }

    @Test fun messageTimes() = ScreenShots.draw("time-message-lines") {
        ScreenColumn {
            for (time in listOf(
                MessageTime(80_000, writingEstimated = false, reviewMs = 35_000),
                MessageTime(40_000, writingEstimated = true, reviewMs = 35_000),
                MessageTime(40_000, writingEstimated = true, reviewMs = null),
            )) MessageLine(time)
        }
    }

    @Composable
    private fun MessageLine(time: MessageTime) {
        CompositionLocalProvider(LocalMessageTimes provides remember { MessageTimes { time } }) {
            messageTimeStats("message")?.let { ListCard({ Stats(it, Modifier.padding(vertical = 14.dp)) }) }
        }
    }

    private fun translations(name: String, height: Int = 1100, language: String? = "es", reads: suspend () -> List<ReplyRead>) =
        ScreenShots.draw(name, height) {
            CompositionLocalProvider(LocalViewModelStoreOwner provides remember { models.owner(reads = reads) }) {
                TranslationRelianceScreen(language)
            }
        }

    private fun replies(vararg neededOfTenByWeek: Int, each: Int = 10) = TimeModels.replies(*neededOfTenByWeek, each = each)

    @Test fun translationsLoading() = translations("translations-loading") { awaitCancellation() }

    @Test fun translationsEmpty() = translations("translations-empty") { emptyList() }

    /** Too few for a percentage or a week's bar. */
    @Test fun translationsFew() = translations("translations-few") { replies(1, 1, each = 3) }

    /** Enough for bars, not for a trend. */
    @Test fun translationsWeeks() = translations("translations-weeks") { replies(0, 4, 0, 10) }

    @Test fun translationsDown() = translations("translations-down") { replies(1, 2, 2, 3, 5, 6, 6, 7) }

    @Test fun translationsUp() = translations("translations-up") { replies(8, 7, 6, 6, 3, 2, 2, 1) }

    @Test fun translationsSame() = translations("translations-same", language = null) { replies(4, 4, 5, 4, 4, 5, 4, 4) }
}
