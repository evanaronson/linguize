package com.evanaronson.linguize.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.R
import com.evanaronson.linguize.ui.theme.Linguize

/**
 * Swipe toward the start to delete, for rows Undo can bring back. What it holds is a [SwipeRow],
 * whose actions include the same Delete for screen readers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwipeToDelete(onDelete: () -> Unit, content: @Composable () -> Unit) {
    val state = rememberDeleteSwipeState(onDelete)
    SwipeToDismissBox(
        state = state,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.error)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(stringResource(R.string.delete), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onError)
            }
        },
        enableDismissFromStartToEnd = false,
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun rememberDeleteSwipeState(onDelete: () -> Unit): SwipeToDismissBoxState {
    val delete by rememberUpdatedState(onDelete)
    val state = rememberSwipeToDismissBoxState()
    LaunchedEffect(state.settledValue) {
        if (state.settledValue == SwipeToDismissBoxValue.EndToStart) {
            // currentValue changes halfway through a drag. Wait for release and
            // the dismissal animation to settle, so resetting cannot interrupt
            // a slow gesture while the finger is still down.
            // Lazy rows retain saveable state when removed. Undo must restore a settled
            // row, rather than restoring this dismissal and deleting the row again.
            state.snapTo(SwipeToDismissBoxValue.Settled)
            delete()
        }
    }
    return state
}

/**
 * The row inside [SwipeToDelete]: opaque, so the red shows only while swiping, and all of it the
 * target. [actions] are what screen readers offer on the row: Delete, and what else it can do.
 */
@Composable
internal fun SwipeRow(
    onClick: () -> Unit,
    onClickLabel: String,
    actions: List<CustomAccessibilityAction>,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Linguize.colors.card)
            // On the same node as the click, so screen readers offer the actions on the row they're on.
            .semantics { customActions = actions }
            .clickable(onClickLabel = onClickLabel, onClick = onClick)
            .padding(vertical = 12.dp),
        content = content,
    )
}
