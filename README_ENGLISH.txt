Brevo Mobile RP Android launcher

The launcher home, loading, settings, and in-game interfaces are branded for
Brevo Mobile RP. The configured game server is `188.127.241.74:2924`.

The game cache is downloaded as one Google Drive ZIP. The archive is about
1.99 GB and expands to roughly 6.38 GB; reserve at least 9 GB of free device
storage during installation.

Build the `app` module in Android Studio using JDK 17+ and Android SDK Platform
36, or run `./gradlew assembleDebug`. The debug APK is written to
`app/build/outputs/apk/debug/app-debug.apk`. A release signing key is not
included; configure your own key before distributing a release build.
