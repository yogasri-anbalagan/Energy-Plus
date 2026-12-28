package com.example.myenergyplus

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import android.os.Handler
import android.os.Looper

class GeminiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val apiKey = BuildConfig.GEMINI_API_KEY

    fun sendMessage(
        userMessage: String,

        voltage: Float,
        current: Float,
        power: Float,
        energy: Float,

        bill: Float,
        relay: String,
        billLimit: Float,
        tariff: Float,

        historySummary: String,

        onResponse: (String) -> Unit
    ) {

        // ✅ FIX: All responses go through mainHandler to ensure main thread delivery
        val mainHandler = Handler(Looper.getMainLooper())

        if (apiKey.isNullOrBlank() || apiKey == "null") {
            mainHandler.post { onResponse("❌ API Key not configured") }
            return
        }

        val lowerMsg = userMessage.lowercase()

        val needsAiAnalysis =
            lowerMsg.contains("why") ||
                    lowerMsg.contains("analyze") ||
                    lowerMsg.contains("analyse") ||
                    lowerMsg.contains("trend") ||
                    lowerMsg.contains("recommend") ||
                    lowerMsg.contains("suggest") ||
                    lowerMsg.contains("improve") ||
                    lowerMsg.contains("reduce") ||
                    lowerMsg.contains("increase") ||
                    lowerMsg.contains("efficient") ||
                    lowerMsg.contains("compare") ||
                    lowerMsg.contains("history")

        // =========================
        // ✅ GREETING
        // =========================
        if (lowerMsg == "hi" || lowerMsg.contains("hello") || lowerMsg.contains("hey")) {
            mainHandler.post {
                onResponse(
                    """
                    👋 Welcome to My Energy+ Assistant
                    
                    I can help you with:
                    
                    ⚡ Voltage, Current and Power
                    📈 Energy Consumption
                    💰 Estimated Bill
                    📊 Bill Limit Status
                    🔌 Relay Status
                    ⚙️ Tariff Information
                    💡 Energy Saving Tips
                    
                    Ask me anything about your energy usage.
                    """.trimIndent()
                )
            }
            return
        }

        if (lowerMsg == "what is voltage") {
            mainHandler.post {
                onResponse("⚡ Voltage is the electrical pressure that pushes current through a circuit. It is measured in volts (V).")
            }
            return
        }

        if (lowerMsg == "what is current") {
            mainHandler.post {
                onResponse("🔋 Current is the flow of electricity through a circuit. It is measured in amperes (A).")
            }
            return
        }

        if (lowerMsg == "what is power") {
            mainHandler.post {
                onResponse("⚡ Power is the rate at which electrical energy is consumed. It is measured in watts (W).")
            }
            return
        }

        if (lowerMsg == "what is energy") {
            mainHandler.post {
                onResponse("📈 Energy is the total electricity used over time. It is measured in kilowatt-hours (kWh).")
            }
            return
        }

        if (
            lowerMsg.contains("voltage") ||
            lowerMsg.contains("voltan")
        ) {
            mainHandler.post {
                onResponse("⚡ Current voltage is %.1f V.".format(voltage))
            }
            return
        }

        if (
            lowerMsg == "current" ||
            lowerMsg == "electric current" ||
            lowerMsg.contains("current drawn") ||
            lowerMsg.contains("arus")
        ) {
            mainHandler.post {
                onResponse("🔋 Current drawn is %.2f A.".format(current))
            }
            return
        }

        if (
            lowerMsg.contains("summary") ||
            lowerMsg.contains("status") ||
            lowerMsg.contains("energy report")
        ) {
            mainHandler.post {
                onResponse(
                    """
                    📊 My Energy+ Summary
                    
                    ⚡ Voltage: %.1f V
                    🔋 Current: %.2f A
                    ⚡ Power: %.2f W
                    📈 Energy: %.4f kWh
                    
                    💰 Bill: RM %.2f
                    📊 Bill Limit: RM %.2f
                    
                    🔌 Relay: $relay
                    """.trimIndent().format(
                        voltage,
                        current,
                        power,
                        energy,
                        bill,
                        billLimit
                    )
                )
            }
            return
        }

        // =========================
        // ✅ ENERGY (CALCULATION FIRST)
        // =========================
        if (
            lowerMsg.contains("calculate energy") ||
            lowerMsg.contains("energy formula") ||
            lowerMsg.contains("energy calculation")
        ) {
            mainHandler.post {
                onResponse(
                    "⚡ Energy (kWh) = Power (W) × Time (hours) ÷ 1000.\n" +
                            "Example: 1000W × 2h = 2 kWh."
                )
            }
            return
        }

        if (
            !needsAiAnalysis &&
            (
                    lowerMsg.contains("current energy") ||
                            lowerMsg.contains("energy usage") ||
                            lowerMsg.contains("how much energy") ||
                            lowerMsg.contains("energy consumed") ||
                            lowerMsg.contains("kwh")
                    )
        ) {
            mainHandler.post {
                onResponse("⚡ Your current energy usage is %.4f kWh.".format(energy))
            }
            return
        }

        if (
            lowerMsg.contains("power") ||
            lowerMsg.contains("watt") ||
            lowerMsg.contains("power consumption")
        ) {
            mainHandler.post {
                onResponse("⚡ Current power consumption is %.2f W.".format(power))
            }
            return
        }

        if (
            lowerMsg.contains("remaining budget") ||
            lowerMsg.contains("budget left") ||
            lowerMsg.contains("how much left")
        ) {
            val remaining = billLimit - bill
            mainHandler.post {
                onResponse(
                    "💵 You have RM %.2f remaining before reaching your bill limit.".format(remaining)
                )
            }
            return
        }

        if (lowerMsg.contains("why is my relay off")) {
            mainHandler.post {
                if (relay.equals("OFF", true) && bill >= billLimit) {
                    onResponse("⚠️ Your relay is OFF because the bill limit has been reached.")
                } else {
                    onResponse("🔌 The relay is OFF. It may have been switched OFF manually.")
                }
            }
            return
        }

        if (
            lowerMsg.contains("will relay turn off") ||
            lowerMsg.contains("relay off") ||
            lowerMsg.contains("exceed limit")
        ) {
            val percent = if (billLimit > 0) (bill / billLimit) * 100 else 0f
            mainHandler.post {
                onResponse(
                    "📊 You have used %.1f%% of your bill limit. The relay will automatically turn OFF when the bill reaches the configured limit."
                        .format(percent)
                )
            }
            return
        }

        if (
            lowerMsg.contains("what can you do") ||
            lowerMsg.contains("your function") ||
            lowerMsg.contains("features")
        ) {
            mainHandler.post {
                onResponse(
                    """
                    🤖 MyEnergy+ Assistant
                    
                    I can help you:
                    
                    ⚡ Check energy usage
                    💰 Check estimated bill
                    📊 Check bill limit
                    🔌 Check relay status
                    ⚙️ Explain tariff rates
                    💡 Provide energy-saving tips
                    
                    Ask me anything about your energy consumption.
                    """.trimIndent()
                )
            }
            return
        }

        // =========================
        // ✅ BILL
        // =========================
        if (
            !needsAiAnalysis &&
            lowerMsg.contains("bill") &&
            !lowerMsg.contains("limit")
        ) {
            mainHandler.post {
                onResponse("💰 Your current bill is RM %.2f.".format(bill))
            }
            return
        }

        // =========================
        // ✅ BILL LIMIT
        // =========================
        if (
            lowerMsg.contains("bill limit") ||
            lowerMsg.contains("budget") ||
            lowerMsg.contains("limit")
        ) {
            val remaining = billLimit - bill
            val percent = if (billLimit > 0f) (bill / billLimit) * 100 else 0f
            mainHandler.post {
                onResponse(
                    """
                    📊 Current Bill: RM %.2f
                    
                    💰 Bill Limit: RM %.2f
                    
                    📈 Used: %.1f%%
                    
                    💵 Remaining Budget: RM %.2f
                    """.trimIndent().format(bill, billLimit, percent, remaining)
                )
            }
            return
        }

        // =========================
        // ✅ RELAY (FUNCTION FIRST)
        // =========================
        if (lowerMsg.contains("relay function") || lowerMsg.contains("what is relay")) {
            mainHandler.post {
                onResponse(
                    "🔌 A relay is a smart switch that allows you to control electrical devices remotely. " +
                            "It can turn appliances ON or OFF automatically."
                )
            }
            return
        }

        if (
            !needsAiAnalysis &&
            (
                    lowerMsg.contains("relay") ||
                            lowerMsg.contains("device") ||
                            lowerMsg.contains("appliance")
                    )
        ) {
            val relayText = if (relay.equals("ON", true)) "ON ✅" else "OFF ⛔"
            mainHandler.post {
                onResponse("🔌 Relay Status: $relayText")
            }
            return
        }

        // =========================
        // ✅ TARIFF (CALCULATION FIRST)
        // =========================
        if (
            lowerMsg.contains("calculate tariff") ||
            lowerMsg.contains("tariff calculation") ||
            (lowerMsg.contains("how") && lowerMsg.contains("tariff"))
        ) {
            mainHandler.post {
                onResponse(
                    "📊 Bill = Energy (kWh) × Tariff rate.\n" +
                            "Example: 100 kWh × RM 0.218 = RM 21.80."
                )
            }
            return
        }

        if (lowerMsg.contains("current tariff")) {
            mainHandler.post {
                onResponse("⚡ Your current tariff is RM %.2f per kWh.".format(tariff))
            }
            return
        }

        if (lowerMsg.contains("tariff")) {
            mainHandler.post {
                onResponse(
                    "⚡ Tariff is the price per kWh of electricity. " +
                            "Lower usage is cheaper, higher usage costs more."
                )
            }
            return
        }

        // =========================
        // ✅ TIPS / SAVINGS
        // =========================
        if (lowerMsg.contains("tips") || lowerMsg.contains("save")) {
            mainHandler.post {
                onResponse(
                    "💡 To save energy:\n" +
                            "- Turn off device when unused\n" +
                            "- Reduce usage\n" +
                            "- Avoid standby power (phantom load)"
                )
            }
            return
        }

        // =========================
        // ✅ WARNING
        // =========================
        if (billLimit > 0f && bill > billLimit) {
            mainHandler.post {
                onResponse("⚠️ Your bill exceeded your limit! Try reducing usage.")
            }
            return
        }

        // =========================
        // 🤖 AI FALLBACK
        // =========================
        val percentUsed = if (billLimit > 0f) (bill / billLimit) * 100 else 0f

        // ✅ FIX: Handle empty history gracefully
        val historyDisplay = if (historySummary.isBlank()) {
            "No historical data available yet."
        } else {
            historySummary
        }

        val prompt = """
        You are the AI assistant for MyEnergy+.
        
        Current Live Data:
        
        Voltage: $voltage V
        Current: $current A
        Power: $power W
        
        Energy Used: $energy kWh
        
        Estimated Bill: RM $bill
        
        Bill Limit: RM $billLimit
        
        Tariff: RM $tariff per kWh
        
        Relay Status: $relay
        
        Historical Usage:
        
        $historyDisplay
        
        User Question:
        
        $userMessage
        
        Rules:
        
        1. Use the provided live energy data whenever possible.
        2. Use historical data for comparisons and trends.
        3. If the user asks "why", explain using the current readings.
        4. If the user asks for recommendations, provide practical electricity-saving suggestions.
        5. Keep responses below 4 sentences.
        6. Do not invent values.
        7. If data is unavailable, say so clearly.
        """.trimIndent()

        val url =
            "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key=$apiKey"

        val json = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put("text", prompt)
                        )
                    )
                )
            )
        }

        val body = json.toString().toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(url)
            .post(body)
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post {
                    onResponse("⚠️ Network error. Try again.")
                }
            }

            override fun onResponse(call: Call, response: Response) {

                val responseBody = response.body?.string()

                if (response.code == 429) {
                    mainHandler.post {
                        onResponse("⏳ Too many requests. Please wait.")
                    }
                    return
                }

                if (!response.isSuccessful) {
                    mainHandler.post {
                        onResponse("⚠️ I couldn't process that request right now. Please try again.")
                    }
                    return
                }

                try {
                    val json = JSONObject(responseBody ?: "")

                    val text = json
                        .getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")

                    mainHandler.post {
                        onResponse(text.trim())
                    }

                } catch (e: Exception) {
                    mainHandler.post {
                        onResponse("⚠️ Failed to read response")
                    }
                }
            }
        })
    }
}