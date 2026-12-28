package com.example.myenergyplus

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val ai = GeminiService()
    private val storage = ChatStorage(application)

    var messages = mutableStateListOf<ChatMessage>()
        private set

    var isTyping by mutableStateOf(false)
        private set

    private var lastRequestTime = 0L
    private val cooldown = 3000L

    init {
        // ✅ LOAD SAVED CHAT
        messages.addAll(storage.load())
    }

    fun sendMessage(input: String, energyVM: EnergyViewModel) {

        val cleanInput = input.trim()
        if (cleanInput.isBlank()) return

        val now = System.currentTimeMillis()

        if (now - lastRequestTime < cooldown) {
            messages.add(
                ChatMessage(
                    "⏳ Please wait a few seconds before sending another message.",
                    false
                )
            )
            save()
            return
        }

        if (isTyping) return

        lastRequestTime = now
        isTyping = true

        messages.add(ChatMessage(cleanInput, true))
        save()

        // ✅ FIX: Handle empty history gracefully
        val historyText = if (energyVM.monthlyHistory.isEmpty()) {
            ""
        } else {
            energyVM.monthlyHistory.entries.joinToString("\n") { month ->
                val totalEnergy = month.value.sumOf { it.energy.toDouble() }
                val totalBill = month.value.sumOf { it.bill.toDouble() }
                "${month.key}: " +
                        "%.2f".format(totalEnergy) +
                        " kWh, RM " +
                        "%.2f".format(totalBill)
            }
        }

        ai.sendMessage(
            userMessage = cleanInput,

            voltage = energyVM.voltage,
            current = energyVM.current,
            power = energyVM.power,
            energy = energyVM.energy,

            bill = energyVM.calculatedBill,

            relay = energyVM.relay,
            billLimit = energyVM.billLimit,
            tariff = energyVM.tariff,
            historySummary = historyText,

            onResponse = { response ->
                isTyping = false
                messages.add(ChatMessage(response, false))
                save()
            }
        )
    }

    fun clearChat() {
        messages.clear()
        storage.clear()
    }

    private fun save() {
        storage.save(messages)
    }
}