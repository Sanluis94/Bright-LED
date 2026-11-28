# Bright LED

An Android survival game with touch controls and optional ambient-light input. Use the on-screen joystick to move and tap outside it to cast a projectile. Where an ambient-light sensor is available, its readings influence the player's light mechanic; without one the game uses the low-light state.

## Build and test

Open the repository in Android Studio with Android SDK Platform 33 and a Gradle 7.5-compatible runtime (JDK 11 is recommended for this project). On Windows, run:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

On Linux or macOS, run `bash gradlew testDebugUnitTest assembleDebug`.

### Device smoke test

- Start a game, move with one finger, then use another finger to cast. Movement should still track the joystick finger.
- Return to the home screen and reopen the game. Movement should not remain stuck and the timer should not count time spent in the background.
- Play on an emulator with no ambient-light sensor and verify the game still starts.
- Let the player lose all health and verify the game-over screen appears and the timer stops.
