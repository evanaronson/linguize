package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import com.evanaronson.linguize.App
import com.evanaronson.linguize.core.Language
import com.evanaronson.linguize.core.language.LanguageScope
import com.evanaronson.linguize.ui.language.LanguageIcon
import com.evanaronson.linguize.ui.language.LanguageOption
import com.evanaronson.linguize.ui.language.brandName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.evanaronson.linguize.ui.text.displayName
import com.evanaronson.linguize.ui.theme.Sizes

/**
 * "Auto-detect ▾": picks the language to check as, from auto-detect (null) and the writer's
 * languages ([options]; by default [rememberMyLanguages]), plus [selected] if it isn't one of
 * them. For the popup, and drawn as a [MenuButton]; the app's own pages have the selector in the
 * top bar.
 */
@Composable
fun LanguagePicker(
    selected: Language?,
    onSelect: (Language?) -> Unit,
    modifier: Modifier = Modifier,
    options: List<Language> = rememberMyLanguages(),
) {
    val entries = (listOf<Language?>(null) + options + listOfNotNull(selected)).distinctBy { it?.code }
    val name = label(selected)
    val varieties = rememberVarieties()
    MenuButton(
        ButtonKind.Tonal,
        description = stringResource(R.string.language_accessibility, name,
            selected?.displayName() ?: stringResource(R.string.detect_language)),
        modifier = modifier,
        menu = { close ->
            // As they were when it opened: rows don't move under a finger once the languages are read.
            val shown = remember { entries }
            val chosen = remember { selected }
            val flags = remember { varieties }
            shown.forEach { entry ->
                LanguageOptionRow(entry, entry == chosen, flags) {
                    close()
                    onSelect(entry)
                }
            }
        },
    ) {
        PickerIcon(selected, varieties, Modifier.clearAndSetSemantics {})
        Spacer(Modifier.width(8.dp))
        Text(name)
    }
}

/** Lab, lang-selector: the selector's circular icon for [language] (Linguize's mark for Auto), with the writer's variety. */
@Composable
private fun PickerIcon(language: Language?, varieties: Map<String, String?>, modifier: Modifier = Modifier) {
    LanguageIcon(language?.let { LanguageOption(it.code, varieties[it.code]) }, modifier, size = Sizes.iconInControl)
}

@Composable
private fun LanguageOptionRow(language: Language?, chosen: Boolean, varieties: Map<String, String?>, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .selectable(selected = chosen, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PickerIcon(language, varieties, Modifier.clearAndSetSemantics {})
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label(language), style = MaterialTheme.typography.bodyLarge)
            Caption(language?.displayName() ?: stringResource(R.string.detect_language))
        }
        Spacer(Modifier.width(16.dp))
        Text(
            if (chosen) "✓" else " ",
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

/**
 * Auto-detect is an action, distinct from the app's brand. Languages have the selector's brand
 * names (Lab, lang-selector: "Catalanize", "Gallicize", from the language catalog), else the
 * language's own name.
 */
@Composable
private fun label(language: Language?): String =
    if (language == null) stringResource(R.string.auto_detect) else brandName(language.code)

/** Lab, lang-selector: each writing profile's variety by language, for Castilianize's flag; empty until read. */
@Composable
private fun rememberVarieties(): Map<String, String?> {
    val context = LocalContext.current
    val varieties by produceState(emptyMap<String, String?>(), context) {
        withContext(Dispatchers.IO) {
            runCatching { App.of(context).settings.writingProfiles.associate { it.language to it.variety } }.getOrNull()
        }?.let { value = it }
    }
    return varieties
}

/**
 * Lab, language-generic: the writer's languages, read once off the main thread; Catalan and
 * Spanish until then (or where the app's settings can't be reached, as in a preview).
 */
@Composable
fun rememberMyLanguages(): List<Language> {
    val context = LocalContext.current
    val codes by produceState(LanguageScope.DEFAULT_LANGUAGES, context) {
        withContext(Dispatchers.IO) {
            runCatching { App.of(context).settings.myLanguages.codes }.getOrNull()
        }?.let { value = it }
    }
    return remember(codes) { codes.mapNotNull(Language::forCode) }
}
