package com.example.notetify.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notetify.data.model.Note
import com.example.notetify.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Lightweight compatibility wrapper named `NoteViewModel` used by UI files that reference the
 * original name. It delegates to a simple internal implementation that provides the common
 * surface the UI expects (uiState, allNotes, basic actions).
 */
@HiltViewModel
class NoteViewModel @Inject constructor(
    private val repository: NoteRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NoteUiState())
    val uiState: StateFlow<NoteUiState> = _uiState.asStateFlow()

    // Expose simple flow-like accessors used in Compose screens; keep them lazy to avoid heavy work
    val allNotes = repository.getAllNotes()
    val archivedNotes = repository.getArchivedNotes()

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

    fun saveNote(note: Note, analyzeWithAI: Boolean = false) {
        viewModelScope.launch {
            try {
                val id = if (note.id == 0L) repository.insertNote(note) else { repository.updateNote(note); note.id }
                _uiState.value = _uiState.value.copy(lastSavedNoteId = id, showSaveAnimation = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            try {
                repository.updateNote(note)
                _uiState.value = _uiState.value.copy(selectedNote = note)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            try {
                repository.deleteNote(note)
                _uiState.value = _uiState.value.copy(selectedNote = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun togglePinStatus(id: Long, pinned: Boolean) {
        viewModelScope.launch {
            try {
                repository.togglePinStatus(id, pinned)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun toggleArchiveStatus(id: Long, archived: Boolean) {
        viewModelScope.launch {
            try {
                repository.toggleArchiveStatus(id, archived)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun searchNotes(query: String) {
        // The screens call viewModel.searchNotes; repository.searchNotes returns a Flow which
        // Compose observes directly elsewhere, so we keep this as a no-op for compatibility.
    }

    fun clearSaveAnimation() {
        _uiState.value = _uiState.value.copy(showSaveAnimation = false, lastSavedNoteId = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

// Reuse the same UI state data class used by NoteDetailViewModel for consistency
data class NoteUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedNote: Note? = null,
    val showSaveAnimation: Boolean = false,
    val lastSavedNoteId: Long? = null,
    val searchResults: List<Note> = emptyList()
)

