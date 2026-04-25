package com.example.antrianshimazaya

import android.app.Application
import android.content.ContextWrapper
import com.example.antrianshimazaya.di.appModule
import com.pixplicity.easyprefs.library.Prefs
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Prefs.Builder()
            .setContext(this)
            .setMode(ContextWrapper.MODE_PRIVATE)
            .setPrefsName(packageName)
            .setUseDefaultSharedPreference(true)
            .build()
        startKoin {
            androidContext(this@MyApplication)
            modules(appModule())
        }

    }
}