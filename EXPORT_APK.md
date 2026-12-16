# Vesper IDE — Android APK Build & Export Guide

## Prerequisites
- JDK 17+ and Android SDK (API 36)
- Gradle wrapper (`./gradlew`)

## Build & Export to `./repo/vesper-ide.apk`

Run the included packaging script from the project root:

```bash
chmod +x scripts/build-apk.sh
./scripts/build-apk.sh debug
```

For a release build (when signing env vars `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` are configured):

```bash
./scripts/build-apk.sh release
```

Both commands compile the Android project and place the output APK at:

```
./repo/vesper-ide.apk
```
