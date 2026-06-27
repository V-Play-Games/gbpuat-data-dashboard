# GBPUAT Exam Portal

A modern Kotlin Multiplatform (KMP) application designed to search, view, and navigate academic exam allocations, room capacities, and faculty invigilation duties for G. B. Pant University of Agriculture and Technology (GBPUAT).

---

## 🏛️ Project Architecture

The workspace is organized into a clean multi-module structure:
1. **`:shared` (Kotlin Multiplatform)**: Contains common data models (`Student`, `Faculty`, `Room`, `Course`, `Exam`), DTOs, search definitions, and API route endpoints.
2. **`:server` (Ktor REST API Backend)**: Loads raw university schedules and student profiles from `.data/` into an in-memory prefix trie lookup system, exposing clean HTTP REST endpoints.
3. **`:androidApp` (Jetpack Compose UI Client)**: A premium Material 3 client app featuring a global debounced search, directories for students, faculty, and rooms, detailed schedules, and connection state handling.

---

## 🛠️ Prerequisites

Before building, ensure you have:
* **Java Development Kit (JDK)**: JDK 21 or higher. Adoptium Eclipse Temurin JDK is recommended.
* **Android SDK**: Android API level 34 or higher.
* **Android Studio / Gradle**: Gradle wrapper (`gradlew.bat` for Windows or `./gradlew` for Unix) is pre-configured.

---

## 🚀 Step 1: Run the Ktor Backend Server

The backend parses the consolidated schedules and runs a lightweight Netty engine on port `8080`.

1. Open your terminal at the project root.
2. Build and run the server using the Gradle wrapper:
   ```powershell
   .\gradlew.bat :server:run
   ```
3. Once started, you will see a log indicating the server is running. You can verify it by opening your browser or running a GET request:
   ```bash
   curl http://localhost:8080/
   # Returns: "GBPUAT Ktor Server is Running!"
   ```

### Key API Endpoints
* **Global Search**: `GET http://localhost:8080/api/search?q={query}&types={student,exam,faculty,room,course,department,college}`
* **Student Detail**: `GET http://localhost:8080/api/students/{id}`
* **Student Exams**: `GET http://localhost:8080/api/students/{id}/exams`
* **Room Schedule**: `GET http://localhost:8080/api/rooms/{id}/schedule`

---

## 📱 Step 2: Build & Run the Android Client App

The Android client is pre-configured to fetch data from the host machine using the loopback IP `10.0.2.2:8080` (which automatically routes to `localhost:8080` on the developer machine from the Android Emulator).

### Build Debug APK
To package and generate the debug APK without launching it:
```powershell
.\gradlew.bat :androidApp:assembleDebug
```
The compiled APK will be located at:
`androidApp/build/outputs/apk/debug/androidApp-debug.apk`

### Install and Run on Emulator or Connected Device
If you have an emulator running or a physical device connected via USB debugging:
```powershell
.\gradlew.bat :androidApp:installDebug
```

---

## 🔧 Troubleshooting & Performance Settings

### Gradle Heap Space Errors
Kotlin Multiplatform & Jetpack Compose builds require a high memory ceiling. If the build daemon halts or GC thrashes, ensure the following is configured in your [gradle.properties](file:///d:/Projects/PantnagarData2/gradle.properties):
```properties
org.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=512m
```

### Network Communication (Emulator -> Server)
* If running on the **Android Emulator**, the app connects to the server via `http://10.0.2.2:8080`.
* If running on a **Physical Device**, update `HOST_IP` in [ApiClient.kt](/androidApp/src/main/kotlin/net/vplaygames/gbpuat/android/data/ApiClient.kt) to match your host machine's local network IP (e.g. `192.168.1.X`) and ensure both device and host are on the same Wi-Fi network.
