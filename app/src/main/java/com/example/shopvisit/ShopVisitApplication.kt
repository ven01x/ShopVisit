package com.example.shopvisit

import android.app.Application
import com.example.shopvisit.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class ShopVisitApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@ShopVisitApplication)
            modules(appModules)
        }
    }
}
