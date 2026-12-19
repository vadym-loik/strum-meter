# Strum Meter

[![CI](https://github.com/vadym-loik/strum-meter/actions/workflows/ci.yml/badge.svg)](https://github.com/vadym-loik/strum-meter/actions/workflows/ci.yml)
[![CodeQL](https://github.com/vadym-loik/strum-meter/actions/workflows/codeql.yml/badge.svg)](https://github.com/vadym-loik/strum-meter/actions/workflows/codeql.yml)

**Strum Meter** is an Android app that shows how your phone charges, in real time.

"Струм" (*strum*) is the Ukrainian word for "electric current". The app uses a neon style on a dark background. The neon colors come from the flag of the app language.

## Features

- **Live power:** a neon gauge shows the charging power in watts.
- **Live data:** current (mA), voltage (V), temperature (°C), and battery level (%). The current has a minus sign (`−900 mA`) when the phone discharges.
- **Charging state:** charging, discharging, full, or not charging.
- **Power source:** charger, USB, wireless, or dock.
- **Live graph:** the charging power for the last minute.
- **Time to 80 % and until full:** estimates while the phone charges. "Full" follows the charge limit of the phone, for example 80 %.
- **Battery health:** a page with the health status, the estimated capacity, the charge cycles (Android 14+), and the technology. The user can type the design capacity from the phone specifications, or tap one of five popular phones. Then the app shows the health in percent.
- **Alerts:** a notification when the battery reaches a level (50–100 %, default 80 %), and when the battery gets hot while it charges (35–50 °C, default 40 °C). The app checks the battery in the background, also when it is closed.
- **Charge history:** a list of the charging sessions of the last 90 days, with the levels, the duration, the charged mAh, and the maximum power. A tap on a session shows its power and level graphs.
- **Four pages:** Charging, History, Battery, and Settings. Swipe left or right, or tap a dot at the top. Back goes to the first page.
- **Languages:** English, Ukrainian, and French. The user can select the language on the Settings page, or follow the phone language.
- **Flag themes:** the colors change with the language:

  | Language | Flag | Colors |
  |---|---|---|
  | Українська | 🇺🇦 Ukraine | blue, yellow |
  | Français | 🇫🇷 France | blue, white, red |
  | English (and all other languages) | 🇬🇧 United Kingdom | red, white, blue |

### Planned

- Home screen widgets
- Always-on charging screen

## Install

Strum Meter is not on Google Play. You install it from GitHub:

1. Open the [latest release](https://github.com/vadym-loik/strum-meter/releases/latest) and download `strum-meter-<version>.apk`.
2. Optional: check the file. `sha256sum strum-meter-<version>.apk` must give the value in `SHA256SUMS` of the release.
3. Open the APK on the phone. Android asks you to allow installs from this source.

The app needs Android 8.0 or later.

**Automatic updates:** add `https://github.com/vadym-loik/strum-meter` to [Obtainium](https://github.com/ImranR98/Obtainium).

**Signing certificate:** all releases have the same signature. The SHA-256 of the certificate is:

```
1E:CF:13:5E:D1:9C:98:A1:2F:F7:C2:AE:94:27:3E:6B:75:58:72:5F:55:EE:5B:7B:AB:5E:31:AF:6C:24:AE:0F
```

You can check it with [AppVerifier](https://github.com/soupslurpr/AppVerifier) or with `apksigner verify --print-certs`.
An APK with a different certificate does not come from this project.

## Privacy

- The app has no internet permission. It cannot send your data anywhere.
- There are no accounts, ads, analytics, or crash reports.
- The settings and the charge history stay in the storage of the app on your phone. "Delete history" removes the history.
- Android can include the app data in the backup of the phone (Google backup, or a transfer to a new phone). So your history can move to a new phone. Android encrypts this backup.
- Permissions: notifications (only for the alerts, the app asks when you turn them on).
  The background checks (WorkManager) also need: keep the phone awake for a short time, start again after a restart of the phone, and read the network state. The app does not use the network.

## Requirements for the build

- Android 8.0 (API 26) or later on the phone
- JDK 17
- Android SDK with platform 37

## Build

The project uses [mise](https://mise.jdx.dev/) to select Java 17 and to set `ANDROID_HOME`. See `mise.toml`.

```bash
mise trust
mise x -- ./gradlew assembleDebug
```

The APK is in `app/build/outputs/apk/debug/app-debug.apk`.

If you do not use mise, set `JAVA_HOME` to a JDK 17. Then put the SDK path in `local.properties`:

```properties
sdk.dir=/path/to/Android/Sdk
```

### Install a debug build on a phone

Turn on USB debugging on the phone and connect it. Then run:

```bash
mise x -- ./gradlew installDebug
```

### Tests and checks

```bash
mise x -- ./gradlew testDebugUnitTest          # unit tests
mise x -- ./gradlew connectedDebugAndroidTest  # UI tests, on a phone or an emulator
mise x -- ./gradlew lintDebug                  # Android lint
```

The UI tests need a running emulator or a connected phone. They change the app language and the screen orientation, and then reset them.

## Tech stack

- Kotlin
- Jetpack Compose with Material 3
- AndroidX Lifecycle (ViewModel, StateFlow)
- AndroidX AppCompat (in-app language on Android 8–12)
- AndroidX DataStore (settings)
- AndroidX WorkManager (background battery checks)
- AndroidX Room with KSP (charge history). Room saves the database schema in `app/schemas/`.

## Project structure

```
app/src/main/java/com/vloik/strummeter/
├── MainActivity.kt                  Entry point. Creates the parts of the app and starts the background checks.
├── monitor/                         Background battery checks while the phone charges.
│   ├── MonitorRules.kt              When to check again, for the alerts and the history.
│   ├── MonitorScheduler.kt          Plans the checks with WorkManager.
│   └── BatteryMonitorWorker.kt      One check: saves a history sample, sends the alerts, plans the next check.
├── alerts/
│   ├── AlertRules.kt                Decides which alerts to send.
│   └── AlertNotifier.kt             Shows the notifications.
├── data/                            Reads the battery and saves the settings.
│   ├── BatteryReading.kt            One snapshot of the battery state.
│   ├── BatteryMath.kt               Fixes the unit and the sign of the current.
│   ├── ChargeTime.kt                Estimates the time to 80 % and 100 %.
│   ├── BatteryRepository.kt         Interface for the battery data.
│   ├── BatteryHealth.kt             Health values. Estimates the capacity and the health percent.
│   ├── BatteryHealthRepository.kt   Interface for the health data.
│   ├── AndroidBatteryRepository.kt  Android implementation of both interfaces.
│   ├── DesignCapacityRepository.kt  Saves the design capacity.
│   ├── AlertRepository.kt           Saves the alert settings and which alerts the app sent.
│   ├── SettingsDataStore.kt         The one DataStore file for all settings.
│   └── history/                     The charge history.
│       ├── HistoryDatabase.kt       Room tables: sessions and samples.
│       ├── HistoryRepository.kt     Saves the samples and gives the sessions.
│       ├── SessionRules.kt          Session gap, retention, and the session summary.
│       └── HistorySettingsRepository.kt  Saves the "Record history" switch.
├── language/                        In-app language selection.
│   ├── AppLanguage.kt               Available languages. Reads and applies the choice.
│   └── LanguageList.kt              The list of languages on the settings page.
└── ui/
    ├── StrumApp.kt                  The back stack: the pages, and a session on top of them.
    ├── AppPages.kt                  The four pages with the swipe, and the dots at the top.
    ├── components/                  Parts that several screens use.
    │   ├── Cards.kt                 Neon cards.
    │   ├── ScreenHeader.kt          Back arrow and title of a second-level screen.
    │   ├── SwitchCard.kt            A card with a label and a switch.
    │   ├── PageIndicator.kt         The dots that show the current page.
    │   ├── NeonGraph.kt             Neon line graph with grid lines and labels.
    │   ├── GraphScale.kt            The scale of a graph: nice maximum, ticks, labels, point positions.
    │   └── DurationText.kt          Formats a time, for example "1 h 10 min".
    ├── theme/
    │   ├── FlagTheme.kt             Flag colors, and the flag for each language.
    │   └── Theme.kt                 Common colors. Applies the flag theme to Material.
    ├── meter/                       The main screen.
    │   ├── MeterViewModel.kt        Keeps the latest reading and the graph history.
    │   ├── MeterScreen.kt           Screen layout.
    │   ├── NeonGauge.kt             Round neon gauge.
    │   └── CurrentFormat.kt         Formats the current with a sign.
    ├── health/                      The battery health screen.
    │   ├── HealthViewModel.kt       Combines the health data and the design capacity.
    │   ├── HealthScreen.kt          Screen layout.
    │   ├── DesignCapacityDialog.kt  The dialog for the design capacity.
    │   ├── CapacityInput.kt         Checks the text that the user types.
    │   └── PopularPhones.kt         Five popular phones and their capacities, for the dialog.
    ├── settings/
    │   └── SettingsScreen.kt        The settings page: the alerts and the language.
    ├── alerts/                      The alerts section of the settings page.
    │   ├── AlertsViewModel.kt       Saves the settings and checks again.
    │   ├── AlertsRoute.kt           Asks for the notification permission.
    │   └── AlertsSection.kt         Layout of the section.
    └── history/                     The history screen and the session screen.
        ├── HistoryViewModel.kt      Gives the sessions. Turns the history on or off, and deletes it.
        ├── HistoryScreen.kt         The list of sessions.
        ├── SessionScreen.kt         One session with its graphs.
        └── HistoryFormat.kt         Formats the date, the levels, and the values.
```

The app has three layers:

1. **Data** (`data/`) reads Android battery values and converts them.
2. **ViewModels** (`MeterViewModel`, `HealthViewModel`, `AlertsViewModel`, `HistoryViewModel`) turn the data into the screen state.
3. **UI** (`ui/`) only draws the state.

## About the battery data

Android must report the current in microamps, with a positive value when the phone charges. Many phones do not follow this rule:

- Some phones report milliamps.
- Some phones flip the sign.

`BatteryMath.kt` corrects both problems. The values are estimates from the phone sensors. Use them to compare chargers and cables, not as laboratory measurements.

### Time to 80 % and until full

- The app reads the charge in the battery (`BATTERY_PROPERTY_CHARGE_COUNTER`). It divides this charge by the level to get the charge for each percent.
- It divides the missing charge by the average current of the last 30 seconds. The average keeps the estimate stable.
- For "until full", the app uses the estimate of Android first (Android 9+). Android knows that phones charge more slowly above about 80 %, and it knows the charge limit of the phone. With a limit, for example "Limit to 80 %" on a Pixel, "until full" means until the limit, and the two times can be the same.
- If Android has no estimate, the app uses its own estimate to 100 %. This estimate is too short, and it does not know the charge limit.
- The time to 80 % is never longer than the time until full.
- The app shows `—` when it has no estimate: the phone does not charge, the level is at the target already, or the phone does not report the charge.

### Battery health

- Android does not give the design capacity or the health percent to normal apps. So the user types the design capacity from the phone specifications (for example, Pixel 10 Pro XL: typical 5200 mAh). Until then, the health card asks for it.
- The estimated capacity is the charge in the battery divided by the level. At a low level, a small error in the level gives a large error in the capacity. So the app shows the capacity only from 20 %.
- Health = estimated capacity ÷ design capacity. A new battery can show more than 100 %.

### Background checks

- Android 8+ does not let a closed app get "charger connected" events. So the app uses WorkManager with a "charging" constraint. The system starts a check only while the phone charges, also after a restart of the phone.
- Each check plans the next one. With the history on, the next check comes after 2 minutes at most. With only the alerts on, it comes near the time when the battery reaches the alert level (1 to 10 minutes later).
- When the history and the alerts are both off, the next check does not plan a new one.
- To test the checks on an emulator without a wait, run the planned job now:

  ```bash
  adb shell dumpsys jobscheduler | grep 'JOB .*@com.vloik.strummeter/'   # the job ID is after "u0a…/"
  adb shell cmd jobscheduler run -f -n androidx.work.systemjobscheduler com.vloik.strummeter <job ID>
  ```

### Alerts

- An alert can come 1 to 2 minutes late, because the checks do not run all the time.
- Each alert comes one time. The level alert can come again after the level goes below the limit. The hot alert can come again after the battery cools down by 2 °C.
- On Android 13+, the app asks for the notification permission when the user turns on the alerts.

### Charge history

- The history is on by default. It needs no permission. The "Record history" switch turns it off.
- A new session starts when a check finds the charger connected after more than 15 minutes without a sample. So a disconnect of less than 15 minutes continues the same session. The end of a session can be up to 2 minutes early.
- The charged mAh is the difference of the charge counter between the first and the last sample. Without a charge counter, the app shows `—`.
- The app deletes the sessions that are older than 90 days when a new session starts.

## Release (for the maintainer)

Only the owner can sign a release: the key and its passwords stay on the owner's computer.
The key is also the identity of the app. Without it, there can be no updates, so keep two backups of the key file and its password.

1. Update `versionCode` and `versionName` in `app/build.gradle.kts`, and `CHANGELOG.md`.
2. Check: `mise x -- ./gradlew clean testDebugUnitTest lintDebug connectedDebugAndroidTest`
3. Build the unsigned APK: `mise x -- ./gradlew assembleRelease`
4. Sign it: `scripts/sign-release.sh ~/.android-keys/strum-meter.jks`. The script asks for the passwords.
   The output is in `build/release/`: the APK and `SHA256SUMS`.
5. Test the signed APK on a real phone: `adb install -r build/release/strum-meter-<version>.apk`
6. Publish:

   ```bash
   gh release create v<version> build/release/strum-meter-<version>.apk build/release/SHA256SUMS \
     --title "Strum Meter <version>" --notes-file <release notes>
   ```

Releases are immutable: after the release is published, nobody can change its files or move its tag.

The first key was made with:

```bash
mkdir -p ~/.android-keys
mise x -- keytool -genkeypair -v -keystore ~/.android-keys/strum-meter.jks \
  -alias release -keyalg RSA -keysize 4096 -validity 10000
```

## Add a language

1. Create `app/src/main/res/values-xx/strings.xml`, where `xx` is the language code. Translate all strings from `values/strings.xml`.
2. Add the language to the `AppLanguage` enum in `language/AppLanguage.kt`.
3. Add a flag to `FlagTheme`, and connect it to the language in `flagThemeFor()` in `ui/theme/FlagTheme.kt`.

The build makes the Android 13+ language list automatically from the `values-xx` folders.

## Security

See [SECURITY.md](SECURITY.md): how to report a vulnerability, and which checks run on GitHub.

- `.github/workflows/ci.yml`: build, unit tests, and Android lint. The lint results go to the Security tab.
- `.github/workflows/codeql.yml`: CodeQL analysis of the Kotlin code, also each week.
- `.github/workflows/dependency-submission.yml`: the full Gradle dependency graph for Dependabot alerts.
- `.github/dependabot.yml`: weekly updates of the libraries and the GitHub Actions.

All actions are pinned to a commit SHA, and each job gets only the permissions that it needs.

**Kotlin updates:** CodeQL supports Kotlin only up to a version. Before a Kotlin update, check the
[CodeQL changelog](https://github.com/github/codeql/blob/codeql-cli/latest/java/ql/lib/CHANGELOG.md).
Dependabot does not suggest Kotlin minor updates for this reason.

## License

Copyright 2026 Vadym Loik

Strum Meter is licensed under the [Apache License 2.0](LICENSE).
