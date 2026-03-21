package com.komal.studentcompanionai.domain.usecase

import com.komal.studentcompanionai.domain.model.UserProfile
import com.komal.studentcompanionai.domain.repository.UserRepository

class GetUserProfileUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(uid: String): Result<UserProfile> {
        return repository.getUserProfile(uid)
    }
}