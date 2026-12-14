# Empties Counter (Android)

A small native Android app for tallying water-bottle empties by type, using quantity entry or push-to-talk voice entry.

## Included bottle counters
- Primo — 5 gallon
- Pure Life — 5 gallon
- Ozarka — 5 gallon
- Ozarka — 3 gallon
- Mountain Valley — 2.5 gallon
- Mountain Valley — 5 gallon

## Features
- Enter a pickup quantity for each bottle type and tap Add.
- Tap Push to Talk and say a quantity plus bottle type (for example, “Add five Primo”). The app asks for confirmation before adding.
- Running daily total and per-type subtotals.
- Daily History stores the date and total when you reset, and automatically archives the previous day's count when the date changes.
- Reset All saves today's total to history before clearing the current counters.
- Counts and history are stored locally on the device.

## Build and install
1. Install Android Studio on a computer.
2. Extract this ZIP file.
3. In Android Studio, choose **Open** and select the extracted `EmptiesCounter` folder.
4. Allow Android Studio to sync the Gradle project and install any requested Android SDK components.
5. Connect your Android phone with USB debugging enabled, or use an Android emulator.
6. Press **Run** in Android Studio to install the app.
7. Allow microphone/speech access when prompted. Voice recognition is provided by the Android speech-recognition service on the phone; availability and offline support depend on the device and its installed speech service. Manual quantity entry does not require speech recognition.

To create an APK in Android Studio, choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The APK is normally placed under `app/build/outputs/apk/debug/`.

## Notes
- This is the Android Studio source project, not a prebuilt APK. An Android SDK/Gradle build environment is required to produce an installable APK.
- Daily history stores one combined total per calendar date, not individual stop records.
- Resetting more than once on the same date adds each saved batch to that date's history total.
