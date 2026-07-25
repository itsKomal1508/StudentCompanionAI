package com.komal.studentcompanionai.domain.usecase

import com.komal.studentcompanionai.domain.repository.NoteRepository

class DeleteNoteUseCase(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(noteId: String, userId: String): Result<Unit> {
        return repository.deleteNote(noteId, userId)
    }
}