package com.wardrobelibrary.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wardrobelibrary.data.ItemRepository
import com.wardrobelibrary.model.Item
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailState {
    data object Loading : DetailState
    data object Missing : DetailState
    data class Loaded(val item: Item) : DetailState
}

class ItemDetailViewModel(private val repository: ItemRepository, private val id: Long) : ViewModel() {
    /** Follows the item, so it shows changes as soon as the edit screen saves them. */
    val state: StateFlow<DetailState> = repository.observeItem(id)
        .map { item -> if (item == null) DetailState.Missing else DetailState.Loaded(item) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailState.Loading)

    /** Deletes the item and its photos, then calls [onDeleted]. */
    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.delete(id)
            onDeleted()
        }
    }
}
