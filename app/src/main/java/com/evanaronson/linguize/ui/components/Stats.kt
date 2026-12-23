package com.evanaronson.linguize.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.ui.components.uiLocale
import com.evanaronson.linguize.ui.motion.Motion
import com.evanaronson.linguize.ui.theme.Sizes

/*
 * How every page shows a number: a [Stat] in [Stats], or a [NumberRow] of a list. What a number is stands
 * under it or at the end of the list's header. How it is counted is in the page's menu ([PageMenu]).
 */

/** A number and what it is, said without explaining it: "278", "Total unique words". */
@Immutable
data class Stat(val value: String, val label: String)

/**
 * Numbers two beside each other, in order, each over its label. One by itself takes the width. They have one
 * size on every page. [small] is only for [MoreStats].
 */
@Composable
fun Stats(stats: List<Stat>, modifier: Modifier = Modifier, small: Boolean = false) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        stats.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                pair.forEach { StatText(it, small, Modifier.weight(1f)) }
                if (pair.size == 1 && stats.size > 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatText(stat: Stat, small: Boolean, modifier: Modifier) {
    Column(modifier.semantics(mergeDescendants = true) { }) {
        val style = MaterialTheme.typography.run { if (small) titleMedium else headlineSmall }
        Text(stat.value, style = style, fontWeight = FontWeight.Medium)
        Quiet(stat.label)
    }
}

/** The space at the end of a card whose last part is [MoreStats], in place of `CardTextPadding`'s. */
val MoreStatsCardPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 8.dp)

/** Numbers of one kind under a [title]: "Different forms used each month". */
@Immutable
data class StatGroup(val title: String, val stats: List<Stat>)

/**
 * The rest of a page's numbers, at the end of its first card, which has [MoreStatsCardPadding]. Closed until
 * pressed. [groups] come after [stats], each under its title.
 */
@Composable
fun MoreStats(stats: List<Stat>, open: Boolean, onOpenChange: (Boolean) -> Unit, groups: List<StatGroup> = emptyList()) {
    AnimatedVisibility(visible = open, enter = Motion.expandIn(), exit = Motion.collapseOut()) {
        Column {
            Stats(stats, Modifier.padding(top = 20.dp), small = true)
            groups.forEach { group ->
                CardLabel(group.title, Modifier.padding(top = 20.dp, bottom = 12.dp))
                Stats(group.stats, small = true)
            }
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .disclosureToggle(open, onOpenChange)
            .heightIn(min = Sizes.touchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(if (open) R.string.progress_fewer_stats else R.string.progress_more_stats),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.weight(1f),
        )
        DisclosureChevron(open)
    }
}

/**
 * A row of a list with a number at its end: its [title], a word or two [about] it, the number. What the
 * numbers are is at the end of the list's header ([SectionHeader]'s column). With [onOpen] it opens, and has an arrow.
 */
@Composable
fun NumberRow(
    title: String,
    modifier: Modifier = Modifier,
    about: String? = null,
    value: String? = null,
    onOpenLabel: String? = null,
    onOpen: (() -> Unit)? = null,
) {
    ListRow(title, about, modifier, onOpen, onOpenLabel) {
        value?.let {
            Text(it, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, textAlign = TextAlign.End, softWrap = false)
        }
        if (onOpen != null) Chevron()
    }
}

/** Under a list that shows its first few: how many there are in all, and the rest on a press. [spoken]: what they are. */
@Composable
fun ShowAll(count: Int, spoken: String, onOpen: () -> Unit) {
    val text = stringResource(R.string.progress_show_all, count.grouped())
    LinguizeButton(
        text, onOpen, ButtonKind.Text,
        Modifier.padding(start = 8.dp, top = 4.dp).semantics { contentDescription = "$text $spoken" },
    )
}

/** "1,204", as the app's language writes it. */
@Composable
internal fun Int.grouped(): String = String.format(LocalResources.current.uiLocale, "%,d", this)
