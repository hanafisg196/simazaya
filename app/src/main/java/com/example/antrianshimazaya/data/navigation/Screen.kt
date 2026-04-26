package com.example.antrianshimazaya.data.navigation

import kotlinx.serialization.Serializable


sealed interface Screen {
    @Serializable
    data object LoginScreen : Screen {}

    @Serializable
    data object HomeScreen : Screen{}
    @Serializable
    data object SplashScreen : Screen{}
}