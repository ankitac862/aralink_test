package com.aaralink.shared.di

import com.aaralink.shared.auth.AuthRepository
import com.aaralink.shared.auth.MockAuthRepository
import com.aaralink.shared.auth.UserAuth
import com.aaralink.shared.dashboard.DashboardRepository
import com.aaralink.shared.dashboard.DashboardViewModel
import org.koin.core.Koin
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.core.context.GlobalContext

private val sharedModule = module {
    single<AuthRepository> { MockAuthRepository() }
    single { UserAuth(get(), get()) }
    single { DashboardRepository() }
    factory { DashboardViewModel(get()) }
}

fun initKoin(platformModule: Module, additionalModules: List<Module> = emptyList()): KoinApplication {
    stopKoin()
    return startKoin {
        modules(listOf(platformModule, sharedModule) + additionalModules)
    }
}

fun getKoin(): Koin = GlobalContext.get()
