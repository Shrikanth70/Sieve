package com.sieve.declutter.features.processing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sieve.declutter.core.database.SieveAction
import com.sieve.declutter.core.database.SieveDecision
import com.sieve.declutter.core.database.SieveEntryDao
import com.sieve.declutter.core.database.SieveEntryEntity
import com.sieve.declutter.core.database.SieveThought
import com.sieve.declutter.core.network.GeminiClient
import com.sieve.declutter.core.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject

sealed class ProcessingState {
    object Idle : ProcessingState()
    object Loading : ProcessingState()
    data class Success(val entryId: Long) : ProcessingState()
    data class Error(val message: String) : ProcessingState()
}

@HiltViewModel
class ProcessingViewModel @Inject constructor(
    private val geminiClient: GeminiClient,
    private val sieveEntryDao: SieveEntryDao,
    private val preferencesManager: PreferencesManager,
    private val json: Json
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProcessingState>(ProcessingState.Idle)
    val uiState: StateFlow<ProcessingState> = _uiState.asStateFlow()

    fun analyzeAndSave(rawText: String) {
        _uiState.value = ProcessingState.Loading
        viewModelScope.launch {
            try {
                val apiKey = preferencesManager.geminiApiKey.first()
                if (apiKey.isBlank()) {
                    _uiState.value = ProcessingState.Error("API Key is missing. Please set it in Settings.")
                    return@launch
                }

                val modelName = preferencesManager.geminiModel.first()
                val result = geminiClient.analyzeThoughts(apiKey, modelName, rawText)

                val dbActions = result.actions.map {
                    SieveAction(
                        id = UUID.randomUUID().toString(),
                        title = it.title,
                        description = it.description,
                        category = it.category,
                        isCompleted = false
                    )
                }
                val dbDecisions = result.decisions.map {
                    SieveDecision(
                        id = UUID.randomUUID().toString(),
                        title = it.title,
                        recommendation = it.recommendation,
                        reason = it.reason,
                        category = it.category,
                        isRecommended = true
                    )
                }
                val dbThoughts = result.thoughts.map {
                    SieveThought(
                        id = UUID.randomUUID().toString(),
                        title = it.title,
                        reflection = it.reflection,
                        tags = it.tags,
                        category = it.category
                    )
                }

                val actionsJson = json.encodeToString(kotlinx.serialization.builtins.ListSerializer(SieveAction.serializer()), dbActions)
                val decisionsJson = json.encodeToString(kotlinx.serialization.builtins.ListSerializer(SieveDecision.serializer()), dbDecisions)
                val thoughtsJson = json.encodeToString(kotlinx.serialization.builtins.ListSerializer(SieveThought.serializer()), dbThoughts)

                val entry = SieveEntryEntity(
                    title = result.title,
                    rawText = rawText,
                    timestamp = System.currentTimeMillis(),
                    actionsJson = actionsJson,
                    decisionsJson = decisionsJson,
                    thoughtsJson = thoughtsJson
                )

                val entryId = sieveEntryDao.insertEntry(entry)
                _uiState.value = ProcessingState.Success(entryId)
            } catch (e: Exception) {
                val errorMessage = e.localizedMessage ?: ""
                val friendlyMessage = when {
                    errorMessage.contains("GRpcError", ignoreCase = true) || 
                    errorMessage.contains("MissingFieldException", ignoreCase = true) ||
                    errorMessage.contains("404", ignoreCase = true) -> {
                        "Analysis failed. This often happens if the API key is invalid or if the free tier rate limit/model availability is restricted in your region. If using a free key, keep your input under 50 words. Paid API keys do not have this restriction."
                    }
                    errorMessage.contains("quota", ignoreCase = true) || 
                    errorMessage.contains("limit", ignoreCase = true) ||
                    errorMessage.contains("429", ignoreCase = true) -> {
                        "API Quota/Rate Limit exceeded. Please try again in a few minutes, or use a billing-enabled Gemini API key."
                    }
                    else -> errorMessage.ifBlank { "Unknown error occurred during analysis" }
                }
                _uiState.value = ProcessingState.Error(friendlyMessage)
            }
        }
    }
}
