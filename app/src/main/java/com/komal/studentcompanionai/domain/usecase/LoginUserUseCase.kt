package com.komal.studentcompanionai.domain.usecase

import com.komal.studentcompanionai.domain.repository.AuthRepository

class LoginUserUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> {
        return repository.login(email, password)
    }
}