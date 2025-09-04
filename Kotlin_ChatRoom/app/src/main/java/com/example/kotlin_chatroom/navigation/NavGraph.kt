package com.example.kotlin_chatroom.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kotlin_chatroom.ui.auth.LoginScreen
import com.example.kotlin_chatroom.ui.auth.RegisterScreen
import com.example.kotlin_chatroom.ui.chat.ChatScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(navController = navController)
        }
        composable("register") {
            RegisterScreen(navController = navController)
        }
        composable("chat") {
            ChatScreen(navController = navController)
        }
    }
}