package com.mx.mondra.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface UserPreferencesRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

private val THEME_KEY = stringPreferencesKey("theme_mode")

class DataStoreUserPreferencesRepository(private val context: Context) : UserPreferencesRepository {

    override val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        when (prefs[THEME_KEY]) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.DARK.name -> ThemeMode.DARK
            else -> ThemeMode.DEFAULT
        }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs -> prefs[THEME_KEY] = mode.name }
    }
}

private var instance: UserPreferencesRepository? = null

val Context.userPreferencesRepository: UserPreferencesRepository
    get() = instance ?: DataStoreUserPreferencesRepository(applicationContext).also { instance = it }
