# Strum Meter

**Strum Meter** is an Android app that shows how your phone charges, in real time.

"Струм" (*strum*) is the Ukrainian word for "electric current". The app uses a neon style on a dark background. The neon colors come from the flag of the app language.

## Features

- **Live power:** a neon gauge shows the charging power in watts.
- **Live data:** current (mA), voltage (V), temperature (°C), and battery level (%). The current has a minus sign (`−900 mA`) when the phone discharges.
- **Charging state:** charging, discharging, full, or not charging.
- **Power source:** charger, USB, wireless, or dock.
- **Live graph:** the charging power for the last minute.
- **Time to 80 % and 100 %:** estimates while the phone charges.
- **Battery health:** a separate screen with the health status, the estimated capacity, the charge cycles (Android 14+), and the technology. The user can type the design capacity from the phone specifications. Then the app shows the health in percent.
- **Alerts:** a notification when the battery reaches a level (50–100 %, default 80 %), and when the battery gets hot while it charges (35–50 °C, default 40 °C). The app checks the battery in the background, also when it is closed.
- **Languages:** English, Ukrainian, and French. The user can select the language in the app, or follow the phone language.
- **Flag themes:** the colors change with the language:

  | Language | Flag | Colors |
  |---|---|---|
  | Українська | 🇺🇦 Ukraine | blue, yellow |
  | Français | 🇫🇷 France | blue, white, red |
  | English (and all other languages) | 🇬🇧 United Kingdom | red, white, blue |

### Planned

- Charge history and session replay
- Home screen widgets
- Always-on charging screen

## Requirements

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

### Install on a phone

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

## Project structure

```
app/src/main/java/com/vloik/strummeter/
├── MainActivity.kt                  Entry point. Connects the screens, the ViewModels, and the language dialog.
├── alerts/                          Background battery checks while the phone charges.
│   ├── AlertRules.kt                Decides which alerts to send, and when to check again.
│   ├── AlertScheduler.kt            Plans the checks with WorkManager.
│   ├── BatteryAlertWorker.kt        One check: reads the battery, sends the alerts, plans the next check.
│   └── AlertNotifier.kt             Shows the notifications.
├── data/                            Reads the battery.
│   ├── BatteryReading.kt            One snapshot of the battery state.
│   ├── BatteryMath.kt               Fixes the unit and the sign of the current.
│   ├── ChargeTime.kt                Estimates the time to 80 % and 100 %.
│   ├── BatteryRepository.kt         Interface for the battery data.
│   ├── BatteryHealth.kt             Health values. Estimates the capacity and the health percent.
│   ├── BatteryHealthRepository.kt   Interface for the health data.
│   ├── AndroidBatteryRepository.kt  Android implementation of both interfaces.
│   ├── DesignCapacityRepository.kt  Saves the design capacity.
│   ├── AlertRepository.kt           Saves the alert settings and which alerts the app sent.
│   └── SettingsDataStore.kt         The one DataStore file for all settings.
├── language/                        In-app language selection.
│   ├── AppLanguage.kt               Available languages. Reads and applies the choice.
│   └── LanguageDialog.kt            The language dialog.
└── ui/
    ├── components/
    │   ├── Cards.kt                 Neon cards that all screens use.
    │   └── ScreenHeader.kt          Back arrow and title of a second-level screen.
    ├── theme/
    │   ├── FlagTheme.kt             Flag colors, and the flag for each language.
    │   └── Theme.kt                 Common colors. Applies the flag theme to Material.
    └── meter/                       The main screen.
        ├── MeterViewModel.kt        Keeps the latest reading and the graph history.
        ├── MeterScreen.kt           Screen layout.
        ├── MeterMenu.kt             The "more options" menu: health, alerts, language.
        ├── NeonGauge.kt             Round neon gauge.
        ├── LiveGraph.kt             Neon line graph.
        ├── CurrentFormat.kt         Formats the current with a sign.
        └── DurationText.kt          Formats an estimated time, for example "1 h 10 min".
    └── health/                      The battery health screen.
        ├── HealthViewModel.kt       Combines the health data and the design capacity.
        ├── HealthScreen.kt          Screen layout.
        ├── DesignCapacityDialog.kt  The dialog for the design capacity.
        └── CapacityInput.kt         Checks the text that the user types.
    └── alerts/                      The alerts settings screen.
        ├── AlertsViewModel.kt       Saves the settings. Starts or stops the checks.
        ├── AlertsRoute.kt           Asks for the notification permission.
        └── AlertsScreen.kt          Screen layout.
```

The app has three layers:

1. **Data** (`data/`) reads Android battery values and converts them.
2. **ViewModels** (`MeterViewModel`, `HealthViewModel`, `AlertsViewModel`) turn the data into the screen state.
3. **UI** (`ui/`) only draws the state.

## About the battery data

Android must report the current in microamps, with a positive value when the phone charges. Many phones do not follow this rule:

- Some phones report milliamps.
- Some phones flip the sign.

`BatteryMath.kt` corrects both problems. The values are estimates from the phone sensors. Use them to compare chargers and cables, not as laboratory measurements.

### Time to 80 % and 100 %

- The app reads the charge in the battery (`BATTERY_PROPERTY_CHARGE_COUNTER`). It divides this charge by the level to get the charge for each percent.
- It divides the missing charge by the average current of the last 30 seconds. The average keeps the estimate stable.
- Phones charge more slowly above about 80 %. So for 100 %, the app uses the estimate of Android first (Android 9+). If Android has no estimate, the app uses its own estimate, which is then too short.
- The app shows `—` when it has no estimate: the phone does not charge, the level is at the target already, or the phone does not report the charge.

### Battery health

- Android does not give the design capacity or the health percent to normal apps. So the user types the design capacity from the phone specifications.
- The estimated capacity is the charge in the battery divided by the level. At a low level, a small error in the level gives a large error in the capacity. So the app shows the capacity only from 20 %.
- Health = estimated capacity ÷ design capacity. A new battery can show more than 100 %.

### Alerts

- Android 8+ does not let a closed app get "charger connected" events. So the app uses WorkManager with a "charging" constraint. The system starts the check only while the phone charges, also after a restart of the phone.
- Each check plans the next one, near the time when the battery reaches the alert level (1 to 10 minutes later). So an alert can come 1 to 2 minutes late.
- Each alert comes one time. The level alert can come again after the level goes below the limit. The hot alert can come again after the battery cools down by 2 °C.
- On Android 13+, the app asks for the notification permission when the user turns on the alerts.
- To test the checks on an emulator without a wait, run the planned job now:

  ```bash
  adb shell dumpsys jobscheduler | grep 'JOB .*@com.vloik.strummeter/'   # the job ID is after "u0a…/"
  adb shell cmd jobscheduler run -f -n androidx.work.systemjobscheduler com.vloik.strummeter <job ID>
  ```

## Add a language

1. Create `app/src/main/res/values-xx/strings.xml`, where `xx` is the language code. Translate all strings from `values/strings.xml`.
2. Add the language to the `AppLanguage` enum in `language/AppLanguage.kt`.
3. Add a flag to `FlagTheme`, and connect it to the language in `flagThemeFor()` in `ui/theme/FlagTheme.kt`.

The build makes the Android 13+ language list automatically from the `values-xx` folders.

## License

Copyright 2026 Vadym Loik

Strum Meter is licensed under the [Apache License 2.0](LICENSE).
