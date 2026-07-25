package com.komal.studentcompanionai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.komal.studentcompanionai.domain.model.UserProfile
import com.komal.studentcompanionai.domain.usecase.CheckUserLoggedInUseCase
import com.komal.studentcompanionai.domain.usecase.GetCurrentUserIdUseCase
import com.komal.studentcompanionai.domain.usecase.GetUserProfileUseCase
import com.komal.studentcompanionai.domain.usecase.LoginUserUseCase
import com.komal.studentcompanionai.domain.usecase.LogoutUseCase
import com.komal.studentcompanionai.domain.usecase.RegisterUserUseCase
import com.komal.studentcompanionai.domain.usecase.SaveUserProfileUseCase
import com.komal.studentcompanionai.ui.profile.ProfileUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val registerUserUseCase: RegisterUserUseCase,
    private val loginUserUseCase: LoginUserUseCase,
    private val checkUserLoggedInUseCase: CheckUserLoggedInUseCase,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase,
    private val saveUserProfileUseCase: SaveUserProfileUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _authUiState = MutableStateFlow(AuthUiState())
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    private val _profileUiState = MutableStateFlow(ProfileUiState())
    val profileUiState: StateFlow<ProfileUiState> = _profileUiState.asStateFlow()

    fun getCurrentUserId(): String? {
        return getCurrentUserIdUseCase()
    }
    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _authUiState.value = AuthUiState(errorMessage = "Name, email and password cannot be empty")
            return
        }

        if (password.length < 6) {
            _authUiState.value = AuthUiState(errorMessage = "Password must be at least 6 characters")
            return
        }

        viewModelScope.launch {
            _authUiState.value = AuthUiState(isLoading = true)

            val registerResult = registerUserUseCase(email, password)

            if (registerResult.isFailure) {
                _authUiState.value = AuthUiState(
                    errorMessage = registerResult.exceptionOrNull()?.message ?: "Registration failed"
                )
                return@launch
            }

            val uid = getCurrentUserIdUseCase()
            if (uid == null) {
                _authUiState.value = AuthUiState(errorMessage = "User ID not found after registration")
                return@launch
            }

            val profile = UserProfile(
                uid = uid,
                name = name.trim(),
                email = email.trim(),
            )

            val saveProfileResult = saveUserProfileUseCase(profile)

            _authUiState.value = if (saveProfileResult.isSuccess) {
                logoutUseCase()
                AuthUiState(
                    isSuccess = true,
                    successMessage = "Registration successful. Please login."
                )
            } else {
                AuthUiState(
                    errorMessage = saveProfileResult.exceptionOrNull()?.message
                        ?: "Profile save failed"
                )
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authUiState.value = AuthUiState(errorMessage = "Email and password cannot be empty")
            return
        }

        viewModelScope.launch {
            _authUiState.value = AuthUiState(isLoading = true)

            val result = loginUserUseCase(email, password)

            _authUiState.value = if (result.isSuccess) {
                AuthUiState(isSuccess = true)
            } else {
                AuthUiState(
                    errorMessage = result.exceptionOrNull()?.message ?: "Login failed"
                )
            }
        }
    }

    fun loadUserProfile() {
        val uid = getCurrentUserIdUseCase()
        if (uid == null) {
            _profileUiState.value = ProfileUiState(errorMessage = "No logged in user found")
            return
        }

        viewModelScope.launch {
            _profileUiState.value = ProfileUiState(isLoading = true)

            val result = getUserProfileUseCase(uid)

            _profileUiState.value = if (result.isSuccess) {
                ProfileUiState(userProfile = result.getOrNull())
            } else {
                ProfileUiState(
                    errorMessage = result.exceptionOrNull()?.message ?: "Failed to load profile"
                )
            }
        }
    }

    fun isUserLoggedIn(): Boolean = checkUserLoggedInUseCase()

    fun logout() {
        logoutUseCase()
        _authUiState.value = AuthUiState()
        _profileUiState.value = ProfileUiState()
    }

    fun resetAuthState() {
        _authUiState.value = AuthUiState()
    }

    class Factory(
        private val registerUserUseCase: RegisterUserUseCase,
        private val loginUserUseCase: LoginUserUseCase,
        private val checkUserLoggedInUseCase: CheckUserLoggedInUseCase,
        private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase,
        private val saveUserProfileUseCase: SaveUserProfileUseCase,
        private val getUserProfileUseCase: GetUserProfileUseCase,
        private val logoutUseCase: LogoutUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                return AuthViewModel(
                    registerUserUseCase,
                    loginUserUseCase,
                    checkUserLoggedInUseCase,
                    getCurrentUserIdUseCase,
                    saveUserProfileUseCase,
                    getUserProfileUseCase,
                    logoutUseCase
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
class Factory(
    private val registerUserUseCase: RegisterUserUseCase,
    private val loginUserUseCase: LoginUserUseCase,
    private val checkUserLoggedInUseCase: CheckUserLoggedInUseCase,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase,
    private val saveUserProfileUseCase: SaveUserProfileUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(
            registerUserUseCase,
            loginUserUseCase,
            checkUserLoggedInUseCase,
            getCurrentUserIdUseCase,
            saveUserProfileUseCase,
            getUserProfileUseCase,
            logoutUseCase
        ) as T
    }
}