package com.komal.studentcompanionai.domain.usecase

import com.komal.studentcompanionai.domain.repository.AuthRepository

class GetCurrentUserIdUseCase(
    private val repository: AuthRepository
) {
    operator fun invoke(): String? = repository.getCurrentUserId()
}