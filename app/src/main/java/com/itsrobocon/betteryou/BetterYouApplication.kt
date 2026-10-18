package com.itsrobocon.betteryou

import android.app.Application
import com.itsrobocon.betteryou.feature_core.di.appModule
import com.itsrobocon.betteryou.feature_core.di.databaseModule
import com.itsrobocon.betteryou.feature_core.di.repositoryModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BetterYouApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@BetterYouApplication)
            modules(appModule, databaseModule, repositoryModule)
        }
    }
}
