package com.aaralink

import android.app.Application
import com.aaralink.shared.di.androidPlatformModule
import com.aaralink.shared.di.initKoin
import com.aaralink.ui.onboarding.onboardingModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module

class AaralinkApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val koinApp = initKoin(
            platformModule = androidPlatformModule(this),
            additionalModules = listOf(androidModule())
        )
        koinApp.androidContext(this)
    }
}

fun androidModule(): Module = org.koin.dsl.module {
    includes(
        com.aaralink.ui.auth.authModule,
        com.aaralink.ui.dashboard.dashboardModule,
        onboardingModule,
    )
    includes(com.aaralink.ui.auth.authModule, com.aaralink.ui.dashboard.dashboardModule)
}
