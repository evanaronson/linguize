package com.evanaronson.linguize.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/**
 * Asks before something is deleted for good. [onConfirm] also closes the dialog. What Undo can
 * bring back needs no question ([SwipeToDelete]), and a dialog with a field handles Back for its
 * keyboard, so it stays with its screen.
 */
@Composable
fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, cancel: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { LinguizeButton(confirm, onConfirm, ButtonKind.Destructive) },
        dismissButton = { LinguizeButton(cancel, onDismiss, ButtonKind.Text) },
    )
}
