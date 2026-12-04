package com.wardrobelibrary

import android.app.Application
import com.wardrobelibrary.data.ItemRepository
import com.wardrobelibrary.data.WardrobeDatabase
import com.wardrobelibrary.photo.PhotoStore

/** Holds the app's single repository and photo store, created the first time a screen asks for them. */
class WardrobeApp : Application() {
    val photoStore: PhotoStore by lazy { PhotoStore(this) }
    val repository: ItemRepository by lazy {
        ItemRepository(WardrobeDatabase.get(this).itemDao(), photoStore.dir)
    }
}
