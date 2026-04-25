package com.example.antrianshimazaya.di

import com.example.antrianshimazaya.screen.viewmodel.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val provideViewModelModule = module {
    viewModel {
        LoginViewModel(get(),)
    }
}