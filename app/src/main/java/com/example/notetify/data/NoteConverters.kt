package com.example.notetify.data

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

class NoteConverters {
    private val json = Json { encodeDefaults = true }

    @TypeConverter
    fun listToString(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun stringToList(value: String): List<String> =
        if (value.isBlank()) emptyList() else json.decodeFromString(value)

    @TypeConverter
    fun suggestionsToString(value: AISuggestions?): String? =
        value?.let { json.encodeToString(it) }

    @TypeConverter
    fun stringToSuggestions(value: String?): AISuggestions? =
        value?.let { json.decodeFromString(it) }
}