package com.example.applicationprasarana.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    companion object {
        val TOKEN_KEY = stringPreferencesKey("jwt_token")
        val ROLE_KEY = stringPreferencesKey("user_role")
        val NIS_KEY = stringPreferencesKey("user_nis")
        val NAMA_KEY = stringPreferencesKey("user_nama")
        val KELAS_KEY = stringPreferencesKey("user_kelas")
        val USERNAME_KEY = stringPreferencesKey("user_username")
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    val roleFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ROLE_KEY]
    }

    val nisFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[NIS_KEY]
    }

    val namaFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[NAMA_KEY]
    }

    val kelasFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KELAS_KEY]
    }

    val usernameFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USERNAME_KEY]
    }

    suspend fun saveSession(
        token: String,
        role: String,
        nis: String?,
        nama: String?,
        kelas: String?,
        username: String?
    ) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
            preferences[ROLE_KEY] = role
            preferences[NIS_KEY] = nis ?: ""
            preferences[NAMA_KEY] = nama ?: ""
            preferences[KELAS_KEY] = kelas ?: ""
            preferences[USERNAME_KEY] = username ?: ""
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
