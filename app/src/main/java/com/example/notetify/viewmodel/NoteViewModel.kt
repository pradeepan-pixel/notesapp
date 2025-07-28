package com.example.notetify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notetify.ai.AIAnalysisService
import com.example.notetify.data.Note
import com.example.notetify.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NoteViewModel(
    private val repository: NoteRepository,
    private val aiService: AIAnalysisService = AIAnalysisService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteUiState())
    val uiState: StateFlow<NoteUiState> = _uiState.asStateFlow()

    val allNotes = repository.getAllNotes()
    val pinnedNotes = repository.getPinnedNotes()
    val archivedNotes = repository.getArchivedNotes()

    init {
        loadNotes()
    }

    private fun loadNotes() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // Notes are loaded via Flow from repository
                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                )
            }
        }
    }

    fun searchNotes(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _uiState.value = _uiState.value.copy(searchResults = emptyList())
            } else {
                repository.searchNotes(query).collect { results ->
                    _uiState.value = _uiState.value.copy(searchResults = results)
                }
            }
        }
    }

    fun saveNote(note: Note, analyzeWithAI: Boolean = true) {
        viewModelScope.launch {
            try {
                val updatedNote = if (analyzeWithAI && note.content.isNotBlank()) {
                    val aiSuggestions = aiService.analyzeText(note.content)
                    val sentiment = aiService.detectSentiment(note.content)
                    note.copy(
                        aiSuggestions = aiSuggestions,
                        sentiment = sentiment,
                        updatedAt = System.currentTimeMillis()
                    )
                } else {
                    note.copy(updatedAt = System.currentTimeMillis())
                }
                
                repository.insertNote(updatedNote)
                _uiState.value = _uiState.value.copy(
                    showSaveAnimation = true,
                    lastSavedNote = updatedNote
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            try {
                repository.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            try {
                repository.deleteNote(note)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun togglePinStatus(noteId: Long, isPinned: Boolean) {
        viewModelScope.launch {
            try {
                repository.togglePinStatus(noteId, isPinned)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun toggleArchiveStatus(noteId: Long, isArchived: Boolean) {
        viewModelScope.launch {
            try {
                repository.toggleArchiveStatus(noteId, isArchived)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun getNoteById(id: Long) {
        viewModelScope.launch {
            try {
                val note = repository.getNoteById(id)
                _uiState.value = _uiState.value.copy(selectedNote = note)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearSaveAnimation() {
        _uiState.value = _uiState.value.copy(showSaveAnimation = false)
    }

    fun setSelectedNote(note: Note?) {
        _uiState.value = _uiState.value.copy(selectedNote = note)
    }
}

data class NoteUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchResults: List<Note> = emptyList(),
    val selectedNote: Note? = null,
    val showSaveAnimation: Boolean = false,
    val lastSavedNote: Note? = null
)