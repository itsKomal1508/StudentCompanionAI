package com.komal.studentcompanionai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.komal.studentcompanionai.data.repository.AuthRepositoryImpl
import com.komal.studentcompanionai.data.repository.NoteRepositoryImpl
import com.komal.studentcompanionai.data.repository.UserRepositoryImpl
import com.komal.studentcompanionai.domain.usecase.*
import com.komal.studentcompanionai.ui.auth.AuthViewModel
import com.komal.studentcompanionai.ui.navigation.AppNavGraph
import com.komal.studentcompanionai.ui.notes.NotesViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔹 Firebase
        val firestore = FirebaseFirestore.getInstance()

        // 🔹 Repositories
        val authRepository = AuthRepositoryImpl()
        val userRepository = UserRepositoryImpl()
        val noteRepository = NoteRepositoryImpl(firestore)

        // 🔹 Auth UseCases
        val registerUserUseCase = RegisterUserUseCase(authRepository)
        val loginUserUseCase = LoginUserUseCase(authRepository)
        val checkUserLoggedInUseCase = CheckUserLoggedInUseCase(authRepository)
        val getCurrentUserIdUseCase = GetCurrentUserIdUseCase(authRepository)
        val saveUserProfileUseCase = SaveUserProfileUseCase(userRepository)
        val getUserProfileUseCase = GetUserProfileUseCase(userRepository)
        val logoutUseCase = LogoutUseCase(authRepository)

        // 🔹 Notes UseCases
        val addNoteUseCase = AddNoteUseCase(noteRepository)
        val getNotesUseCase = GetNotesUseCase(noteRepository)
        val updateNoteUseCase = UpdateNoteUseCase(noteRepository)
        val deleteNoteUseCase = DeleteNoteUseCase(noteRepository)

        setContent {

            // 🔹 ViewModels (using Factory)
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.Factory(
                    registerUserUseCase,
                    loginUserUseCase,
                    checkUserLoggedInUseCase,
                    getCurrentUserIdUseCase,
                    saveUserProfileUseCase,
                    getUserProfileUseCase,
                    logoutUseCase
                )
            )

            val notesViewModel: NotesViewModel = viewModel(
                factory = NotesViewModel.Factory(
                    addNoteUseCase,
                    getNotesUseCase,
                    updateNoteUseCase,
                    deleteNoteUseCase
                )
            )

            // 🔥 App Navigation
            AppNavGraph(
                authViewModel = authViewModel,
                notesViewModel = notesViewModel
            )
        }
    }
}