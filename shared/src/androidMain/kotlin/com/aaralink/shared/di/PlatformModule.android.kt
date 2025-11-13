package com.aaralink.shared.di

import android.content.Context
import com.aaralink.shared.auth.AndroidCredentialStore
import com.aaralink.shared.auth.CredentialStore
import org.koin.core.module.Module
import org.koin.dsl.module

fun androidPlatformModule(applicationContext: Context): Module = module {
    single<Context> { applicationContext }
    single<CredentialStore> { AndroidCredentialStore(get()) }
}
