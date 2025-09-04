package com.example.kotlin_chatroom.data.model

data class LoginResponse(
    val refresh: String,
    val access: String,
    val user: User
)