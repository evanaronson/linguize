package com.evanaronson.linguize.ui.settings

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.evanaronson.linguize.R
import com.evanaronson.linguize.ui.components.ButtonKind
import com.evanaronson.linguize.ui.components.LinguizeButton
import com.evanaronson.linguize.ui.components.ListCard
import com.evanaronson.linguize.ui.components.ListRow
import com.evanaronson.linguize.ui.components.SectionHeader
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.components.SwitchRow
import com.evanaronson.linguize.ui.components.grouped
import com.evanaronson.linguize.ui.components.shortDate
import com.evanaronson.linguize.ui.components.uiLocale
import com.evanaronson.linguize.ui.openExternal
import com.evanaronson.linguize.ui.theme.Alphas

/** The save-history preference. Data controls belong to the full History page. */
@Composable
internal fun HistorySwitch(state: SettingsState, settings: SettingsViewModel) {
    ListCard({
        SwitchRow(
            stringResource(R.string.save_history),
            stringResource(if (state.historyEnabled) R.string.save_history_on else R.string.save_history_off),
            checked = state.historyEnabled,
            onChange = settings::setHistoryEnabled,
        )
    })
}

/**
 * What the phone keeps, with Export and Delete all: the end of the History page. The numbers cover every language and
 * source, as the two actions do, so they sit with them rather than over a list they don't describe.
 */
@Composable
internal fun HistoryDataCard(settings: SettingsViewModel) {
    val kept by settings.history.collectAsState()
    val count = kept?.count ?: 0
    var confirmingClear by rememberSaveable { mutableStateOf(false) }

    val resources = LocalResources.current
    val since = kept?.since?.let { shortDate(it, locale = resources.uiLocale) }

    SectionHeader(stringResource(R.string.history_kept_title))
    ListCard(
        if (count == 0 || since == null) null else ({
            Stats(
                listOf(
                    Stat(count.grouped(), pluralStringResource(R.plurals.history_kept_checks, count)),
                    Stat(since, stringResource(R.string.history_kept_oldest)),
                ),
                Modifier.padding(vertical = 14.dp),
            )
        }),
        {
            val enabled = count > 0 && !settings.exporting
            ListRow(
                stringResource(R.string.export),
                stringResource(if (settings.exporting) R.string.exporting else R.string.export_summary),
                modifier = if (enabled) Modifier else Modifier.alpha(Alphas.disabled),
                onClick = if (enabled) settings::exportHistory else null,
            )
        },
        {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.error) {
                ListRow(
                    stringResource(R.string.delete_all),
                    stringResource(R.string.delete_all_summary),
                    onClick = { confirmingClear = true },
                )
            }
        },
    )

    if (confirmingClear) {
        AlertDialog(
            onDismissRequest = { confirmingClear = false },
            title = { Text(stringResource(R.string.delete_all_question)) },
            text = { Text(stringResource(R.string.delete_all_history_description)) },
            confirmButton = {
                LinguizeButton(stringResource(R.string.delete), onClick = {
                    confirmingClear = false
                    settings.clearHistory()
                }, kind = ButtonKind.Destructive)
            },
            dismissButton = { TextButton(onClick = { confirmingClear = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

/** Owned by History itself, so scrolling its lazy footer away cannot lose an export. */
@Composable
internal fun HistoryExportEffect(settings: SettingsViewModel) {
    val context = LocalContext.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    val inFront = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    val exported = settings.exported
    LaunchedEffect(settings, exported, inFront) {
        // A short background/rotation wait is allowed; takeExport drops stale offers and
        // claims a current one synchronously, before opening the external share sheet.
        if (exported == null || !inFront) return@LaunchedEffect
        settings.takeExport()?.let { share(context, it) }
    }
}

/** Offers the exported file through the share sheet. */
private fun share(context: Context, exported: Export) {
    val uri = when (exported) {
        is Export.Ready -> exported.uri
        Export.Failed -> {
            Toast.makeText(context, R.string.export_failed, Toast.LENGTH_LONG).show()
            return
        }
    }
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri("", uri)
    context.openExternal(Intent.createChooser(send, context.getString(R.string.export_history)))
}
