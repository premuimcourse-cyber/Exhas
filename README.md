# Exhas – Xtream Codes IPTV Player (Android)

Kotlin + Jetpack Compose + Media3 ExoPlayer. Login: Xtream Codes only.
Sections: Live TV, Movies, Series, Catch-up, Favorites, Settings.

## Get the APK

**Option A – Android Studio**
1. Open this folder in Android Studio (Koala or newer), let Gradle sync.
2. Build > Build Bundle(s) / APK(s) > Build APK(s).
3. APK: app/build/outputs/apk/debug/app-debug.apk

**Option B – GitHub Actions (no install)**
1. Create a GitHub repo and push this folder.
2. Open the Actions tab > "Build Exhas APK" > Run workflow.
3. Download the `Exhas-APK` artifact (contains app-debug.apk).

**Option C – command line** (JDK 17 + Android SDK): `./gradlew assembleDebug`

Install the debug APK on your phone (allow "install unknown apps").
