# 👨‍💻 Developer Guide: Meus Remedinhos (Native)

> Complete technical reference for developers: setup, project structure, coding patterns, and debugging.

---

## 1. Local Development Setup

### 1.1 Prerequisites
- **JDK 17+** (OpenJDK / `mise`, or Android Studio's embedded JBR).
- **Android Studio** (compatible with AGP 9.x).
- **Android SDK** (`compileSdk = 37`, `targetSdk = 36`, `minSdk = 24`).
- **Gradle 9.x** (wrapper bundled with the project).

### 1.2 Installation & Run
1.  **Clone** the repository.
2.  **Open** the project in Android Studio.
3.  **Sync Gradle** to download all dependencies.
4.  **Run** the `:app` module on an emulator (API 34+) or a physical device.

### 1.3 Linux CLI Environment
Builds and tests run natively on Linux. When running `./gradlew` from the terminal outside Android Studio, ensure `JAVA_HOME` is exported (for example via `mise` or Android Studio's embedded JBR):
```bash
export JAVA_HOME="$HOME/.local/share/JetBrains/Toolbox/apps/android-studio/jbr"
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew assembleDebug
```

---

## 2. Project Structure

```text
app/src/main/java/com/franciscokahil/appMeusRemedinhos/
│
├── ui/ ........................ Jetpack Compose screens and ViewModels
│   ├── dashboard/ ............. Main schedule list and editing logic
│   ├── onboarding/ ............ First-run experience
│   └── theme/ ................. Material Design 3 theme definitions
│
├── data/ ...................... Persistence and Repository layer
│   ├── local/ ................. Room database, DAOs, and Entities
│   └── repository/ ............ Data orchestration and side-effects
│
├── background/ ................ Alarm scheduling and notifications
│   ├── AlarmScheduler.kt ...... Logic for system alarms
│   └── NotificationHelper.kt .. Dispatching system notifications
│
└── widget/ .................... Jetpack Glance home screen widgets
```

---

## 3. Architecture & Patterns

### 3.1 MVVM (Model-View-ViewModel)
The project strictly follows MVVM. ViewModels expose state via `StateFlow` to Compose screens.
- **Immutability**: Data classes (Entities/Models) should be immutable. Use `.copy()` for updates.
- **Main Safety**: Repositories must ensure operations are main-safe using `Dispatchers.IO` for database work.

### 3.2 Reactive UI
UI automatically recomposes when the underlying Room database changes, thanks to `Flow` emissions from DAOs being collected as `StateFlow` in ViewModels.

### 3.3 Dependency Injection (Manual)
For simplicity, we use manual DI via ViewModel Factories. Check `DashboardViewModelFactory.kt` for implementation details.

---

## 4. Key Development Rules

- **Resource-Only Strings**: Never hardcode UI text. Use `res/values/strings.xml` for all strings to support localization (currently PT and EN).
- **Trailing Commas**: Always use trailing commas in parameters and collection literals for cleaner git diffs.
- **Pure Composables**: Keep UI components decoupled from business logic. Pass data and callbacks (hoisting state).
- **KSP over KAPT**: Use KSP for Room and other annotation processing tasks.

---

## 5. Testing
The project prioritizes a robust testing suite:
- **Unit Tests**: Test logic in ViewModels and Repositories.
- **Instrumented Tests**: Test UI, Room DAO, and deep-linking.

Refer to [**docs/TESTING.md**](TESTING.md) for detailed execution commands.

---

## 7. Changelog

### Version 4.1.0 (Current)
- **Stock Management Integration**: Seamless flow between medication scheduling and stock control.
- **Deep-linking Navigation**: Automatic expansion and scrolling to specific medication cards when navigating from the Dashboard.
- **UI/UX Modernization**: Standardized `OutlinedTextField` across all forms for better Material 3 compliance.
- **Enhanced Localization**: Full support for emojis in placeholders and more intuitive labeling in PT-BR and EN-US.

### Version 4.0.0
- **Initial Release**: Basic medication tracking with local persistence and notification support.

---

## 6. Debugging Tips
- **Logcat**: Filter by package name `com.franciscokahil.appMeusRemedinhos`.
- **Database**: Use Android Studio's **App Inspection** tool to view the live SQLite database.
- **Alarms**: Use `adb shell dumpsys alarm | grep appMeusRemedinhos` to verify scheduled triggers.
