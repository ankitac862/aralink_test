package com.aaralink.ui.onboarding

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class OnboardingPage(
    val title: String,
    val description: String,
    val illustration: Int,
)

class OnboardingViewModel(
    private val preferences: OnboardingPreferences,
) : ViewModel() {

    private val _pages = MutableStateFlow(
        listOf(
            OnboardingPage(
                title = "Handle Maintenance",
                description = "Create requests and track status easily.",
                illustration = com.aaralink.R.drawable.illustration_maintenance,
            ),
            OnboardingPage(
                title = "Manage Your Properties",
                description = "Add, edit, and track all units in one place.",
                illustration = com.aaralink.R.drawable.illustration_properties,
            ),
            OnboardingPage(
                title = "Streamline Communication",
                description = "Stay connected with tenants and teams effortlessly.",
                illustration = com.aaralink.R.drawable.illustration_communication,
            ),
        )
    )
    val pages: StateFlow<List<OnboardingPage>> = _pages

    fun markCompleted() {
        preferences.markOnboardingComplete()
    }
}
