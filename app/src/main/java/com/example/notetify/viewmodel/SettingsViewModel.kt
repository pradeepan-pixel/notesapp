package com.example.notetify.viewmodel

import android.content.Context
import com.example.notetify.data.model.Note
import com.example.notetify.data.repository.NoteRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import com.example.notetify.data.repository.SettingsRepository

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: NoteRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val gson = Gson()
    
    fun getAutoSaveEnabled(): Flow<Boolean> = settingsRepository.autoSaveEnabled
    
    suspend fun setAutoSaveEnabled(enabled: Boolean) {
        settingsRepository.setAutoSaveEnabled(enabled)
    }

    private val _isWorking = MutableStateFlow(false)
    val isWorking: StateFlow<Boolean> = _isWorking.asStateFlow()

    suspend fun getAllNotesJson(): String = withContext(Dispatchers.IO) {
        val notes = repository.getAllNotesOnce()
        gson.toJson(notes)
    }

    suspend fun importFromJson(json: String): ImportResult = withContext(Dispatchers.IO) {
        try {
            _isWorking.value = true
            val type = object : TypeToken<List<Note>>() {}.type
            val notes: List<Note> = gson.fromJson(json, type)
            repository.insertAll(notes)
            _isWorking.value = false
            ImportResult(success = true, imported = notes.size)
        } catch (e: Exception) {
            _isWorking.value = false
            ImportResult(success = false, error = e.message)
        }
    }

    suspend fun clearAllWithBackup(context: Context): BackupResult = withContext(Dispatchers.IO) {
        return@withContext try {
            val notes = repository.getAllNotesOnce()
            val json = gson.toJson(notes)
            // Save to cache as backup
            val file = java.io.File(context.cacheDir, "notetify_backup_${System.currentTimeMillis()}.json")
            file.writeText(json)
            repository.clearAll()
            BackupResult(success = true, backupPath = file.absolutePath)
        } catch (e: Exception) {
            BackupResult(success = false, error = e.message)
        }
    }

    suspend fun restoreFromBackupFile(path: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = java.io.File(path)
            if (!file.exists()) return@withContext false
            val json = file.readText()
            val type = object : TypeToken<List<Note>>() {}.type
            val notes: List<Note> = gson.fromJson(json, type)
            repository.insertAll(notes)
            return@withContext true
        } catch (e: Exception) {
            return@withContext false
        }
    }

    data class ImportResult(val success: Boolean, val imported: Int = 0, val error: String? = null)
    data class BackupResult(val success: Boolean, val backupPath: String? = null, val error: String? = null)
}
