package com.example.notetify.repository

import com.example.notetify.data.Note
import com.example.notetify.data.NoteDao
import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao
) {
    
    fun getAllNotes(): Flow<List<Note>> = noteDao.getAllNotes()
    
    fun getPinnedNotes(): Flow<List<Note>> = noteDao.getPinnedNotes()
    
    fun getArchivedNotes(): Flow<List<Note>> = noteDao.getArchivedNotes()
    
    suspend fun getNoteById(id: Long): Note? = noteDao.getNoteById(id)
    
    fun searchNotes(query: String): Flow<List<Note>> = noteDao.searchNotes(query)
    
    fun getNotesByTag(tag: String): Flow<List<Note>> = noteDao.getNotesByTag(tag)
    
    suspend fun insertNote(note: Note): Long = noteDao.insertNote(note)
    
    suspend fun updateNote(note: Note) = noteDao.updateNote(note)
    
    suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)
    
    suspend fun deleteNoteById(id: Long) = noteDao.deleteNoteById(id)
    
    suspend fun togglePinStatus(id: Long, isPinned: Boolean) = 
        noteDao.updatePinStatus(id, isPinned)
    
    suspend fun toggleArchiveStatus(id: Long, isArchived: Boolean) = 
        noteDao.updateArchiveStatus(id, isArchived)
    
    suspend fun getAllTags(): List<String> = noteDao.getAllTags()
}