package com.sieve.declutter.features.splash

import androidx.lifecycle.ViewModel
import com.sieve.declutter.core.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    preferencesManager: PreferencesManager
) : ViewModel() {
    val isOnboardingCompleted: Flow<Boolean> = preferencesManager.isOnboardingCompleted
}
