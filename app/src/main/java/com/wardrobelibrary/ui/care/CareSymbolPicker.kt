package com.wardrobelibrary.ui.care

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wardrobelibrary.model.CareGroup
import com.wardrobelibrary.model.CareSymbol

/**
 * Full-screen list of care symbols, grouped as on a care label. Each row shows the icon **and** its words and
 * has a check box, so a choice never depends on recognising the icon or on color. Tapping a symbol of the same
 * kind as one already chosen replaces it ([CareSymbol.toggle]). Changes apply as they're made; Done closes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareSymbolPicker(
    selected: Set<CareSymbol>,
    onToggle: (CareSymbol) -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit,
) {
    Dialog(onDismissRequest = onDone, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("Care symbols") },
                    actions = {
                        if (selected.isNotEmpty()) TextButton(onClick = onClear) { Text("Clear all") }
                        TextButton(onClick = onDone) { Text("Done") }
                    },
                )
            },
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            ) {
                item {
                    Text(
                        "Tick what the care label shows. Choosing another symbol of the same kind replaces the first.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
                CareGroup.entries.forEach { group ->
                    item(key = "group_${group.name}") {
                        Text(
                            group.label,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp).semantics { heading() },
                        )
                    }
                    items(CareSymbol.inGroup(group), key = { it.code }) { symbol ->
                        PickerRow(symbol, checked = symbol in selected, onToggle = { onToggle(symbol) })
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerRow(symbol: CareSymbol, checked: Boolean, onToggle: () -> Unit) {
    // The whole row is one check box for TalkBack: "Machine wash cold, 30 °C, checked".
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() }),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        CareSymbolIcon(symbol, contentDescription = null, size = 40.dp)
        Text(symbol.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}
