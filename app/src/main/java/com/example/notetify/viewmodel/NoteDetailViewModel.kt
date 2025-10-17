package com.example.notetify.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notetify.data.model.Note
import com.example.notetify.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteDetailViewModel @Inject constructor(
    private val repository: NoteRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteUiState())
    val uiState: StateFlow<NoteUiState> = _uiState.asStateFlow()

    // The ID of the note being edited or viewed
    private val noteId: Long? = savedStateHandle.get<Long>("noteId")

    init {
        noteId?.takeIf { it != 0L }?.let { loadNote(it) }
    }

    private fun loadNote(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val note = repository.getNoteById(id)
                _uiState.value = _uiState.value.copy(isLoading = false, selectedNote = note)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
            }
        }
    }

    fun saveOrUpdateNote(title: String, content: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val currentTime = System.currentTimeMillis()
                val currentNote = _uiState.value.selectedNote

                val noteToSave = currentNote?.copy(
                    title = title.ifBlank { currentNote.title },
                    content = content,
                    updatedAt = currentTime
                ) ?: Note(
                    title = title,
                    content = content,
                    createdAt = currentTime,
                    updatedAt = currentTime
                )

                val savedNoteId = if (noteToSave.id == 0L) {
                    repository.insertNote(noteToSave)
                } else {
                    repository.updateNote(noteToSave)
                    noteToSave.id
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    selectedNote = repository.getNoteById(savedNoteId),
                    showSaveAnimation = true,
                    lastSavedNoteId = savedNoteId
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
            }
        }
    }

    fun deleteNote() {
        val note = _uiState.value.selectedNote ?: return
        viewModelScope.launch {
            try {
                repository.deleteNote(note)
                _uiState.value = _uiState.value.copy(selectedNote = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun togglePinStatus(isPinned: Boolean) {
        _uiState.value.selectedNote?.let { note ->
            viewModelScope.launch {
                try {
                    repository.togglePinStatus(note.id, isPinned)
                    _uiState.value = _uiState.value.copy(selectedNote = note.copy(isPinned = isPinned))
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(errorMessage = e.message)
                }
            }
        }
    }

    fun toggleArchiveStatus(isArchived: Boolean) {
        _uiState.value.selectedNote?.let { note ->
            viewModelScope.launch {
                try {
                    repository.toggleArchiveStatus(note.id, isArchived)
                    _uiState.value = _uiState.value.copy(selectedNote = note.copy(isArchived = isArchived))
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(errorMessage = e.message)
                }
            }
        }
    }

    /** Apply an AI-suggested title to the current note (or create a new note with the title). */
    fun updateNoteTitle(newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val current = _uiState.value.selectedNote
                val now = System.currentTimeMillis()
                val toSave = if (current != null) {
                    current.copy(title = newTitle, updatedAt = now)
                } else {
                    Note(title = newTitle, content = "", createdAt = now, updatedAt = now)
                }

                if (toSave.id == 0L) {
                    val id = repository.insertNote(toSave)
                    val saved = repository.getNoteById(id)
                    _uiState.value = _uiState.value.copy(isLoading = false, selectedNote = saved)
                } else {
                    repository.updateNote(toSave)
                    val saved = repository.getNoteById(toSave.id)
                    _uiState.value = _uiState.value.copy(isLoading = false, selectedNote = saved)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearSaveAnimation() {
        _uiState.value = _uiState.value.copy(showSaveAnimation = false, lastSavedNoteId = null)
    }
}
