package com.aaralink.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val SPLASH_DELAY_MS = 3200L

class SplashViewModel(
    private val preferences: OnboardingPreferences,
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination

    init {
        viewModelScope.launch {
            delay(SPLASH_DELAY_MS)
            val hasCompleted = preferences.hasCompletedOnboarding()
            _destination.value = if (hasCompleted) {
                SplashDestination.Login
            } else {
                SplashDestination.Onboarding
            }
        }
    }

    fun consumeDestination() {
        _destination.value = null
    }
}

sealed interface SplashDestination {
    object Onboarding : SplashDestination
    object Login : SplashDestination
}
