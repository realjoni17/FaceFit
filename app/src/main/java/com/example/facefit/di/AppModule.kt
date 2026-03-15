package com.example.facefit.di

import com.example.facefit.data.repositories.AuthRepositoryImpl
import com.example.facefit.data.repositories.FilterRepositoryImpl
import com.example.facefit.domain.repositories.AuthRepository
import com.example.facefit.domain.repositories.FilterRepository
import com.example.facefit.viewmodels.AuthViewModel
import com.example.facefit.viewmodels.CameraViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModules = module {
    single { FirebaseFirestore.getInstance() }
    single { FirebaseAuth.getInstance(FirebaseApp.getInstance()) }

    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<FilterRepository> { FilterRepositoryImpl(get(),get()) }

    viewModelOf(::AuthViewModel)
    viewModelOf(::CameraViewModel)
}