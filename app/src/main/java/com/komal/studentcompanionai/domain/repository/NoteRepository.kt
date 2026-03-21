package com.komal.studentcompanionai.domain.repository

import com.komal.studentcompanionai.domain.model.Note

interface NoteRepository {

    suspend fun addNote(note: Note): Result<Unit>

    suspend fun getNotes(userId: String): Result<List<Note>>
}