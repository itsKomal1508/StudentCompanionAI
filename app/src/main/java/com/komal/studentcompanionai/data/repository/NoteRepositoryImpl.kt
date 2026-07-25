package com.komal.studentcompanionai.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.komal.studentcompanionai.data.model.NoteDto
import com.komal.studentcompanionai.data.model.toDomain
import com.komal.studentcompanionai.data.model.toDto
import com.komal.studentcompanionai.domain.model.Note
import com.komal.studentcompanionai.domain.repository.NoteRepository
import kotlinx.coroutines.tasks.await

class NoteRepositoryImpl(
    private val firestore: FirebaseFirestore
) : NoteRepository {

    // Add a new note
    override suspend fun addNote(note: Note, userId: String): Result<Unit> {
        return try {
            val docRef = firestore.collection("users")
                .document(userId)
                .collection("notes")
                .document() // auto-generate ID

            val newNote = note.copy(id = docRef.id)
            docRef.set(newNote.toDto()).await() // convert to DTO for Firestore

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get all notes for a user
    override suspend fun getNotes(userId: String): Result<List<Note>> {
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("notes")
                .get()
                .await()

            val notes = snapshot.documents.mapNotNull { doc ->
                doc.toObject(NoteDto::class.java)?.toDomain() // convert DTO -> Domain
            }

            Result.success(notes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Update an existing note
    override suspend fun updateNote(note: Note, userId: String): Result<Unit> {
        return try {
            val updatedNote = note.copy(updatedAt = System.currentTimeMillis()) // update timestamp
            firestore.collection("users")
                .document(userId)
                .collection("notes")
                .document(updatedNote.id)
                .set(updatedNote.toDto()) // convert Domain -> DTO
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Delete a note by ID
    override suspend fun deleteNote(noteId: String, userId: String): Result<Unit> {
        return try {
            firestore.collection("users")
                .document(userId)
                .collection("notes")
                .document(noteId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}