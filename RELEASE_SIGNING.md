# Release Signing & Build Guide (ماشین حساب - com.navora.calculator)

This project is pre-configured for generating signed release **APKs** and **Android App Bundles (AAB)** without hardcoding passwords or using fake certificates.

## 1. Generate a Secure Release Keystore

Run the following `keytool` command on your local machine to create a private upload/release keystore (keep this file safe and never commit it to version control):

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias upload
```

You will be prompted to enter a keystore password, key password, and certificate details.

## 2. Configure Signing Environment Variables

The `app/build.gradle.kts` `release` signing config reads credentials from environment variables:

- `KEYSTORE_PATH`: Absolute or project-relative path to your `.jks` keystore file (defaults to `${rootDir}/my-upload-key.jks`).
- `STORE_PASSWORD`: Your keystore password.
- `KEY_PASSWORD`: Your key password for alias `upload`.

Example (Linux/macOS):

```bash
export KEYSTORE_PATH="/path/to/my-upload-key.jks"
export STORE_PASSWORD="your-strong-store-password"
export KEY_PASSWORD="your-strong-key-password"
```

## 3. Build Signed Release APK or AAB

- **Signed Android App Bundle (.aab) for Google Play:**
  ```bash
  ./gradlew bundleRelease
  ```
  Output: `app/build/outputs/bundle/release/app-release.aab`

- **Signed Release APK (.apk):**
  ```bash
  ./gradlew assembleRelease
  ```
  Output: `app/build/outputs/apk/release/app-release.apk`
