package com.komal.studentcompanionai.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.komal.studentcompanionai.domain.model.Note
import com.komal.studentcompanionai.domain.usecase.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NotesViewModel(
    private val addNoteUseCase: AddNoteUseCase,
    private val getNotesUseCase: GetNotesUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Fetch all notes for a user
    fun fetchNotes(userId: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = getNotesUseCase(userId)
            _loading.value = false
            if (result.isSuccess) {
                _notes.value = result.getOrDefault(emptyList())
            } else {
                _error.value = result.exceptionOrNull()?.message
            }
        }
    }

    // Add a new note
    fun addNote(note: Note, userId: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = addNoteUseCase(note, userId)
            _loading.value = false
            if (result.isSuccess) {
                fetchNotes(userId)
            } else {
                _error.value = result.exceptionOrNull()?.message
            }
        }
    }

    // Update an existing note
    fun updateNote(note: Note, userId: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = updateNoteUseCase(note, userId)
            _loading.value = false
            if (result.isSuccess) {
                fetchNotes(userId)
            } else {
                _error.value = result.exceptionOrNull()?.message
            }
        }
    }

    // Delete a note
    fun deleteNote(noteId: String, userId: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = deleteNoteUseCase(noteId, userId)
            _loading.value = false
            if (result.isSuccess) {
                fetchNotes(userId)
            } else {
                _error.value = result.exceptionOrNull()?.message
            }
        }
    }
    class Factory(
        private val addNoteUseCase: AddNoteUseCase,
        private val getNotesUseCase: GetNotesUseCase,
        private val updateNoteUseCase: UpdateNoteUseCase,
        private val deleteNoteUseCase: DeleteNoteUseCase
    ) : ViewModelProvider.Factory {

        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NotesViewModel(
                addNoteUseCase,
                getNotesUseCase,
                updateNoteUseCase,
                deleteNoteUseCase
            ) as T
        }
    }
}

