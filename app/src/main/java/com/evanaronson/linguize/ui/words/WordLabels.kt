package com.evanaronson.linguize.ui.words

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.Language
import com.evanaronson.linguize.core.corpus.Lexeme
import com.evanaronson.linguize.core.corpus.Pos
import com.evanaronson.linguize.core.words.WordLevel
import com.evanaronson.linguize.ui.components.uiLocale
import com.evanaronson.linguize.ui.text.displayName
import com.evanaronson.linguize.ui.text.labelResource
import java.util.Locale

/** The part of speech: noun, verb, adjective…; null when it isn't known. */
@get:StringRes
internal val Pos.labelResource: Int?
    get() = when (this) {
        Pos.Noun -> R.string.lab_words_pos_noun
        Pos.Verb -> R.string.lab_words_pos_verb
        Pos.Adjective -> R.string.lab_words_pos_adjective
        Pos.Adverb -> R.string.lab_words_pos_adverb
        Pos.Pronoun -> R.string.lab_words_pos_pronoun
        Pos.Determiner -> R.string.lab_words_pos_determiner
        Pos.Article -> R.string.lab_words_pos_article
        Pos.Preposition -> R.string.lab_words_pos_preposition
        Pos.Conjunction -> R.string.lab_words_pos_conjunction
        Pos.Numeral -> R.string.lab_words_pos_numeral
        Pos.Interjection -> R.string.lab_words_pos_interjection
        Pos.Other -> R.string.lab_words_pos_other
        Pos.Unknown -> null
    }

/** "el (article)"; just the lemma when nothing is known about its part of speech. */
@Composable
internal fun lexemeTitle(lexeme: Lexeme): String =
    lexeme.pos.labelResource?.let { stringResource(R.string.lab_words_lexeme, lexeme.lemma, stringResource(it)) } ?: lexeme.lemma

@Composable
internal fun levelLabel(level: WordLevel): String = stringResource(
    when (level) {
        WordLevel.Forms -> R.string.progress_level_forms
        WordLevel.Lexemes -> R.string.progress_level_words
        WordLevel.Lemmas -> R.string.progress_level_entries
    },
)

/** What counts as one word at [level], by example. */
@Composable
internal fun levelAbout(level: WordLevel): String = stringResource(
    when (level) {
        WordLevel.Forms -> R.string.progress_level_forms_about
        WordLevel.Lexemes -> R.string.progress_level_words_about
        WordLevel.Lemmas -> R.string.progress_level_entries_about
    },
)

/** A language's name: Catalan, Spanish, or another the corpus holds. */
@Composable
internal fun languageLabel(code: String?): String {
    val locale = LocalResources.current.uiLocale
    return Language.forCode(code)?.displayName()
        ?: code?.let { Locale.forLanguageTag(it).getDisplayLanguage(locale) }?.takeIf { it.isNotBlank() && it != code }
            ?.replaceFirstChar { it.titlecase(locale) }
        ?: stringResource(R.string.lab_words_other_language)
}
