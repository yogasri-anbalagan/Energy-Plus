package com.example.myenergyplus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.statusBarsPadding

@Composable
fun RelayScreen(
    onBack: () -> Unit
) {
    val vm: EnergyViewModel = viewModel()

    var isOn by remember { mutableStateOf(false) }

    val relayState = vm.relay

    // ✅ FIX: this is the ONLY place isOn gets set now — always mirrors the
    // real Firebase relay value instead of being set optimistically on tap.
    // This stops the switch from visually flipping ON when the write was
    // actually blocked by the bill-limit check.
    LaunchedEffect(relayState) {
        isOn = relayState == "ON"
    }

    // ✅ NEW — true once usage has hit the bill limit
    val isOverLimit = vm.calculatedBill >= vm.billLimit

    val isLoading = relayState.isEmpty()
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
                "Relay Control 🔌",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )

            Spacer(modifier = Modifier.height(100.dp))

            // 🔹 INFO CARD
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(Color(0xFFE3F2FD)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "A relay works like a smart switch to control electrical devices remotely. Turn it ON to supply power, or OFF to stop the device.",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(50.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = green)
                }
            } else {

                // 🔹 CONTROL CARD (FIXED DESIGN)
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(Color(0xFFF5F5F5)),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            "Power Control",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Column {
                                Text(
                                    "Relay Switch",
                                    fontSize = 20.sp,
                                    color = Color.Gray
                                )

                                Text(
                                    text = if (isOn) "ON" else "OFF",
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOn) green else Color.Gray
                                )
                            }

                            Switch(
                                checked = isOn,
                                // ✅ FIX: disable the switch entirely when over limit
                                // so the user physically can't tap it into a fake ON state
                                enabled = !isOverLimit,
                                onCheckedChange = {
                                    // ✅ FIX: no more "isOn = it" here — the switch
                                    // only updates once Firebase confirms the change
                                    // via the LaunchedEffect above
                                    vm.updateRelay(if (it) "ON" else "OFF")
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = green,
                                    disabledCheckedThumbColor = Color.White,
                                    disabledUncheckedThumbColor = Color.White,
                                    disabledCheckedTrackColor = Color.Gray,
                                    disabledUncheckedTrackColor = Color.LightGray
                                )
                            )
                        }

                        // ✅ NEW — explains why the switch is locked
                        if (isOverLimit) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "🔒 Relay locked — bill limit reached. Increase your bill limit to turn the device back on.",
                                fontSize = 13.sp,
                                color = Color(0xFFC62828),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 🔹 STATUS CARD (IMPROVED)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOn)
                            Color(0xFFA5D6A7)
                        else
                            Color(0xFFFFCDD2)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isOn) "⚡" else "⛔",
                            fontSize = 18.sp
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = if (isOn)
                                "Device is ON and running"
                            else
                                "Device is OFF and stopped",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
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