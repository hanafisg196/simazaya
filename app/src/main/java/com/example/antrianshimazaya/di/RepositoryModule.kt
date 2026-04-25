package com.example.antrianshimazaya.di

import com.example.antrianshimazaya.data.repository.NetworkRepository
import org.koin.dsl.module

val provideRepositoryModule = module {
    single<NetworkRepository> { NetworkRepository(get()) }
}