package com.komal.studentcompanionai.domain.usecase

import com.komal.studentcompanionai.domain.repository.AuthRepository

class LogoutUseCase(
    private val repository: AuthRepository
) {
    operator fun invoke() {
        repository.logout()
    }
}