package com.justunfold.bmitracker

import android.app.Application
import com.justunfold.bmitracker.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class BmiApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@BmiApplication)
            modules(appModule)
        }
    }
}