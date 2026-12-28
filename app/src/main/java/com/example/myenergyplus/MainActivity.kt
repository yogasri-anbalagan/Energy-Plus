package com.example.myenergyplus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        FirebaseApp.initializeApp(this)

        setContent {

            // ✅ VIEWMODELS
            val authVM: AuthViewModel = viewModel()
            val chatVM: ChatViewModel = viewModel()
            val energyVM: EnergyViewModel = viewModel()

            // ✅ START FIREBASE ONLY ONCE
            LaunchedEffect(true) {
                energyVM.start()
            }

            // ✅ START WITH SPLASH
            var screen by remember { mutableStateOf("splash") }
            var selectedMonth by remember { mutableStateOf("") }

            MaterialTheme {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {

                    when (screen) {

                        "splash" -> SplashScreen(
                            onFinish = {
                                screen = if (authVM.isLoggedIn) "main" else "login"                            }
                        )

                        "login" -> LoginScreen(
                            viewModel = authVM,
                            onLoginSuccess = { screen = "main" },
                            onGoSignup = { screen = "signup" }
                        )

                        "signup" -> SignupScreen(
                            viewModel = authVM,
                            onSignupSuccess = { screen = "login" },
                            onBack = { screen = "login" }
                        )

                        "main" -> MainScreen(
                            onGoEnergy = { screen = "energy" },
                            onGoRelay = { screen = "relay" },
                            onGoTariff = { screen = "tariff" },
                            onGoBill = { screen = "bill" },
                            onGoHistory = { screen = "history" },
                            onGoChat = { screen = "chat" },
                            onLogout = {
                                authVM.logout()
                                screen = "login"
                            }
                        )

                        "energy" -> EnergyScreen(
                            onBack = { screen = "main" }
                        )

                        "relay" -> RelayScreen(
                            onBack = { screen = "main" }
                        )

                        "tariff" -> TariffScreen(
                            onBack = { screen = "main" }
                        )

                        "bill" -> BillLimitScreen(
                            onBack = { screen = "main" }
                        )

                        "history" -> HistoryScreen(
                            onBack = { screen = "main" },
                            onMonthClick = { month: String ->
                                selectedMonth = month
                                screen = "monthDetail"
                            }
                        )

                        "monthDetail" -> MonthDetailScreen(
                            month = selectedMonth,
                            onBack = { screen = "history" }
                        )

                        "chat" -> ChatScreen(
                            chatVM = chatVM,
                            energyVM = energyVM,
                            onBack = { screen = "main" }
                        )

                        else -> Text("Unknown screen")
                    }
                }
            }
        }
    }
}