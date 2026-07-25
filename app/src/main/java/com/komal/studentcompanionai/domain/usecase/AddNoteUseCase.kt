package com.komal.studentcompanionai.domain.usecase

import com.komal.studentcompanionai.domain.model.Note
import com.komal.studentcompanionai.domain.repository.NoteRepository

class AddNoteUseCase(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(note: Note, userId: String): Result<Unit> {
        return repository.addNote(note, userId)
    }
}