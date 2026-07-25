package com.komal.studentcompanionai.domain.usecase

import com.komal.studentcompanionai.domain.model.Note
import com.komal.studentcompanionai.domain.repository.NoteRepository

class GetNotesUseCase(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(userId: String): Result<List<Note>> {
        return repository.getNotes(userId)
    }
}