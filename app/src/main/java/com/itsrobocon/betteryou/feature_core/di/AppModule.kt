package com.itsrobocon.betteryou.feature_core.di

import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import org.koin.dsl.module

val appModule = module {
    single { DataStoreManager(get()) }
}
