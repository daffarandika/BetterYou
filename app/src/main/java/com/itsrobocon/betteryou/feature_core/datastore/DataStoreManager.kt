package com.itsrobocon.betteryou.feature_core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException


val Context.dataStore by preferencesDataStore(name = "better_you")

private val USER_NAME = stringPreferencesKey("user_name")
private val USER_COIN = intPreferencesKey("user_coin")

class DataStoreManager(private val context: Context) {

    private suspend fun updateBalance(transform: (Int) -> Int) {
        context.dataStore.edit { pref ->
            val currentBalance = pref[USER_COIN] ?: 0
            pref[USER_COIN] = transform(currentBalance).coerceAtLeast(0)
        }
    }

    suspend fun addCoins(amount: Int) {
        if (amount <= 0) return
        updateBalance { currentBalance -> currentBalance + amount }
    }

    suspend fun subtractCoins(amount: Int): Boolean {
        if (amount <= 0) return false
        var success = false
        context.dataStore.edit { pref ->
            val currentBalance = pref[USER_COIN] ?: 0
            if (currentBalance >= amount) {
                pref[USER_COIN] = currentBalance - amount
                success = true
            } else {
                success = false
            }
        }

        return success    }

    suspend fun saveUserName(name: String) {
        context.dataStore.edit { pref ->
            pref[USER_NAME] = name
        }
    }

    val userCoin: Flow<Int> = context.dataStore.data
        .catch { ex ->
            if (ex is IOException) {
                emit(emptyPreferences())
            } else {
                throw ex
            }
        }
        .map { pref ->
            pref[USER_COIN] ?: 0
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
            pref[USER_NAME] ?: "user"
        }

}