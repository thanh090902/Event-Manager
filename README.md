# COMP1786 – Mobile Application Design and Development

Thanh Thai · GCS220179

| Folder | What it is | Language |
| --- | --- | --- |
| `app/` (Gradle project at the root) | **Event Manager** – Android admin app, coursework features a) to f) | Java |
| `hybrid/event-finder/` | **Event Finder** – cross-platform user app, features g) and h) | React Native (JavaScript, Expo) |
| `BMICalculator/` | Logbook Exercise 1 – BMI Calculator | Java |
| `docs/` | Report and logbook PDFs, coursework specifications | – |

Logbook Exercises 2 and 3 are earlier versions of the admin app:
Exercise 2 is commit `214d2c0`, Exercise 3 is commit `7eb83ee`.

## Event Manager (admin app)

Requirements: Android Studio, JDK 17, an emulator or phone with Android 7.0 (API 24) or later.

1. Open the repository root folder in Android Studio.
2. Wait for Gradle sync, then run the `app` configuration.

From the command line:

    ./gradlew installDebug      # build and install
    ./gradlew test              # JUnit tests for the validators

The Firebase Realtime Database URL is in `app/src/main/res/values/cloud_config.xml`.

## Event Finder (user app)

Requirements: Node.js 20 or later, JDK 17, the Android SDK and a running emulator or phone.

    cd hybrid/event-finder
    npm install
    npx expo run:android        # build, install and start the Metro bundler
    npm test                    # Jest tests

The app reads the events uploaded by the admin app, so upload from Event Manager first.
More detail is in `hybrid/event-finder/README.md`.

## BMI Calculator (logbook Exercise 1)

Open the `BMICalculator/` folder in Android Studio and run the `app` configuration.
