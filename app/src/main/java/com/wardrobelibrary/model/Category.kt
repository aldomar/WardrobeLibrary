package com.wardrobelibrary.model

/**
 * The kinds of item in the closet.
 *
 * NEVER CHANGE an existing [id]: it is saved in the database for every item. To add a category, add a new
 * entry at the end with a new id. Splitting one later (e.g. Bottoms into shorts, skirts and pants) needs new
 * ids plus a database migration. Guarded by `CategoryTest`.
 *
 * The labels are English for now; they move to string resources if the app is ever translated.
 */
enum class Category(val id: String, val label: String) {
    TOPS("tops", "Tops"),
    BOTTOMS("bottoms", "Bottoms"),
    DRESSES("dresses", "Dresses"),
    OUTERWEAR("outerwear", "Outerwear"),
    SHOES("shoes", "Shoes"),
    JEWELRY("jewelry", "Jewelry"),
    BAGS("bags", "Bags"),
    HAIR("hair", "Hair"),
    OTHER("other", "Other");

    companion object {
        /** The category saved under [id], or null if this version of the app doesn't know it. */
        fun fromId(id: String): Category? = entries.firstOrNull { it.id == id }
    }
}
