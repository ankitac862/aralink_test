package com.aaralink.ui.onboarding

import android.content.Context
import android.content.SharedPreferences

private const val PREF_NAME = "onboarding_prefs"
private const val KEY_COMPLETED = "completed_onboarding"

class OnboardingPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun hasCompletedOnboarding(): Boolean = prefs.getBoolean(KEY_COMPLETED, false)

    fun markOnboardingComplete() {
        prefs.edit().putBoolean(KEY_COMPLETED, true).apply()
    }
}
