package com.komal.studentcompanionai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.komal.studentcompanionai.data.repository.AuthRepositoryImpl
import com.komal.studentcompanionai.domain.usecase.CheckUserLoggedInUseCase
import com.komal.studentcompanionai.domain.usecase.LoginUserUseCase
import com.komal.studentcompanionai.domain.usecase.LogoutUseCase
import com.komal.studentcompanionai.domain.usecase.RegisterUserUseCase
import com.komal.studentcompanionai.ui.auth.AuthViewModel
import com.komal.studentcompanionai.ui.auth.LoginScreen
import com.komal.studentcompanionai.ui.auth.RegisterScreen
import com.komal.studentcompanionai.ui.common.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = AuthRepositoryImpl()
        val registerUserUseCase = RegisterUserUseCase(repository)
        val loginUserUseCase = LoginUserUseCase(repository)
        val checkUserLoggedInUseCase = CheckUserLoggedInUseCase(repository)
        val logoutUseCase = LogoutUseCase(repository)

        val factory = AuthViewModel.Factory(
            registerUserUseCase = registerUserUseCase,
            loginUserUseCase = loginUserUseCase,
            checkUserLoggedInUseCase = checkUserLoggedInUseCase,
            logoutUseCase = logoutUseCase
        )

        setContent {
            val authViewModel: AuthViewModel = viewModel(factory = factory)
            var currentScreen by remember { mutableStateOf("login") }

            LaunchedEffect(Unit) {
                currentScreen = if (authViewModel.isUserLoggedIn()) "home" else "login"
            }

            when (currentScreen) {
                "login" -> LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { currentScreen = "home" },
                    onNavigateToRegister = {
                        authViewModel.resetState()
                        currentScreen = "register"
                    }
                )

                "register" -> RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = { currentScreen = "login" },
                    onNavigateToLogin = {
                        authViewModel.resetState()
                        currentScreen = "login"
                    }
                )

                "home" -> HomeScreen(
                    onLogout = {
                        authViewModel.logout()
                        currentScreen = "login"
                    }
                )
            }
        }
    }
}