package com.example.notetify.data.repository

import com.example.notetify.data.dao.NoteDao
import com.example.notetify.data.model.Note
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NoteRepository @Inject constructor(
    private val noteDao: NoteDao
) {
    suspend fun insertNote(note: Note): Long = noteDao.insert(note)
    suspend fun insertAll(notes: List<Note>) = noteDao.insertAll(notes)
    suspend fun updateNote(note: Note) = noteDao.update(note)
    suspend fun deleteNote(note: Note) = noteDao.delete(note)
    suspend fun clearAll() = noteDao.clearAll()

    suspend fun getNoteById(id: Long): Note = noteDao.getNoteById(id)

    fun getAllNotes(): Flow<List<Note>> = noteDao.getAllNotes()
    suspend fun getAllNotesOnce(): List<Note> = noteDao.getAllNotesOnce()
    fun getPinnedNotes(): Flow<List<Note>> = noteDao.getPinnedNotes()
    fun getArchivedNotes(): Flow<List<Note>> = noteDao.getArchivedNotes()
    fun searchNotes(query: String): Flow<List<Note>> = noteDao.searchNotes(query)

    suspend fun togglePinStatus(id: Long, isPinned: Boolean) = noteDao.updatePinStatus(id, isPinned)
    suspend fun toggleArchiveStatus(id: Long, isArchived: Boolean) = noteDao.updateArchiveStatus(id, isArchived)
}
