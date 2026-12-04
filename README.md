# PowerMesh

An open-source, local-first battery monitoring application for Android.

PowerMesh aims to make battery information accessible,
transparent, and independent of proprietary ecosystems.

## Features

- Real-time local battery monitoring
- Battery level and charging status
- Battery voltage and temperature
- Device information
- English and Traditional Chinese
- Fully offline operation
- No Google Play Services required
- No Internet permission

## Requirements

- Android 8.0 (API 26) or later

## Privacy

PowerMesh v0.1.0 monitors battery information locally.

It does not require an account, a remote server,
or an Internet connection.

## Build from Source

Requirements:

- Android SDK 37
- Compatible JDK and Android Gradle Plugin environment

Build the debug APK:

    ./gradlew :app:assembleDebug

Build the unsigned release APK:

    ./gradlew :app:assembleRelease

## Technology Stack

- Kotlin
- Jetpack Compose
- Material 3
- AndroidX
- MVVM

## Roadmap

PowerMesh is developed incrementally.

Future development may include:

- Self-hosted server integration
- Cross-device battery monitoring
- Customizable dashboards
- Background monitoring
- Battery alerts
- Wear OS support
- Developer tools
- External device integration

## 繁體中文

PowerMesh 是一款開源、以本機優先為設計理念的
Android 電量監測應用程式。

目前版本提供本機電量、充電狀態、電壓、
溫度及裝置資訊，支援英文與繁體中文。

不需要 Google Play Services、使用者帳號、
網路連線或遠端伺服器。

未來將逐步加入跨裝置電量監測與自架伺服器支援。

## Development Philosophy

Software should be accessible to everyone,
and understandable to those who are curious.

Build a small but complete product first,
then expand it incrementally.

## License

PowerMesh is licensed under the
GNU General Public License v3.0 only (GPL-3.0-only).

See [LICENSE](LICENSE) for details.
