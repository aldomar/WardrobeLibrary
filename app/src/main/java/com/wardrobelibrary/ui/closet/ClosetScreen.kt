package com.wardrobelibrary.ui.closet

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wardrobelibrary.R
import com.wardrobelibrary.model.Category
import com.wardrobelibrary.model.CategoryFilter
import com.wardrobelibrary.model.Item
import com.wardrobelibrary.model.ItemSearch
import com.wardrobelibrary.ui.common.AppIcon
import com.wardrobelibrary.ui.common.ItemPhoto
import java.io.File

/** The home screen: every item as a photo grid, with category chips and a search box. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClosetScreen(
    viewModel: ClosetViewModel,
    photoFile: (String) -> File,
    onOpenItem: (Long) -> Unit,
    onAddItem: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val allItems by viewModel.items.collectAsStateWithLifecycle()
    val category = viewModel.category
    val query = viewModel.query
    val shown = remember(allItems, category, query) {
        allItems?.let { ItemSearch.filter(it, category, query) }
    }
    val counts = remember(allItems) { CategoryFilter.counts(allItems.orEmpty()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Closet") },
                actions = {
                    // Icon and word, so it's clear without guessing what the gear means.
                    TextButton(onClick = onOpenSettings) {
                        AppIcon(R.drawable.ic_settings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Settings")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddItem,
                icon = { AppIcon(R.drawable.ic_add, contentDescription = null) },
                text = { Text("Add item") },
            )
        },
    ) { padding ->
        val everything = allItems
        if (everything == null || shown == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        // Search and chips scroll with the grid, so at 200% font size the photos still get the screen.
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            fullWidth {
                SearchBox(query = query, onQueryChange = { viewModel.query = it })
            }
            fullWidth {
                CategoryChips(selected = category, counts = counts, onSelect = { viewModel.category = it })
            }
            when {
                everything.isEmpty() -> fullWidth {
                    Message("Your closet is empty. Tap Add item to add your first piece.")
                }
                shown.isEmpty() -> fullWidth {
                    Message("Nothing matches. Try another word or choose All.")
                }
                else -> items(shown, key = { it.id }) { item ->
                    ItemCard(item, photoFile, onClick = { onOpenItem(item.id) })
                }
            }
        }
    }
}

private fun LazyGridScope.fullWidth(content: @Composable () -> Unit) =
    item(span = { GridItemSpan(maxLineSpan) }) { content() }

@Composable
private fun SearchBox(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Search name, brand, color, material, notes") },
        leadingIcon = { AppIcon(R.drawable.ic_search, contentDescription = null) },
        trailingIcon = if (query.isEmpty()) {
            null
        } else {
            { IconButton(onClick = { onQueryChange("") }) { AppIcon(R.drawable.ic_close, "Clear search") } }
        },
        singleLine = true,
    )
}

/**
 * All, Tops, Bottoms, then "More" with the other categories in a list (with item counts), so the row fits on
 * one line. A category picked from More takes the More chip's place ("Shoes", with a check mark). The row still
 * scrolls sideways if very large text makes it too wide.
 */
@Composable
private fun CategoryChips(selected: Category?, counts: Map<Category, Int>, onSelect: (Category?) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CategoryChip("All", selected == null) { onSelect(null) }
        CategoryFilter.PINNED.forEach { category ->
            CategoryChip(category.label, selected == category) { onSelect(category) }
        }
        MoreChip(selected = selected?.takeIf { it in CategoryFilter.MORE }, counts = counts, onSelect = onSelect)
    }
}

/** A check mark as well as the color change, so the choice never relies on color alone. */
private fun checkIfSelected(isSelected: Boolean): (@Composable () -> Unit)? =
    if (isSelected) {
        { AppIcon(R.drawable.ic_check, contentDescription = null) }
    } else {
        null
    }

@Composable
private fun CategoryChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = checkIfSelected(isSelected),
    )
}

@Composable
private fun MoreChip(selected: Category?, counts: Map<Category, Int>, onSelect: (Category?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selected != null,
            onClick = { open = true },
            label = { Text(selected?.label ?: "More") },
            leadingIcon = checkIfSelected(selected != null),
            trailingIcon = { AppIcon(R.drawable.ic_arrow_drop_down, contentDescription = null) },
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            CategoryFilter.MORE.forEach { category ->
                val count = counts[category] ?: 0
                DropdownMenuItem(
                    text = { Text(category.label) },
                    onClick = {
                        open = false
                        onSelect(category)
                    },
                    leadingIcon = checkIfSelected(category == selected),
                    // Shows "8"; TalkBack reads "8 items".
                    trailingIcon = {
                        Text(
                            count.toString(),
                            modifier = Modifier.semantics {
                                contentDescription = if (count == 1) "1 item" else "$count items"
                            },
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun ItemCard(item: Item, photoFile: (String) -> File, onClick: () -> Unit) {
    // The card reads as one: "Blue linen shirt, Tops". The photo is left silent because the name says it.
    Card(onClick = onClick) {
        ItemPhoto(
            file = item.photoFile?.let(photoFile),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                item.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                item.category.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        style = MaterialTheme.typography.bodyLarge,
    )
}
