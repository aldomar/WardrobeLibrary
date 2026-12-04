package com.wardrobelibrary.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wardrobelibrary.R
import com.wardrobelibrary.model.Item
import com.wardrobelibrary.model.MaterialCheck
import com.wardrobelibrary.ui.care.CareSymbolList
import com.wardrobelibrary.ui.common.AppIcon
import com.wardrobelibrary.ui.common.ColorSwatch
import com.wardrobelibrary.ui.common.ItemPhoto
import java.io.File

/** One item: big photo, details, materials, care instructions, tag photo. Edit and delete from the top bar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    viewModel: ItemDetailViewModel,
    photoFile: (String) -> File,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var askDelete by rememberSaveable { mutableStateOf(false) }
    val item = (state as? DetailState.Loaded)?.item

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Item") },
                navigationIcon = {
                    IconButton(onClick = onBack) { AppIcon(R.drawable.ic_arrow_back, "Back") }
                },
                actions = {
                    if (item != null) {
                        IconButton(onClick = onEdit) { AppIcon(R.drawable.ic_edit, "Edit") }
                        IconButton(onClick = { askDelete = true }) { AppIcon(R.drawable.ic_delete, "Delete") }
                    }
                },
            )
        },
    ) { padding ->
        when (state) {
            DetailState.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            DetailState.Missing -> Text(
                "This item is no longer in your closet.",
                modifier = Modifier.padding(padding).padding(16.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
            is DetailState.Loaded -> ItemDetails(item!!, photoFile, Modifier.padding(padding))
        }
    }

    if (askDelete && item != null) {
        AlertDialog(
            onDismissRequest = { askDelete = false },
            title = { Text("Delete ${item.name}?") },
            text = { Text("This removes the item and its photos from your phone. It can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    askDelete = false
                    viewModel.delete(onDeleted)
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { askDelete = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ItemDetails(item: Item, photoFile: (String) -> File, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ItemPhoto(
            file = item.photoFile?.let(photoFile),
            contentDescription = "Photo of ${item.name}",
            modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
            contentScale = ContentScale.Fit,
        )
        Text(item.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })

        Section("Details") {
            Field("Category", item.category.label)
            if (item.colors.isNotEmpty()) {
                Column {
                    Text("Colors", style = MaterialTheme.typography.labelLarge)
                    item.colors.forEach { color ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ColorSwatch(color)
                            Text(color, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
            if (item.brand.isNotBlank()) Field("Brand", item.brand)
            if (item.size.isNotBlank()) Field("Size", item.size)
        }

        Section("Materials") {
            if (item.materials.isEmpty()) {
                Text("No materials added.", style = MaterialTheme.typography.bodyLarge)
            } else {
                item.materials.forEach { Text(it.display(), style = MaterialTheme.typography.bodyLarge) }
                MaterialCheck.warnings(item.materials).forEach {
                    Text(
                        "Note: $it",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Section("Care") {
            if (item.careSymbols.isEmpty()) {
                Text("No care symbols added.", style = MaterialTheme.typography.bodyLarge)
            } else {
                CareSymbolList(item.careSymbols)
            }
        }

        if (item.tagPhotoFile != null || item.tagPhotoBackFile != null) {
            Section("Tag") {
                item.tagPhotoFile?.let {
                    ItemPhoto(
                        file = photoFile(it),
                        contentDescription = "Photo of the tag of ${item.name}",
                        modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
                item.tagPhotoBackFile?.let {
                    ItemPhoto(
                        file = photoFile(it),
                        contentDescription = "Photo of the back of the tag of ${item.name}",
                        modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
        }

        if (item.notes.isNotBlank()) {
            Section("Notes") { Text(item.notes, style = MaterialTheme.typography.bodyLarge) }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider()
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        content()
    }
}

/** A label and its value, read by TalkBack as one: "Brand, Acme". */
@Composable
private fun Field(label: String, value: String) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
