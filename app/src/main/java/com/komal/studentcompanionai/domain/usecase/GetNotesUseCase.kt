package com.komal.studentcompanionai.domain.usecase

import com.komal.studentcompanionai.domain.repository.NoteRepository

class GetNotesUseCase(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(userId: String) = repository.getNotes(userId)
}