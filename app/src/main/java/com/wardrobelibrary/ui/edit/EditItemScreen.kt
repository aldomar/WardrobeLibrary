package com.wardrobelibrary.ui.edit

import android.content.ActivityNotFoundException
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wardrobelibrary.R
import com.wardrobelibrary.model.Category
import com.wardrobelibrary.model.ColorPalette
import com.wardrobelibrary.model.ItemForm
import com.wardrobelibrary.model.MaterialCheck
import com.wardrobelibrary.model.MaterialParts
import com.wardrobelibrary.model.MaterialRow
import com.wardrobelibrary.model.SizeOptions
import com.wardrobelibrary.ui.care.CareSymbolList
import com.wardrobelibrary.ui.care.CareSymbolPicker
import com.wardrobelibrary.ui.common.AppIcon
import com.wardrobelibrary.ui.common.ColorSwatch
import com.wardrobelibrary.ui.common.ItemPhoto
import kotlinx.coroutines.launch
import java.io.File

/**
 * Add or edit an item. Cancel (or the system Back gesture) asks before throwing away changes.
 * [onClose] leaves the screen, after saving or discarding.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditItemScreen(viewModel: EditItemViewModel, photoFile: (String) -> File, onClose: () -> Unit) {
    val form = viewModel.form
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    var showPicker by rememberSaveable { mutableStateOf(false) }

    // Which photo the camera app or Photo Picker is working on. Saved, in case Android closes this app
    // while the camera is open (it can, on phones with little memory).
    var cameraTarget by rememberSaveable { mutableStateOf<PhotoTarget?>(null) }
    var pickTarget by rememberSaveable { mutableStateOf<PhotoTarget?>(null) }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val target = cameraTarget
        cameraTarget = null
        if (ok && target != null) viewModel.importCapture(target)
    }
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val target = pickTarget
        pickTarget = null
        if (uri != null && target != null) viewModel.importPicked(target, uri)
    }
    val photoActions = PhotoActions(
        take = { target ->
            cameraTarget = target
            try {
                takePicture.launch(viewModel.newCaptureUri())
            } catch (_: ActivityNotFoundException) {
                cameraTarget = null
                scope.launch { snackbar.showSnackbar("No camera app found. Choose a photo instead.") }
            }
        },
        choose = { target ->
            pickTarget = target
            pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        remove = viewModel::removePhoto,
        crop = viewModel::cropSaved,
    )

    // The Crop the tag screen, saved too: Android may close the app while it's open (the user switched away).
    var savedCrop by rememberSaveable { mutableStateOf<List<String>?>(null) }
    LaunchedEffect(Unit) { savedCrop?.let { CropRequest.fromList(it) }?.let(viewModel::restoreCrop) }
    LaunchedEffect(viewModel.crop) { savedCrop = viewModel.crop?.toList() }

    val leave: () -> Unit = {
        if (viewModel.hasChanges) askDiscard = true else onClose()
    }
    BackHandler(enabled = viewModel.hasChanges) { askDiscard = true }

    LaunchedEffect(viewModel.saved) { if (viewModel.saved) onClose() }
    LaunchedEffect(viewModel.message) {
        viewModel.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isNew) "Add item" else "Edit item") },
                navigationIcon = { IconButton(onClick = leave) { AppIcon(R.drawable.ic_close, "Cancel") } },
                actions = {
                    TextButton(onClick = viewModel::save, enabled = viewModel.loaded && !viewModel.busy) { Text("Save") }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            if (viewModel.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            when {
                !viewModel.loaded -> Unit
                viewModel.missing -> Text(
                    "This item is no longer in your closet.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                else -> FormFields(
                    viewModel = viewModel,
                    form = form,
                    photoFile = photoFile,
                    photoActions = photoActions,
                    onOpenPicker = { showPicker = true },
                )
            }
        }
    }

    if (showPicker) {
        CareSymbolPicker(
            selected = form.careSymbols,
            onToggle = viewModel::toggleCare,
            onClear = { viewModel.update { it.copy(careSymbols = emptySet()) } },
            onDone = { showPicker = false },
        )
    }

    viewModel.crop?.let { request ->
        CropTagScreen(
            source = viewModel.cropFile(request),
            what = request.target.what,
            loadPreview = viewModel::cropPreview,
            onDone = viewModel::finishCrop,
            onCancel = viewModel::cancelCrop,
        )
    }

    viewModel.tagChoices?.let { choices ->
        TagChoicesSheet(
            choices = choices,
            form = form,
            onChange = viewModel::changeTagChoices,
            onUse = viewModel::useTagChoices,
            onClose = viewModel::closeTagChoices,
        )
    }

    if (askDiscard) {
        AlertDialog(
            onDismissRequest = { askDiscard = false },
            title = { Text("Discard changes?") },
            text = { Text(if (viewModel.isNew) "This item won't be added." else "Your changes to this item won't be saved.") },
            confirmButton = {
                TextButton(onClick = {
                    askDiscard = false
                    onClose()
                }) { Text("Discard") }
            },
            dismissButton = { TextButton(onClick = { askDiscard = false }) { Text("Keep editing") } },
        )
    }
}

private class PhotoActions(
    val take: (PhotoTarget) -> Unit,
    val choose: (PhotoTarget) -> Unit,
    val remove: (PhotoTarget) -> Unit,
    val crop: (PhotoTarget) -> Unit,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormFields(
    viewModel: EditItemViewModel,
    form: ItemForm,
    photoFile: (String) -> File,
    photoActions: PhotoActions,
    onOpenPicker: () -> Unit,
) {
    val showErrors = viewModel.showErrors
    val update = viewModel::update
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val displayName = form.name.trim().ifEmpty { "this item" }
        PhotoSlot(
            title = "Photo",
            target = PhotoTarget.ITEM,
            file = form.photoFile?.let(photoFile),
            description = "Photo of $displayName",
            enabled = !viewModel.busy,
            actions = photoActions,
        )
        PhotoSlot(
            title = "Tag photo (optional)",
            target = PhotoTarget.TAG,
            file = form.tagPhotoFile?.let(photoFile),
            description = "Photo of the tag of $displayName",
            enabled = !viewModel.busy,
            actions = photoActions,
        )
        // Many tags print materials on one side and care on the other. Offered once the front is set.
        if (form.tagPhotoFile != null || form.tagPhotoBackFile != null) {
            PhotoSlot(
                title = "Back of the tag (optional)",
                target = PhotoTarget.TAG_BACK,
                file = form.tagPhotoBackFile?.let(photoFile),
                description = "Photo of the back of the tag of $displayName",
                enabled = !viewModel.busy,
                actions = photoActions,
            )
        }
        if (form.tagPhotoFile != null || form.tagPhotoBackFile != null) {
            ReadTag(reading = viewModel.readingTag, enabled = !viewModel.busy, onRead = viewModel::readTag)
        }

        SectionTitle("Details")
        val nameError = form.nameError.takeIf { showErrors }
        OutlinedTextField(
            value = form.name,
            onValueChange = { v -> update { it.copy(name = v) } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Name (required)") },
            isError = nameError != null,
            supportingText = nameError?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        ChoiceButton(
            label = "Category",
            value = form.category.label,
            choices = Category.entries.map { it.label },
            onChoose = { i -> update { it.copy(category = Category.entries[i]) } },
        )
        OutlinedTextField(
            value = form.brand,
            onValueChange = { v -> update { it.copy(brand = v) } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Brand") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        )
        SizeField(form, update)

        SectionTitle("Colors")
        ColorChooser(form, update)

        SectionTitle("Materials")
        MaterialsEditor(form, showErrors, update)

        SectionTitle("Care symbols")
        if (form.careSymbols.isEmpty()) {
            Text("None chosen yet.", style = MaterialTheme.typography.bodyLarge)
        } else {
            CareSymbolList(form.careSymbols.toList())
        }
        OutlinedButton(onClick = onOpenPicker) {
            Text(if (form.careSymbols.isEmpty()) "Choose care symbols" else "Change care symbols")
        }

        SectionTitle("Notes")
        OutlinedTextField(
            value = form.notes,
            onValueChange = { v -> update { it.copy(notes = v) } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Notes") },
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )

        Button(
            onClick = viewModel::save,
            enabled = !viewModel.busy,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Save") }
    }
}

/**
 * Read tag: reads the tag photos on the phone and offers what it finds. While it runs, "Reading the tag…" shows
 * and TalkBack says it (a live region).
 */
@Composable
private fun ReadTag(reading: Boolean, enabled: Boolean, onRead: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = onRead, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text("Read tag") }
        Text(
            "Fills in materials and care from the tag photos. You can check everything before it's used.",
            style = MaterialTheme.typography.bodyMedium,
        )
        if (reading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            ) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
                Text("Reading the tag…", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider()
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
    }
}

/** The item photo or a tag photo, with its buttons. Button words name which photo, for TalkBack. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhotoSlot(
    title: String,
    target: PhotoTarget,
    file: File?,
    description: String,
    enabled: Boolean,
    actions: PhotoActions,
) {
    val what = target.what
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        ItemPhoto(
            file = file,
            contentDescription = description,
            modifier = Modifier.fillMaxWidth().height(220.dp),
            contentScale = ContentScale.Fit,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { actions.take(target) }, enabled = enabled) { Text("Take $what") }
            OutlinedButton(onClick = { actions.choose(target) }, enabled = enabled) { Text("Choose $what") }
            if (file != null && target.isTag) {
                OutlinedButton(onClick = { actions.crop(target) }, enabled = enabled) { Text("Crop $what") }
            }
            if (file != null) {
                TextButton(onClick = { actions.remove(target) }, enabled = enabled) { Text("Remove $what") }
            }
        }
    }
}

/** A button showing "Label: value" that opens a list of choices. */
@Composable
private fun ChoiceButton(label: String, value: String, choices: List<String>, onChoose: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: $value", modifier = Modifier.weight(1f))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            choices.forEachIndexed { i, choice ->
                DropdownMenuItem(
                    text = { Text(choice) },
                    onClick = {
                        open = false
                        onChoose(i)
                    },
                )
            }
        }
    }
}

/** Size dropdown suited to the category, plus "Custom…" for anything else (e.g. 32×30). Saved as text. */
@Composable
private fun SizeField(form: ItemForm, update: ((ItemForm) -> ItemForm) -> Unit) {
    val options = SizeOptions.forCategory(form.category)
    var customChosen by rememberSaveable { mutableStateOf(false) }
    val custom = customChosen || SizeOptions.isCustom(form.size, form.category)
    val value = when {
        custom -> "Custom"
        form.size.isBlank() -> "Not set"
        else -> form.size
    }
    ChoiceButton(
        label = "Size",
        value = value,
        choices = listOf("Not set") + options + "Custom…",
        onChoose = { i ->
            when (i) {
                0 -> {
                    customChosen = false
                    update { it.copy(size = "") }
                }
                options.size + 1 -> customChosen = true
                else -> {
                    customChosen = false
                    update { it.copy(size = options[i - 1]) }
                }
            }
        },
    )
    if (custom) {
        OutlinedTextField(
            value = form.size,
            onValueChange = { v -> update { it.copy(size = v) } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Custom size") },
            supportingText = { Text("For example 32×30, or a ring size") },
            singleLine = true,
        )
    }
}

/** Palette chips (swatch and name) plus any color the user typed in. A check mark shows the chosen ones. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorChooser(form: ItemForm, update: ((ItemForm) -> ItemForm) -> Unit) {
    val names = ColorPalette.colors.map { it.name } + form.colors.filter { ColorPalette.find(it) == null }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        names.forEach { name ->
            val selected = form.colors.any { it.equals(name, ignoreCase = true) }
            FilterChip(
                selected = selected,
                onClick = { update { it.toggleColor(name) } },
                label = { Text(name) },
                leadingIcon = when {
                    selected -> { { AppIcon(R.drawable.ic_check, contentDescription = null) } }
                    ColorPalette.find(name) != null -> { { ColorSwatch(name) } }
                    else -> null
                },
            )
        }
    }
    var other by rememberSaveable { mutableStateOf("") }
    val addOther: () -> Unit = {
        val clean = other.trim()
        if (clean.isNotEmpty() && form.colors.none { it.equals(clean, ignoreCase = true) }) {
            update { it.toggleColor(clean) }
        }
        other = ""
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = other,
            onValueChange = { other = it },
            modifier = Modifier.weight(1f),
            label = { Text("Other color") },
            singleLine = true,
        )
        TextButton(onClick = addOther, enabled = other.isNotBlank()) { Text("Add color") }
    }
}

/**
 * One row per fiber: its part (shell, lining…), name and percent. Each part's total other than 100% is a note,
 * not an error.
 */
@Composable
private fun MaterialsEditor(form: ItemForm, showErrors: Boolean, update: ((ItemForm) -> ItemForm) -> Unit) {
    fun replace(index: Int, row: MaterialRow) =
        update { f -> f.copy(materials = f.materials.toMutableList().also { it[index] = row }) }

    form.materials.forEachIndexed { index, row ->
        val error = form.rowError(row).takeIf { showErrors }
        val number = index + 1
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PartField(number, row.part) { replace(index, row.copy(part = it)) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = row.fiber,
                    onValueChange = { replace(index, row.copy(fiber = it)) },
                    modifier = Modifier.weight(0.6f),
                    label = { Text("Fiber $number") },
                    isError = error != null,
                    singleLine = true,
                )
                OutlinedTextField(
                    value = row.percent,
                    onValueChange = { replace(index, row.copy(percent = it)) },
                    modifier = Modifier.weight(0.4f),
                    label = { Text("Percent") },
                    isError = error != null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                IconButton(onClick = {
                    update { f -> f.copy(materials = f.materials.filterIndexed { i, _ -> i != index }) }
                }) {
                    AppIcon(R.drawable.ic_delete, "Remove fiber $number")
                }
            }
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    OutlinedButton(onClick = { update { it.copy(materials = it.materials + MaterialRow()) } }) {
        Text("Add material")
    }
    val parts = form.materialParts()
    MaterialCheck.warnings(parts).forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
    if (MaterialCheck.shouldWarn(parts) && parts.all { it.part == null }) {
        Text(
            "If the tag lists shell and lining separately, choose a part for each fiber.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/**
 * The part a fiber belongs to: a dropdown of common parts, "Whole item" (none), or "Custom…" for anything
 * else. Saved as text, like sizes.
 */
@Composable
private fun PartField(number: Int, part: String, onChange: (String) -> Unit) {
    val options = MaterialParts.common
    var customChosen by rememberSaveable { mutableStateOf(false) }
    val custom = customChosen || (part.isNotBlank() && part !in options)
    val value = when {
        custom -> "Custom"
        part.isBlank() -> "Whole item"
        else -> part
    }
    ChoiceButton(
        label = "Fiber $number part",
        value = value,
        choices = listOf("Whole item") + options + "Custom…",
        onChoose = { i ->
            when (i) {
                0 -> {
                    customChosen = false
                    onChange("")
                }
                options.size + 1 -> customChosen = true
                else -> {
                    customChosen = false
                    onChange(options[i - 1])
                }
            }
        },
    )
    if (custom) {
        OutlinedTextField(
            value = part,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Fiber $number custom part") },
            supportingText = { Text("For example Sleeves, or Hood lining") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
    }
}
