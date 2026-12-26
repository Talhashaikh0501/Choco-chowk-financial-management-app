# C.C. Admin

**C.C. Admin** is an offline-first Android event accounting app for the Choco Chowk business.

## Current working features

- Android app built with Kotlin, Jetpack Compose and Material 3.
- Local Room database for events, daily accounts, expenses, expense-photo references, inventory, shopping lists and items.
- Create and complete events; completed events remain available.
- Record one daily cash/UPI account per event and date. Saving the same date edits that daily record.
- Add daily and one-time expenses; event totals and net result are calculated from saved records.
- Manage inventory items, units, latest prices and supplier details.
- Create shopping lists for event dates, record estimated and actual prices, and create a linked expense once when an item is marked purchased.
- Per-event financial summaries, daily sales breakdown and expense categories.
- Export a selected event report to PDF and Excel (.xlsx).

The application stores data locally on the device. It does not require a cloud account or network connection for routine accounting.

## Still to complete and verify

- Bill-photo picking, copying into persistent app storage, and image viewing/removal.
- Editing event details and direct edit controls for existing expense entries.
- Carrying forward unpurchased items and richer shopping-list editing.
- Overall multi-event comparisons, backup/restore and additional recovery safeguards.
- End-event confirmation with a printable final reconciliation.
- Device testing, export validation and full release checks.

The present build is a working MVP foundation, not yet the fully verified production release.

## Technology

- Kotlin Compose plugin 2.5.0 and Jetpack Compose 1.10
- Android Gradle Plugin 9.4.1
- Gradle wrapper 9.6.0
- Room 2.8.5 with KSP 2.3.16
- Minimum Android API 26
- Compile / target SDK 36
- Java toolchain target 17

Financial amounts are stored as integer paise. Date values are stored as ISO calendar dates (yyyy-MM-dd). No floating-point arithmetic is used for money.

## Open in Android Studio

1. Clone this repository.
2. In Android Studio, choose **Open** and select the repository root (the folder containing `settings.gradle.kts`).
3. Install Android SDK Platform 36 and Android SDK Build-Tools 36.0.0 when prompted.
4. Let Gradle sync complete.
5. Run the **app** configuration on an API 26 or newer Android device.

## Windows commands

```powershell
git clone https://github.com/Talhashaikh0501/Choco-chowk-financial-management-app.git
cd Choco-chowk-financial-management-app
.\gradlew.bat assembleDebug
```

Run JVM unit tests:

```powershell
.\gradlew.bat testDebugUnitTest
```

Run Android instrumented tests with a connected phone:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Roadmap

1. Android foundation and project setup — complete
2. UI design system and navigation — complete
3. Room database architecture — complete
4. Dashboard and event overview — MVP implemented
5. Event creation and live event view — MVP implemented
6. Daily accounts and expenses — MVP implemented
7. Shopping lists and purchase tracking — MVP implemented
8. Inventory and supplier information — MVP implemented
9. Bill photos and attachments — pending
10. End-event workflow and completed-event editing — basic completion implemented; richer edit/reconciliation pending
11. Reports, PDF and Excel exports — basic per-event exports implemented; further validation pending
12. Backup, export and recovery — pending
13. Full testing, bug fixes and release APK — pending

## Data and privacy

The app currently writes accounting records to a local Room database on the device. The database is not synced to another phone or cloud service. Exported reports are saved only to the destination selected by the user. Do not commit signing keys, passwords, API tokens or private business data to this public repository.
