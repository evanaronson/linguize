package com.evanaronson.linguize.ui.progress

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.Quiet
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.language.scopeLanguageName

/*
 * Lab, Progress IA: every page Progress opens has the same parts, so Words, Your conjugations,
 * Your patterns and Time spent read as one area. A page starts with its language ([ScopeHeader])
 * and a summary card of StatTiles, then its detail, and ends with [HowItsCounted]. Nothing yet is
 * an EmptyCard; reading is PageLoading. Those three are in ui/components.
 */

/**
 * A page's first header: the language it shows ("Catalan"), or "Auto-detect" under
 * Linguize. Pages opened from a tab have no selector, so the page says it.
 */
@Composable
fun ScopeHeader(language: String?) {
    SectionHeader(language?.let { scopeLanguageName(it) } ?: stringResource(R.string.lab_ia_progress_all_languages))
}

/** The last section of a page: how its numbers are made, one short paragraph each. */
@Composable
fun HowItsCounted(paragraphs: List<String>) {
    SectionHeader(stringResource(R.string.lab_ia_progress_how))
    SectionCard(contentPadding = CardTextPadding) {
        paragraphs.forEachIndexed { index, text ->
            if (index > 0) Spacer(Modifier.height(8.dp))
            Quiet(text)
        }
    }
}
