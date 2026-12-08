package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

private val Context.wakeUpDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "wake_up_player_prefs"
)

interface PlayerPreferencesRepository {
    val playerNameFlow: Flow<String>
    val collectedCluesFlow: Flow<Set<String>>
    val collectedItemsFlow: Flow<Set<String>>
    suspend fun savePlayerName(name: String)
    suspend fun saveCollectedClue(clueId: String)
    suspend fun clearCollectedClues()
    suspend fun saveCollectedItem(itemId: String)
    suspend fun clearCollectedItems()

    companion object {
        const val DEFAULT_PLAYER_NAME = "بشرى"
    }
}

class DataStorePlayerPreferencesRepository(
    private val context: Context
) : PlayerPreferencesRepository {

    private val playerNameKey = stringPreferencesKey("player_name")
    private val collectedCluesKey = stringSetPreferencesKey("collected_clues")
    private val collectedItemsKey = stringSetPreferencesKey("collected_items")

    override val playerNameFlow: Flow<String> = context.wakeUpDataStore.data.map { prefs ->
        prefs[playerNameKey]?.takeIf { it.isNotBlank() }
            ?: PlayerPreferencesRepository.DEFAULT_PLAYER_NAME
    }

    override val collectedCluesFlow: Flow<Set<String>> = context.wakeUpDataStore.data.map { prefs ->
        prefs[collectedCluesKey] ?: emptySet()
    }

    override val collectedItemsFlow: Flow<Set<String>> = context.wakeUpDataStore.data.map { prefs ->
        prefs[collectedItemsKey] ?: emptySet()
    }

    override suspend fun savePlayerName(name: String) {
        val sanitized = name.trim().ifBlank { PlayerPreferencesRepository.DEFAULT_PLAYER_NAME }
        context.wakeUpDataStore.edit { prefs ->
            prefs[playerNameKey] = sanitized
        }
    }

    override suspend fun saveCollectedClue(clueId: String) {
        context.wakeUpDataStore.edit { prefs ->
            val current = prefs[collectedCluesKey] ?: emptySet()
            prefs[collectedCluesKey] = current + clueId
        }
    }

    override suspend fun clearCollectedClues() {
        context.wakeUpDataStore.edit { prefs ->
            prefs.remove(collectedCluesKey)
        }
    }

    override suspend fun saveCollectedItem(itemId: String) {
        context.wakeUpDataStore.edit { prefs ->
            val current = prefs[collectedItemsKey] ?: emptySet()
            prefs[collectedItemsKey] = current + itemId
        }
    }

    override suspend fun clearCollectedItems() {
        context.wakeUpDataStore.edit { prefs ->
            prefs.remove(collectedItemsKey)
        }
    }
}

class InMemoryPlayerPreferencesRepository(
    initialName: String = PlayerPreferencesRepository.DEFAULT_PLAYER_NAME,
    initialClues: Set<String> = emptySet(),
    initialItems: Set<String> = emptySet()
) : PlayerPreferencesRepository {
    private val _name = MutableStateFlow(initialName)
    override val playerNameFlow: Flow<String> = _name.asStateFlow()

    private val _clues = MutableStateFlow(initialClues)
    override val collectedCluesFlow: Flow<Set<String>> = _clues.asStateFlow()

    private val _items = MutableStateFlow(initialItems)
    override val collectedItemsFlow: Flow<Set<String>> = _items.asStateFlow()

    override suspend fun savePlayerName(name: String) {
        _name.value = name.trim().ifBlank { PlayerPreferencesRepository.DEFAULT_PLAYER_NAME }
    }

    override suspend fun saveCollectedClue(clueId: String) {
        _clues.value = _clues.value + clueId
    }

    override suspend fun clearCollectedClues() {
        _clues.value = emptySet()
    }

    override suspend fun saveCollectedItem(itemId: String) {
        _items.value = _items.value + itemId
    }

    override suspend fun clearCollectedItems() {
        _items.value = emptySet()
    }
}
