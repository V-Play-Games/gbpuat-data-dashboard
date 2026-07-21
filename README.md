# GBPUAT Exam Portal

A modern Kotlin Multiplatform (KMP) application designed to search, view, and navigate academic exam allocations, room capacities, and faculty invigilation duties for G. B. Pant University of Agriculture and Technology (GBPUAT).

---

## 🏛️ Project Architecture

The workspace is organized into a clean multi-module structure:
1. **`:shared` (Kotlin Multiplatform)**: Contains common data models, search definitions, HTTP client wrappers, color/typography design tokens, and Compose Multiplatform screens (lists and details) shared identically across Android and Web.
2. **`:webApp` (Compose Multiplatform Wasm / Web)**: A WebAssembly (`wasmJs`) web target that renders the shared Compose Multiplatform screens within a responsive browser canvas. Features a custom glassmorphic tab router and state-based navigation.
3. **`:server` (Ktor REST API & Static Hosting)**: Loads raw schedules, exposes REST endpoints, and hosts the compiled `:webApp` target statically.
4. **`:androidApp` (Jetpack Compose UI Client)**: A premium Material 3 client app featuring native platform navigation tabs and connection state handling.

---

## 🛠️ Prerequisites

Before building, ensure you have:
* **Java Development Kit (JDK)**: JDK 21 or higher. Adoptium Eclipse Temurin JDK is recommended.
* **Android SDK**: Android API level 34 or higher.
* **Node.js**: The Kotlin multiplatform Gradle plugin auto-installs Node.js inside the build folder for compiling and bundling WebAssembly JS targets.

---

## 🚀 Running the Web App & Ktor Backend Server

The backend runs a Netty engine serving both the REST API endpoints and hosting the compiled WebAssembly frontend statically on port `8080`.

1. Open your terminal at the project root.
2. Run the server using the Gradle wrapper (which will compile the production bundle of `:webApp` and copy it into the server resources automatically):
   ```powershell
   .\gradlew.bat :server:run
   ```
3. Once started, open your browser and navigate to:
   ```
   http://localhost:8080/
   ```
   You will see the fully responsive Compose Multiplatform web portal, powered by Skia canvas and hardware shaders (via `kashif_e.backdrop`).

### Key API Endpoints
* **Global Search**: `GET http://localhost:8080/api/search?q={query}&types={student,exam,faculty,room,course,department,college}`
* **Student Detail**: `GET http://localhost:8080/api/students/{id}`
* **Room Schedule**: `GET http://localhost:8080/api/rooms/{id}/schedule`

---

## 📱 Running the Android Client App

The Android client connects to the backend at the loopback IP `10.0.2.2:8080` when running on an emulator.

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

### Manual Web Compilation and Bundling
If you need to compile the production bundle manually to verify changes without starting the server, run:
```powershell
.\gradlew.bat :server:copyWebApp
```
This forces the production webpack bundling task of `:webApp` and copies `index.html` and the `.wasm` binaries directly into `server/src/main/resources/static/`.

### Network Communication (Emulator -> Server)
* If running on the **Android Emulator**, the app connects to the server via `http://10.0.2.2:8080`.
* If running on a **Physical Device**, update `HOST_IP` in [ApiClient.kt](/androidApp/src/main/kotlin/net/vplaygames/gbpuat/android/data/ApiClient.kt) to match your host machine's local network IP (e.g. `192.168.1.X`) and ensure both device and host are on the same Wi-Fi network.
