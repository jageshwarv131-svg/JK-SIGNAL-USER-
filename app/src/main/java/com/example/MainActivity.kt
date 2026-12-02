package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.data.AuthRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.main.MainScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val authRepository = AuthRepository(applicationContext)

        setContent {
            MyApplicationTheme {
                var isLoggedIn by remember { mutableStateOf(authRepository.isLoggedIn()) }

                if (isLoggedIn) {
                    MainScreen(
                        authRepository = authRepository,
                        onLogout = {
                            isLoggedIn = false
                        }
                    )
                } else {
                    AuthScreen(
                        authRepository = authRepository,
                        onLoginSuccess = {
                            isLoggedIn = true
                        }
                    )
                }
            }
        }
    }
}
