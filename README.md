# Brevo Mobile RP Android Launcher

This Android launcher is branded for Brevo Mobile RP. Its configured server is
`188.127.241.74:2924`; the game cache is downloaded from the Google Drive archive
configured in `app/src/main/java/com/bkuzn/launcher/activity/LoaderActivity.java`.

## Build a debug APK

Requirements: JDK 17 or newer and Android SDK Platform 36.

```sh
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The source
does not include a release signing key; configure your own signing credentials
before distributing a release build.

The initial game-cache download is about 1.99 GB and expands to roughly 6.38 GB.
Keep at least 9 GB free on the device while installing.