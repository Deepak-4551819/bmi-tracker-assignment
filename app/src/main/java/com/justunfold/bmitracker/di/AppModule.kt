package com.justunfold.bmitracker.di

import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.justunfold.bmitracker.data.local.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val firebaseModule = module {
    single { FirebaseAuth.getInstance() }
}

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "bmi_tracker_db"
        ).build()
    }

    single { get<AppDatabase>().userProfileDao() }
}

val appModule = module {
    includes(databaseModule, firebaseModule)
}