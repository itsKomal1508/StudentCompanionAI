package com.komal.studentcompanionai.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.komal.studentcompanionai.ui.auth.AuthViewModel

@Composable
fun HomeScreen(
    viewModel: AuthViewModel,
    onOpenNotes: () -> Unit,
    onLogout: () -> Unit
) {
    val profileState = viewModel.profileUiState.collectAsState().value

    LaunchedEffect(Unit) {
        viewModel.loadUserProfile()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when {
            profileState.isLoading -> {
                CircularProgressIndicator()
            }

            profileState.userProfile != null -> {
                val user = profileState.userProfile
                Text("Welcome, ${user?.name}")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Email: ${user?.email}")
                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = onOpenNotes) {
                    Text("Open Notes")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = onLogout) {
                    Text("Logout")
                }
            }

            profileState.errorMessage != null -> {
                Text("Error: ${profileState.errorMessage}")
                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = onOpenNotes) {
                    Text("Open Notes")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = onLogout) {
                    Text("Logout")
                }
            }

            else -> {
                Text("No profile data available")
                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = onOpenNotes) {
                    Text("Open Notes")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = onLogout) {
                    Text("Logout")
                }
            }
        }
    }
}