package com.evanaronson.linguize.ui.progress

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.ui.components.CardTextPadding
import com.evanaronson.linguize.ui.components.Chevron
import com.evanaronson.linguize.ui.components.Quiet
import com.evanaronson.linguize.ui.components.SectionCard
import com.evanaronson.linguize.ui.language.LanguageIcon
import com.evanaronson.linguize.ui.language.LanguageOption
import com.evanaronson.linguize.ui.theme.Alphas
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Radii

/*
 * What Progress and the pages it opens have in common. A page has two levels of header: whose numbers these are
 * ([ScopeHeading]; on a page of its own, the top bar's subtitle), then what each card counts or the time it is about
 * (SectionHeader). An arrow is on everything that opens, and only there. The numbers are in ui/components/Stats.kt.
 */

private val PlaceHeight = 132.dp
private val HeadingHeight = 64.dp
private val FirstHeadingHeight = 40.dp

/** The languages in use, in their order on Progress. A language's lines have one colour everywhere: by its place here. */
val LocalLanguageOrder = compositionLocalOf<List<String>> { emptyList() }

/** The colour of [language]'s charts, on every page: red for the first language in use, black for the second. */
@Composable
@ReadOnlyComposable
fun languageColor(language: String?): Color = when (LocalLanguageOrder.current.indexOf(language).coerceAtLeast(0) % 4) {
    0 -> Linguize.colors.proof
    1 -> MaterialTheme.colorScheme.onSurface
    2 -> Linguize.colors.proof.copy(alpha = Alphas.thirdLanguage)
    else -> MaterialTheme.colorScheme.outline
}

/** Whose numbers follow: a language with its flag, or all of them without [option]. [first]: nothing is above it. */
@Composable
fun ScopeHeading(title: String, option: LanguageOption? = null, first: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = if (first) FirstHeadingHeight else HeadingHeight)
            // The header below brings space of its own.
            .padding(start = 20.dp, top = if (first) 8.dp else 32.dp, end = 8.dp)
            .semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        option?.let { LanguageIcon(it, Modifier.clearAndSetSemantics { }) }
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}

/** A card that opens a page as a whole, with its arrow at the top. Without [onOpen], a card like any other. */
@Composable
fun OpenCard(onOpen: (() -> Unit)?, openLabel: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Box {
        SectionCard(
            if (onOpen == null) Modifier else Modifier.clip(RoundedCornerShape(Radii.card)).clickable(onClickLabel = openLabel, onClick = onOpen),
            CardTextPadding,
            content,
        )
        if (onOpen != null) Chevron(Modifier.align(Alignment.TopEnd).padding(20.dp))
    }
}

/** A page to go to: its [title], and what is there for the writer. */
class Place(@DrawableRes val icon: Int, val title: String, val about: String, val onOpen: () -> Unit)

/**
 * Pages to go to, two beside each other. They have no numbers and aren't white: a white card is what the writer
 * did, a tile is somewhere to go.
 */
@Composable
fun Places(places: List<Place>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        places.chunked(2).forEach { pair ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { PlaceTile(it, Modifier.weight(1f).fillMaxHeight()) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PlaceTile(place: Place, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(Radii.card))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable(onClick = place.onOpen)
            .heightIn(min = PlaceHeight)
            .padding(16.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(place.icon), contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Spacer(Modifier.weight(1f))
            Chevron()
        }
        Text(place.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        Quiet(place.about)
    }
}
