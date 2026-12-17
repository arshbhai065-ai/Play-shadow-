Brevo Mobile RP Android Studio build guide

Requirements:
- Android Studio with JDK 17 or newer.
- Android SDK Platform 36 (the project compiles against API 36 and targets 35).
- Internet access for the first Gradle dependency sync.

Open the folder containing `settings.gradle` in Android Studio and allow Gradle
sync to finish. Select the `app` module and build the debug APK with:

    ./gradlew assembleDebug

The output is `app/build/outputs/apk/debug/app-debug.apk`. On Windows use
`gradlew.bat assembleDebug`.

The launcher is configured for server `188.127.241.74:2924`. On first install,
it downloads the game cache ZIP from the Google Drive ID configured in
`LoaderActivity`. The archive is about 1.99 GB and expands to roughly 6.38 GB;
allow at least 9 GB free space on the device.

The project intentionally does not include a release signing key. Debug builds
use Android's debug signing; configure your own key before producing a
distributable release build. Native game libraries are provided for arm64-v8a
and armeabi-v7a.
