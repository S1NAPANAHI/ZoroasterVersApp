
package com.example.zoroastervers.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.zoroastervers.ui.auth.BackendAuthViewModel
import com.example.zoroastervers.ui.auth.BackendAuthUiState
import com.example.zoroastervers.ui.components.GlassCard
import com.example.zoroastervers.ui.navigation.Screen

@Composable
fun LoginScreen(
    navController: NavController,
    onLoginSuccess: () -> Unit,
    viewModel: BackendAuthViewModel = hiltViewModel(),
    loginViewModel: LoginViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()

    val wallpaperUri by loginViewModel.wallpaperUri.collectAsState()
    val presetName by loginViewModel.presetName.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is BackendAuthUiState.Success) {
            onLoginSuccess()
            viewModel.refreshCurrentUser()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        StaticBackground(wallpaperUri, presetName)

        GlassCard(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.8f)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Login", style = MaterialTheme.typography.headlineMedium)

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState is BackendAuthUiState.Error
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState is BackendAuthUiState.Error
                )

                if (uiState is BackendAuthUiState.Error) {
                    Text(
                        text = (uiState as BackendAuthUiState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = { viewModel.signIn(email, password) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    enabled = uiState !is BackendAuthUiState.Loading
                ) {
                    if (uiState is BackendAuthUiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.height(24.dp))
                    } else {
                        Text("Login")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(onClick = { navController.navigate("signup") }) {
                    Text("Don't have an account? Sign up")
                }

                TextButton(onClick = { navController.navigate(Screen.Home.route) }) {
                    Text("Enter as guest")
                }
            }
        }
    }
}
