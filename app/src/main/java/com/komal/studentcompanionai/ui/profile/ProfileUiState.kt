package com.komal.studentcompanionai.ui.profile

import com.komal.studentcompanionai.domain.model.UserProfile


data class ProfileUiState(
    val isLoading: Boolean = false,
    val userProfile: UserProfile? = null,
    val errorMessage: String? = null
)