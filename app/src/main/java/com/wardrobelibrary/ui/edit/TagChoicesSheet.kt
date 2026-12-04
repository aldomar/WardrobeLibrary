package com.wardrobelibrary.ui.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wardrobelibrary.model.ItemForm
import com.wardrobelibrary.model.TagChoices
import com.wardrobelibrary.ui.care.CareSymbolIcon

/**
 * "Found on the tag": the suggestions Read tag made, each with a checkbox. Use these fills the form (nothing is
 * saved until Save); Cancel leaves the form as it was. Scrolls, so it works at 200% font size.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TagChoicesSheet(
    choices: TagChoices,
    form: ItemForm,
    onChange: ((TagChoices) -> TagChoices) -> Unit,
    onUse: () -> Unit,
    onClose: () -> Unit,
) {
    val found = choices.found
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Found on the tag", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })

            if (found.foundNothing) {
                Text(
                    "Couldn't read materials or care words. Try a sharper, closer photo, or fill them in by hand.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }

            if (found.materials.isNotEmpty()) {
                SheetHeading("Materials")
                if (found.checkPercents) {
                    Text(
                        "The percents were printed apart from the fibers, so check that each percent goes with the right fiber.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (choices.replacesMaterials(form)) {
                    Text(
                        "The ticked materials will replace the ones already in the form.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                found.materials.forEachIndexed { i, material ->
                    CheckRow(checked = i in choices.materials, onToggle = { onChange { it.toggleMaterial(i) } }) {
                        Text(material.display(), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            if (found.careSymbols.isNotEmpty()) {
                SheetHeading("Care")
                found.careSymbols.forEach { symbol ->
                    CheckRow(checked = symbol in choices.care, onToggle = { onChange { it.toggleCare(symbol) } }) {
                        // The icon is silent for TalkBack: the words say it.
                        CareSymbolIcon(symbol, contentDescription = null, size = 36.dp)
                        Text(symbol.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            if (found.otherLines.isNotEmpty()) {
                SheetHeading("Add to notes")
                found.otherLines.forEachIndexed { i, line ->
                    CheckRow(checked = i in choices.notes, onToggle = { onChange { it.toggleNote(i) } }) {
                        Text(line, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            AllText(choices.text)

            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(onClick = onClose) { Text("Cancel") }
                if (!found.foundNothing || found.otherLines.isNotEmpty()) {
                    Button(onClick = onUse) { Text("Use these") }
                }
            }
        }
    }
}

@Composable
private fun SheetHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
}

/** A whole row that ticks its checkbox: a big touch target, read by TalkBack as one checkbox with its words. */
@Composable
private fun CheckRow(checked: Boolean, onToggle: () -> Unit, content: @Composable () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() }),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        content()
    }
}

/** Everything the phone read, hidden until asked for. Selectable, so a bit of it can be copied. */
@Composable
private fun AllText(lines: List<String>) {
    var open by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { open = !open }) {
        Text(if (open) "Hide the text read from the tag" else "Show the text read from the tag")
    }
    if (open) {
        OutlinedCard(Modifier.fillMaxWidth()) {
            SelectionContainer {
                Text(
                    lines.joinToString("\n").ifEmpty { "No text was found on the photo." },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}
