package com.example.myenergyplus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.statusBarsPadding
import java.util.Calendar


@Composable
fun EnergyScreen(
    onBack: () -> Unit
) {
    val vm: EnergyViewModel = viewModel()

    val green = Color(0xFF1B5E20)

    val isLoading = vm.voltage == 0f &&
            vm.current == 0f &&
            vm.power == 0f &&
            vm.energy == 0f

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = green)
        }
        return
    }

    // ✅ Get current month name e.g. "June" — still needed for the card label
    val currentMonth = java.text.SimpleDateFormat("MMMM", java.util.Locale.ENGLISH)
        .format(Calendar.getInstance().time)

    // ✅ FIX: use ViewModel's today/month values instead of local calculation.
    // vm.todayEnergy / vm.todayBill show 0 automatically if the hardware hasn't
    // written anything today (see EnergyViewModel's lastUpdateDate check).
    // vm.currentMonthEnergy / vm.currentMonthBill stay in sync with "Today"
    // since they substitute in the live value for today's date.
    val monthlyEnergy = vm.currentMonthEnergy
    val monthlyCost = vm.currentMonthBill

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
                "Energy Monitoring ⚡",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )
            Spacer(modifier = Modifier.height(18.dp))

            // 🔹 INFO CARD
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(Color(0xFFE3F2FD)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Monitor real-time voltage, current, power consumption, energy usage, estimated electricity cost, and energy usage status.",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 🔹 TODAY SUMMARY CARD
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(Color(0xFFE3F2FD)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Today",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Usage", fontSize = 13.sp, color = Color.Gray)
                            Text(
                                // ✅ FIX: was vm.energy
                                "%.4f kWh".format(vm.todayEnergy),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Cost", fontSize = 13.sp, color = Color.Gray)
                            Text(
                                // ✅ FIX: was vm.calculatedBill
                                "RM %.2f".format(vm.todayBill),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ✅ MONTHLY SUMMARY CARD
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(Color(0xFFE3F2FD)), // ✅ light blue
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "$currentMonth (This Month)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray // ✅
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Usage", fontSize = 13.sp, color = Color.Gray) // ✅
                            Text(
                                "%.4f kWh".format(monthlyEnergy),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B5E20) // ✅
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Cost", fontSize = 13.sp, color = Color.Gray) // ✅
                            Text(
                                "RM %.2f".format(monthlyCost),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B5E20) // ✅
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 🔹 LIVE DATA
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(Color.White),
                elevation = CardDefaults.cardElevation(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    EnergyRow("Voltage", "%.1f V".format(vm.voltage))
                    Spacer(modifier = Modifier.height(16.dp))
                    EnergyRow("Current", "%.3f A".format(vm.current))
                    Spacer(modifier = Modifier.height(16.dp))
                    EnergyRow("Power", "%.2f W".format(vm.power))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))




            // 🔹 USAGE STATUS
            val usagePercent =
                if (vm.billLimit > 0)
                    (vm.calculatedBill / vm.billLimit) * 100
                else
                    0f

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        when {
                            usagePercent >= 100f -> Color(0xFFFFCDD2)
                            usagePercent >= 80f  -> Color(0xFFFFF9C4)
                            else                 -> Color(0xFFA5D6A7)
                        }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text =
                        when {
                            usagePercent >= 100f -> "Bill Limit Reached ⛔ Relay Disabled"
                            usagePercent >= 80f  -> "Approaching Bill Limit ⚠️"
                            else                 -> "Normal Usage ✅"
                        },
                    modifier = Modifier.padding(18.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 🔽 BACK BUTTON
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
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

@Composable
fun EnergyRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray, fontSize = 15.sp)
        Text(value, color = Color(0xFF1B5E20), fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}