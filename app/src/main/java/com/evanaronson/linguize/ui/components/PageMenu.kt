package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R

/** One choice of a page's menu. */
class PageAction(val name: String, val enabled: Boolean = true, val onClick: () -> Unit)

/** What the page on screen puts in the top bar's menu. The app's window holds one; the bar and the page meet in it. */
@Stable
class PageMenuState {
    internal var owner by mutableStateOf<Any?>(null)
    internal var actions by mutableStateOf<List<PageAction>>(emptyList())
}

/** Null where a page has no bar over it, as in a test of the page. */
val LocalPageMenu = staticCompositionLocalOf<PageMenuState?> { null }

/** Gives the page on screen a menu in the top bar, with [actions]. A page of numbers takes [CountedPageMenu]. */
@Composable
fun PageMenu(actions: List<PageAction>) {
    val menu = LocalPageMenu.current ?: return
    val owner = remember { Any() }
    val latest by rememberUpdatedState(actions)
    DisposableEffect(menu) {
        menu.owner = owner
        menu.actions = latest
        // The next page may have put its own there already.
        onDispose { if (menu.owner === owner) { menu.owner = null; menu.actions = emptyList() } }
    }
    SideEffect { if (menu.owner === owner) menu.actions = latest }
}

/** The menu of every page of numbers: its own [actions], then "How it's counted", which opens [paragraphs] in a dialog. */
@Composable
fun CountedPageMenu(paragraphs: List<String>, actions: List<PageAction> = emptyList()) {
    var open by rememberSaveable { mutableStateOf(false) }
    PageMenu(actions + PageAction(stringResource(R.string.lab_ia_progress_how)) { open = true })
    if (open) HowItsCounted(paragraphs) { open = false }
}

/** How a page's numbers are made: a few short paragraphs. */
@Composable
fun HowItsCounted(paragraphs: List<String>, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.lab_ia_progress_how)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                paragraphs.forEach { Quiet(it) }
            }
        },
        confirmButton = { LinguizeButton(stringResource(R.string.progress_close), onClose, ButtonKind.Text) },
    )
}

/** The three dots in the top bar, when the page on screen has a menu. */
@Composable
internal fun PageMenuButton() {
    val actions = LocalPageMenu.current?.actions.orEmpty()
    if (actions.isEmpty()) return
    var open by remember { mutableStateOf(false) }
    Box {
        LinguizeIconButton(R.drawable.lab_chat_ic_more, stringResource(R.string.progress_more_options), { open = true })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            actions.forEach { action ->
                DropdownMenuItem(text = { Text(action.name) }, onClick = { open = false; action.onClick() }, enabled = action.enabled)
            }
        }
    }
}
