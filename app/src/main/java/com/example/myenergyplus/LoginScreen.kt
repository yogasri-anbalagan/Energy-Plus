package com.example.myenergyplus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onGoSignup: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    // ✅ ADDED: Reset message state
    var resetMessage by remember { mutableStateOf("") }

    // ✅ HANDLE LOGIN SUCCESS SAFELY
    val loginSuccess = viewModel.isLoggedIn

    // ✅ Clear any leftover errors from signup when login screen opens
    LaunchedEffect(Unit) {
        viewModel.clearError()
    }

    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            isLoading = false
            onLoginSuccess()
        }
    }

    // ✅ Stop loading spinner when ViewModel reports an error
    LaunchedEffect(viewModel.errorMessage) {
        if (viewModel.errorMessage.isNotEmpty()) {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(40.dp))

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "App Logo",
            modifier = Modifier.size(100.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Welcome Back",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF1B5E20)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            "Login to continue",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(30.dp))

        Card(
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(Color.White),
            elevation = CardDefaults.cardElevation(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(modifier = Modifier.padding(24.dp)) {

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        localError = ""
                        resetMessage = "" // ✅ ADDED: clear reset message on email change
                    },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        localError = ""
                    },
                    label = { Text("Password") },

                    visualTransformation =
                        if (passwordVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),

                    trailingIcon = {
                        IconButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            }
                        ) {
                            Icon(
                                imageVector =
                                    if (passwordVisible)
                                        Icons.Filled.Visibility
                                    else
                                        Icons.Filled.VisibilityOff,
                                contentDescription = "Toggle Password Visibility"
                            )
                        }
                    },

                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(26.dp))

                Button(
                    onClick = {
                        viewModel.clearError()
                        resetMessage = "" // ✅ ADDED: clear reset message on login attempt

                        if (email.isBlank() || password.isBlank()) {
                            localError = "Please enter email and password"
                        } else {
                            localError = ""
                            isLoading = true

                            viewModel.login(email, password) {
                                // handled by LaunchedEffect
                            }
                        }
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E7D32)
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                ) {

                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text("Login", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ✅ ADDED: Forgot Password button
                TextButton(
                    onClick = {
                        localError = ""
                        viewModel.resetPassword(email) { success, message ->
                            resetMessage = message
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Forgot password?", color = Color(0xFF1B5E20))
                }

                // ✅ ADDED: Reset message feedback
                if (resetMessage.isNotEmpty()) {
                    Text(
                        resetMessage,
                        color = if (resetMessage.contains("✅")) Color(0xFF2E7D32) else Color.Red,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onGoSignup,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        "Don't have an account? Sign Up!",
                        color = Color(0xFF1B5E20)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (localError.isNotEmpty()) {
                    Text(localError, color = Color.Red)
                }

                if (viewModel.errorMessage.isNotEmpty()) {
                    Text(viewModel.errorMessage, color = Color.Red)
                }
            }
        }
    }
}