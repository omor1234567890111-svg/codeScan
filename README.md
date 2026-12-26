# File Scanner App

**Intelligent Code & File Analyzer** for Android

A premium Material 3 dark-themed Android application that analyzes any code or file and explains:
- What language it is
- What the file is for / which tool it belongs to
- Code structure (classes, functions, imports)
- Detailed breakdown
- Overall explanation of the purpose

## Features

- **Paste Code** tab – paste any code directly into a terminal-style editor
- **Select File** tab – pick any file from your device
- **Smart Scan** – detects language, purpose, structure, and generates a clear report
- Supports: Kotlin, Java, Python, JavaScript, TypeScript, C/C++, HTML, CSS, JSON, XML, SQL, Shell, Go, Rust, Swift, Dart, PHP, Ruby and more
- Beautiful modern premium UI (Material Design 3)

## How to open in Android Studio

1. Unzip the `FileScannerApp.zip`
2. Open **Android Studio**
3. **File → Open** → select the `FileScannerApp` folder
4. Wait for Gradle Sync to finish
5. If asked, let Android Studio install missing SDK / build tools
6. Click **Run** (green play button) or **Build → Build Bundle(s) / APK(s) → Build APK(s)**

## Requirements

- Android Studio Hedgehog / Iguana / Ladybug or newer recommended
- minSdk 26 (Android 8.0+)
- Target / Compile SDK 34
- JDK 17

## Project Structure

```
FileScannerApp/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/filescanner/
│       │   ├── MainActivity.kt
│       │   └── CodeAnalyzer.kt
│       └── res/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Notes

- Analysis is performed **locally** on device (no internet / API key required).
- For even smarter AI-level explanations you can later integrate Gemini / OpenAI API inside `CodeAnalyzer.kt`.
- Launcher icons use adaptive icon (vector). On very old devices you may want to generate PNG mipmaps via Android Studio → Image Asset.

Enjoy scanning! 🚀
