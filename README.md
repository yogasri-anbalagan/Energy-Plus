# Energy-Plus

An IoT-based energy monitoring system integrating an Android application, ESP32 microcontroller, and Firebase.

## Overview

Energy-Plus combines mobile application development and Internet of Things (IoT) technology to provide an interface for monitoring and interacting with an ESP32-based energy system.

The project consists of two main components:

- **Android Application:** Developed using Kotlin and Jetpack Compose.
- **ESP32 Firmware:** Developed using Arduino IDE and C++ to manage ESP32 hardware and communicate with connected services.

## System Architecture

```text
+------------------------------+
|      Android Application     |
|   Kotlin + Jetpack Compose   |
+------------------------------+
               |
               v
+------------------------------+
|           Firebase           |
| Authentication + Realtime DB |
+------------------------------+
               |
               v
+------------------------------+
|       ESP32 Microcontroller  |
|        Arduino Firmware      |
+------------------------------+
               |
               v
+------------------------------+
|       Connected Hardware     |
+------------------------------+
```

*Note: The diagram provides a high-level overview. Update it if the actual communication flow differs.*

## Technologies Used

| Component | Technologies |
|---|---|
| Mobile Application | Kotlin, Jetpack Compose |
| Microcontroller | ESP32 |
| Firmware | Arduino IDE, C++ |
| Backend / Database | Firebase Authentication, Firebase Realtime Database |
| AI Integration | Google Gemini API |
| Version Control | Git, GitHub |

## Project Structure

```text
Energy-Plus/
│
├── app/                    # Android application
│
├── arduino/
│   └── esp32_energy.ino    # ESP32 firmware
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

**Security note:** Private configuration files such as `arduino/secrets.h` and `local.properties` are excluded from version control.

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/yogasri-anbalagan/Energy-Plus.git
```

### 2. Android Application Setup

1. Open the cloned project in Android Studio.
2. Allow Gradle to sync.
3. Configure the required API keys and Firebase configuration.
4. Connect an Android device or start an emulator.
5. Build and run the application.

### 3. ESP32 Firmware Setup

1. Open `arduino/esp32_energy.ino` using Arduino IDE.
2. Install the required ESP32 board package and libraries.
3. Create your own `arduino/secrets.h` file.
4. Configure your Wi-Fi and Firebase credentials in `secrets.h`.
5. Select the appropriate ESP32 board and port.
6. Upload the firmware to your ESP32.

## Configuration

The ESP32 firmware requires a local `secrets.h` file containing:

```cpp
#define WIFI_SSID "YOUR_WIFI_NAME"
#define WIFI_PASSWORD "YOUR_WIFI_PASSWORD"

#define API_KEY "YOUR_FIREBASE_API_KEY"
#define DATABASE_URL "YOUR_FIREBASE_DATABASE_URL"
```

The Android application also requires its appropriate local configuration for API keys and Firebase.

**Important:** Never commit private credentials, Wi-Fi passwords, or API keys to a public repository.

## Features

- Android-based user interface.
- ESP32 hardware integration.
- Firebase-based authentication and data communication.
- AI integration using the Google Gemini API.

## Future Improvements

- Improve system reliability and error handling.
- Enhance energy monitoring and data visualisation.
- Improve documentation and setup instructions.

## Author

**Yogasri Anbalagan**

GitHub: [@yogasri-anbalagan](https://github.com/yogasri-anbalagan)

---

*Developed as an IoT and Android application project.*