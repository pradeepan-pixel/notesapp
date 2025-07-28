package com.example.notetify.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var title: String = "",
    var content: String = "",
    var tags: String = "",
    var isPinned: Boolean = false,
    var isArchived: Boolean = false,
    var createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis(),
    var audioFilePath: String? = null,
    var aiSuggestions: AISuggestions? = null,
    var sentiment: String? = null,
    var isCloudSynced: Boolean = false,
    var cloudId: String? = null
) : Parcelable

@Parcelize
@Serializable
data class AISuggestions(
    val suggestedTitle: String? = null,
    val summary: String? = null,
    val todoItems: List<String> = emptyList(),
    val keywords: List<String> = emptyList()
) : Parcelable