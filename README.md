# FocusPact (Android) 📵🤝

**FocusPact** is a social screen time accountability app that turns productivity into a team effort. Unlike traditional app blockers that are easy to ignore, FocusPact requires your friends to "vouch" for you before you can unlock restricted apps.

## 🌟 Key Features

- **Social App Blocking**: Set daily limits on distracting apps. Once hit, you must request more time from your "Circle."
- **The Walk of Shame**: A real-time feed showing every time a member of your circle hits their limit or tries to bypass the lock.
- **Proof-of-Focus**: Requesting extra time requires a photo and a justification message—your friends vote live on whether your reason is valid.
- **Tamper Detection**: If you disable permissions or force-stop the app to cheat, your friends receive an immediate alert.
- **Competitive Leaderboards**: Rank against your friends based on discipline and time saved.

## 🛠 Tech Stack

- **UI**: Jetpack Compose (Modern, declarative UI)
- **DI**: Hilt (Dependency Injection)
- **Local DB**: Room (Offline queueing and caching)
- **Networking**: Retrofit + OKHttp + Socket.io (Real-time updates)
- **Background**: Foreground Services + WorkManager (Persistent monitoring)
- **Auth**: Supabase Auth
- **Push Notifications**: Firebase Cloud Messaging (FCM)

---

## 🚀 Getting Started

### 1. Firebase Setup (FCM)
1. Add a project in the [Firebase Console](https://console.firebase.google.com/).
2. Add an Android app with package `com.vouch.app`.
3. Download `google-services.json` and place it in the `app/` directory.

### 2. Backend Connection
Open `app/build.gradle.kts` and update the `BASE_URL` to point to your hosted backend (e.g., Railway) or your local development IP:
```kotlin
buildConfigField("String", "BASE_URL", "\"http://YOUR_IP_ADDRESS:3000\"")
```

### 3. Build & Install
Connect your device and run:
```bash
./gradlew installDebug
```

---

## 🛡 Mandatory Permissions

To function correctly, FocusPact requires:
1. **Usage Access**: To track time spent in apps like Instagram or YouTube.
2. **Accessibility Service**: To trigger the lock screen overlay instantly.
3. **Overlay (Appear on top)**: Fallback blocking mechanism for Samsung/Android 13+ devices.
4. **Notifications**: To receive "Unlock Approved" signals from your friends.

---

## 📲 Sharing with Friends

Since this app is built for direct social accountability, you can share the APK directly:
1. Generate a signed APK: `Build > Generate Signed Bundle / APK` in Android Studio.
2. Send the `.apk` file to your friends via WhatsApp, Telegram, or Drive.
3. Instruct them to enable **"Install from unknown sources"** in their phone settings to install.

---

## 🏗 Project Structure

```
app/src/main/java/com/vouch/app/
├── VouchApp.kt              — Firebase & Channel Initialization
├── MainActivity.kt          — Navigation Host & FCM Sync
├── core/
│   ├── network/             — API Service & Interceptors
│   ├── service/             — Usage Monitor, Blocker, & FCM Services
│   └── utils/               — Permission Helpers
└── ui/
    ├── screens/
    │   ├── home/            — Dashboard & Limits Summary
    │   ├── unlock/          — The Block Screen & Request Form
    │   └── feed/            — The "Walk of Shame" History
    └── theme/               — Vouch Brand Design System
```
