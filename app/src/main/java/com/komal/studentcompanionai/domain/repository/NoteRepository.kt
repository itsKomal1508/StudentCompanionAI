package com.komal.studentcompanionai.domain.repository

import com.komal.studentcompanionai.domain.model.Note
interface NoteRepository {

    // Add a single note
    suspend fun addNote(note: Note, userId: String): Result<Unit>

    // Get all notes for a user
    suspend fun getNotes(userId: String): Result<List<Note>>

    // Update an existing note
    suspend fun updateNote(note: com.komal.studentcompanionai.domain.model.Note, userId: String): Result<Unit>

    // Delete a note by its ID
    suspend fun deleteNote(noteId: String, userId: String): Result<Unit>
}