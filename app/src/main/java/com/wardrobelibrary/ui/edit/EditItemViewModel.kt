package com.wardrobelibrary.ui.edit

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wardrobelibrary.data.ItemRepository
import com.wardrobelibrary.model.CareSymbol
import com.wardrobelibrary.model.Item
import com.wardrobelibrary.model.ItemForm
import com.wardrobelibrary.model.TagChoices
import com.wardrobelibrary.model.TagTextParser
import com.wardrobelibrary.ocr.TagReader
import com.wardrobelibrary.photo.CropBox
import com.wardrobelibrary.photo.PhotoStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Which of the item's photos a camera or picker result is for. [what] names it on the buttons ("Take tag photo"),
 * so TalkBack users can tell the buttons apart.
 */
enum class PhotoTarget(val what: String) {
    ITEM("photo"),
    TAG("tag photo"),
    TAG_BACK("photo of the tag's back");

    /** A new tag photo opens the Crop the tag screen; the item photo doesn't. */
    val isTag: Boolean get() = this != ITEM

    fun get(form: ItemForm): String? = when (this) {
        ITEM -> form.photoFile
        TAG -> form.tagPhotoFile
        TAG_BACK -> form.tagPhotoBackFile
    }

    fun set(form: ItemForm, name: String?): ItemForm = when (this) {
        ITEM -> form.copy(photoFile = name)
        TAG -> form.copy(tagPhotoFile = name)
        TAG_BACK -> form.copy(tagPhotoBackFile = name)
    }
}

/**
 * A photo on the Crop the tag screen, for [target]. [source] names either a full-size photo set aside for cropping
 * ([setAside] true: [PhotoStore.setAsideFile], deleted once it's cropped or the crop is cancelled) or a tag photo
 * already in the form ([PhotoStore.file]: kept; the cut-out is saved as a new photo).
 */
data class CropRequest(val target: PhotoTarget, val source: String, val setAside: Boolean) {
    /** For saving across Android closing the app. */
    fun toList(): List<String> = listOf(target.name, source, setAside.toString())

    companion object {
        fun fromList(values: List<String>): CropRequest? = runCatching {
            CropRequest(PhotoTarget.valueOf(values[0]), values[1], values[2].toBooleanStrict())
        }.getOrNull()
    }
}

/**
 * The add / edit form. [id] 0 = a new item.
 *
 * Photos are imported into the photos folder as soon as they are taken or chosen. Ones the user doesn't end up
 * keeping (replaced, removed, or the edit is cancelled) are deleted here; the item's earlier photos are deleted
 * by the repository only once the change is saved.
 *
 * A new tag photo is set aside full size and opens the Crop the tag screen ([crop]); only the cut-out joins the form.
 *
 * [newTagReader] makes an OCR reader for Read tag. It is called only when the user taps the button, off the main
 * thread, and the reader is closed as soon as it's done (light on the phone).
 */
class EditItemViewModel(
    private val repository: ItemRepository,
    private val photos: PhotoStore,
    private val id: Long,
    private val newTagReader: () -> TagReader,
) : ViewModel() {
    var form by mutableStateOf(ItemForm())
        private set

    /** False while an existing item is still loading; the form can't be saved yet. */
    var loaded by mutableStateOf(id == 0L)
        private set

    /** True if the item was deleted in the meantime. */
    var missing by mutableStateOf(false)
        private set

    /** Turned on by the first Save attempt, so errors don't show while the user is still filling in. */
    var showErrors by mutableStateOf(false)
        private set

    /** Importing a photo or saving. */
    var busy by mutableStateOf(false)
        private set

    /** A one-off message for the snackbar. */
    var message by mutableStateOf<String?>(null)
        private set

    var saved by mutableStateOf(false)
        private set

    /** Read tag is running (also sets [busy]): the screen shows "Reading the tag…". */
    var readingTag by mutableStateOf(false)
        private set

    /** What Read tag found, while the "Found on the tag" sheet is open; null otherwise. */
    var tagChoices by mutableStateOf<TagChoices?>(null)
        private set

    /** The photo on the Crop the tag screen while it's open; null otherwise. */
    var crop by mutableStateOf<CropRequest?>(null)
        private set

    private var initial = ItemForm()
    private var original: Item? = null
    private val imported = mutableSetOf<String>()

    init {
        if (id != 0L) {
            viewModelScope.launch {
                val item = repository.getItem(id)
                if (item == null) {
                    missing = true
                } else {
                    original = item
                    form = ItemForm.from(item)
                    initial = form
                }
                loaded = true
            }
        }
    }

    val isNew: Boolean get() = id == 0L

    val hasChanges: Boolean get() = form != initial

    fun update(change: (ItemForm) -> ItemForm) {
        form = change(form)
    }

    fun toggleCare(symbol: CareSymbol) = update { it.copy(careSymbols = CareSymbol.toggle(it.careSymbols, symbol)) }

    fun messageShown() {
        message = null
    }

    fun newCaptureUri(): Uri = photos.newCaptureUri()

    fun importCapture(target: PhotoTarget) =
        if (target.isTag) setAsideWith(target) { photos.setAsideCapture() } else importWith(target) { photos.importCapture() }

    fun importPicked(target: PhotoTarget, uri: Uri) =
        if (target.isTag) setAsideWith(target) { photos.setAside(uri) } else importWith(target) { photos.import(uri) }

    fun removePhoto(target: PhotoTarget) = setPhoto(target, null)

    /** Crop tag photo: opens the Crop the tag screen on the tag photo already in the form. */
    fun cropSaved(target: PhotoTarget) {
        val name = target.get(form) ?: return
        if (busy || crop != null) return
        crop = CropRequest(target, name, setAside = false)
    }

    /** The photo file [request] is about. */
    fun cropFile(request: CropRequest): File =
        if (request.setAside) photos.setAsideFile(request.source) else photos.file(request.source)

    /** After Android closed the app on the Crop the tag screen: opens it again if the photo is still there. */
    fun restoreCrop(request: CropRequest) {
        if (crop == null && cropFile(request).exists()) crop = request
    }

    /**
     * Done (or Use whole photo, with [CropBox.WHOLE]): saves the part [box] of the photo, turned [turns] quarter
     * turns, as the tag photo.
     */
    fun finishCrop(box: CropBox, turns: Int) {
        val request = crop ?: return
        crop = null
        importWith(request.target) {
            try {
                photos.importCrop(cropFile(request), box, turns)
            } finally {
                if (request.setAside) photos.deleteSetAside(request.source)
            }
        }
    }

    /** Cancel or Back: keeps the photo the form had before. */
    fun cancelCrop() {
        val request = crop ?: return
        crop = null
        if (request.setAside) viewModelScope.launch { photos.deleteSetAside(request.source) }
    }

    /** A copy of [file] small enough to show on the Crop the tag screen. */
    suspend fun cropPreview(file: File, longSide: Int): Bitmap = photos.preview(file, longSide)

    private fun setAsideWith(target: PhotoTarget, keep: suspend () -> String) {
        viewModelScope.launch {
            busy = true
            try {
                crop = CropRequest(target, keep(), setAside = true)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message = "Couldn't read that photo. Try again or choose another one."
            } finally {
                busy = false
            }
        }
    }

    private fun importWith(target: PhotoTarget, read: suspend () -> String) {
        viewModelScope.launch {
            busy = true
            try {
                val name = read()
                imported += name
                setPhoto(target, name)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message = "Couldn't read that photo. Try again or choose another one."
            } finally {
                busy = false
            }
        }
    }

    private fun setPhoto(target: PhotoTarget, name: String?) {
        val old = target.get(form)
        form = target.set(form, name)
        // A photo imported during this edit and now replaced can go right away.
        if (old != null && old != name && imported.remove(old)) {
            viewModelScope.launch { photos.delete(old) }
        }
    }

    /** Reads both tag photos (front, then back), joins their text and opens the "Found on the tag" sheet. */
    fun readTag() {
        val files = listOfNotNull(form.tagPhotoFile, form.tagPhotoBackFile).map(photos::file)
        if (files.isEmpty() || busy) return
        busy = true
        readingTag = true
        viewModelScope.launch {
            try {
                val lines = withContext(Dispatchers.Default) {
                    newTagReader().use { reader -> files.flatMap(reader::read) }
                }
                tagChoices = TagChoices(TagTextParser.parse(lines), lines)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message = "Couldn't read the tag. Try again, or fill in materials and care by hand."
            } finally {
                readingTag = false
                busy = false
            }
        }
    }

    fun changeTagChoices(change: (TagChoices) -> TagChoices) {
        tagChoices = tagChoices?.let(change)
    }

    /** "Use these": fills the form with the ticked suggestions. Nothing is saved until Save. */
    fun useTagChoices() {
        val choices = tagChoices ?: return
        form = choices.applyTo(form)
        tagChoices = null
        message = "Filled in from the tag. Check them, then tap Save."
    }

    fun closeTagChoices() {
        tagChoices = null
    }

    fun save() {
        if (!form.isValid) {
            showErrors = true
            message = "Check the fields marked in red."
            return
        }
        if (busy || !loaded) return
        busy = true
        viewModelScope.launch {
            try {
                repository.save(form.toItem(original))
                val kept = form.photoFiles()
                imported.filter { it !in kept }.forEach { photos.delete(it) }
                imported.clear()
                saved = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message = "Couldn't save. Please try again."
            } finally {
                busy = false
            }
        }
    }

    /** Leaving without saving: drop the photos imported during this edit. */
    override fun onCleared() {
        if (!saved) imported.forEach { photos.file(it).delete() }
        crop?.takeIf { it.setAside }?.let { photos.setAsideFile(it.source).delete() }
    }
}
