# Developer & Release Keystore Setup

## 1. Local Development

1. Install **Android Studio** (or JDK 25 + Android SDK Platform 36/37 & `platform-tools`).
2. Open this repository (`bella-desk-buddy`).
3. *(Optional for debug builds only)* Copy `.env.example` or create `local.properties` (never commit either) with:
   ```properties
   GEMINI_API_KEY=your_key_here
   GROQ_API_KEY=your_key_here
   ```
   In normal use, enter both keys inside the app (**Settings → API Keys**), where they are sealed with the phone's Android Keystore.
4. Build & test locally:
   ```powershell
   .\gradlew.bat testDebugUnitTest assembleDebug lintDebug
   ```

## 2. Generate & Back Up Your Fixed Release Keystore (Once)

GitHub Actions uses **one fixed signing keystore** so future release APKs install cleanly over older versions without losing Bella's Room database or Keystore-encrypted settings.

Run this **once** on your PC (requires JDK `keytool`):

```powershell
keytool -genkeypair -v `
  -keystore bella-release.jks `
  -alias bella `
  -keyalg RSA -keysize 2048 -validity 10000
```

- Choose strong passwords for the keystore and key alias (`bella`).
- **Back up `bella-release.jks` and both passwords immediately** in a password manager + offline encrypted drive. **Never commit `bella-release.jks` to Git.**

Convert the keystore to a single-line Base64 string for GitHub Actions:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("bella-release.jks")) | Set-Clipboard
```

## 3. Add GitHub Actions Secrets

In your GitHub repo **Settings → Secrets and variables → Actions → New repository secret**, add:

| Secret Name | Value |
|---|---|
| `BELLA_KEYSTORE_BASE64` | Base64 output from the command above |
| `BELLA_KEYSTORE_PASSWORD` | Your keystore password |
| `BELLA_KEY_ALIAS` | `bella` |
| `BELLA_KEY_PASSWORD` | Your key password |

## 4. Releasing a New Version

1. Increment `versionCode` by `1` and update `versionName` in `app/build.gradle.kts`.
2. Commit and tag:
   ```powershell
   git tag v0.1.0
   git push origin main --tags
   ```
3. GitHub Actions builds and signs `bella-<version>-universal.apk` and attaches it to the release.
