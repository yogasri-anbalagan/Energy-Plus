#include <WiFi.h>
#include <Firebase_ESP_Client.h>
#include <time.h>

// ================= WIFI =================
#define WIFI_SSID "Yogasri"
#define WIFI_PASSWORD "12345678"

// ============== FIREBASE ===============
#define API_KEY "AIzaSyDuvqKzuflwC6Xo7OstSxdC0vmZvRT6Kf4"
#define DATABASE_URL "https://tuyatestapp-720f4-default-rtdb.asia-southeast1.firebasedatabase.app/"

// ================= PINS =================
#define RELAY_PIN 26
#define CURRENT_PIN 34
#define VOLTAGE_PIN 35   

// =============== ACS712 =================
float sensitivity = 0.185;
float offsetVoltage = 2.5;

// =============== ZMPT101B ===============
float voltageCalibration = 1.0;

// ============ FIREBASE OBJECTS ==========
FirebaseData fbdo;
FirebaseData fbdoRead;
FirebaseAuth auth;
FirebaseConfig config;

// ============ STATE ======================
bool relayState = false;
float totalEnergy = 0.0;
unsigned long lastEnergyTime = 0;
String lastSavedDate = "";

// ============ NTP CONFIG =================
#define NTP_SERVER "pool.ntp.org"
#define GMT_OFFSET_SEC 28800   // GMT+8 Malaysia
#define DAYLIGHT_OFFSET_SEC 0

// =========================================
// GET DATE STRING "YYYY-MM-DD"
// =========================================
String getDateString() {
  struct tm timeinfo;
  if (!getLocalTime(&timeinfo)) return "";
  char buf[11];
  strftime(buf, sizeof(buf), "%Y-%m-%d", &timeinfo);
  return String(buf);
}

// =========================================
// GET MONTH KEY e.g. "June"
// =========================================
String getMonthKey() {
  struct tm timeinfo;
  if (!getLocalTime(&timeinfo)) return "";
  char buf[20];
  strftime(buf, sizeof(buf), "%B", &timeinfo);
  return String(buf);
}

// =========================================
// READ VOLTAGE FROM ZMPT101B
// =========================================
float readVoltage() {
  int samples = 500;
  float sumSquares = 0;
  for (int i = 0; i < samples; i++) {
    int raw = analogRead(VOLTAGE_PIN);
    float v = (raw * 3.3 / 4095.0) - 1.65;
    sumSquares += v * v;
    delayMicroseconds(100);
  }
  float rms = sqrt(sumSquares / samples);
  float voltage = rms * voltageCalibration * 100.0;
  return voltage;
}

// =========================================
// READ CURRENT FROM ACS712
// =========================================
float readCurrent() {
  int raw = analogRead(CURRENT_PIN);
  float v = raw * (3.3 / 4095.0);
  float current = (v - offsetVoltage) / sensitivity;
  if (current > -0.05 && current < 0.05) current = 0;
  return abs(current);
}

// =========================================
// SAVE/UPDATE TODAY'S HISTORY IN FIREBASE
// =========================================
void saveDailyHistory(String date, float energy, float bill) {
  String month = getMonthKey();
  if (month == "" || date == "") return;

  String path = "/history/" + month + "/" + date;
  Firebase.RTDB.setFloat(&fbdo, (path + "/energy").c_str(), energy);
  Firebase.RTDB.setFloat(&fbdo, (path + "/bill").c_str(), bill);

  Serial.println("✅ History updated: " + path);
}

// =========================================
// SETUP
// =========================================
void setup() {
  Serial.begin(115200);

  pinMode(RELAY_PIN, OUTPUT);
  digitalWrite(RELAY_PIN, LOW);

  // ============ WIFI ============
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("Connecting to WiFi");
  while (WiFi.status() != WL_CONNECTED) {
    Serial.print(".");
    delay(500);
  }
  Serial.println("\nWiFi Connected!");

  // ============ NTP ============
  configTime(GMT_OFFSET_SEC, DAYLIGHT_OFFSET_SEC, NTP_SERVER);
  Serial.print("Syncing time");
  struct tm timeinfo;
  while (!getLocalTime(&timeinfo)) {
    Serial.print(".");
    delay(500);
  }
  Serial.println("\nTime synced!");

  // ============ FIREBASE ============
  config.api_key = API_KEY;
  config.database_url = DATABASE_URL;
  Firebase.reconnectWiFi(true);

  if (Firebase.signUp(&config, &auth, "", "")) {
    Serial.println("Firebase Connected!");
  } else {
    Serial.printf("Firebase Error: %s\n",
                  config.signer.signupError.message.c_str());
  }

  Firebase.begin(&config, &auth);

  // =====================================
  // ✅ CHECK IF TODAY IS A NEW DAY
  // If Firebase's last recorded date isn't today,
  // start fresh at 0 instead of resuming yesterday's value
  // =====================================
  String todayOnBoot = getDateString();
  String firebaseLastDate = "";

  if (Firebase.RTDB.getString(&fbdoRead, "/energy/lastUpdateDate")) {
    firebaseLastDate = fbdoRead.stringData();
  }

  if (todayOnBoot != "" && todayOnBoot == firebaseLastDate) {
    // Same day — resume where it left off
    if (Firebase.RTDB.getFloat(&fbdoRead, "/energy/energy")) {
      totalEnergy = fbdoRead.floatData();
      Serial.printf("Resumed energy: %.5f kWh\n", totalEnergy);
    }
  } else {
    // New day (or unknown) — start fresh
    totalEnergy = 0;
    Firebase.RTDB.setFloat(&fbdo, "/energy/energy", 0);
    Firebase.RTDB.setFloat(&fbdo, "/energy/bill", 0);
    Serial.println("🔄 New day detected on boot — starting at 0");
  }

  lastSavedDate = todayOnBoot;
  lastEnergyTime = millis();

  // Initial values
  Firebase.RTDB.setString(&fbdo, "/energy/relay", "OFF");
  Firebase.RTDB.setFloat(&fbdo, "/energy/current", 0);
  Firebase.RTDB.setFloat(&fbdo, "/energy/voltage", 0);
  Firebase.RTDB.setFloat(&fbdo, "/energy/power", 0);
  Firebase.RTDB.setString(&fbdo, "/energy/lastUpdateDate", todayOnBoot);
}

// =========================================
// LOOP
// =========================================
void loop() {

  // =====================================
  // READ RELAY COMMAND FROM FIREBASE
  // =====================================
  if (Firebase.RTDB.getString(&fbdoRead, "/energy/relay")) {
    String relayCommand = fbdoRead.stringData();
    if (relayCommand == "ON") {
      relayState = true;
      digitalWrite(RELAY_PIN, HIGH);
      Serial.println("Relay ON");
    } else if (relayCommand == "OFF") {
      relayState = false;
      digitalWrite(RELAY_PIN, LOW);
      Serial.println("Relay OFF");
    }
  }

  // =====================================
  // READ SENSORS
  // =====================================
  float voltage = readVoltage();
  float current = 0;
  float power = 0;

  if (relayState) {
    current = readCurrent();
    power = voltage * current;
  }

  // =====================================
  // ENERGY ACCUMULATION (kWh)
  // =====================================
  unsigned long now = millis();
  float deltaHours = (now - lastEnergyTime) / 3600000.0;
  lastEnergyTime = now;

  if (relayState && power > 0) {
    totalEnergy += (power * deltaHours) / 1000.0;
  }

  // =====================================
  // READ TARIFF FROM FIREBASE
  // =====================================
  float tariff = 0.5;
  if (Firebase.RTDB.getFloat(&fbdoRead, "/energy/tariff")) {
    tariff = fbdoRead.floatData();
  }

  float bill = totalEnergy * tariff;

  // =====================================
  // GET CURRENT DATE & TIME
  // =====================================
  String today = getDateString();

  // =====================================
  // MIDNIGHT RESET — save yesterday then reset
  // =====================================
  if (today != "" && today != lastSavedDate) {
    saveDailyHistory(lastSavedDate, totalEnergy, bill);
    totalEnergy = 0;
    bill = 0;
    lastSavedDate = today;
    Serial.println("🔄 Daily reset done");
  }

  // =====================================
  // ✅ SAVE TODAY'S DATA IN REALTIME
  // Every loop cycle (~1 second), so History screen
  // always matches what the live Energy screen shows
  // =====================================
  saveDailyHistory(today, totalEnergy, bill);

  // =====================================
  // UPDATE FIREBASE LIVE DATA
  // =====================================
  Firebase.RTDB.setFloat(&fbdo, "/energy/voltage", voltage);
  Firebase.RTDB.setFloat(&fbdo, "/energy/current", current);
  Firebase.RTDB.setFloat(&fbdo, "/energy/power", power);
  Firebase.RTDB.setFloat(&fbdo, "/energy/energy", totalEnergy);
  Firebase.RTDB.setFloat(&fbdo, "/energy/bill", bill);
  Firebase.RTDB.setInt(&fbdo,   "/energy/timestamp", (int)(now / 1000));
  Firebase.RTDB.setString(&fbdo, "/energy/lastUpdateDate", today);

  // =====================================
  // SERIAL MONITOR
  // =====================================
  Serial.printf("V: %.1f | I: %.3f | P: %.2f | E: %.5f kWh | Bill: RM %.4f\n",
                voltage, current, power, totalEnergy, bill);

  delay(1000);
}
