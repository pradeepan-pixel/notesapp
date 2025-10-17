package com.example.notetify.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val autoSaveKey = booleanPreferencesKey("auto_save_enabled")

    val autoSaveEnabled: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences: Preferences ->
            preferences[autoSaveKey] ?: false
        }

    suspend fun setAutoSaveEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences.toMutablePreferences().apply {
                this[autoSaveKey] = enabled
            }
        }
    }
}