package com.example.kotlin_chatroom.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlin_chatroom.data.model.ApiResult
import com.example.kotlin_chatroom.data.model.LoginResponse
import com.example.kotlin_chatroom.data.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<ApiResult<LoginResponse>?>(null)
    val loginState: StateFlow<ApiResult<LoginResponse>?> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<ApiResult<LoginResponse>?>(null)
    val registerState: StateFlow<ApiResult<LoginResponse>?> = _registerState.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            repository.login(username, password).collect { result ->
                _loginState.value = result
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            repository.register(username, email, password).collect { result ->
                _registerState.value = result
            }
        }
    }

    fun clearLoginState() {
        _loginState.value = null
    }

    fun clearRegisterState() {
        _registerState.value = null
    }
}