package com.example.myenergyplus

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

class EnergyViewModel : ViewModel() {

    // ✅ DATABASE (ASIA REGION)
    private val database = FirebaseDatabase
        .getInstance("https://tuyatestapp-720f4-default-rtdb.asia-southeast1.firebasedatabase.app/")

    private val db = database.getReference("energy")

    // =========================
    // 🔥 STATE
    // =========================
    var voltage by mutableFloatStateOf(0f)
    var current by mutableFloatStateOf(0f)
    var power by mutableFloatStateOf(0f)
    var energy by mutableFloatStateOf(0f)

    var relay by mutableStateOf("OFF")

    var tariff by mutableFloatStateOf(0.5f)
    var billLimit by mutableFloatStateOf(10f)

    // ✅ NEW — tracks the date the ESP32 last wrote energy/bill for
    var lastUpdateDate by mutableStateOf("")
        private set

    // ✅ NEW — today's date on the PHONE, not the hardware
    private fun todayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
    }

    // ✅ NEW — true only if Firebase's last write actually happened today
    val isDataFromToday: Boolean
        get() = lastUpdateDate == todayDateString()

    // ✅ NEW — what the "Today" card should actually display
    // If hardware hasn't written anything today (or isn't connected), show 0
    val todayEnergy: Float
        get() = if (isDataFromToday) energy else 0f

    val todayBill: Float
        get() = if (isDataFromToday) calculatedBill else 0f

    val calculatedBill: Float
        get() = energy * tariff

    private var listener: ValueEventListener? = null

    // =========================
    // 🔥 INIT (SAFE START)
    // =========================
    @Volatile
    private var started = false

    fun start() {
        if (started) return
        started = true

        println("🔥 START CALLED ONLY ONCE")

        startListening()
        startHistoryListener()
    }

    // =========================
    // 🔥 REALTIME LISTENER
    // =========================
    private fun startListening() {

        println("🔥 START LISTENING")

        listener?.let {
            db.removeEventListener(it)
        }

        listener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                println("🔥 DATA RECEIVED")

                // 🔥 DO HEAVY WORK IN BACKGROUND
                viewModelScope.launch(Dispatchers.IO) {

                    val newVoltage = snapshot.child("voltage")
                        .getValue(Double::class.java)?.toFloat() ?: 0f

                    val newCurrent = snapshot.child("current")
                        .getValue(Double::class.java)?.toFloat() ?: 0f

                    val newPower = snapshot.child("power")
                        .getValue(Double::class.java)?.toFloat() ?: 0f

                    val newEnergy = snapshot.child("energy")
                        .getValue(Double::class.java)?.toFloat() ?: 0f

                    val newRelay = snapshot.child("relay")
                        .getValue(String::class.java) ?: "OFF"

                    val newTariff = snapshot.child("tariff")
                        .getValue(Double::class.java)?.toFloat() ?: 0.5f

                    val newBillLimit = snapshot.child("billLimit")
                        .getValue(Double::class.java)?.toFloat() ?: 10f

                    // ✅ NEW — read the date the ESP32 says it last updated
                    val newLastUpdateDate = snapshot.child("lastUpdateDate")
                        .getValue(String::class.java) ?: ""

                    // 🔥 SWITCH BACK TO UI THREAD
                    withContext(Dispatchers.Main) {
                        voltage = newVoltage
                        current = newCurrent
                        power = newPower
                        energy = newEnergy
                        relay = newRelay
                        tariff = newTariff
                        billLimit = newBillLimit
                        lastUpdateDate = newLastUpdateDate

                        // Auto cut-off when bill exceeds limit
                        if (calculatedBill >= billLimit &&
                            relay == "ON") {

                            updateRelay("OFF")
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                println("❌ Firebase Error: ${error.message}")
            }
        }

        db.addValueEventListener(listener!!)
    }

    // =========================
    // 🔌 CONTROL FUNCTIONS
    // =========================
    fun updateRelay(state: String) {

        // User wants ON
        if (state == "ON") {

            if (calculatedBill >= billLimit) {

                // Do nothing
                return
            }
        }

        db.child("relay").setValue(state)
    }

    fun updateTariff(value: Float) {
        db.child("tariff").setValue(value)
    }

    fun updateBillLimit(value: Float) {
        db.child("billLimit").setValue(value)
    }

    // =========================
    // 📊 HISTORY
    // =========================
    var monthlyHistory = mutableStateMapOf<String, List<EnergyHistory>>()
        private set

    // ✅ NEW — current month key, e.g. "July", matched against history's month names
    private fun currentMonthName(): String {
        return SimpleDateFormat("MMMM", Locale.ENGLISH).format(Date())
    }

    // ✅ NEW — total usage/cost for the CURRENT calendar month, summed from history
    // exactly the same way HistoryScreen sums a selected month's entries
    val currentMonthEnergy: Float
        get() = monthlyHistory[currentMonthName()]
            ?.sumOf { it.energy.toDouble() }
            ?.toFloat() ?: 0f

    val currentMonthBill: Float
        get() = monthlyHistory[currentMonthName()]
            ?.sumOf { it.bill.toDouble() }
            ?.toFloat() ?: 0f

    private fun startHistoryListener() {

        val historyRef = database.getReference("history")

        historyRef.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                // 🔥 PROCESS IN BACKGROUND
                viewModelScope.launch(Dispatchers.IO) {

                    val tempMap = mutableMapOf<String, List<EnergyHistory>>()

                    for (monthSnap in snapshot.children) {

                        val month = monthSnap.key ?: continue
                        val list = mutableListOf<EnergyHistory>()

                        for (daySnap in monthSnap.children) {

                            val date = daySnap.key ?: ""

                            val energy = daySnap.child("energy")
                                .getValue(Double::class.java)?.toFloat() ?: 0f

                            val bill = daySnap.child("bill")
                                .getValue(Double::class.java)?.toFloat() ?: 0f

                            list.add(EnergyHistory(date, energy, bill))
                        }

                        tempMap[month] = list
                    }

                    // 🔥 UPDATE UI SAFELY
                    withContext(Dispatchers.Main) {
                        monthlyHistory.clear()
                        monthlyHistory.putAll(tempMap)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // =========================
    // 🧹 CLEANUP
    // =========================
    override fun onCleared() {
        super.onCleared()
        listener?.let {
            db.removeEventListener(it)
        }
    }
}