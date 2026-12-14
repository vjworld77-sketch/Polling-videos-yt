package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.arenaDataStore: DataStore<Preferences> by preferencesDataStore(name = "arena_prefs")

class CoinDataStore(private val context: Context) {

    companion object {
        const val DEFAULT_COINS = 1000
        private val KEY_COINS = intPreferencesKey("arena_coins_v3")
        private val KEY_BLOGGER_BASE_URL = stringPreferencesKey("arena_blogger_base_url")
    }

    val coinsFlow: Flow<Int> = context.arenaDataStore.data.map { prefs ->
        prefs[KEY_COINS] ?: DEFAULT_COINS
    }

    val bloggerBaseUrlFlow: Flow<String?> = context.arenaDataStore.data.map { prefs ->
        prefs[KEY_BLOGGER_BASE_URL]
    }

    suspend fun setCoins(newAmount: Int) {
        context.arenaDataStore.edit { prefs ->
            prefs[KEY_COINS] = newAmount.coerceAtLeast(0)
        }
    }

    suspend fun spendCoins(cost: Int): Boolean {
        var success = false
        context.arenaDataStore.edit { prefs ->
            val current = prefs[KEY_COINS] ?: DEFAULT_COINS
            if (current >= cost) {
                prefs[KEY_COINS] = current - cost
                success = true
            }
        }
        return success
    }

    suspend fun setBloggerBaseUrl(url: String) {
        context.arenaDataStore.edit { prefs ->
            val clean = url.trim().trimEnd('/')
            if (clean.isNotEmpty()) {
                prefs[KEY_BLOGGER_BASE_URL] = clean
            }
        }
    }
}
