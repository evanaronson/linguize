package com.evanaronson.linguize.ui.time

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.time.SpeedDirection
import com.evanaronson.linguize.core.time.SpeedPoint
import com.evanaronson.linguize.core.time.SpeedTrend
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.EmptyMessage
import com.evanaronson.linguize.ui.components.NumberChart
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.WeekDots
import com.evanaronson.linguize.ui.components.dayLabel
import java.time.LocalDate

/**
 * Lab, Time spent: Speed over time in one language: how long a word takes to type and a change to review, a dot
 * for each week (or two) with enough messages. A dot's number says which week it is of. How much faster or
 * slower that is than the first dot stands beside it, once there is enough to say so.
 */
@Composable
internal fun SpeedOverTime(trend: SpeedTrend, today: LocalDate) {
    SectionCard(contentPadding = CardTextPadding) {
        if (!trend.hasWriting && !trend.hasReview) {
            EmptyMessage(stringResource(R.string.lab_time_spent_speed_empty_title), stringResource(R.string.lab_time_spent_speed_empty))
            return@SectionCard
        }
        val colors = timeColors()
        val twoWeeks = trend.weeksPerPoint == 2
        if (trend.hasWriting) {
            Series(
                trend, today, stringResource(R.string.progress_time_to_type), { it.msPerWord }, { perWord(it) }, colors.writing,
                if (twoWeeks) R.string.lab_time_spent_speed_writing_two_weeks else R.string.lab_time_spent_speed_writing_weeks, changeStat(trend),
            )
        }
        if (trend.hasWriting && trend.hasReview) Spacer(Modifier.height(24.dp))
        if (trend.hasReview) {
            Series(
                trend, today, stringResource(R.string.progress_time_change), { it.msPerChange }, { duration(it) }, colors.reviewing,
                if (twoWeeks) R.string.lab_time_spent_speed_review_two_weeks else R.string.lab_time_spent_speed_review_weeks, null,
            )
        }
    }
}

/** "20%", "Faster since Sep 25": against the first week with enough messages. */
@Composable
internal fun changeStat(trend: SpeedTrend): Stat? {
    val change = trend.change ?: return null
    val since = dayLabel(trend.points.first { it.msPerWord != null }.start)
    return when (change.direction) {
        SpeedDirection.Faster -> Stat(stringResource(R.string.progress_percent, change.percent), stringResource(R.string.progress_faster_since, since))
        SpeedDirection.Slower -> Stat(stringResource(R.string.progress_percent, change.percent), stringResource(R.string.progress_slower_since, since))
        SpeedDirection.Same -> Stat(stringResource(R.string.progress_same), stringResource(R.string.progress_same_as, since))
    }
}

/** One time over the periods: its latest value and when that was, then every value as a dot. */
@Composable
private fun Series(
    trend: SpeedTrend,
    today: LocalDate,
    name: String,
    value: (SpeedPoint) -> Long?,
    format: @Composable (Long) -> String,
    color: Color,
    description: Int,
    change: Stat?,
) {
    val latest = trend.points.last { value(it) != null }
    val end = latest.start.plusWeeks(trend.weeksPerPoint.toLong()).minusDays(1)
    val label = if (end < today) stringResource(R.string.progress_label_between, name, dayLabel(latest.start), dayLabel(end))
        else stringResource(R.string.progress_label_since, name, dayLabel(latest.start))
    val thin = stringResource(R.string.lab_time_spent_speed_thin)
    val spoken = trend.points.map { point ->
        stringResource(R.string.lab_time_spent_speed_point, dayLabel(point.start), value(point)?.let { format(it) } ?: thin)
    }.joinToString(", ")
    val said = stringResource(description, spoken)
    NumberChart(
        listOfNotNull(Stat(format(checkNotNull(value(latest))), label), change),
        from = dayLabel(trend.points.first().start), to = stringResource(R.string.progress_this_week),
    ) { WeekDots(trend.points.map(value), color, said) }
}
