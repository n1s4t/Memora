<div align="center">

# Memora

**Reminders and to-do lists for Android**

Add a task in seconds, see what’s due today, and get an alert when it’s time.

[![Download Memora 1.1.0 for Android](https://img.shields.io/badge/Download%20APK-v1.1.0-383683?style=for-the-badge&logo=android&logoColor=white)](https://github.com/n1s4t/Memora/releases/download/v1.1.0/Memora-1.1.0.apk)

[Release notes](https://github.com/n1s4t/Memora/releases/tag/v1.1.0) · Android 7.0 or later

<img src="docs/today.png" width="300" alt="Memora’s Today screen with a saved reminder, an Add reminder button, and tabs for Today, Upcoming, Calendar, and Settings">

</div>

## Your first reminder

1. Open **Memora Reminders** and tap **Get started**.
2. Tap **Add reminder**, enter a title, and save it. Add a date and time if you want an alert.
3. Open **More details** to add notes, choose a category, set a repeat schedule, or pick a sound.

Use **Today** for your current list and **Upcoming** or **Calendar** for what’s ahead. Tasks and reminders are stored on your device. You can export or restore a JSON backup from Settings with Orbit mode enabled.

## Installing alongside v1.0

Open the downloaded APK on your Android phone and follow the install prompt. Version 1.1.0 appears in your launcher as **Memora Reminders** and can run alongside v1.0. Each version stores its reminders separately. To move your reminders, export a JSON backup from v1.0 and restore it in the new app.

## Build from source

Open the project in Android Studio and sync Gradle. On Windows, run:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

Maintained by [n1s4t](https://github.com/n1s4t) · [MIT license](LICENSE)
