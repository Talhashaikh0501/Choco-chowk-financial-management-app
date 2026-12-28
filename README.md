# C.C. Admin

**C.C. Admin** is an offline-first Android event accounting app for the Choco Chowk business.

## Implemented MVP features

- Kotlin, Jetpack Compose and Material 3 Android application.
- Local Room database for events, daily accounts, expenses, expense-photo references, inventory, shopping lists and items.
- Create and complete events; completed events remain available for later review.
- Record one daily cash/UPI account per event and date. Saving the same date updates that day's existing account.
- Add daily and one-time expenses; event totals and net result are calculated from saved records.
- Manage inventory items, units, latest prices, shop/location and supplier contact details.
- Create shopping lists by event and intended date; add manual items or saved inventory items, with planned quantities and estimates.
- Carry forward unpurchased items from the previous event shopping list when a new later-dated list is created.
- Mark a shopping item purchased with its actual paid value. A Room transaction creates one linked expense and blocks duplicate purchase recording.
- Attach multiple bill photos to an expense using Android's photo picker. Photos are copied to private app storage, previewed in the expense history and removed with their own expense.
- Dashboard totals for cash, UPI, income, expenses and net result across recorded events.
- All-events financial totals and per-event comparisons, with daily accounting, category expenses and net profit/loss.
- Export a selected event report to PDF and Excel (.xlsx) using Android's document picker.
- Event completion confirmation with the final figures from saved records.

The app stores data locally on the device. Routine accounting does not require a cloud account or network connection.

## Choco Chowk AI (initial release)

- Groq-powered assistant available from the AI item in the bottom navigation.
- API key, model ID and HTTPS API base URL can be configured inside the app.
- API keys are encrypted locally using Android Keystore; they are not committed to the repository.
- The assistant reads a snapshot of saved events, daily cash/UPI sales, expenses, inventory and shopping records from Room.
- Local keyword-based retrieval selects relevant records to include with each question. This is an initial retrieval-grounded implementation, not yet embedding/vector RAG.
- AI access is read-only. It cannot create, edit or delete accounting records.
- Questions and selected business context are sent to Groq. The app's accounting database remains local on the phone.
- Groq access requires an internet connection and a valid API key/model.

The first AI release intentionally prioritizes safe, read-only analysis. Vector embeddings, advanced forecasting, interactive chart generation and controlled tool-calling are future enhancements.

## Remaining work before a production release

- More detailed financial trend analysis over time.
- Add camera capture, embed bill images in PDF where appropriate, and validate exports with real documents.
- Full real-device testing, a device-to-device restore exercise, accessibility checks, release signing and export validation.

This is a feature-bearing MVP, not yet a fully verified production release. Create regular ZIP backups and test a restore before relying on the app as the only copy of business records.

## Technology

- Kotlin Compose plugin 2.5.0 and Jetpack Compose
- Android Gradle Plugin 9.4.1
- Gradle wrapper 9.6.0
- Room 2.8.5 with KSP 2.3.16
- Navigation Compose 2.9.5
- Minimum Android API 26
- Compile / target SDK 36
- Java toolchain target 17

Financial amounts are stored as integer paise. Dates are stored as ISO calendar dates (yyyy-MM-dd). No floating-point arithmetic is used for money.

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

## Roadmap status

1. Android foundation and project setup — complete
2. UI design system and navigation — complete
3. Room database architecture — implemented
4. Dashboard and event overview — MVP implemented
5. Event creation and live event view — MVP implemented
6. Daily accounts and expenses — MVP implemented
7. Shopping lists and purchase tracking — MVP implemented; carry-forward pending
8. Inventory and supplier information — basic CRUD implemented
9. Bill photos and attachments — photo picker, private storage and preview implemented; camera capture pending
10. End-event workflow — completion, final totals, event details, daily accounts and ordinary expense editing implemented
11. Reports, PDF and Excel exports — basic export/report implemented; device validation pending
12. Backup, export and recovery — ZIP backup/restore for database records and bill photos implemented; device-to-device recovery testing pending
13. Full testing, bug fixes and release APK — pending

## Data and privacy

The app currently writes accounting records to a local Room database on the device. The database is not synced to another phone or cloud service. Exported reports are saved only to the destination selected by the user. Do not commit signing keys, passwords, API tokens or private business data to this public repository.
