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
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun SignupScreen(
    viewModel: AuthViewModel,
    onSignupSuccess: () -> Unit,
    onBack: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    // ✅ Password rule checks
    val hasMinLength = password.length >= 8
    val hasUppercase = password.any { it.isUpperCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSpecial = password.any { !it.isLetterOrDigit() }
    val isPasswordValid = hasMinLength && hasUppercase && hasDigit && hasSpecial

    // ✅ Clear any leftover errors from signup when sign up screen opens
    LaunchedEffect(Unit) {
        viewModel.clearError()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState()) // ✅ FIX: allows scrolling when content overflows
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier.size(100.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Create Account",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF1B5E20)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            "Start monitoring your energy",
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
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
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

                // ✅ Password rules shown below the password field
                if (password.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        PasswordRuleRow("At least 8 characters", hasMinLength)
                        PasswordRuleRow("At least 1 uppercase letter (A-Z)", hasUppercase)
                        PasswordRuleRow("At least 1 number (0-9)", hasDigit)
                        PasswordRuleRow("At least 1 special character (!@#\$...)", hasSpecial)
                    }
                } else {
                    // ✅ Static hint when field is empty
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Password must be 8+ chars, include uppercase, number & special character.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        localError = ""
                    },
                    label = { Text("Re-enter Password") },

                    visualTransformation =
                        if (confirmPasswordVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),

                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                imageVector =
                                    if (confirmPasswordVisible)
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
                // ✅ Show mismatch warning as user types
                if (confirmPassword.isNotEmpty() && confirmPassword != password) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "❌ Passwords do not match",
                        fontSize = 12.sp,
                        color = Color.Red
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                Button(
                    onClick = {
                        viewModel.clearError()

                        when {
                            email.isBlank() || password.isBlank() || confirmPassword.isBlank() -> {
                                localError = "Please fill all fields"
                            }

                            !isPasswordValid -> {
                                localError = "Password does not meet the requirements"
                            }

                            password != confirmPassword -> {
                                localError = "Passwords do not match"
                            }

                            else -> {
                                localError = ""
                                isLoading = true

                                viewModel.signup(email, password) {
                                    isLoading = false
                                    onSignupSuccess()
                                }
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
                        Text("Create Account", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        "Already have an account? Login!",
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

// ✅ Reusable row to show each password rule with green tick or red cross
@Composable
fun PasswordRuleRow(rule: String, passed: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = if (passed) "✅" else "❌",
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = rule,
            fontSize = 12.sp,
            color = if (passed) Color(0xFF2E7D32) else Color.Gray
        )
    }
}