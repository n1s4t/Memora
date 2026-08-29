# 🌟 Memora — Modern, Offline-First Reminder & Focus App for Android

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Platform Android"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Language Kotlin"/>
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/Architecture-M3%20Clean%20Architecture-00599C?style=for-the-badge" alt="Clean Architecture"/>
  <img src="https://img.shields.io/badge/Database-Room%20SQLite-00B0FF?style=for-the-badge&logo=sqlite&logoColor=white" alt="Room SQLite"/>
  <img src="https://img.shields.io/badge/Updates-GitHub%20Releases-24292e?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Releases"/>
</p>

<p align="center">
  <b>Developed with ❤️ by <a href="https://github.com/n1s4t">@n1s4t</a></b><br>
  Official Repository: <a href="https://github.com/n1s4t/memora">https://github.com/n1s4t/memora</a>
</p>

---

## 📖 Overview

**Memora** is a high-performance, private, and beautifully crafted Android task and reminder manager built natively with **Kotlin**, **Jetpack Compose**, and **Material Design 3**. 

Designed around an **offline-first** philosophy, Memora keeps all your data safely stored on your device using an embedded **Room SQLite** database while offering a frictionless 3-tier experience scaling from tranquil minimalism to power-user analytics.

Memora also features a native **GitHub Releases In-App Auto-Updater**, alerting users whenever new version tags and APKs are published to [github.com/n1s4t/memora](https://github.com/n1s4t/memora).

---

## ✨ Key Features

### 1. 🎛️ 3-Tier Adaptive Experience Modes
- **🌱 Breeze Mode**: Minimalist, zen layout focused on zero clutter, core tasks, and essential notifications.
- **✨ Flow Mode**: Balanced daily workflow with calendar views, recurring schedules, and custom category management.
- **🚀 Orbit Mode**: Power-user dashboard featuring weekly completion analytics, a searchable completed task database, and offline JSON backup & restore.

### 2. ⚡ Smart Natural Language Input
- Type reminders naturally: *"Meeting with Alex tomorrow at 3pm"*, *"Submit tax files in 20 minutes"*, or *"Gym workout every Monday at 7am"*.
- Built-in intelligent heuristic parser automatically detects dates, exact minutes, and recurring rules.

### 3. 🎯 Priority & Organization Engine
- **4-Tier Priority Levels**: Low (Calm Cyan), Medium (Balanced Emerald), High (Amber Notice), and Urgent (High-Contrast Crimson ⚡).
- **Subtask Checklists**: Break down complex reminders into discrete checkable sub-items with real-time completion progress rings.
- **Custom Categories**: Vibrant emoji tags, custom palette colors, and quick-filtering chips.
- **Location Geofence Triggers**: Set alerts triggered upon *Arriving* or *Departing* specific locations.

### 4. 📊 Analytics & Completed Tasks Database (Orbit Mode)
- **Weekly Completion Bar Chart**: Visual breakdown of your daily task momentum.
- **Searchable Completed Database**: Filter historical completed tasks by category, search queries, or date ranges, with one-tap restore and permanent purge capabilities.

### 5. 🔄 Offline Data Portability & Backup
- **100% Offline & Private**: Zero mandatory sign-ins or telemetry trackers.
- **JSON Import / Export**: Complete backup of reminders, categories, and settings with support for both *Merge* and *Overwrite* modes.

### 6. 🚀 Automated In-App GitHub Releases Updater
- Direct integration with [github.com/n1s4t/memora](https://github.com/n1s4t/memora) via the GitHub REST API (`/releases/latest`).
- **Semantic Version Checking**: Compares installed `VERSION_NAME` against the latest published GitHub release tag (e.g. `v1.0` ➔ `v1.1`).
- **Direct APK Asset Delivery**: Detects `.apk` assets in release bundles to provide one-tap downloads or browser redirects.
- **Changelog Dialog**: View formatted release notes directly inside the app before updating.

---

## 📱 Screenshots & Design System

- **Material Design 3 (M3)**: Full dynamic color system support, light/dark themes, AMOLED pitch black mode, and customizable accent palettes (Indigo, Emerald, Violet, Coral, Amber, Ocean).
- **Fluid Typography**: Dynamic scale adjustment with modern sans, serif, and rounded typographic scales.
- **Haptic & Audio Alerts**: Configurable chime alerts, haptic feedback, and custom snooze intervals (5m, 15m, 30m, 60m).

---

## 🛠️ Architecture & Tech Stack

```
com.example/
├── data/
│   ├── local/            # Room Database (AppDatabase, ReminderDao, Converters)
│   ├── model/            # Domain Entities (Reminder, Category, AppSettings, GitHubReleaseInfo)
│   └── ReminderRepository.kt  # Unified Repository Layer (Room + Encrypted SharedPreferences)
├── network/
│   └── GitHubUpdateChecker.kt # OkHttp3 GitHub Releases API client & semantic version comparator
├── notification/
│   ├── NotificationHelper.kt  # Android AlarmManager & NotificationChannel manager
│   └── ReminderAlarmReceiver.kt
├── ui/
│   ├── components/       # Reusable M3 widgets (AppUpdateDialog, WeeklyBarChart, TaskCard)
│   ├── screens/          # Primary Views (HomeScreen, SettingsScreen, OnboardingScreen)
│   └── theme/            # Theme, Typography, Shapes & Color Palettes
└── viewmodel/
    └── ReminderViewModel.kt # MVVM StateFlow Coordinator
```

---

## 📥 Installation & Running

### Prerequisites
- Android Studio Ladybug (2024.2+) or newer
- Android SDK 35 (compileSdk 35, minSdk 26)
- JDK 17+

### 1. Clone the Repository
```bash
git clone https://github.com/n1s4t/memora.git
cd memora
```

### 2. Build the Debug APK
```bash
gradle assembleDebug
```
The APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

### 3. Run Unit & Robolectric Tests
```bash
gradle :app:testDebugUnitTest
```

---

## 🚀 Publishing Updates to GitHub (For @n1s4t)

To release a new update that triggers the in-app update prompt for users:

1. **Update the App Version**:
   In `app/build.gradle.kts`, bump `versionName` and `versionCode`:
   ```kotlin
   defaultConfig {
       versionCode = 2
       versionName = "1.1"
   }
   ```

2. **Build the Release APK**:
   ```bash
   gradle assembleRelease
   ```

3. **Create a GitHub Release**:
   - Go to [github.com/n1s4t/memora/releases](https://github.com/n1s4t/memora/releases)
   - Click **"Draft a new release"**
   - Set **Tag version** to `v1.1` (or matching version)
   - Enter a **Release Title** and markdown **Changelog**
   - Drag & drop your generated `app-release.apk` into the **Attach binaries** section
   - Click **Publish release**

4. **In-App Detection**:
   When users open Memora, the in-app updater will automatically query `api.github.com/repos/n1s4t/memora/releases/latest`, display your changelog, and offer the one-tap update download!

---

## 👤 Author & Maintainer

- **Developer**: [n1s4t](https://github.com/n1s4t)
- **GitHub Profile**: [https://github.com/n1s4t](https://github.com/n1s4t)
- **Project Repository**: [https://github.com/n1s4t/memora](https://github.com/n1s4t/memora)

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
