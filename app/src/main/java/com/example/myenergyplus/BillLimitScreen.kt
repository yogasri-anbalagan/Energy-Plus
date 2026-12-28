package com.example.myenergyplus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun BillLimitScreen(
    onBack: () -> Unit
) {
    val vm: EnergyViewModel = viewModel()

    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var isSaved by remember { mutableStateOf(false) }

    LaunchedEffect(vm.billLimit) {
        input = "%.2f".format(vm.billLimit)
    }

    val green = Color(0xFF1B5E20)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        // 🔼 CONTENT
        Column {

            Text(
                "Bill Limit 💰",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 🔹 INFO CARD
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(Color(0xFFE3F2FD)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Set a maximum electricity cost limit. When the estimated bill exceeds this limit, the relay will automatically turn OFF to prevent further energy consumption. Increase the bill limit and turn the relay ON again to resume power.",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🔹 INPUT CARD
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(Color(0xFFF5F5F5)),
                elevation = CardDefaults.cardElevation(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(modifier = Modifier.padding(22.dp)) {

                    Text(
                        "Enter Limit (RM)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = input,
                        onValueChange = {
                            input = it
                            error = ""
                            isSaved = false
                        },
                        placeholder = { Text("e.g. 50.00") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        )
                    )

                    if (error.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            error,
                            color = Color.Red,
                            fontSize = 14.sp
                        )
                    }

                    if (isSaved) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "✅ Saved successfully",
                            color = Color(0xFF2E7D32),
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val value = input.toFloatOrNull()

                            if (value != null && value > 0) {
                                vm.updateBillLimit(value)
                                error = ""
                                isSaved = true
                            } else {
                                error = "Please enter a valid amount"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = green)
                    ) {
                        Text(
                            "Save Limit",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🔹 CURRENT LIMIT
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(Color(0xFFA5D6A7)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Current Limit: RM %.2f".format(vm.billLimit),
                    modifier = Modifier.padding(18.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(Color(0xFFE8F5E9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Current Bill: RM %.2f".format(vm.calculatedBill),
                    modifier = Modifier.padding(18.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 🔥 WARNING CARD (UPGRADED)
            if (vm.relay == "OFF" && vm.calculatedBill >= vm.billLimit) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(Color(0xFFFFCDD2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "⚠️ Power Cut Off: Limit Exceeded",
                        modifier = Modifier.padding(16.dp),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Red
                    )
                }
            }
        }

        // 🔽 BACK BUTTON
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = green)
        ) {
            Text(
                "Back",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}