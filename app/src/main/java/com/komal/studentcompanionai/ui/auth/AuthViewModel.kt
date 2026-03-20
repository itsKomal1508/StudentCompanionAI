package com.komal.studentcompanionai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.komal.studentcompanionai.domain.usecase.CheckUserLoggedInUseCase
import com.komal.studentcompanionai.domain.usecase.LoginUserUseCase
import com.komal.studentcompanionai.domain.usecase.LogoutUseCase
import com.komal.studentcompanionai.domain.usecase.RegisterUserUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val registerUserUseCase: RegisterUserUseCase,
    private val loginUserUseCase: LoginUserUseCase,
    private val checkUserLoggedInUseCase: CheckUserLoggedInUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun register(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email and password cannot be empty")
            return
        }

        if (password.length < 6) {
            _uiState.value = AuthUiState(errorMessage = "Password must be at least 6 characters")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            val result = registerUserUseCase(email, password)

            _uiState.value = if (result.isSuccess) {
                logoutUseCase()
                AuthUiState(
                    isSuccess = true,
                    successMessage = "Registration successful. Please login."
                )
            } else {
                AuthUiState(
                    errorMessage = result.exceptionOrNull()?.message ?: "Registration failed"
                )
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email and password cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            val result = loginUserUseCase(email, password)

            _uiState.value = if (result.isSuccess) {
                AuthUiState(isSuccess = true)
            } else {
                AuthUiState(
                    errorMessage = result.exceptionOrNull()?.message ?: "Login failed"
                )
            }
        }
    }

    fun isUserLoggedIn(): Boolean = checkUserLoggedInUseCase()

    fun logout() {
        logoutUseCase()
        _uiState.value = AuthUiState()
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }

    class Factory(
        private val registerUserUseCase: RegisterUserUseCase,
        private val loginUserUseCase: LoginUserUseCase,
        private val checkUserLoggedInUseCase: CheckUserLoggedInUseCase,
        private val logoutUseCase: LogoutUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                return AuthViewModel(
                    registerUserUseCase,
                    loginUserUseCase,
                    checkUserLoggedInUseCase,
                    logoutUseCase
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}