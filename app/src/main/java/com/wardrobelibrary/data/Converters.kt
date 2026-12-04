package com.wardrobelibrary.data

import androidx.room.TypeConverter
import com.wardrobelibrary.model.MaterialPart
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/** Turns the lists in [ItemEntity] into JSON text for the database, and back. */
class Converters {
    @TypeConverter
    fun stringsToJson(value: List<String>): String = json.encodeToString(strings, value)

    @TypeConverter
    fun jsonToStrings(value: String): List<String> = json.decodeFromString(strings, value)

    @TypeConverter
    fun materialsToJson(value: List<MaterialPart>): String = json.encodeToString(materials, value)

    @TypeConverter
    fun jsonToMaterials(value: String): List<MaterialPart> = json.decodeFromString(materials, value)

    private companion object {
        // ignoreUnknownKeys: a newer app version may add fields; an older one can still read the rest.
        val json: Json = Json { ignoreUnknownKeys = true }

        // Types written out: Room's code generator (KSP) runs before the serialization plugin creates
        // MaterialPart.serializer(), so it can't infer them.
        val strings: KSerializer<List<String>> = ListSerializer(String.serializer())
        val materials: KSerializer<List<MaterialPart>> = ListSerializer(MaterialPart.serializer())
    }
}
