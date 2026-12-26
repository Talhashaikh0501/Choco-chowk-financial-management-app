# C.C. Admin

**C.C. Admin** is an offline-first Android accounting app for the Choco Chowk event business.

## Phase 1 status

This commit establishes the native Android project and branded app shell. It does **not** yet store event accounts, expenses, inventory, shopping lists, bill photos, or reports. Those features are scheduled for the later roadmap phases.

## Current app navigation

The bottom navigation currently opens Dashboard, Events, Inventory, Shopping and Reports. These are navigable workspace shells, not completed accounting modules yet.

## Technology

- Kotlin with the Kotlin Compose compiler plugin
- Jetpack Compose and Material 3
- Android Gradle Plugin 9.4.1
- Gradle wrapper 9.6.0
- Minimum Android API 26
- Compile / target SDK 37
- Java target 17

The project is structured to add a Room-backed local database and MVVM architecture in upcoming phases. Financial amounts will be stored as integer paise, not floating-point values.

## Open in Android Studio

1. Clone this repository.
2. In Android Studio, choose **Open** and select the repository root (the folder containing `settings.gradle.kts`).
3. Install Android SDK Platform 37 and Android SDK Build-Tools 36.0.0 when prompted.
4. Let Gradle sync complete.
5. Run the **app** configuration on an API 26 or newer emulator/device.

## Windows commands

```powershell
git clone https://github.com/Talhashaikh0501/Choco-chowk-financial-management-app.git
cd Choco-chowk-financial-management-app
.\gradlew.bat assembleDebug
```

Run local unit tests:

```powershell
.\gradlew.bat testDebugUnitTest
```

Run the Compose launch smoke test with an emulator/device connected:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Roadmap

1. Android foundation and project setup
2. UI design system and navigation
3. Room database and domain architecture
4. Home dashboard
5. Event creation and live event dashboard
6. Daily accounts and expenses
7. Next-day shopping lists
8. Inventory and supplier information
9. Bill photos and attachments
10. End-event workflow and completed-event editing
11. Reports, PDF and Excel exports
12. Backup, export and recovery
13. Testing, bug fixes and APK delivery

## Data and privacy

No remote service or cloud account is required by the Phase 1 app shell. No financial data is collected or persisted yet. Do not commit signing keys, passwords, API tokens, or private data to this public repository.
