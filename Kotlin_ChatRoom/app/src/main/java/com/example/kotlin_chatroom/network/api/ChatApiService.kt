package com.example.kotlin_chatroom.network.api

import com.example.kotlin_chatroom.data.model.LoginResponse
import com.example.kotlin_chatroom.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ChatApiService {

    @POST("register/")
    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>

    @POST("login/")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("messages/")
    suspend fun getMessages(@Header("Authorization") token: String): Response<MessageListResponse>

    @GET("users/")
    suspend fun getUsers(@Header("Authorization") token: String): Response<List<User>>

    companion object {
        const val BASE_URL = "http://10.0.2.2:8000/api/"
    }
}

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val password2: String
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class MessageListResponse(
    val messages: List<com.example.kotlin_chatroom.data.model.ChatMessage>
)