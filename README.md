# Vouch Android

Native Android app for **Vouch** — the social screen time accountability app.
Stack: Kotlin + Jetpack Compose + Hilt + Room + Retrofit + Socket.io + CameraX

---

## Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android device or emulator running API 26+ (Android 8.0+)
- Backend running (see vouch-backend README)

---

## 1. Setup google-services.json (for FCM)

1. Go to Firebase Console → your project → Project Settings → Your Apps
2. Add an Android app with package `com.vouch.app`
3. Download `google-services.json`
4. Place it in `vouch-android/app/` folder

> ⚠️ Without this file, the build will fail. FCM needs it even if you don't use Firestore/Analytics.

---

## 2. Set your Backend URL

Open `app/build.gradle.kts` and update the release URL:
```kotlin
buildConfigField("String", "BASE_URL", "\"https://your-railway-app.railway.app\"")
```

For debug on **emulator**: `http://10.0.2.2:3000` (already set)
For debug on **real device over USB**: use your computer's local IP (e.g., `http://192.168.1.100:3000`)

---

## 3. Set up Supabase Auth for Android

In `AppModule.kt` or a separate Hilt module, create the Supabase client:

```kotlin
@Provides @Singleton
fun provideSupabaseClient(): SupabaseClient = createSupabaseClient(
    supabaseUrl = "https://your-project.supabase.co",
    supabaseKey = "your-anon-key"
) {
    install(Auth)
}

@Provides @Singleton
fun provideAuth(client: SupabaseClient): Auth = client.auth
```

---

## 4. Build & Run

```bash
# Open Android Studio → Open → select vouch-android folder
# Or via command line:
./gradlew assembleDebug        # Build debug APK
./gradlew installDebug         # Build and install on connected device
./gradlew assembleRelease      # Build release APK (requires signing config)
```

APK output location: `app/build/outputs/apk/debug/app-debug.apk`

---

## 5. Required User Permissions Flow

When a user opens Vouch for the first time, they must grant:

1. **Usage Access** — Settings → Apps → Special App Access → Usage Access → Vouch
2. **Accessibility** — Settings → Accessibility → Installed Services → Vouch App Blocker
3. **Notifications** — Standard permission dialog on Android 13+
4. **Camera** — When taking the unlock request photo

The onboarding screen guides the user through all of these with plain language explanations.

---

## 6. How App Blocking Works

```
UsageMonitorService (foreground service, 30s interval)
    → reads UsageStatsManager for today's app usage
    → compares to limits fetched from backend
    → updates lockedApps set

BlockingAccessibilityService (always listening)
    → receives TYPE_WINDOW_STATE_CHANGED event
    → checks if new foreground app is in lockedApps
    → if yes → launches BlockScreen over the top

User taps "Request more time"
    → opens UnlockRequestScreen
    → takes photo + writes message
    → submits to backend

Backend notifies friends via FCM + Socket.io
    → friend votes approve/deny
    → backend sends FCM data message to device

FcmService receives unlock command
    → clears lockedApps
    → BlockingAccessibilityService stops blocking
```

---

## 7. Project Structure

```
app/src/main/java/com/vouch/app/
├── VouchApp.kt              — Application class, notification channels
├── MainActivity.kt          — Single activity host
├── core/
│   ├── network/             — Retrofit API client and service
│   ├── data/
│   │   ├── local/           — Room DB for offline queue
│   │   └── prefs/           — DataStore session manager
│   ├── di/                  — Hilt DI module
│   ├── service/             — Foreground services (usage monitor, blocking, FCM)
│   └── utils/               — Extensions and permission helpers
└── ui/
    ├── theme/               — Colors, typography, shapes
    ├── components/          — Reusable Compose components
    ├── navigation/          — NavGraph with all routes
    └── screens/             — All app screens with ViewModels
```

---

## 8. Sharing the APK

Since you're sharing with friends (no Play Store):
1. Build release: `./gradlew assembleRelease`
2. Sign the APK (Android Studio → Build → Generate Signed APK)
3. Share the `.apk` file via WhatsApp, Telegram, Google Drive etc.
4. Friends must enable "Install from unknown sources" in their phone settings
5. If sharing via link, they can download and tap to install directly
