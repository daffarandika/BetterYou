package com.itsrobocon.betteryou.feature_core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException


val Context.dataStore by preferencesDataStore(name = "better_you")

private val USER_NAME = stringPreferencesKey("user_name")

class DataStoreManager(private val context: Context) {

    suspend fun saveUserName(name: String) {
        context.dataStore.edit { pref ->
            pref[USER_NAME] = name
        }
    }

    val userName: Flow<String> = context.dataStore.data
        .catch { ex ->
            if (ex is IOException) {
                emit(emptyPreferences())
            } else {
                throw ex
            }
        }
        .map { pref ->
            pref[USER_NAME] ?: ""
        }

}