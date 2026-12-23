package com.evanaronson.linguize.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow

/*
 * What a text beside the content is for picks its style: all but [CardLabel] are muted. The
 * content itself is a plain Text in one of Material's styles. A text cut at its maxLines ends
 * in an ellipsis.
 */

/**
 * Muted body text: a status, an explanation, an empty state's hint. Smaller, under or beside
 * something else: [Caption]. Under a card, in line with its rows: [CardNote].
 */
@Composable
fun Quiet(text: String, modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) =
    Muted(text, MaterialTheme.typography.bodyMedium, modifier, maxLines)

/** Muted small text that explains what it's under or beside. A date, a source or a field's name: [Meta]. */
@Composable
fun Caption(text: String, modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) =
    Muted(text, MaterialTheme.typography.bodySmall, modifier, maxLines)

/** A muted label: when and where something was written, a field's name, the ends of a chart. A sentence: [Caption]. */
@Composable
fun Meta(text: String, modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) =
    Muted(text, MaterialTheme.typography.labelMedium, modifier, maxLines)

/** The smallest muted text, where even [Caption] is too large: a scale's ends, the note under an answer. */
@Composable
fun FinePrint(text: String, modifier: Modifier = Modifier) =
    Muted(text, MaterialTheme.typography.labelSmall, modifier)

/**
 * A small title inside a card, a heading to screen readers with [isHeading]. Above a card: [SectionHeader].
 * With no [color] it takes the one around it, which in the popup isn't onSurface: pass one only on purpose.
 */
@Composable
fun CardLabel(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified, isHeading: Boolean = false) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = color,
        modifier = if (isHeading) modifier.semantics { heading() } else modifier,
    )
}

@Composable
private fun Muted(text: String, style: TextStyle, modifier: Modifier, maxLines: Int = Int.MAX_VALUE) {
    Text(
        text,
        style = style,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = maxLines,
        overflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis,
        modifier = modifier,
    )
}
