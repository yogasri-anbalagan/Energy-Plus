\# Energy-Plus



An IoT-based energy monitoring project integrating an Android application with an ESP32 microcontroller.



\## Overview



Energy-Plus combines mobile application development and IoT technology to provide an interface for monitoring and interacting with an ESP32-based energy system.



The project consists of two main components:



\- \*\*Android Application:\*\* A mobile application developed using Kotlin and Jetpack Compose.

\- \*\*ESP32 Firmware:\*\* Arduino-based firmware responsible for the ESP32 hardware and its communication with the connected services.



\## System Architecture



```text

&#x20;      Android Application

&#x20;      (Kotlin + Jetpack Compose)

&#x20;                |

&#x20;                |

&#x20;             Firebase

&#x20;                |

&#x20;                |

&#x20;         ESP32 Microcontroller

&#x20;                |

&#x20;                |

&#x20;         Connected Hardware

```



\*Update this diagram if your actual communication flow or hardware architecture differs.\*



\## Technologies Used



| Component | Technologies |

|---|---|

| Mobile Application | Kotlin, Jetpack Compose |

| Microcontroller | ESP32 |

| Firmware | Arduino IDE, C++ |

| Backend / Database | Firebase Authentication, Firebase Realtime Database |

| AI Integration | Google Gemini API |

| Version Control | Git, GitHub |



\## Project Structure



```text

Energy-Plus/

│

├── app/                    # Android application

├── arduino/

│   └── esp32\_energy.ino    # ESP32 firmware

│

├── gradle/

├── build.gradle.kts

├── settings.gradle.kts

└── README.md

```



\*\*Note:\*\* Private configuration files such as `arduino/secrets.h` and `local.properties` are excluded from version control.



\## Getting Started



\### 1. Clone the Repository



```bash

git clone https://github.com/yogasri-anbalagan/Energy-Plus.git

```



\### 2. Android Application Setup



1\. Open the project in Android Studio.

2\. Allow Gradle to sync.

3\. Configure the required API keys and Firebase configuration.

4\. Connect an Android device or start an emulator.

5\. Build and run the application.



\### 3. ESP32 Firmware Setup



1\. Open `arduino/esp32\_energy.ino` using Arduino IDE.

2\. Install the required ESP32 board package and libraries.

3\. Create your own `arduino/secrets.h` file.

4\. Configure your Wi-Fi and Firebase credentials in `secrets.h`.

5\. Select the appropriate ESP32 board and port.

6\. Upload the firmware to your ESP32.



\*\*Important:\*\* Never upload private credentials, Wi-Fi passwords, or API keys to a public repository.



\## Configuration



The ESP32 firmware requires a local `secrets.h` file containing:



```cpp

\#define WIFI\_SSID "YOUR\_WIFI\_NAME"

\#define WIFI\_PASSWORD "YOUR\_WIFI\_PASSWORD"



\#define API\_KEY "YOUR\_FIREBASE\_API\_KEY"

\#define DATABASE\_URL "YOUR\_FIREBASE\_DATABASE\_URL"

```



The Android application also requires its appropriate local configuration for API keys and Firebase.



\## Features



\- Android-based user interface.

\- ESP32 hardware integration.

\- Firebase-based authentication and data communication.

\- AI integration using the Google Gemini API.



\*Add screenshots and more detailed feature descriptions as the project documentation is completed.\*



\## Future Improvements



\- Improve system reliability and error handling.

\- Enhance energy monitoring and data visualisation.

\- Improve documentation and setup instructions.



\## Author



\*\*Yogasri Anbalagan\*\*



GitHub: \[@yogasri-anbalagan](https://github.com/yogasri-anbalagan)



\---



\*Developed as an IoT and Android application project.\*

