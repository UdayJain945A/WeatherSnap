# WeatherSnap

WeatherSnap is a modern Android weather application built using Kotlin and Jetpack Compose. It seamlessly combines real-time weather reporting with device camera capabilities, allowing users to capture and save detailed weather-related reports.

## Features
- **Real-Time Weather Data**: Fetch and display current weather conditions.
- **Camera Integration**: Capture weather-related snaps directly from within the app using CameraX.
- **Save & View Reports**: Create weather reports with images and store them locally for offline access.
- **Permissions Handling**: Smoothly requests and manages necessary device permissions (Camera, Location, etc.).
- **Modern UI**: Clean and declarative UI built entirely with Jetpack Compose.

## Tech Stack
The application is built with modern Android development practices and architecture:
- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Dependency Injection**: [Dagger Hilt](https://dagger.dev/hilt/)
- **Networking**: [Retrofit](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/)
- **Local Database**: [Room Database](https://developer.android.com/training/data-storage/room)
- **Camera**: [CameraX](https://developer.android.com/training/camerax)
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/)
- **Asynchrony**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- **Navigation**: [Jetpack Navigation Compose](https://developer.android.com/jetpack/compose/navigation)

## Prerequisites
- **Android Studio**: Koala Feature Drop (or newer recommended)
- **Java Development Kit (JDK)**: Version 17
- **Android SDK**: Minimum API Level 24 (Target API Level 35)

## Setup & Run Instructions

### Using Android Studio (Recommended)
1. Clone the repository or download the source code.
2. Open Android Studio.
3. Select **File > Open** and navigate to the project root directory (`WeatherSnap`).
4. Wait for Gradle to complete syncing the project and downloading all necessary dependencies.
5. Set up an Android Emulator (AVD) running API 24+ or connect a physical Android device via USB (ensure USB Debugging is enabled in Developer Options).
6. Click the **Run 'app'** (green play button) in the top toolbar, or press `Shift + F10`.

### Using Command Line (Windows)
If you prefer building from the terminal, ensure you have the Android SDK set up and `ANDROID_HOME` configured in your environment variables.

1. Open your terminal (e.g., PowerShell or Command Prompt).
2. Navigate to the project root directory:
   ```cmd
   cd "d:\company project\WeatherSnap (2)\WeatherSnap"
   ```
3. To build the application APK:
   ```cmd
   .\gradlew.bat assembleDebug
   ```
   *The generated APK will be located at `app\build\outputs\apk\debug\app-debug.apk`.*

4. To install the app directly to a connected device or running emulator:
   ```cmd
   .\gradlew.bat installDebug
   ```

## Project Structure
- `ui/`: Contains all Jetpack Compose screens (Weather, Camera, Reports, etc.) and UI components.
- `theme/`: Defines the application's color palette, typography, and shapes.
- *Other directories follow standard Android MVVM architecture patterns (data, domain, presentation).*
