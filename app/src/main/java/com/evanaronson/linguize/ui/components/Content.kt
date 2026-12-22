package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Radii
import com.evanaronson.linguize.ui.theme.Sizes

/*
 * Pieces shared by the card and the app screens. Two visual rules hold everywhere:
 * an underline is a change you can accept, and a row with a chevron opens more detail
 * or a reading you can clarify.
 */

internal val InsetShape = RoundedCornerShape(Radii.inset)

/** The grey inset inside a card, as wide as the card lets it. Any padding inside comes after it. Only text: [TextBlock]. */
@Composable
fun Modifier.insetPanel(): Modifier = fillMaxWidth().clip(InsetShape).background(Linguize.colors.panel)

/** Text set apart on the grey inset: a meaning, a translation, saved text. Selectable. */
@Composable
fun TextBlock(text: String, modifier: Modifier = Modifier) {
    SelectionContainer {
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = modifier.insetPanel().padding(12.dp),
        )
    }
}

private val ChevronSize = 22.sp
private val ChevronLineHeight = 20.sp

/**
 * "›", or "‹" right to left: the row goes somewhere. Decoration only: screen readers skip it.
 * Something that opens in place is a [Disclosure].
 */
@Composable
fun Chevron(modifier: Modifier = Modifier) {
    Text(
        if (LocalLayoutDirection.current == LayoutDirection.Rtl) "‹" else "›",
        fontSize = ChevronSize,
        lineHeight = ChevronLineHeight,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.clearAndSetSemantics {},
    )
}

/**
 * A full-width drill-down row: a reading the writer can clarify ("Clarify what you mean ›").
 * At a card's foot, edge to edge: [FooterRow].
 */
@Composable
fun ClarifyLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, onClickLabel: String? = null) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.cell))
            .clickable(onClickLabel = onClickLabel, onClick = onClick)
            .heightIn(min = Sizes.touchTarget)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f))
        Chevron()
    }
}

/**
 * A drill-down at the bottom of a card, edge to edge under a hairline: a title, a muted
 * subtitle and a chevron. The card's last item; place it outside the card's padding.
 */
@Composable
fun FooterRow(title: String, subtitle: String, onClick: () -> Unit, onClickLabel: String? = null) {
    Column {
        Hairline()
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = onClickLabel, onClick = onClick)
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                CardLabel(title)
                Caption(subtitle, Modifier.padding(top = 2.dp))
            }
            Chevron()
        }
    }
}

/** A hairline between parts of a card. Between a card's rows: [RowDivider]. */
@Composable
fun Hairline(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier, color = MaterialTheme.colorScheme.outlineVariant)
}
