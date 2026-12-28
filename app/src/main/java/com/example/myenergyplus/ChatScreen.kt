package com.example.myenergyplus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.statusBarsPadding

@Composable
fun ChatScreen(
    chatVM: ChatViewModel,
    energyVM: EnergyViewModel, // ✅ FIX: Passed from parent instead of creating new instance
    onBack: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val green = Color(0xFF1B5E20)

    LaunchedEffect(chatVM.messages.size) {
        if (chatVM.messages.isNotEmpty()) {
            listState.animateScrollToItem(chatVM.messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {

        // ✅ HEADER WITH CLEAR BUTTON
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Energy Assistant 🤖",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )

            TextButton(onClick = { chatVM.clearChat() }) {
                Text("Clear", color = Color.Red)
            }
        }

        // ✅ CHAT LIST
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            items(chatVM.messages) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser)
                        Arrangement.End else Arrangement.Start
                ) {

                    if (!msg.isUser) {
                        Icon(Icons.Default.Face, null, tint = green)
                    }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (msg.isUser) green else Color(0xFFE8F5E9)
                        )
                    ) {
                        Text(
                            msg.text,
                            modifier = Modifier.padding(14.dp),
                            color = if (msg.isUser) Color.White else Color.Black
                        )
                    }

                    if (msg.isUser) {
                        Icon(Icons.Default.Person, null, tint = green)
                    }
                }
            }

            if (chatVM.isTyping) {
                item {
                    Text("🤖 Thinking...", color = Color.Gray)
                }
            }
        }

        // ✅ INPUT BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF5F5F5))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask about energy...") },
                shape = RoundedCornerShape(25.dp),
                singleLine = true
            )

            IconButton(
                onClick = {
                    if (input.isNotBlank() && !chatVM.isTyping) {
                        chatVM.sendMessage(input, energyVM)
                        input = ""
                    }
                },
                colors = IconButtonDefaults.iconButtonColors(containerColor = green)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, null, tint = Color.White)
            }
        }

        // ✅ BACK BUTTON
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = green)
        ) {
            Text("Back", color = Color.White, fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold)
        }
    }
}