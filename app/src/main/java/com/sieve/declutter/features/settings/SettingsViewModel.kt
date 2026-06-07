package com.sieve.declutter.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sieve.declutter.core.database.UserDao
import com.sieve.declutter.core.database.UserEntity
import com.sieve.declutter.core.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userDao: UserDao,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _user = MutableStateFlow<UserEntity?>(null)
    val user: StateFlow<UserEntity?> = _user.asStateFlow()

    val isDarkModeEnabled: Flow<Boolean> = preferencesManager.isDarkModeEnabled
    val isNotificationsEnabled: Flow<Boolean> = preferencesManager.isNotificationsEnabled
    val isFocusModeEnabled: Flow<Boolean> = preferencesManager.isFocusModeEnabled
    val geminiApiKey: Flow<String> = preferencesManager.geminiApiKey
    val geminiModel: Flow<String> = preferencesManager.geminiModel

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            _user.value = userDao.getUser()
        }
    }

    fun updateApiKey(apiKey: String) {
        viewModelScope.launch {
            preferencesManager.setGeminiApiKey(apiKey)
        }
    }

    fun updateGeminiModel(modelName: String) {
        viewModelScope.launch {
            preferencesManager.setGeminiModel(modelName)
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setDarkModeEnabled(enabled)
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setNotificationsEnabled(enabled)
        }
    }

    fun toggleFocusMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setFocusModeEnabled(enabled)
        }
    }

    fun updateUserProfile(name: String, occupation: String, goal: String) {
        viewModelScope.launch {
            val updatedUser = UserEntity(
                id = 1,
                name = name,
                occupation = occupation,
                primaryGoal = goal
            )
            userDao.saveUser(updatedUser)
            _user.value = updatedUser
        }
    }
}
