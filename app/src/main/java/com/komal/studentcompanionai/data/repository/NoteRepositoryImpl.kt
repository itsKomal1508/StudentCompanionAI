package com.komal.studentcompanionai.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.komal.studentcompanionai.domain.model.Note
import com.komal.studentcompanionai.domain.repository.NoteRepository
import kotlinx.coroutines.tasks.await

class NoteRepositoryImpl(
    private val firestore: FirebaseFirestore
) : NoteRepository {

    override suspend fun addNote(note: Note): Result<Unit> {
        return try {
            val docRef = firestore.collection("notes").document()
            val newNote = note.copy(id = docRef.id)

            docRef.set(newNote).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getNotes(userId: String): Result<List<Note>> {
        return try {
            val snapshot = firestore.collection("notes")
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val notes = snapshot.documents.mapNotNull {
                it.toObject(Note::class.java)
            }

            Result.success(notes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}