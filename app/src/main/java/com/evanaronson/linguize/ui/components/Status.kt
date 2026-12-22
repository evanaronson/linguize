package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.ui.theme.Radii
import com.evanaronson.linguize.ui.theme.Sizes
import com.evanaronson.linguize.ui.theme.Strokes

/*
 * What a screen or the popup says about itself: working, nothing here, something went wrong,
 * something is right.
 */

private val SpinnerSize = 20.dp

// Working

/**
 * The small spinner, beside words that say what is loading. Then pass `clearAndSetSemantics`, so
 * screen readers hear only the words. A whole page: [PageLoading].
 */
@Composable
fun Spinner(modifier: Modifier = Modifier, size: Dp = SpinnerSize) {
    CircularProgressIndicator(modifier.size(size), strokeWidth = Strokes.strong, color = MaterialTheme.colorScheme.onSurface)
}

/** A page that is reading: a small spinner and what is being read. */
@Composable
fun PageLoading(label: String) {
    Row(
        Modifier.fillMaxWidth().padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spinner(Modifier.clearAndSetSemantics { })
        Quiet(label)
    }
}

/** An ink bar on a light track: a check, a reply or a save under way. Screen readers hear [label]. */
@Composable
internal fun ProgressBar(label: String) {
    LinearProgressIndicator(
        Modifier.fillMaxWidth().semantics { contentDescription = label },
        color = MaterialTheme.colorScheme.onSurface,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
    )
}

// Nothing here

/** What's missing and how it fills, inside a card that has more in it. By itself: [EmptyCard]. */
@Composable
fun EmptyMessage(title: String, hint: String?, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        hint?.let { Quiet(it, Modifier.padding(top = 2.dp)) }
    }
}

/** A page with nothing to show yet: an [EmptyMessage] in a card. */
@Composable
fun EmptyCard(title: String, hint: String?) {
    Spacer(Modifier.height(8.dp))
    SectionCard(contentPadding = CardTextPadding) { EmptyMessage(title, hint) }
}

/** A strip over a screen that says what it can't do without, and the [action] that adds it. */
@Composable
fun NoticeStrip(title: String, text: String, action: String, onAction: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.strip))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(text, style = MaterialTheme.typography.bodySmall)
        }
        LinguizeButton(action, onAction, ButtonKind.Text)
    }
}

// What went wrong, and right

/** Something couldn't be read: what, and Retry. A page built from History's evidence: [EvidenceFailureNotice]. */
@Composable
fun RetryNotice(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Quiet(message)
        LinguizeButton(stringResource(R.string.retry), onRetry, ButtonKind.Text)
    }
}

/** A failed evidence read keeps existing results visible without presenting them as current. */
@Composable
internal fun EvidenceFailureNotice(retained: Boolean, onRetry: () -> Unit) {
    Column {
        CardNote(stringResource(if (retained) R.string.lab_evidence_refresh_failed else R.string.lab_evidence_load_failed))
        LinguizeButton(stringResource(R.string.lab_evidence_retry), onRetry, ButtonKind.Text)
    }
}

/** A title with optional detail: the popup card's whole message, with a check when it's a [success]. */
@Composable
internal fun CardMessage(title: String, detail: String? = null, success: Boolean = false) {
    // Polite live region: a screen reader announces when a check finishes or fails.
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        if (success) SuccessLine(title, style = MaterialTheme.typography.titleMedium)
        else Text(title, style = MaterialTheme.typography.titleMedium)
        if (detail != null) Quiet(detail)
    }
}

/** A checkmark accompanies successful judgments and accepted changes; the words carry the state. */
@Composable
internal fun SuccessLine(
    text: String,
    quiet: Boolean = false,
    style: TextStyle = if (quiet) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleSmall,
) {
    val color = if (quiet) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(painterResource(R.drawable.ic_check), contentDescription = null,
            modifier = Modifier.size(Sizes.iconInText), tint = color)
        Text(text, style = style, color = color)
    }
}
