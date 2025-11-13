package com.aaralink.ui.onboarding

import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val onboardingModule = module {
    single { OnboardingPreferences(androidContext()) }
    viewModel { SplashViewModel(get()) }
    viewModel { OnboardingViewModel(get()) }
}
