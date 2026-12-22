# FocusForge

**A habit tracker and Pomodoro timer for Android.** Check off a morning routine, link a focus block to a habit, then see how the last four weeks went.

[![Download APK](https://img.shields.io/badge/Download_APK-v1.0.0-10B981?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Amir234-debug/focusforge-habit-tracker/releases/download/v1.0.0/FocusForge-v1.0.0-production.apk)

Android 8.0+ · Production-signed build above · [Debug APK for testing](https://github.com/Amir234-debug/focusforge-habit-tracker/releases/download/v1.0.0/FocusForge-v1.0.0.apk) · [Release notes and checksums](https://github.com/Amir234-debug/focusforge-habit-tracker/releases/tag/v1.0.0)

**Already using FocusForge?** Choose the same signing type as your installed app. Switching between debug and production requires uninstalling the previous build, which deletes local habits, sessions and settings.

Open the downloaded APK on your Android device and tap **Install**. If prompted, allow installation from the browser or file manager you used.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7C3AED)
![Jetpack Compose](https://img.shields.io/badge/Jetpack-Compose-6366F1)
![Material 3](https://img.shields.io/badge/Material-3-10B981)
![Room](https://img.shields.io/badge/Room-SQLite-2563EB)
![Android](https://img.shields.io/badge/Android-8.0%2B-10B981)
[![MIT](https://img.shields.io/badge/License-MIT-F59E0B)](LICENSE)

## Screenshots

| Today | Focus | Analytics | Settings |
| :---: | :---: | :---: | :---: |
| [![Today showing four of six habits completed](docs/media/today.png)](docs/media/today.png) | [![Running Pomodoro linked to Deep work](docs/media/focus.png)](docs/media/focus.png) | [![Weekly consistency and 28-day heatmap](docs/media/analytics.png)](docs/media/analytics.png) | [![Timer durations and local data controls](docs/media/settings.png)](docs/media/settings.png) |

Captured on an Android 11 emulator with 21 days of sample history. Select any screenshot to view it at full size.

## Explore the app

| Tab | What you can do |
| --- | --- |
| **Today** | Review the daily ring and today's totals. Select any of the last seven days, tap a circle to check in, or tap a card to edit its schedule, goal, time label and color. |
| **Focus** | Link a habit, start a 25-minute block, pause or reset, and choose a 5- or 15-minute break. Completed focus blocks count toward minutes and sessions. |
| **Analytics** | Compare seven days of completion rates, scan a 28-day heatmap and rank habits by their longest streaks. Each card includes lifetime consistency and linked minutes. |
| **Settings** | Tune the three durations, add sample history, or clear local data after confirmation. |

### Try a populated dashboard

Open **Settings → Load Sample Habits & History**. On an empty database this gives you six habits, 21 days of history, four check-ins today and 75 minutes of focus. Existing habits are preserved. A confirmation replaces the button while sample habits remain.

**Clear all data** removes personal and sample records together and resets timer settings.

## Run in Android Studio

1. Open the repository root containing `settings.gradle.kts` in Android Studio with support for AGP 9.4.1. Use Android Studio's bundled JBR 25 as the Gradle JDK.
2. In **Tools → SDK Manager**, install Android SDK Platform 37, Build Tools 36.0.0 and Platform Tools. Allow the Gradle sync to download dependencies on the first build.
3. Create an API 26+ emulator in **Device Manager** or connect an Android device with USB debugging enabled.
4. Select **app** and click **Run**. No accounts, API keys or backend setup are required.

### Tests and debug APK

From the repository root with `JAVA_HOME` set to the Gradle JDK and `ANDROID_HOME` pointing to the SDK (or use Android Studio's generated `local.properties`), run

```sh
./gradlew test assembleDebug
```

On Windows PowerShell use

```powershell
.\gradlew.bat test assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Use `./gradlew installDebug` with a connected device to install it. Keep signing keys outside version control.

## Architecture

The single activity hosts Material 3 screens. Compose observes lifecycle-aware state from `ForgeViewModel`, which delegates writes to the repository. Room exposes SQLite changes as Kotlin flows. The app requests no network permission.

| Package | Responsibility |
| --- | --- |
| `data` | Habits, check-ins, sessions, timer preferences, DAO and transactional repository |
| `viewmodel` | Dashboard state, local date rollover, monotonic timer and completion logging |
| `ui/theme` · `ui/components` | Dark palette, custom Canvas rings and bars, intensity grid and shared layouts |
| `ui/screens` | Four tabs and the habit editor |
| `util` | Schedule math, statistics, timer state machine and deterministic sample data |

### Behavior and limits

- Each scheduled day has one check-in per habit. Targets and reminder times are labels. The app does not send notifications.
- Streaks skip days off. A pending check-in preserves the current streak until the day ends. Schedule edits recalculate history using the updated weekdays. A day with no scheduled habits contributes zero to the chart.
- Switching tabs or rotating the device preserves the running timer. The timer uses elapsed time while the process lives. Android process termination ends an unfinished session. Completed sessions persist independently of check-ins.
- Deleting a habit removes its checks and preserves its focus minutes without the link.

## Author

**Amir Ejaz** · [GitHub](https://github.com/Amir234-debug) · +923312952118

Released under the [MIT License](LICENSE).
