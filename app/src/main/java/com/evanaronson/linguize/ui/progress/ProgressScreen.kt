package com.evanaronson.linguize.ui.progress

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.chat.TranslationReliance
import com.evanaronson.linguize.core.conjugations.ConjugationReport
import com.evanaronson.linguize.core.language.LanguageScope
import com.evanaronson.linguize.core.time.TimeReport
import com.evanaronson.linguize.core.words.LanguageWords
import com.evanaronson.linguize.core.words.WordList
import com.evanaronson.linguize.data.phrasebook.Phrase
import com.evanaronson.linguize.data.phrasebook.PhrasebookStore
import com.evanaronson.linguize.ui.components.ButtonKind
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.DayCount
import com.evanaronson.linguize.ui.components.EmptyMessage
import com.evanaronson.linguize.ui.components.EvidenceFailureNotice
import com.evanaronson.linguize.ui.components.LinguizeButton
import com.evanaronson.linguize.ui.components.PageLoading
import com.evanaronson.linguize.ui.components.ScreenColumn
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.grouped
import com.evanaronson.linguize.ui.conjugations.CONJUGATION_LANGUAGES
import com.evanaronson.linguize.ui.conjugations.ConjugationsViewModel
import com.evanaronson.linguize.ui.language.LanguageOption
import com.evanaronson.linguize.ui.language.scopeLanguageName
import com.evanaronson.linguize.ui.reliance.translationReliance
import com.evanaronson.linguize.ui.time.TimeDays
import com.evanaronson.linguize.ui.time.duration
import com.evanaronson.linguize.ui.time.timeSpent
import com.evanaronson.linguize.ui.time.timeToType
import com.evanaronson.linguize.ui.words.WordsViewModel
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/** A page Progress opens. [Language] is Progress itself for one language, from its card under All languages. */
enum class ProgressView { Language, Words, Conjugations, Patterns, Phrasebook, Time, Translations }

/** What Progress shows. */
internal sealed interface ProgressContent {
    /** Nothing written, in the language chosen or in any. */
    data object Nothing : ProgressContent

    /** One language: its pages, its week, and how it grew. */
    data class One(val language: String) : ProgressContent

    /** Every language together, then a card for each. */
    data class All(val languages: List<String>) : ProgressContent
}

/**
 * What to show with [chosen] (null: All languages), for the languages [found] in the writer's data. With one
 * language in use there is only its page: all of one is that one. A language that has only phrases has a page
 * too, or its Phrasebook couldn't be reached.
 */
internal fun progressContent(chosen: String?, found: Collection<String?>, mine: List<String> = LanguageScope.DEFAULT_LANGUAGES): ProgressContent {
    if (found.none(LanguageScope::isCode)) return ProgressContent.Nothing
    val used = LanguageScope.inUse(found, mine)
    return when {
        chosen != null -> if (chosen in used) ProgressContent.One(chosen) else ProgressContent.Nothing
        used.size == 1 -> ProgressContent.One(used.single())
        else -> ProgressContent.All(used)
    }
}

/** The pages of [language], by what the writer finds there. Conjugations only where the app knows the verbs. */
internal fun progressPlaces(language: String): List<ProgressView> = listOfNotNull(
    ProgressView.Words,
    ProgressView.Patterns,
    ProgressView.Conjugations.takeIf { language in CONJUGATION_LANGUAGES },
    ProgressView.Phrasebook,
)

/**
 * Progress, one of the four destinations: how the writer is doing, all read from History. Nothing here asks a
 * model or suggests anything. It follows the language in the top bar: under All languages it has everything
 * together and then each language's week, whose card opens that language's page, with Back and without
 * changing the app's language. [inside]: it is that page.
 */
@Composable
fun ProgressScreen(
    words: WordsViewModel,
    conjugations: ConjugationsViewModel,
    language: String?,
    /** The selector's languages, for their order and flags (Spanish's follows the variety). */
    languageOptions: StateFlow<List<LanguageOption>>,
    inside: Boolean = false,
    onOpenChat: () -> Unit = {},
    /** Opens a page, of one language or with null of all. */
    onOpen: (ProgressView, String?) -> Unit,
) {
    val wordsState by words.state.collectAsState()
    val conjugationsState by conjugations.state.collectAsState()
    val options by languageOptions.collectAsState()
    LaunchedEffect(conjugations) { conjugations.refresh() }
    val time = timeSpent()
    val overview = time?.overview?.collectAsState()?.value
    LaunchedEffect(time) { time?.refreshOverview() }
    val reliance = translationReliance()
    val relianceState = reliance?.state?.collectAsState()?.value
    LaunchedEffect(reliance) { reliance?.refresh() }
    val phrases = rememberPhrases()

    val byLanguage = wordsState.index?.languages.orEmpty().associateBy { it.language }
    val failed = wordsState.evidenceFailed || conjugationsState.failed
    val loading = (wordsState.index == null && !wordsState.evidenceFailed) || (conjugationsState.loading && !conjugationsState.failed) ||
        overview == null
    val found = byLanguage.filterValues { it.totalWords > 0 }.keys + phrases.orEmpty().map { it.language } +
        conjugationsState.reports.filterValues { !it.isEmpty }.keys + overview?.all?.languages.orEmpty().map { it.language }

    fun option(code: String) = options.firstOrNull { it.code == code } ?: LanguageOption(code)

    // Another language is another page, so it starts at the top.
    key(language) {
        ScreenColumn {
            if (failed) {
                EvidenceFailureNotice(wordsState.index != null || conjugationsState.reports.isNotEmpty()) {
                    words.refresh()
                    conjugations.refresh()
                }
            }
            if (loading || overview == null) {
                PageLoading(stringResource(R.string.lab_home_ia_progress))
                return@ScreenColumn
            }
            when (val content = progressContent(language, found, options.map { it.code })) {
                ProgressContent.Nothing -> if (!failed) NothingYet(onOpenChat)
                is ProgressContent.One -> {
                    val code = content.language
                    val report = overview.of(code)
                    if (!inside) ScopeHeading(scopeLanguageName(code), option(code), first = true)
                    SectionHeader(stringResource(R.string.progress_explore))
                    Places(progressPlaces(code).map { view -> place(view) { onOpen(view, code) } })
                    SectionHeader(stringResource(R.string.progress_this_week))
                    SectionCard(contentPadding = CardTextPadding) {
                        Stats(weekStats(code, report, byLanguage[code], conjugationsState.reports[code]))
                    }
                    TimePerDay(report) { onOpen(ProgressView.Time, code) }
                    TotalWords(listOfNotNull(byLanguage[code]), report.today, ::option)
                    SectionHeader(stringResource(R.string.lab_reliance_title))
                    OpenCard({ onOpen(ProgressView.Translations, code) }, stringResource(R.string.lab_reliance_open)) {
                        Stats(listOf(Stat(repliesTranslated(relianceState?.report(code)), stringResource(R.string.progress_replies_all_time))))
                    }
                }
                is ProgressContent.All -> {
                    ScopeHeading(stringResource(R.string.progress_all_languages), first = true)
                    TimePerDay(overview.all) { onOpen(ProgressView.Time, null) }
                    TotalWords(content.languages.mapNotNull(byLanguage::get), overview.all.today, ::option)
                    content.languages.forEach { code ->
                        val name = scopeLanguageName(code)
                        ScopeHeading(name, option(code))
                        SectionHeader(stringResource(R.string.progress_this_week))
                        OpenCard({ onOpen(ProgressView.Language, code) }, stringResource(R.string.progress_open_language, name)) {
                            Stats(weekStats(code, overview.of(code), byLanguage[code], conjugationsState.reports[code]))
                        }
                    }
                }
            }
        }
    }
}

/** The four numbers of a language's week, the same on its card and on its page. */
@Composable
private fun weekStats(language: String, time: TimeReport, words: LanguageWords?, conjugations: ConjugationReport?): List<Stat> {
    val monday = time.monday.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val fresh = remember(words, monday) { words?.newSince(monday) ?: 0 }
    return listOfNotNull(
        Stat(duration(time.thisWeek.totalMs), stringResource(R.string.progress_time_spent)),
        Stat(fresh.grouped(), stringResource(R.string.progress_new_words)),
        timeToType(time.msPerWordThisWeek),
        if (language in CONJUGATION_LANGUAGES) Stat((conjugations?.gridCellsUsedSince(monday) ?: 0).grouped(), stringResource(R.string.progress_verb_forms)) else null,
    )
}

/** Time, all of it and this week's, and a square for each day. */
@Composable
private fun TimePerDay(report: TimeReport, onOpen: () -> Unit) {
    SectionHeader(stringResource(R.string.progress_time_per_day))
    OpenCard(onOpen, stringResource(R.string.lab_time_spent_title)) {
        Stats(listOf(
            Stat(duration(report.allTime.totalMs), stringResource(R.string.progress_all_time)),
            Stat(duration(report.thisWeek.totalMs), stringResource(R.string.progress_this_week)),
        ))
        TimeDays(report, Modifier.padding(top = 16.dp))
    }
}

/** How the words of each language grew. Nothing until one is used right. */
@Composable
private fun TotalWords(languages: List<LanguageWords>, today: LocalDate, option: (String) -> LanguageOption) {
    val lines = remember(languages) {
        languages.mapNotNull { words ->
            val growth = WordList.growth(words.rows(words.usualLevel), null).map { DayCount(it.day, it.words) }
            words.language?.takeIf { growth.isNotEmpty() }?.let { it to growth }
        }
    }
    if (lines.isEmpty()) return
    SectionHeader(stringResource(R.string.progress_total_words))
    SectionCard(contentPadding = CardTextPadding) { WordLines(lines.map { (code, growth) -> LanguageGrowth(option(code), growth) }, today) }
}

/** "42%", or "3 of 8" while a percentage would say more than there is, or Not yet. */
@Composable
internal fun repliesTranslated(report: TranslationReliance?): String {
    if (report == null || report.isEmpty) return stringResource(R.string.progress_not_yet)
    return report.percent?.let { stringResource(R.string.progress_percent, it) }
        ?: stringResource(R.string.progress_of, report.needed.grouped(), report.replies.grouped())
}

@Composable
private fun place(view: ProgressView, onOpen: () -> Unit): Place = when (view) {
    ProgressView.Words -> Place(R.drawable.ic_progress_words, stringResource(R.string.lab_words_title), stringResource(R.string.progress_words_about), onOpen)
    ProgressView.Patterns -> Place(R.drawable.ic_progress_patterns, stringResource(R.string.lab_patterns_title), stringResource(R.string.progress_patterns_about), onOpen)
    ProgressView.Conjugations -> Place(R.drawable.ic_progress_conjugations, stringResource(R.string.lab_conjugations_title), stringResource(R.string.progress_conjugations_about), onOpen)
    else -> Place(R.drawable.ic_lab_phrasebook_star, stringResource(R.string.lab_phrasebook_title), stringResource(R.string.progress_phrasebook_about), onOpen)
}

@Composable
private fun NothingYet(onOpenChat: () -> Unit) {
    Spacer(Modifier.height(8.dp))
    SectionCard(contentPadding = CardTextPadding) {
        EmptyMessage(stringResource(R.string.progress_empty_title), stringResource(R.string.progress_empty))
        LinguizeButton(stringResource(R.string.progress_open_chat), onOpenChat, ButtonKind.Tonal, Modifier.padding(top = 12.dp))
    }
}

/** Gives what is inside each language its colour ([languageColor]): by its place among those written in. */
@Composable
fun ProvideLanguageOrder(words: WordsViewModel, languageOptions: StateFlow<List<LanguageOption>>, content: @Composable () -> Unit) {
    val state by words.state.collectAsState()
    val options by languageOptions.collectAsState()
    val order = remember(state.index, options) {
        LanguageScope.inUse(state.index?.languages.orEmpty().filter { it.totalWords > 0 }.map { it.language }, options.map { it.code })
    }
    CompositionLocalProvider(LocalLanguageOrder provides order, content = content)
}

/** Every saved phrase; null until the file has been read. */
@Composable
private fun rememberPhrases(): List<Phrase>? {
    val context = LocalContext.current
    val store = remember(context) { PhrasebookStore.of(context) }
    val phrases by store.phrases.collectAsState()
    LaunchedEffect(store) {
        try {
            withContext(Dispatchers.IO) { store.load() }
        } catch (_: java.io.IOException) {
            // Its page presents the load error and retry.
        }
    }
    return phrases
}
