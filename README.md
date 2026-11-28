# Bright LED

Bright LED is an Android survival game and a tutorial for introductory electronics. Move with the joystick and tap elsewhere to cast a projectile. A second finger can cast without interrupting movement. Ambient light adjusts the player's light radius on supported devices; without a light sensor, the game uses its low-light radius.

When a round ends, its summary offers **Play again** and **Return to menu**. Android Back also returns from a running round to the menu. The tutorial remains available from the start screen.

## Build

Open the project in Android Studio, install **Android SDK Platform 33**, and use **JDK 11** with the bundled Gradle 7.5 wrapper. Android Studio creates the machine-specific `local.properties`; a command-line setup can use the `ANDROID_HOME` environment variable.

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

On Linux/macOS, use `bash gradlew testDebugUnitTest lintDebug assembleDebug`. The debug APK is built under `app/build/outputs/apk/debug/`. This branch is for review, not a signed store release; signing credentials do not belong in Git.

## Device smoke test

- Launch the tutorial from the menu, navigate back, and start a round.
- On two landscape screen sizes, check that the joystick stays visible and the camera centers on the player.
- Hold the joystick with one finger and tap elsewhere with another; movement should continue while casting.
- Background the app, then return. The joystick must reset and simulation time must not include time in the background.
- Lose all health. The end screen must be readable with larger text and native buttons must be focusable. Restart and verify that time and enemy countdown reset.
- Verify the low-light fallback on an emulator without a light sensor, then test ambient-light response on physical hardware if available.
