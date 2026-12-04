package com.wardrobelibrary.ui.settings

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wardrobelibrary.R
import com.wardrobelibrary.ui.common.AppIcon

/** Zip files as different phones and PCs label them, so a backup copied around can still be picked. */
private val BACKUP_TYPES = arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")

/** Settings: save and restore a backup of the closet, and the app's version. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()

    // Android's own "Save to" and "Open" screens: the user picks the folder, the app needs no storage permission.
    val saveTo = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) {
        viewModel.save(it)
    }
    val openFrom = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { viewModel.open(it) }

    // While saving or restoring, stay here: the work finishes anyway, and the result is shown on this screen.
    BackHandler(enabled = ui.busy) {}

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !ui.busy) { AppIcon(R.drawable.ic_arrow_back, "Back") }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Heading("Backup")
            Text(
                "Save your whole closet, items and photos, to one file in a folder you choose, such as Downloads. " +
                    "Keep a copy somewhere safe: it's how you get your closet back on a new phone or after the app " +
                    "is removed.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(ui.lastBackup, style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = { saveTo.launch(viewModel.suggestedFileName()) },
                enabled = !ui.busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text("Save a backup") }
            OutlinedButton(
                onClick = { openFrom.launch(BACKUP_TYPES) },
                enabled = !ui.busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text("Restore from a backup") }
            Text(
                "Restoring replaces every item in your closet with the ones in the backup.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            ui.progress?.let { text ->
                LinearProgressIndicator(Modifier.fillMaxWidth())
                // Read out by TalkBack as it changes.
                Text(
                    text,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            ui.message?.let { text ->
                Card(Modifier.fillMaxWidth()) {
                    Text(
                        text,
                        modifier = Modifier.padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Heading("About")
            Text("Wardrobe Library", style = MaterialTheme.typography.bodyMedium)
            Text(ui.version, style = MaterialTheme.typography.bodyMedium)
        }
    }

    ui.pending?.let { pending ->
        AlertDialog(
            onDismissRequest = viewModel::cancelRestore,
            title = { Text("Replace your closet?") },
            text = {
                Text(
                    viewModel.describe(pending) +
                        " Every item in your closet now will be replaced by the backup's. This can't be undone." +
                        if (pending.currentCount > 0) " To keep a copy of your closet now, cancel and save a backup first." else "",
                )
            },
            confirmButton = { TextButton(onClick = viewModel::confirmRestore) { Text("Replace") } },
            dismissButton = { TextButton(onClick = viewModel::cancelRestore) { Text("Cancel") } },
        )
    }
}

@Composable
private fun Heading(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
}
