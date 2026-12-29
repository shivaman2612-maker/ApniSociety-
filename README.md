# Apni Society

**Aapki Society, Aapka Digital Management.**

A modern, Material Design 3 Android application built with Kotlin, Jetpack Compose, and Firebase Firestore for Indian housing societies, apartments, and residential complexes.

---

## Key Features

- **Google Sign-In & Role-Based Access**
  - Clean **Login / Sign Up** flow powered by Google Sign-In via Jetpack `CredentialManager`.
  - No OTP login and no demo/seed data.
  - Create a new society as **Admin** (generates a unique shareable **Society Join Code**) or join an existing society as a **Resident** or **Security Guard**.
- **Admin Dashboard**
  - Live statistics: total flats, occupied flats, total residents, and pending dues.
  - Shareable Society Join Code card with one-tap copy.
  - Real monthly collection chart built strictly from Admin-marked **Paid** dues.
  - Manage residents directory, staff roster & duty toggles, amenities/facilities, booking approvals, complaints queue, and society notices.
- **Resident Dashboard**
  - **Dues-Only Maintenance View** (read-only for residents — no online payment gateway).
  - Pre-approve guests, deliveries, and cabs with instant **QR Gate Passes** and alphanumeric pass codes (`GP-XXXX`).
  - Raise complaints with a 4-stage tracking timeline and optional photo attachment (zero-permission Android Photo Picker).
  - Book society amenities, view digital notice board, manage family members & vehicles, and call standard emergency helplines (`100` / `101` / `108`).
- **Security Guard Console**
  - Large, high-contrast quick entry buttons: **New Visitor**, **Delivery Entry**, **Cab Entry**, and **Visitor Exit**.
  - Verify resident QR Gate Pass codes at the gate.
  - Track pending approvals, currently inside visitors, and gate history.
- **Dues-Only Workflow**
  - Residents view monthly maintenance dues and breakdowns read-only.
  - **Only the Society Admin** can add dues and update payment status (`PENDING`, `PAID`, `OVERDUE`) with optional receipt reference and note — enforced both in the UI and in `firestore.rules`.
- **Personalization**
  - Full **Dark Mode** (Night Navy) toggle.
  - Instant **Language** switch (English / Hinglish).
  - Adaptive layout with bottom navigation bar on phones and navigation rail on large screens (`>= 840.dp`).

---

## Brand Palette

| Role | Color | Hex |
| --- | --- | --- |
| Primary | Deep Navy | `#0E2855` |
| Secondary | Emerald Green | `#0A8754` |
| Accent / Warning | Saffron | `#EE7B1A` |
| Logo Backdrop | Warm Cream | `#FAF8F3` |

---

## Tech Stack

- **Language:** Kotlin (`2.4.21`)
- **UI:** Jetpack Compose + Material Design 3 + Coil (`2.7.0`)
- **Architecture:** MVVM with `ViewModel`, Kotlin Coroutines, and `StateFlow`
- **Backend:** Firebase Firestore & Firebase Authentication (Google Sign-In via `CredentialManager`)
- **Preferences:** Jetpack DataStore Preferences
- **Build:** Gradle (`9.3.1`, Kotlin DSL), AGP (`9.1.1`)
- **Application ID:** `com.aistudio.apnisociety.krtvnm` (`minSdk = 24`, `targetSdk = 37`, `versionName = "1.0"`)

---

## Project Structure

```text
├── app/
│   ├── google-services.json          # Firebase configuration
│   └── src/main/
│       ├── java/com/example/
│       │   ├── data/
│       │   │   ├── local/            # DataStore UI preferences
│       │   │   ├── model/            # Domain & Firestore models
│       │   │   ├── remote/           # Firestore error handling
│       │   │   └── repository/       # Live Firestore repository
│       │   ├── ui/
│       │   │   ├── auth/             # Credential Manager Google Sign-In helper
│       │   │   ├── components/       # Cards, charts, top bar, QR pass & dues sheets
│       │   │   ├── screens/          # Splash, Onboarding, Auth, Admin, Resident, Guard, Profile
│       │   │   ├── theme/            # M3 colors, typography, bundled fonts, localization
│       │   │   ├── ApniSocietyApp.kt
│       │   │   └── SocietyViewModel.kt
│       │   └── util/                 # INR formatting, date helpers, pass code generator
│       └── res/                      # Drawables, adaptive launcher icon, strings, themes
├── firestore.rules                   # Zero-trust Firestore security rules
├── firestore.test.js                 # Local Firestore emulator security rules tests
├── firebase-blueprint.json           # Firestore schema blueprint
├── firebase.json                     # Firebase emulator configuration
└── .github/workflows/
    └── android-debug-release.yml     # Builds Debug APK & publishes GitHub Release
```

---

## Build Locally

1. Ensure JDK 21 and the Android SDK (API 37) are installed.
2. Decode the debug keystore (so Google Sign-In SHA-1 matches your Firebase project):
   ```bash
   base64 -d debug.keystore.base64 > debug.keystore
   ```
3. Build the debug APK:
   ```bash
   chmod +x ./gradlew
   ./gradlew :app:assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`

---

## GitHub Debug APK Release Workflow

This repository includes `.github/workflows/android-debug-release.yml`, which automatically:

1. Decodes `debug.keystore.base64` into `debug.keystore`.
2. Builds `apni-society-v1.0-debug.apk` via `./gradlew :app:assembleDebug`.
3. Uploads the APK as a workflow artifact.
4. Creates/updates a **GitHub Release** (`v1.0.0` or the pushed `v*` tag) with the debug APK attached.

To trigger a release manually from GitHub:
1. Open the **Actions** tab in your repository.
2. Select **Build & Release Debug APK**.
3. Click **Run workflow**.

Or push a version tag:
```bash
git tag v1.0.0
git push origin v1.0.0
```

> **Note:** For Google Play Store distribution, generate a signed **release** APK/AAB using your own upload keystore (or via AI Studio's export/build menu).

---

## Firestore Rules Testing

To verify the zero-trust security rules locally with the Firebase Emulator:

```bash
firebase emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"
```
