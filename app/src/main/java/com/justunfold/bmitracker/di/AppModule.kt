package com.justunfold.bmitracker.di

import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.justunfold.bmitracker.data.local.AppDatabase
import com.justunfold.bmitracker.data.repository.AuthRepositoryImpl
import com.justunfold.bmitracker.data.repository.UserProfileRepositoryImpl
import com.justunfold.bmitracker.domain.repository.AuthRepository
import com.justunfold.bmitracker.domain.repository.UserProfileRepository
import com.justunfold.bmitracker.domain.usecase.GetAuthStateUseCase
import com.justunfold.bmitracker.domain.usecase.SendPasswordResetUseCase
import com.justunfold.bmitracker.domain.usecase.SignInWithEmailUseCase
import com.justunfold.bmitracker.domain.usecase.SignInWithGoogleUseCase
import com.justunfold.bmitracker.domain.usecase.SignUpWithEmailUseCase
import com.justunfold.bmitracker.presentation.auth.AuthViewModel
import com.justunfold.bmitracker.presentation.dashboard.DashboardViewModel
import com.justunfold.bmitracker.presentation.onboarding.OnboardingViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val firebaseModule = module {
    single { FirebaseAuth.getInstance() }
}

val authModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    factory { SignInWithEmailUseCase(get()) }
    factory { SignUpWithEmailUseCase(get()) }
    factory { SignInWithGoogleUseCase(get()) }
    factory { SendPasswordResetUseCase(get()) }
    factory { GetAuthStateUseCase(get()) }
    viewModel { AuthViewModel(get(), get(), get(), get(), get()) }
}

val profileModule = module {
    single<UserProfileRepository> { UserProfileRepositoryImpl(get()) }
    viewModel { OnboardingViewModel(get()) }
    viewModel { DashboardViewModel(get()) }
}

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "bmi_tracker_db"
        ).fallbackToDestructiveMigration()
            .build()
    }

    single { get<AppDatabase>().userProfileDao() }
    single { get<AppDatabase>().weightLogDao() }
}

val appModule = module {
    includes(databaseModule, firebaseModule, authModule, profileModule)
}