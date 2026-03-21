package com.komal.studentcompanionai.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.komal.studentcompanionai.domain.model.Note
import com.komal.studentcompanionai.domain.usecase.AddNoteUseCase
import com.komal.studentcompanionai.domain.usecase.GetNotesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NotesUiState(
    val isLoading: Boolean = false,
    val notes: List<Note> = emptyList(),
    val error: String? = null
)

class NotesViewModel(
    private val addNoteUseCase: AddNoteUseCase,
    private val getNotesUseCase: GetNotesUseCase
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _state = MutableStateFlow(NotesUiState())
    val state: StateFlow<NotesUiState> = _state.asStateFlow()

    fun addNote(title: String, content: String) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            _state.value = _state.value.copy(error = "User not logged in")
            return
        }

        if (title.isBlank() || content.isBlank()) {
            _state.value = _state.value.copy(error = "Title and content cannot be empty")
            return
        }

        val note = Note(
            title = title.trim(),
            content = content.trim(),
            userId = userId
        )

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            val result = addNoteUseCase(note)

            if (result.isSuccess) {
                loadNotes()
            } else {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Failed to add note"
                )
            }
        }
    }

    fun loadNotes() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            _state.value = _state.value.copy(error = "User not logged in")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            val result = getNotesUseCase(userId)

            _state.value = if (result.isSuccess) {
                NotesUiState(
                    isLoading = false,
                    notes = result.getOrDefault(emptyList())
                )
            } else {
                NotesUiState(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Failed to load notes"
                )
            }
        }
    }

    class Factory(
        private val addNoteUseCase: AddNoteUseCase,
        private val getNotesUseCase: GetNotesUseCase
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
                return NotesViewModel(
                    addNoteUseCase = addNoteUseCase,
                    getNotesUseCase = getNotesUseCase
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}