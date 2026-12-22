package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.ui.theme.Linguize
import com.evanaronson.linguize.ui.theme.Radii
import com.evanaronson.linguize.ui.theme.Strokes

private val PopupElevation = 8.dp

/** How far the card fades out above its bottom edge while it goes on. */
private val ScrollFade = 32.dp

/**
 * The popup's card, for a check's result and whatever else the popup says: paper with a hairline,
 * content padded inside, and an optional [footer] that runs edge to edge at the bottom. Long
 * content scrolls, with the bottom edge faded while there is more. An app screen's card is a
 * [SectionCard].
 */
@Composable
internal fun ResultSurface(
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val container = Linguize.colors.popup
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Radii.card),
        color = container,
        border = BorderStroke(Strokes.hairline, MaterialTheme.colorScheme.outlineVariant),
        // Floating over another app it casts a shadow; inside a screen it sits flat.
        shadowElevation = if (scrollable) PopupElevation else 0.dp,
    ) {
        val scroll = rememberScrollState()
        Box {
            Column(Modifier.then(if (scrollable) Modifier.verticalScroll(scroll) else Modifier)) {
                Column(
                    Modifier
                        .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = if (footer != null) 14.dp else 18.dp),
                    content = content,
                )
                footer?.invoke()
            }
            // Fades out the bottom edge while there's more to scroll to.
            if (scrollable && scroll.canScrollForward) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(ScrollFade)
                        .background(Brush.verticalGradient(listOf(container.copy(alpha = 0f), container))),
                )
            }
        }
    }
}
