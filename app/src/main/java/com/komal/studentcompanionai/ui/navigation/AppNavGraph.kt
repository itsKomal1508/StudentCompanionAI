package com.komal.studentcompanionai.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.komal.studentcompanionai.ui.auth.*
import com.komal.studentcompanionai.ui.common.HomeScreen
import com.komal.studentcompanionai.ui.notes.*

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel,
    notesViewModel: NotesViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // LOGIN
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        // REGISTER
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // HOME
        composable("home") {
            HomeScreen(
                viewModel = authViewModel,
                onOpenNotes = {
                    navController.navigate("notes")
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        // NOTES LIST
        composable("notes") {
            val userId = authViewModel.getCurrentUserId() ?: ""

            NotesListScreen(
                navController = navController,
                viewModel = notesViewModel,
                userId = userId
            )
        }

        // ADD NOTE
        composable("add_edit_note") {
            val userId = authViewModel.getCurrentUserId() ?: ""

            AddEditNoteScreen(
                navController = navController,
                viewModel = notesViewModel,
                userId = userId
            )
        }

        // EDIT NOTE
        composable(
            "add_edit_note/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.StringType })
        ) { backStackEntry ->

            val userId = authViewModel.getCurrentUserId() ?: ""
            val noteId = backStackEntry.arguments?.getString("noteId")

            AddEditNoteScreen(
                navController = navController,
                viewModel = notesViewModel,
                userId = userId,
                noteId = noteId
            )
        }
    }
}