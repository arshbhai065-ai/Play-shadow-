# Shadowplay Roleplay - ProGuard/R8 rules (minify is currently disabled)
-keepattributes *Annotation*
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.bkuzn.** { *; }
-dontwarn org.**
-dontwarn javax.**
