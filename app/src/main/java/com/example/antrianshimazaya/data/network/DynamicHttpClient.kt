package com.example.antrianshimazaya.data.network

import com.pixplicity.easyprefs.library.Prefs

object DynamicHttpClient {

    fun getBaseUrl(): String {
        return Prefs.getString("base_url", "https://simazaya-pagaruyung.tanahdatar.go.id").trimEnd('/')
    }
}