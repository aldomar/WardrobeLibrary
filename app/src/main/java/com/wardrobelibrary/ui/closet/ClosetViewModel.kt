package com.wardrobelibrary.ui.closet

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wardrobelibrary.data.ItemRepository
import com.wardrobelibrary.model.Category
import com.wardrobelibrary.model.Item
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ClosetViewModel(repository: ItemRepository) : ViewModel() {
    /** Every item, newest change first; null while the database is still opening. */
    val items: StateFlow<List<Item>?> = repository.observeItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** The chosen category chip; null = All. */
    var category by mutableStateOf<Category?>(null)

    /** The search box. Compose state (not a Flow) so typing never lags or jumps the cursor. */
    var query by mutableStateOf("")
}
