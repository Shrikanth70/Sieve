package com.sieve.declutter.features.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sieve.declutter.core.database.SieveAction
import com.sieve.declutter.core.database.SieveDecision
import com.sieve.declutter.core.database.SieveEntryDao
import com.sieve.declutter.core.database.SieveEntryEntity
import com.sieve.declutter.core.database.SieveThought
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject

data class SieveHistoryItem(
    val entity: SieveEntryEntity,
    val actionCount: Int,
    val decisionCount: Int,
    val thoughtCount: Int
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val sieveEntryDao: SieveEntryDao,
    private val json: Json
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val historyItems: StateFlow<List<SieveHistoryItem>> = sieveEntryDao.getAllEntriesFlow()
        .combine(_searchQuery) { entries, query ->
            val filtered = if (query.isBlank()) {
                entries
            } else {
                entries.filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.rawText.contains(query, ignoreCase = true)
                }
            }
            
            filtered.map { entry ->
                val actionCount = try {
                    json.decodeFromString(
                        kotlinx.serialization.builtins.ListSerializer(SieveAction.serializer()),
                        entry.actionsJson
                    ).size
                } catch (e: Exception) { 0 }

                val decisionCount = try {
                    json.decodeFromString(
                        kotlinx.serialization.builtins.ListSerializer(SieveDecision.serializer()),
                        entry.decisionsJson
                    ).size
                } catch (e: Exception) { 0 }

                val thoughtCount = try {
                    json.decodeFromString(
                        kotlinx.serialization.builtins.ListSerializer(SieveThought.serializer()),
                        entry.thoughtsJson
                    ).size
                } catch (e: Exception) { 0 }

                SieveHistoryItem(entry, actionCount, decisionCount, thoughtCount)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun deleteEntry(entry: SieveEntryEntity) {
        viewModelScope.launch {
            sieveEntryDao.deleteEntry(entry)
        }
    }
}
