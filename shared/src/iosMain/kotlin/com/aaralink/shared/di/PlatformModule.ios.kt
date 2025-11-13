package com.aaralink.shared.di

import com.aaralink.shared.auth.CredentialStore
import com.aaralink.shared.auth.IOSCredentialStore
import org.koin.core.module.Module
import org.koin.dsl.module

fun iosPlatformModule(): Module = module {
    single<CredentialStore> { IOSCredentialStore() }
}
