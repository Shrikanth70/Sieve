package com.sieve.declutter.features.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sieve.declutter.core.database.SieveAction
import com.sieve.declutter.core.database.SieveDecision
import com.sieve.declutter.core.database.SieveEntryDao
import com.sieve.declutter.core.database.SieveEntryEntity
import com.sieve.declutter.core.database.SieveThought
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject

sealed class ResultsUiState {
    object Loading : ResultsUiState()
    data class Success(
        val entry: SieveEntryEntity,
        val actions: List<SieveAction>,
        val decisions: List<SieveDecision>,
        val thoughts: List<SieveThought>
    ) : ResultsUiState()
    object Error : ResultsUiState()
}

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val sieveEntryDao: SieveEntryDao,
    private val json: Json
) : ViewModel() {

    private val _uiState = MutableStateFlow<ResultsUiState>(ResultsUiState.Loading)
    val uiState: StateFlow<ResultsUiState> = _uiState.asStateFlow()

    fun loadEntry(entryId: Long) {
        _uiState.value = ResultsUiState.Loading
        viewModelScope.launch {
            val entity = sieveEntryDao.getEntryById(entryId)
            if (entity != null) {
                try {
                    val actions = json.decodeFromString(
                        kotlinx.serialization.builtins.ListSerializer(SieveAction.serializer()),
                        entity.actionsJson
                    )
                    val decisions = json.decodeFromString(
                        kotlinx.serialization.builtins.ListSerializer(SieveDecision.serializer()),
                        entity.decisionsJson
                    )
                    val thoughts = json.decodeFromString(
                        kotlinx.serialization.builtins.ListSerializer(SieveThought.serializer()),
                        entity.thoughtsJson
                    )
                    _uiState.value = ResultsUiState.Success(entity, actions, decisions, thoughts)
                } catch (e: Exception) {
                    _uiState.value = ResultsUiState.Error
                }
            } else {
                _uiState.value = ResultsUiState.Error
            }
        }
    }

    fun toggleActionCompleted(actionId: String) {
        val currentState = _uiState.value
        if (currentState is ResultsUiState.Success) {
            val updatedActions = currentState.actions.map { action ->
                if (action.id == actionId) {
                    action.copy(isCompleted = !action.isCompleted)
                } else {
                    action
                }
            }
            
            viewModelScope.launch {
                val updatedActionsJson = json.encodeToString(
                    kotlinx.serialization.builtins.ListSerializer(SieveAction.serializer()),
                    updatedActions
                )
                val updatedEntity = currentState.entry.copy(actionsJson = updatedActionsJson)
                sieveEntryDao.updateEntry(updatedEntity)
                
                _uiState.value = currentState.copy(
                    entry = updatedEntity,
                    actions = updatedActions
                )
            }
        }
    }
}
