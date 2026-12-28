package com.example.myenergyplus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector

// Icons
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.Chat

@Composable
fun MainScreen(
    onGoEnergy: () -> Unit,
    onGoRelay: () -> Unit,
    onGoTariff: () -> Unit,
    onGoBill: () -> Unit,
    onGoHistory: () -> Unit,
    onGoChat: () -> Unit,
    onLogout: () -> Unit
) {

    val green = Color(0xFF1B5E20)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {

        // 🔝 HEADER
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {

            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier.size(100.dp) // 🔥 bigger
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "My Energy+",
                style = MaterialTheme.typography.headlineLarge, // 🔥 bigger
                fontWeight = FontWeight.Bold,
                color = green
            )

        }

        Spacer(modifier = Modifier.height(40.dp))

        // 🔲 GRID MENU
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                MenuCard("Energy", Icons.Default.ElectricBolt, onGoEnergy)
                MenuCard("Relay", Icons.Default.SettingsPower, onGoRelay)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                MenuCard("Tariff", Icons.Default.AttachMoney, onGoTariff)
                MenuCard("Bill Limit", Icons.Default.BarChart, onGoBill)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                MenuCard("History", Icons.AutoMirrored.Filled.ShowChart, onGoHistory)
                MenuCard("Chat", Icons.AutoMirrored.Filled.Chat, onGoChat)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // 🚪 LOGOUT
        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp), // 🔥 bigger
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = green)
        ) {
            Text(
                "Logout",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun RowScope.MenuCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {

    val green = Color(0xFF1B5E20)
    val lightGreen = Color(0xFFE8F5E9)

    val interactionSource = remember { MutableInteractionSource() }

    Card(
        modifier = Modifier
            .weight(1f)
            .height(135.dp) // 🔥 taller card
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current
            ) {
                onClick()
            },
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(lightGreen)
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 10.dp)
        ) {

            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = green,
                modifier = Modifier.size(42.dp) // 🔥 bigger icon
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                color = green,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp // 🔥 bigger text
            )
        }
    }
}