package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

private val MenuElevation = 6.dp
private val MenuMinWidth = 220.dp
private val MenuMaxWidth = 320.dp

/** A menu in the existing window, including accessibility windows without popup tokens. */
class MenuState {
    internal var owner by mutableStateOf<Any?>(null)
        private set
    internal var anchor by mutableStateOf(Rect.Zero)
        private set
    internal var content by mutableStateOf<(@Composable () -> Unit)?>(null)
        private set

    internal fun show(owner: Any, anchor: Rect, content: @Composable () -> Unit) {
        this.owner = owner
        this.anchor = anchor
        this.content = content
    }

    internal fun move(owner: Any, anchor: Rect) {
        if (this.owner === owner) this.anchor = anchor
    }

    /** True when Back closed a menu rather than the underlying card. */
    fun dismiss(): Boolean {
        if (owner == null) return false
        owner = null
        content = null
        return true
    }
}

internal val LocalMenuState = staticCompositionLocalOf<MenuState> { error("MenuHost is required") }

/** The layer [content]'s menus open in, over it. The theme puts one in every window ([MenuState] is its handle). */
@Composable
fun MenuHost(state: MenuState, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalMenuState provides state) {
        Box(Modifier.fillMaxSize()) {
            content()
            val menu = state.content
            if (menu != null) {
                // Activities use their dispatcher; the accessibility window calls dismiss itself.
                NavigationBackHandler { state.dismiss() }
                Box(Modifier.matchParentSize().clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { state.dismiss() },
                ))
                var bounds by remember { mutableStateOf(Rect.Zero) }
                Layout(
                    content = menu,
                    modifier = Modifier.fillMaxSize().safeDrawingPadding()
                        .onGloballyPositioned { bounds = it.boundsInRoot() },
                ) { measurables, constraints ->
                    val anchor = state.anchor.translate(-bounds.left, -bounds.top)
                    val gap = 4.dp.roundToPx()
                    val below = (constraints.maxHeight - anchor.bottom.toInt() - gap).coerceAtLeast(0)
                    val above = (anchor.top.toInt() - gap).coerceAtLeast(0)
                    val placeable = measurables.single().measure(constraints.copy(
                        minWidth = 0, minHeight = 0,
                        maxHeight = maxOf(below, above).coerceAtMost(constraints.maxHeight),
                    ))
                    val position = menuPosition(anchor, IntSize(constraints.maxWidth, constraints.maxHeight),
                        IntSize(placeable.width, placeable.height), gap)
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.place(position.x, position.y)
                    }
                }
            }
        }
    }
}

/** Below the trigger when it fits; above otherwise, always inside the safe drawing area. */
internal fun menuPosition(anchor: Rect, available: IntSize, menu: IntSize, gap: Int): IntOffset {
    val below = anchor.bottom.toInt() + gap
    val above = anchor.top.toInt() - gap - menu.height
    val y = if (below + menu.height <= available.height) below else above
    return IntOffset(
        anchor.left.toInt().coerceIn(0, (available.width - menu.width).coerceAtLeast(0)),
        y.coerceIn(0, (available.height - menu.height).coerceAtLeast(0)),
    )
}

/**
 * A button that opens [menu] over what's around it in the same window, without moving it or
 * needing a popup window of its own (the accessibility window can't have one); ▾ or ▴ is at its
 * end. [menu] gets a function that closes it, to call before acting on a choice. An open [menu]
 * follows what it reads; one that should stay as it opened remembers it. For the popup's choices;
 * a page's filter is a [FilterDropdown].
 */
@Composable
fun MenuButton(
    kind: ButtonKind,
    /** What screen readers say for the button, instead of what's in it. */
    description: String,
    modifier: Modifier = Modifier,
    menu: @Composable ColumnScope.(close: () -> Unit) -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    val host = LocalMenuState.current
    val owner = remember { Any() }
    var anchor by remember { mutableStateOf(Rect.Zero) }
    val open = host.owner === owner
    DisposableEffect(host, owner) {
        onDispose { if (host.owner === owner) host.dismiss() }
    }
    LinguizeButton(
        onClick = {
            if (open) host.dismiss() else host.show(owner, anchor) { MenuSurface { menu { host.dismiss() } } }
        },
        kind = kind,
        modifier = modifier
            .onGloballyPositioned {
                anchor = it.boundsInRoot()
                host.move(owner, anchor)
            }
            .semantics { contentDescription = description },
    ) {
        content()
        Spacer(Modifier.width(8.dp))
        Text(if (open) "▴" else "▾", Modifier.clearAndSetSemantics {})
    }
}

@Composable
private fun MenuSurface(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = MenuElevation,
        modifier = Modifier.widthIn(min = MenuMinWidth, max = MenuMaxWidth),
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 4.dp), content = content)
    }
}
