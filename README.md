# ContextLock – Mobile Security Assignment 1

ContextLock is an Android application that demonstrates device-based login authentication using six conditions. All conditions must be met simultaneously when the user taps **Unlock**. The status indicators update in real time.

## Login conditions

| Condition | How to satisfy it | Android API |
|---|---|---|
| Battery password | Enter the current battery percentage (e.g., 73). | `ACTION_BATTERY_CHANGED` |
| Charging | Connect the device to a charger or powered USB cable. | `BatteryManager.EXTRA_PLUGGED` |
| Airplane mode | Enable airplane mode. | `Settings.Global.AIRPLANE_MODE_ON` |
| Dark mode | Enable dark mode in the system settings. | `Configuration.UI_MODE_NIGHT_MASK` |
| Media volume | Set the media volume to zero. | `AudioManager.STREAM_MUSIC` |
| Device orientation | Place the phone on a flat surface with its screen facing upward. | `SensorManager`, `TYPE_ACCELEROMETER` |

## How to run

1. Open the ContextLock folder in Android Studio and perform a Gradle sync.
2. Select an Android device or emulator with an accelerometer.
3. Click **Run** and satisfy all six conditions. The battery percentage may change while charging.
4. Tap **Unlock**. If all conditions are met, the application displays **Access granted**. If any condition is unmet, it displays **Access denied**.
5. Tap **Sign out** to reset the password field.

## Technical requirements

The project is written in Java and uses XML for the user interface.

- Android SDK 36.1
- Gradle 9.4.1
- JDK 17 or later
- Android 7.0 (API 24) or later

No special permissions or internet connection are required during use. This authentication mechanism is intended for educational demonstration.


## Demonstration video






[Download original MP4 (full quality)](https://github.com/Saleemtr/ContextLock/raw/refs/heads/main/ContextLock.mp4)



https://github.com/user-attachments/assets/38eb0806-a312-4bf5-92b2-b0afb0e4bb16

