package com.example.myenergyplus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.TextStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.statusBarsPadding

// ✅ NEW — converts a month name like "April" into its calendar index (0-11)
// so months can be sorted in real chronological order instead of
// whatever order Firebase happens to return the keys in.
private val monthOrder = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

private fun monthNameToIndex(month: String): Int {
    val index = monthOrder.indexOf(month)
    return if (index == -1) Int.MAX_VALUE else index // unknown names sort last
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onMonthClick: (String) -> Unit
) {
    val vm: EnergyViewModel = viewModel()

    var selectedOption by remember { mutableStateOf("Overall") }
    var expanded by remember { mutableStateOf(false) }

    // ✅ FIX: sort by calendar order instead of raw map key order
    val months = vm.monthlyHistory.keys.sortedBy { monthNameToIndex(it) }
    val allData = vm.monthlyHistory.values.flatten()

    val data: List<EnergyHistory> =
        if (selectedOption == "Overall") allData
        else vm.monthlyHistory[selectedOption] ?: emptyList()

    val isLoading = vm.monthlyHistory.isEmpty()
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

            // 🔝 TITLE
            Text(
                "Energy History 📊",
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
                    "View historical energy consumption and electricity costs. Select a specific month or view overall usage trends over time.",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 🔽 DROPDOWN
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {

                OutlinedTextField(
                    value = selectedOption,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select View", fontSize = 14.sp) },
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier
                        .menuAnchor(
                            type = MenuAnchorType.PrimaryNotEditable,
                            enabled = true
                        )
                        .fillMaxWidth(),
                    trailingIcon = {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {

                    DropdownMenuItem(
                        text = { Text("Overall", fontSize = 16.sp) },
                        onClick = {
                            selectedOption = "Overall"
                            expanded = false
                        }
                    )

                    months.forEach { month ->
                        DropdownMenuItem(
                            text = { Text(month, fontSize = 16.sp) },
                            onClick = {
                                selectedOption = month
                                expanded = false
                                onMonthClick(month)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 📈 GRAPH CARD
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {

                    Text(
                        if (selectedOption == "Overall")
                            "Energy Usage Over Time"
                        else
                            "Monthly Energy Usage",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = green
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // ✅ FIX: Y-axis label updated
                    Text(
                        if (selectedOption == "Overall") "Energy per Month (kWh)" else "Energy per Day (kWh)",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isLoading) {
                        CircularProgressIndicator()
                    } else if (data.isNotEmpty()) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        ) {
                            LineChartView(data)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // ✅ FIX: X-axis label updated
                        Text(
                            if (selectedOption == "Overall") "Months" else "Dates",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )

                    } else {
                        Text(
                            "No historical data available yet.",
                            color = Color.Gray,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 📊 SUMMARY CARD
            val totalEnergy = data.sumOf { it.energy.toDouble() }
            val totalBill = data.sumOf { it.bill.toDouble() }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(18.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Column {
                        Text(
                            "Total Energy",
                            fontSize = 18.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            "%.4f kWh".format(totalEnergy),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Total Cost",
                            fontSize = 18.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            "RM %.2f".format(totalBill),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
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