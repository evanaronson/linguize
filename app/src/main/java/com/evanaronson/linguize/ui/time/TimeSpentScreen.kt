package com.evanaronson.linguize.ui.time

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.evanaronson.linguize.App
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.time.TimeReport
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.CountedPageMenu
import com.evanaronson.linguize.ui.components.EmptyCard
import com.evanaronson.linguize.ui.components.PageLoading
import com.evanaronson.linguize.ui.components.Quiet
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.uiLocale

@Composable
internal fun timeSpent(): TimeSpentViewModel? {
    val app = LocalContext.current.applicationContext as? App ?: return null
    return viewModel(factory = TimeSpentViewModel.factory(app))
}

/**
 * Lab, Time spent: how long writing and reviewing took, this week and in all, and the last weeks. For one
 * [language] also how long a message, a word and a change take, which mean nothing across languages. How it's
 * counted is in the page's menu.
 */
@Composable
fun TimeSpentScreen(historyOn: Boolean?, language: String? = null) {
    CountedPageMenu(
        if (language == null) listOf(
            stringResource(R.string.progress_how_time_writing),
            stringResource(R.string.progress_how_time_review),
            stringResource(R.string.progress_how_time_estimate),
            stringResource(R.string.progress_how_time_limits),
        ) else listOf(
            stringResource(R.string.progress_how_time_writing),
            stringResource(R.string.progress_how_time_review),
            stringResource(R.string.progress_how_time_estimate_speed),
            stringResource(R.string.progress_how_time_typical),
            stringResource(R.string.progress_how_time_limits),
        ),
    )
    val model = timeSpent() ?: return
    val state by model.state.collectAsState()
    LaunchedEffect(model, language) { model.refresh(language) }
    val report = state.report.takeIf { state.language == language }
    ScreenColumn {
        if (historyOn == false) {
            SectionCard(contentPadding = CardTextPadding) { Quiet(stringResource(R.string.lab_time_spent_history_off)) }
            Spacer(Modifier.height(8.dp))
        }
        when {
            report == null -> PageLoading(stringResource(R.string.lab_time_spent_title))
            report.isEmpty -> EmptyCard(stringResource(R.string.lab_time_spent_empty_title), stringResource(R.string.lab_time_spent_empty))
            else -> Report(report, language)
        }
    }
}

@Composable
private fun Report(report: TimeReport, language: String?) {
    SectionHeader(stringResource(R.string.progress_this_week))
    SectionCard(contentPadding = CardTextPadding) { TimeSplit(report.thisWeek, if (language == null) null else timeToType(report.msPerWordThisWeek)) }
    SectionHeader(stringResource(R.string.progress_all_time))
    SectionCard(contentPadding = CardTextPadding) { TimeSplit(report.allTime) }
    SectionHeader(stringResource(R.string.progress_last_8_weeks))
    SectionCard(contentPadding = CardTextPadding) { TimeWeeks(report.weeks) }
    if (language == null) return
    val notYet = stringResource(R.string.progress_not_yet)
    SectionHeader(stringResource(R.string.progress_typical))
    SectionCard(contentPadding = CardTextPadding) {
        Stats(listOf(
            Stat(report.msPerMessage?.let { duration(it) } ?: notYet, stringResource(R.string.progress_time_message)),
            timeToType(report.msPerWord),
            Stat(report.msPerChange?.let { duration(it) } ?: notYet, stringResource(R.string.progress_time_change)),
        ))
    }
    SectionHeader(stringResource(R.string.lab_time_spent_speed))
    SpeedOverTime(report.speed, report.today)
}

/** "2.4 s", "Time to type a word", or Not yet. */
@Composable
internal fun timeToType(ms: Long?): Stat =
    Stat(ms?.let { perWord(it) } ?: stringResource(R.string.progress_not_yet), stringResource(R.string.progress_time_to_type))

/** "45 s", "12 min", "2 h 5 min"; [precise] keeps the seconds under an hour: "1 min 20 s". */
@Composable
internal fun duration(ms: Long, precise: Boolean = false): String {
    val parts = if (precise) DurationParts.precise(ms) else DurationParts.of(ms)
    return when {
        parts.hours > 0 -> stringResource(R.string.lab_time_spent_hours, parts.hours, parts.minutes)
        parts.minutes > 0 && parts.seconds > 0 -> stringResource(R.string.lab_time_spent_minutes_seconds, parts.minutes, parts.seconds)
        parts.minutes > 0 -> stringResource(R.string.lab_time_spent_minutes, parts.minutes)
        else -> stringResource(R.string.lab_time_spent_seconds, parts.seconds)
    }
}

/** Seconds a word, one decimal: "3.8 s". */
@Composable
internal fun perWord(ms: Long): String {
    val locale = LocalResources.current.uiLocale
    return stringResource(R.string.lab_time_spent_per_word_value, String.format(locale, "%.1f", ms / 1000.0))
}

private fun seconds(ms: Long): Int = (ms / 1000L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

/** A duration split for display: under a minute in seconds, else minutes rounded, hours above an hour. */
internal data class DurationParts(val hours: Int, val minutes: Int, val seconds: Int) {
    companion object {
        fun of(ms: Long): DurationParts {
            val clamped = ms.coerceAtLeast(0L)
            if (clamped < 60_000L) return DurationParts(0, 0, ((clamped + 500) / 1000).toInt().coerceAtMost(59))
            val totalMinutes = ((clamped + 30_000L) / 60_000L).toInt()
            return DurationParts(totalMinutes / 60, totalMinutes % 60, 0)
        }

        /** Like [of], but minutes and seconds under an hour: one message's time, "1 min 20 s". */
        fun precise(ms: Long): DurationParts {
            val totalSeconds = (ms.coerceAtLeast(0L) + 500L) / 1000L
            if (totalSeconds >= 3_600L) return of(ms)
            return DurationParts(0, (totalSeconds / 60).toInt(), (totalSeconds % 60).toInt())
        }
    }
}
