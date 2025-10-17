package com.example.notetify.data.model

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val tags: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val isArchived: Boolean = false
) {
    // Not persisted. Used by UI to display AI suggestions alongside a note.
    @Ignore
    var aiSuggestions: AiSuggestions? = null

    // Optional lightweight sentiment tag produced by local analysis (not persisted by default)
    @Ignore
    var sentiment: String? = null
}

// Helper holder for AI results presented in UI (not stored in DB)
data class AiSuggestions(
    val suggestedTitle: String? = null,
    val summary: String? = null,
    val todoItems: List<String> = emptyList(),
    val keywords: List<String> = emptyList()
)
