package com.evanaronson.linguize.ui.reliance

import com.evanaronson.linguize.ui.progress.repliesTranslated
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.evanaronson.linguize.App
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.chat.TranslationReliance
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.CountedPageMenu
import com.evanaronson.linguize.ui.components.EmptyCard
import com.evanaronson.linguize.ui.components.NumberChart
import com.evanaronson.linguize.ui.components.PageLoading
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.TimeBars
import com.evanaronson.linguize.ui.components.dayLabel
import com.evanaronson.linguize.ui.components.grouped
import com.evanaronson.linguize.ui.progress.languageColor

/** The view model Progress's rows and the Translations page share; null outside the app (previews). */
@Composable
fun translationReliance(): TranslationRelianceViewModel? {
    val app = LocalContext.current.applicationContext as? App ?: return null
    return viewModel(factory = TranslationRelianceViewModel.factory(app))
}

/**
 * Translations: how often the writer needed a reply's translation in [language], in all and over the last weeks.
 */
@Composable
fun TranslationRelianceScreen(language: String?) {
    val model = translationReliance() ?: return
    val state by model.state.collectAsState()
    LaunchedEffect(model) { model.refresh() }
    val report = state.report(language)
    ScreenColumn {
        when {
            report == null -> PageLoading(stringResource(R.string.lab_reliance_title))
            report.isEmpty -> EmptyCard(stringResource(R.string.lab_reliance_empty_title), stringResource(R.string.lab_reliance_empty))
            else -> Report(report, language)
        }
        CountedPageMenu(
            listOf(
                stringResource(R.string.progress_how_translations_learning),
                stringResource(R.string.progress_how_translations_needed),
                stringResource(R.string.progress_how_translations_once),
                stringResource(R.string.progress_how_translations_enough),
                stringResource(R.string.progress_how_translations_delete),
            ),
        )
    }
}

@Composable
private fun Report(report: TranslationReliance, language: String?) {
    SectionHeader(stringResource(R.string.progress_all_time))
    SectionCard(contentPadding = CardTextPadding) {
        Stats(listOfNotNull(
            Stat(repliesTranslated(report), stringResource(R.string.progress_replies)),
            if (report.percent == null) null
            else Stat(stringResource(R.string.progress_of, report.needed.grouped(), report.replies.grouped()), stringResource(R.string.progress_translated)),
        ))
    }
    if (report.hasWeeklyPoints) Weeks(report, languageColor(language))
}

/** The last weeks as bars from 0 to 100%. A week with too few replies has only a short grey line. */
@Composable
private fun Weeks(report: TranslationReliance, color: Color) {
    val weeks = report.weeks
    val from = dayLabel(weeks.first().start)
    val tooFew = stringResource(R.string.lab_reliance_week_too_few)
    val values = weeks.map { week -> week.percent?.let { stringResource(R.string.progress_percent, it) } ?: tooFew }
    val stats = report.trend?.let {
        listOf(
            Stat(stringResource(R.string.progress_percent, it.recentPercent), stringResource(R.string.progress_last_4_weeks)),
            Stat(stringResource(R.string.progress_percent, it.earlierPercent), stringResource(R.string.progress_4_weeks_before)),
        )
    }.orEmpty()
    SectionHeader(stringResource(R.string.progress_last_8_weeks))
    SectionCard(contentPadding = CardTextPadding) {
        NumberChart(stats, from, stringResource(R.string.progress_this_week)) {
            TimeBars(weeks.map { week -> week.percent?.let { it / 100f } }, color, stringResource(R.string.lab_reliance_weeks_description, from, values.joinToString(", ")))
        }
    }
}
