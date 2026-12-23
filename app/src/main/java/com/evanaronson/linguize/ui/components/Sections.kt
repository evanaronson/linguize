package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Radii
import com.evanaronson.linguize.ui.theme.Sizes

/*
 * App screens follow Android's settings layout: a grey ground, a small muted header above
 * each group, and the group's rows in a borderless white card with hairlines between them.
 * Rows that open a page have no chevron; the page title repeats the row's title.
 */

/** Around a screen's content; a lazy list takes it as its contentPadding. */
val ScreenPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp)

/** The padding of a card that holds text rather than rows. */
val CardTextPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)

/** A scrolling app screen on the ground colour. A long list is a LazyColumn with [ScreenPadding] and [cardSegment]. */
@Composable
fun ScreenColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding),
        content = content,
    )
}

/**
 * The small header above a group; [action] sits at its end (View all), or [column], what the numbers at the end
 * of its rows are ([NumberRow]). A title inside a card: [CardLabel].
 */
@Composable
fun SectionHeader(title: String, column: String? = null, action: (@Composable () -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = Sizes.controlHeight)
            .padding(start = 20.dp, top = if (action == null) 14.dp else 4.dp, bottom = if (action == null) 6.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        column?.let { ColumnName(it, Modifier.padding(end = 20.dp)) }
        action?.invoke()
    }
}

/** What the numbers at the end of a list's rows are, over them. */
@Composable
fun ColumnName(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private val SectionCardShape = RoundedCornerShape(Radii.card)

/**
 * A group's card. [content] is padded 20dp at the sides, as rows expect; text by itself takes
 * [CardTextPadding]. Rows with hairlines between them: [ListCard].
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(SectionCardShape)
            .background(Linguize.colors.card)
            .padding(contentPadding),
        content = content,
    )
}

/** A card of rows of different kinds with a hairline between each; null rows are skipped. */
@Composable
fun ListCard(vararg rows: (@Composable () -> Unit)?, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        rows.filterNotNull().forEachIndexed { index, row ->
            if (index > 0) RowDivider()
            row()
        }
    }
}

/**
 * A card with one [row] per item and a hairline between each. [itemKey] keeps a row's state with
 * its item as the list changes. Long lists are lazy and use [cardSegment].
 */
@Composable
fun <T> ListCard(
    items: List<T>,
    modifier: Modifier = Modifier,
    itemKey: ((T) -> Any)? = null,
    row: @Composable (T) -> Unit,
) {
    SectionCard(modifier) {
        items.forEachIndexed { index, item ->
            if (itemKey == null) {
                if (index > 0) RowDivider()
                row(item)
            } else {
                key(itemKey(item)) {
                    if (index > 0) RowDivider()
                    row(item)
                }
            }
        }
    }
}

/** The hairline between rows, for a card [ListCard] can't draw. Between other parts of a card: [Hairline]. */
@Composable
fun RowDivider() {
    HorizontalDivider(color = Linguize.colors.rowDivider)
}

/**
 * A row in a card: a title and an optional muted summary, with [trailing] at the end
 * (a text button or a switch). The whole row is the target when [onClick] is set.
 */
@Composable
fun ListRow(
    title: String,
    summary: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    summaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    /** Deletes something: the title and the press are proof red, the summary stays muted. */
    destructive: Boolean = false,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    // Around the whole row, not only its title: the ripple takes this colour too.
    CompositionLocalProvider(
        LocalContentColor provides if (destructive) MaterialTheme.colorScheme.error else LocalContentColor.current,
    ) {
        Row(
            modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClickLabel = onClickLabel, onClick = onClick) else Modifier)
                .heightIn(min = Sizes.rowHeight)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RowText(title, summary, Modifier.weight(1f), summaryColor)
            trailing?.invoke(this)
        }
    }
}

/** A row's words, for a row that isn't a [ListRow]: a title over an optional muted summary. */
@Composable
fun RowText(
    title: String,
    summary: String?,
    modifier: Modifier = Modifier,
    summaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        if (!summary.isNullOrEmpty()) {
            Text(summary, style = MaterialTheme.typography.bodyMedium, color = summaryColor)
        }
    }
}

/** A row with an inline switch; the switch is on in the brand colour. */
@Composable
fun SwitchRow(title: String, summary: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = Sizes.rowHeight)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        RowText(title, summary, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null, colors = brandSwitchColors())
    }
}

@Composable
internal fun brandSwitchColors() = SwitchDefaults.colors(
    checkedTrackColor = Linguize.colors.proof,
    checkedBorderColor = Linguize.colors.proof,
    checkedThumbColor = Linguize.colors.onProof,
    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
    uncheckedBorderColor = MaterialTheme.colorScheme.outline,
    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

/**
 * One option of a choice: a radio (or, with [multiple], a checkbox), its name and what it does.
 * All of them in a card: [ChoiceCard].
 */
@Composable
fun ChoiceRow(
    title: String,
    description: String?,
    selected: Boolean,
    onClick: () -> Unit,
    multiple: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(
                if (multiple) Modifier.toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() })
                else Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
            )
            .heightIn(min = Sizes.rowHeight)
            .padding(vertical = 12.dp),
        verticalAlignment = if (description == null) Alignment.CenterVertically else Alignment.Top,
    ) {
        if (multiple) Checkbox(checked = selected, onCheckedChange = null)
        else RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(16.dp))
        // A dialog greys its text, and these are what it is about.
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) { RowText(title, description, Modifier.weight(1f)) }
    }
}

/**
 * The options of one choice in a card: radios, or checkboxes with [multiple]. [description] is
 * null for options that need no explanation. A page that is only this choice: [ChoicePage]. A
 * filter over what a page shows: [FilterDropdown].
 */
@Composable
fun <T> ChoiceCard(
    options: List<T>,
    selected: (T) -> Boolean,
    label: @Composable (T) -> String,
    description: @Composable (T) -> String?,
    onSelect: (T) -> Unit,
    multiple: Boolean = false,
) {
    ListCard(options, if (multiple) Modifier else Modifier.selectableGroup()) { option ->
        ChoiceRow(label(option), description(option), selected(option), { onSelect(option) }, multiple)
    }
}

/** A settings page that is one choice: a [ChoiceCard], then [note] and [footer] under it. */
@Composable
fun <T> ChoicePage(
    options: List<T>,
    selected: (T) -> Boolean,
    label: @Composable (T) -> String,
    description: @Composable (T) -> String?,
    onSelect: (T) -> Unit,
    note: String? = null,
    multiple: Boolean = false,
    footer: @Composable () -> Unit = {},
) {
    ScreenColumn {
        Spacer(Modifier.height(8.dp))
        ChoiceCard(options, selected, label, description, onSelect, multiple)
        note?.let { CardNote(it) }
        footer()
    }
}

/** Muted text under a card, aligned with its rows. Inside a card, or by itself: [Quiet]. */
@Composable
fun CardNote(text: String, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = color,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
    )
}

/**
 * One item of a card drawn across a lazy list: the card's colour, with the card's top
 * corners on the [first] item and its bottom corners on the [last].
 */
@Composable
fun Modifier.cardSegment(first: Boolean, last: Boolean): Modifier {
    val radius = Radii.card
    val shape = RoundedCornerShape(
        topStart = if (first) radius else 0.dp, topEnd = if (first) radius else 0.dp,
        bottomStart = if (last) radius else 0.dp, bottomEnd = if (last) radius else 0.dp,
    )
    return this
        .fillMaxWidth()
        .clip(shape)
        .background(Linguize.colors.card)
        .padding(start = 20.dp, end = 20.dp, top = if (first) 4.dp else 0.dp, bottom = if (last) 4.dp else 0.dp)
}
