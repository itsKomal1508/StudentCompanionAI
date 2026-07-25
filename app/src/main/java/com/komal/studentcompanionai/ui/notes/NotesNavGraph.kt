@file:OptIn(ExperimentalMaterial3Api::class)

package com.komal.studentcompanionai.ui.notes

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun NotesNavGraph(userId: String, viewModel: NotesViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "notes_list") {
        composable("notes_list") {
            NotesListScreen(navController, viewModel, userId)
        }
        composable("add_edit_note") {
            AddEditNoteScreen(navController, viewModel, userId)
        }
        composable("add_edit_note/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")
            AddEditNoteScreen(navController, viewModel, userId, noteId)
        }
    }
}