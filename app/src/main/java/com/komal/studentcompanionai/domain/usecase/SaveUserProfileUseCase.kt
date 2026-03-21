package com.komal.studentcompanionai.domain.usecase

import com.komal.studentcompanionai.domain.model.UserProfile
import com.komal.studentcompanionai.domain.repository.UserRepository

class SaveUserProfileUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(userProfile: UserProfile): Result<Unit> {
        return repository.saveUserProfile(userProfile)
    }
}