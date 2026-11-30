# Silver Calculator

A modern, offline-first native Android calculator built with **Kotlin** and **Jetpack Compose**.

## Features
- **100% Offline**: No internet permission, no ads, no tracking.
- **Core Operations**: Addition (`+`), subtraction (`-`), multiplication (`×`), division (`÷`), percentages (`%`), decimals (`.`), and negative numbers (`+/-`).
- **Precision Engine**: `BigDecimal`-backed evaluation prevents floating-point drift (e.g., `0.1 + 0.2 = 0.3`).
- **Clear & Delete**: `AC` to clear and `DEL` (`⌫`) for single-character backspace.
- **Calculation History**: Tap the history icon to view past calculations or reuse any previous result.
- **Dark & Light Themes**: Metallic silver palette with one-tap dark/light theme switching.
- **Custom Adaptive Icon**: Brushed-silver calculator icon for modern Android launchers (tested for Samsung Galaxy S22 Ultra and Android 7.0+ devices).

---

## Install on Your Android Phone

1. Open this GitHub repository on your Android phone.
2. Tap **Releases** (or go to the latest release).
3. Download **`Silver-Calculator.apk`**.
4. Open the downloaded `.apk` file.
5. If prompted, tap **Settings** and enable **Install unknown apps** for your browser or file manager, then tap **Install**.

---

## Building From Source

### Requirements
- JDK 17
- Android SDK (API 35)
- Gradle 8.x (or Android Studio)

### Local Build & Tests
```powershell
gradle testDebugUnitTest
gradle assembleRelease
```

### Release Signing (Private Credentials)
Create a gitignored `keystore.properties` in the project root:
```properties
storeFile=silver-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=silver
keyPassword=YOUR_KEY_PASSWORD
```
Never commit `keystore.properties` or `.jks` files to Git.
