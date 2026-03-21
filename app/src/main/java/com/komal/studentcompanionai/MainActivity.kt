package com.komal.studentcompanionai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.komal.studentcompanionai.data.repository.AuthRepositoryImpl
import com.komal.studentcompanionai.data.repository.NoteRepositoryImpl
import com.komal.studentcompanionai.data.repository.UserRepositoryImpl
import com.komal.studentcompanionai.domain.usecase.AddNoteUseCase
import com.komal.studentcompanionai.domain.usecase.CheckUserLoggedInUseCase
import com.komal.studentcompanionai.domain.usecase.GetCurrentUserIdUseCase
import com.komal.studentcompanionai.domain.usecase.GetNotesUseCase
import com.komal.studentcompanionai.domain.usecase.GetUserProfileUseCase
import com.komal.studentcompanionai.domain.usecase.LoginUserUseCase
import com.komal.studentcompanionai.domain.usecase.LogoutUseCase
import com.komal.studentcompanionai.domain.usecase.RegisterUserUseCase
import com.komal.studentcompanionai.domain.usecase.SaveUserProfileUseCase
import com.komal.studentcompanionai.ui.auth.AuthViewModel
import com.komal.studentcompanionai.ui.auth.LoginScreen
import com.komal.studentcompanionai.ui.auth.RegisterScreen
import com.komal.studentcompanionai.ui.common.HomeScreen
import com.komal.studentcompanionai.ui.notes.NotesScreen
import com.komal.studentcompanionai.ui.notes.NotesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val firestore = FirebaseFirestore.getInstance()

        val authRepository = AuthRepositoryImpl()
        val userRepository = UserRepositoryImpl()
        val noteRepository = NoteRepositoryImpl(firestore)

        val registerUserUseCase = RegisterUserUseCase(authRepository)
        val loginUserUseCase = LoginUserUseCase(authRepository)
        val checkUserLoggedInUseCase = CheckUserLoggedInUseCase(authRepository)
        val getCurrentUserIdUseCase = GetCurrentUserIdUseCase(authRepository)
        val saveUserProfileUseCase = SaveUserProfileUseCase(userRepository)
        val getUserProfileUseCase = GetUserProfileUseCase(userRepository)
        val logoutUseCase = LogoutUseCase(authRepository)

        val addNoteUseCase = AddNoteUseCase(noteRepository)
        val getNotesUseCase = GetNotesUseCase(noteRepository)

        val authFactory = AuthViewModel.Factory(
            registerUserUseCase = registerUserUseCase,
            loginUserUseCase = loginUserUseCase,
            checkUserLoggedInUseCase = checkUserLoggedInUseCase,
            getCurrentUserIdUseCase = getCurrentUserIdUseCase,
            saveUserProfileUseCase = saveUserProfileUseCase,
            getUserProfileUseCase = getUserProfileUseCase,
            logoutUseCase = logoutUseCase
        )

        val notesFactory = NotesViewModel.Factory(
            addNoteUseCase = addNoteUseCase,
            getNotesUseCase = getNotesUseCase
        )

        setContent {
            val authViewModel: AuthViewModel = viewModel(factory = authFactory)
            val notesViewModel: NotesViewModel = viewModel(factory = notesFactory)

            var currentScreen by remember { mutableStateOf("login") }

            LaunchedEffect(Unit) {
                currentScreen = if (authViewModel.isUserLoggedIn()) "home" else "login"
            }

            when (currentScreen) {
                "login" -> LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { currentScreen = "home" },
                    onNavigateToRegister = {
                        authViewModel.resetAuthState()
                        currentScreen = "register"
                    }
                )

                "register" -> RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = { currentScreen = "login" },
                    onNavigateToLogin = {
                        authViewModel.resetAuthState()
                        currentScreen = "login"
                    }
                )

                "home" -> HomeScreen(
                    viewModel = authViewModel,
                    onOpenNotes = { currentScreen = "notes" },
                    onLogout = {
                        authViewModel.logout()
                        currentScreen = "login"
                    }
                )

                "notes" -> NotesScreen(
                    viewModel = notesViewModel,
                    onBack = { currentScreen = "home" }
                )
            }
        }
    }
}