@file:OptIn(ExperimentalMaterial3Api::class)

package com.komal.studentcompanionai.ui.notes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.komal.studentcompanionai.domain.model.Note

@Composable
fun AddEditNoteScreen(
    navController: NavController,
    viewModel: NotesViewModel,
    userId: String,
    noteId: String? = null
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    // Load existing note if editing
    LaunchedEffect(noteId) {
        if (noteId != null) {
            val note = viewModel.notes.value.find { it.id == noteId }
            if (note != null) {
                title = note.title
                content = note.content
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (noteId == null) "Add Note" else "Edit Note") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Content") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val note = if (noteId == null) {
                        Note(title = title, content = content, userId = userId)
                    } else {
                        Note(id = noteId, title = title, content = content, userId = userId)
                    }

                    if (noteId == null) viewModel.addNote(note, userId)
                    else viewModel.updateNote(note, userId)

                    navController.popBackStack() // return to notes list
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = if (noteId == null) "Add Note" else "Update Note")
            }
        }
    }
}