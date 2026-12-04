package com.wardrobelibrary.ui.edit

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
import com.wardrobelibrary.photo.PhotoStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Which of the item's two photos a camera or picker result is for. */
enum class PhotoTarget(val label: String) {
    ITEM("item"),
    TAG("tag");

    fun get(form: ItemForm): String? = if (this == ITEM) form.photoFile else form.tagPhotoFile
    fun set(form: ItemForm, name: String?): ItemForm =
        if (this == ITEM) form.copy(photoFile = name) else form.copy(tagPhotoFile = name)
}

/**
 * The add / edit form. [id] 0 = a new item.
 *
 * Photos are imported into the photos folder as soon as they are taken or chosen. Ones the user doesn't end up
 * keeping (replaced, removed, or the edit is cancelled) are deleted here; the item's earlier photos are deleted
 * by the repository only once the change is saved.
 */
class EditItemViewModel(
    private val repository: ItemRepository,
    private val photos: PhotoStore,
    private val id: Long,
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

    fun importCapture(target: PhotoTarget) = importWith(target) { photos.importCapture() }

    fun importPicked(target: PhotoTarget, uri: Uri) = importWith(target) { photos.import(uri) }

    fun removePhoto(target: PhotoTarget) = setPhoto(target, null)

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
                val kept = setOf(form.photoFile, form.tagPhotoFile)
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
    }
}
