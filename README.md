# AASHIR DIGITAL UNIVERSE — Android app

Native Kotlin + Jetpack Compose (Material 3) app showcasing all 21 repositories of github.com/Aashir-Rajpoot.
Project data is bundled (works offline); GitHub's public API adds live details and APK-release discovery with a 6-hour cache and rate-limit handling.

## Build the APK (recommended: GitHub Actions)
1. Create a new GitHub repo, upload this folder's contents (including `.github/`).
2. Open **Actions → Android CI → Run workflow** (or push to `main`).
3. Download **AashirDigitalUniverse-apks** from the run's Artifacts → install `AashirDigitalUniverse-debug.apk`.

## Signed release APK
Generate a keystore locally (never commit it), then add repo **Secrets**:
`KEYSTORE_BASE64` (`base64 -w0 release.jks`), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
Without these secrets the workflow builds only the debug APK.

## Publish a GitHub Release
`git tag v1.0.0 && git push origin v1.0.0` — the workflow attaches the APK(s) to a Release.

## Local build
Android Studio (Koala+) → Open this folder → Sync → Run. CLI: Gradle 8.9 + JDK 17 + Android SDK 34: `gradle :app:assembleDebug`.
Tests: `gradle :app:testDebugUnitTest`; emulator test: `gradle :app:connectedDebugAndroidTest`.

## Security
HTTPS only (cleartext disabled), links open only for github.com / *.github.io, downloads accepted only for
`github.com/Aashir-Rajpoot/<known repo>/releases/download/**/*.apk`, permissions: INTERNET, ACCESS_NETWORK_STATE
(+ WRITE_EXTERNAL_STORAGE on Android 8–9 only). No secrets in the repo.
