# 🔐 ClueGuard

**An offline password manager for Android and iOS, built with Kotlin Multiplatform and Compose Multiplatform.**

> **Security notice:** ClueGuard is a work in progress and has not been independently audited. iOS encryption has not yet been verified at runtime. Do not store real passwords in it yet.

## ✨ Features

* Add, view, edit and delete credentials
* Passwords encrypted before they are stored
* Password generator (cryptographically secure random) and strength indicator
* App lock with a PIN and optional biometrics
* Password-protected encrypted backup and restore
* Clipboard auto-clear after 60 seconds (best effort)
* Themes and colors
* 12 languages: English, Arabic, Spanish, French, German, Italian, Russian, Portuguese, Turkish, Chinese, Japanese, Hindi, plus the system default

## 📱 Platform status

| Area | Android | iOS |
|---|---|---|
| Builds in CI | ✅ | ✅ |
| Password encryption | AES-256-GCM, Android Keystore | ECIES (P-256, AES-GCM), Keychain / Secure Enclave. ⚠️ Not verified at runtime |
| App lock | PIN, biometrics | PIN, Face ID / Touch ID. ⚠️ Not verified at runtime |
| Encrypted backup format | ✅ | ✅ (cross-platform test vector) |
| Vault excluded from system backup | ✅ | ✅ Not verified at runtime |
| Screenshot protection | ⏳ TODO | ⏳ TODO (app switcher overlay) |

## 🔒 How data is protected

* Only the **password** field is encrypted. Platform names and usernames are stored unencrypted in the app's private storage.
* The PIN is never stored; only a salted PBKDF2 hash.
* Backup files are encrypted with a key derived from your backup password (PBKDF2-HMAC-SHA256, AES-CBC, HMAC-SHA256). A forgotten backup password cannot be recovered.
* The app requests no internet permission on Android.

## 🛠️ Tech stack

Kotlin Multiplatform, Compose Multiplatform, Room 3 with bundled SQLite, Navigation 3, Kotlin Coroutines, AndroidX Biometric, Android Keystore, Apple Security / LocalAuthentication / CommonCrypto.

## 📂 Project structure

```text
ClueGuard/
├── androidApp/        # Android entry point
├── iosApp/            # iOS entry point (Xcode project)
└── shared/src/
    ├── commonMain/    # Shared UI, logic, data and string resources
    ├── androidMain/   # Android implementations
    ├── iosMain/       # iOS implementations
    ├── commonTest/
    ├── androidHostTest/
    └── iosTest/
```

## 🚀 Getting started

**Android** (Android Studio, JDK 21):

```bash
./gradlew :androidApp:assembleDebug
./gradlew :shared:testAndroidHostTest
```

**iOS** (macOS with Xcode, deployment target iOS 18.2): open `iosApp/iosApp.xcodeproj`, choose a simulator and run.

CI (`.github/workflows/build-check.yml`) builds and tests both platforms.

## 🗺️ Roadmap

* [ ] Verify iOS encryption, app lock and backup at runtime
* [ ] Run the iOS Keychain tests inside an app host
* [ ] Screenshot protection
* [ ] Enable R8 for release builds
* [ ] Stronger minimum backup password and PIN
* [ ] Database migrations before the first release
* [ ] Search and organization

## ⚠️ Disclaimer

ClueGuard is an educational and development project. Use it at your own risk.

## [📄 License](LICENSE.md)