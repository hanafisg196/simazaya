package com.example.antrianshimazaya.screen.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.antrianshimazaya.data.network.Result
import com.example.antrianshimazaya.data.repository.NetworkRepository
import com.pixplicity.easyprefs.library.Prefs
import kotlinx.coroutines.launch

class LoginViewModel(
    private val networkRepository: NetworkRepository,
) : ViewModel() {

    private val _loginData = MutableLiveData<Result<Any>>()
    val loginData: LiveData<Result<Any>> = _loginData

    fun login(username: String, password: String) {
        _loginData.value = Result.Loading
        viewModelScope.launch {
            when (val result = networkRepository.login(username, password)) {
                is Result.Success -> {
                    val token = result.value.response?.token
                    val errorMessage = result.value.metadata?.message
                    if (token.isNullOrBlank()) {
//                        Log.d("LOGIN_ERROR", "Token is null or empty")
                        _loginData.value = Result.Error(Exception(errorMessage))
                    } else {
//                        Log.d("LOGIN_SUCCESS", "Token: $token")
                        _loginData.value = Result.Success(result.value)
                        Prefs.putString("token", token)
                    }
                }
                is Result.Error -> {
                    Log.d("LOGIN_ERROR", result.throwable.message ?: "Unknown")
                    _loginData.value = Result.Error(result.throwable)
                }
                Result.Loading -> Unit
            }
        }
    }
}