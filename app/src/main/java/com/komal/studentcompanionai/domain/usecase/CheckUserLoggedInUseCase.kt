package com.komal.studentcompanionai.domain.usecase

import com.komal.studentcompanionai.domain.repository.AuthRepository

class CheckUserLoggedInUseCase(
    private val repository: AuthRepository
) {
    operator fun invoke(): Boolean = repository.isUserLoggedIn()
}