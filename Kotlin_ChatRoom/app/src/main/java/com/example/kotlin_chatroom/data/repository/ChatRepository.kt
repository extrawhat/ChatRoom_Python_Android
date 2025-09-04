package com.example.kotlin_chatroom.data.repository

import com.example.kotlin_chatroom.data.model.ApiResult
import com.example.kotlin_chatroom.data.model.ChatMessage
import com.example.kotlin_chatroom.data.model.LoginResponse
import com.example.kotlin_chatroom.data.model.User
import com.example.kotlin_chatroom.data.store.AppPreferences
import com.example.kotlin_chatroom.network.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class ChatRepository @Inject constructor(
    private val preferences: AppPreferences
) {

    private val apiService = RetrofitClient.chatApiService

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Flow<ApiResult<LoginResponse>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = apiService.register(
                RegisterRequest(username, email, password, password)
            )
            if (response.isSuccessful) {
                response.body()?.let { loginResponse ->
                    preferences.saveAuthTokens(loginResponse.access, loginResponse.refresh)
                    preferences.saveUserInfo(
                        loginResponse.user.id,
                        loginResponse.user.username,
                        loginResponse.user.email
                    )
                    emit(ApiResult.Success(loginResponse))
                } ?: emit(ApiResult.Error("註冊失敗"))
            } else {
                emit(ApiResult.Error("註冊失敗: ${response.code()}"))
            }
        } catch (e: IOException) {
            emit(ApiResult.Error("網路錯誤: ${e.message}"))
        } catch (e: HttpException) {
            emit(ApiResult.Error("HTTP錯誤: ${e.message}"))
        }
    }

    suspend fun login(username: String, password: String): Flow<ApiResult<LoginResponse>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = apiService.login(LoginRequest(username, password))
            if (response.isSuccessful) {
                response.body()?.let { loginResponse ->
                    preferences.saveAuthTokens(loginResponse.access, loginResponse.refresh)
                    preferences.saveUserInfo(
                        loginResponse.user.id,
                        loginResponse.user.username,
                        loginResponse.user.email
                    )
                    emit(ApiResult.Success(loginResponse))
                } ?: emit(ApiResult.Error("登入失敗"))
            } else {
                emit(ApiResult.Error("登入失敗: ${response.code()}"))
            }
        } catch (e: IOException) {
            emit(ApiResult.Error("網路錯誤: ${e.message}"))
        } catch (e: HttpException) {
            emit(ApiResult.Error("HTTP錯誤: ${e.message}"))
        }
    }

    suspend fun getMessages(): Flow<ApiResult<List<ChatMessage>>> = flow {
        emit(ApiResult.Loading)
        try {
            val token = preferences.accessToken.first()
            token?.let { accessToken ->
                val response = apiService.getMessages("Bearer $accessToken")
                if (response.isSuccessful) {
                    response.body()?.let { messageResponse ->
                        emit(ApiResult.Success(messageResponse.messages))
                    } ?: emit(ApiResult.Error("獲取消息失敗"))
                } else {
                    emit(ApiResult.Error("獲取消息失敗: ${response.code()}"))
                }
            } ?: emit(ApiResult.Error("未登入"))
        } catch (e: IOException) {
            emit(ApiResult.Error("網路錯誤: ${e.message}"))
        } catch (e: HttpException) {
            emit(ApiResult.Error("HTTP錯誤: ${e.message}"))
        }
    }

    suspend fun logout() {
        preferences.clear()
    }
}