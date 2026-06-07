package com.sieve.declutter.features.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sieve.declutter.core.database.UserDao
import com.sieve.declutter.core.database.UserEntity
import com.sieve.declutter.core.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userDao: UserDao,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    fun completeOnboarding(
        name: String,
        focus: String,
        goal: String,
        apiKey: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            userDao.saveUser(
                UserEntity(
                    id = 1,
                    name = name,
                    occupation = focus,
                    primaryGoal = goal
                )
            )
            preferencesManager.setGeminiApiKey(apiKey)
            preferencesManager.setOnboardingCompleted(true)
            onSuccess()
        }
    }
}
