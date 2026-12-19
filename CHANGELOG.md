# Changelog

## 1.1.0

- The graphs have a scale: grid lines with values (for example 0 W, 10 W, 20 W) and time labels
  ("−60 s", "−30 s", "now" on the charging page; the clock times in a session).
- The level graph of a session always goes from 0 % to 100 %.
- The points of a session graph are at their real time.

## 1.0.0

The first release.

### Live charging data

- A neon gauge with the charging power in watts.
- Current, voltage, temperature, and battery level. The current has a minus sign when the phone discharges.
- The charging state and the power source (charger, USB, wireless, dock).
- A graph of the power for the last minute.
- The estimated time to 80 % and until full. "Full" follows the charge limit of the phone, for example 80 %.
- A two-column layout in landscape.

### Battery health

- The health status, the estimated capacity, the charge cycles (Android 14+), and the battery technology.
- Type the design capacity from the phone specifications to see the health in percent. A tap on the health card opens the input. The input shows how to find the value, and five popular phones with their capacities.

### Alerts

- A notification when the battery reaches a level (50–100 %), and when it gets hot while it charges (35–50 °C).
- The app checks the battery in the background while the phone charges, also when the app is closed.

### Charge history

- The charging sessions of the last 90 days: the levels, the duration, the charged mAh, and the maximum power.
- Power and level graphs for each session.

### Pages

- Four pages: Charging, History, Battery, and Settings. Swipe left or right, or tap a dot at the top.
- Back goes to the first page. A charging session opens on top of the history, and Back returns to the history.

### Languages and themes

- English, Ukrainian, and French. Select the language on the Settings page, or follow the phone language.
- The neon colors come from the flag of the language.

### Known limits

- The values come from the phone sensors. Some phones report them in a different unit or with a different sign.
  The app corrects the known cases, but the values are estimates.
- An alert can come 1 to 2 minutes late.
