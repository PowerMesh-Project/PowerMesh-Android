# PowerMesh Android

[繁體中文](README.md) | [English](README.en.md)

![License](https://img.shields.io/badge/License-GPL--3.0--only-blue)
![Platform](https://img.shields.io/badge/Platform-Android-green)
![Architecture](https://img.shields.io/badge/Architecture-GMS--free-green)

PowerMesh is a cross-platform battery monitoring system built around a self-hosted server. The Android client collects, synchronizes, and displays device battery information, allowing users to monitor their devices through their own infrastructure.

The project prioritizes user control, open-source software, and reduced reliance on proprietary services.

## Features

- **Device monitoring:** View battery levels, charging status, and available power information for local and remote devices.
- **Battery synchronization:** Send device telemetry to a self-hosted PowerMesh Server through an HTTP API.
- **Device management:** View device details and remove unwanted device records.
- **Meshtastic:** Read battery information from supported nodes over BLE (experimental).
- **Battery alerts:** Local and remote device alerts with configurable thresholds, comparison conditions, notification content, duplicate notification prevention, persistent rules, and stale remote data filtering.
- **Connection Logs:** HTTP API connection records, status codes, and request durations, with INFO, WARN, and ERROR filtering, copying, clearing, persistence, and automatic rotation.
- **Settings and About:** Configure the server URL, check connectivity, and view application version information.

## System Architecture

```mermaid
flowchart LR
    M[Meshtastic Node] <-->|BLE| A[Android Client]
    A <-->|HTTP API| S[PowerMesh Server]
    L[Linux Client] -->|HTTP API| S
    T[Other Android Devices] <-->|HTTP API| S
    S --- D[(SQLite)]
```

PowerMesh Server can be deployed on a personal server, home lab, or another trusted host. Android and Linux clients exchange battery information through the server.

Use a local network or a VPN such as WireGuard for secure remote access. VPN functionality is not built into the app and is not required for local network access. Do not expose an unprotected HTTP API directly to the public Internet.

## GMS-free Architecture

The current Android build removes the Google Play Services Wearable dependency. Its release runtime classpath no longer contains GMS libraries. Core functionality uses the Android Framework, AndroidX, Jetpack Compose, BLE, and HTTP APIs.

Wear OS Data Layer integration is currently disabled. The legacy `wear/` module remains in the source repository but is excluded from the current Android build. No Wear OS APK is provided.

Compatibility testing across GMS-free devices is not yet complete.

## Installation and Usage

1. Deploy [PowerMesh Server](https://github.com/PowerMesh-Project/PowerMesh-Server).
2. Download an available release APK from [GitHub Releases](https://github.com/PowerMesh-Project/PowerMesh-Android/releases).
3. Install the app and enter your server URL in Settings.
4. Ensure your device can reach the server through a local network or VPN.
5. Grant permissions required for features such as notifications and Bluetooth as needed.

Example server URL: `http://192.168.1.100:8000` (replace it with your own server address).

## Build from Source

Requirements: Android Studio or a compatible JDK, Android SDK, and the included Gradle Wrapper. The minimum Android version is Android 8.0 (API 26).

```bash
git clone https://github.com/PowerMesh-Project/PowerMesh-Android.git
cd PowerMesh-Android
./gradlew :app:assembleDebug
```

The debug APK is generated in `app/build/outputs/apk/debug/`.

To build a release:

```bash
./gradlew :app:lintRelease :app:assembleRelease
```

Release APKs must be signed before distribution. Private signing keys must not be committed to the repository.

## Project Structure

```text
PowerMesh-Android/
├── app/                    # Android client
├── wear/                   # Legacy Wear OS module (disabled)
├── gradle/                 # Gradle Wrapper and version catalog
├── licenses/               # Third-party licenses and dependency records
├── LICENSE                 # GPLv3 license text
├── LICENSE-EXCEPTION.md    # Additional linking permission for legacy GMS integration
├── THIRD_PARTY_NOTICES.md  # Third-party notices
├── README.md
└── README.en.md
```

## PowerMesh Ecosystem

- [PowerMesh Project](https://github.com/PowerMesh-Project)
- [PowerMesh Android](https://github.com/PowerMesh-Project/PowerMesh-Android)
- [PowerMesh Linux](https://github.com/PowerMesh-Project/PowerMesh-Linux)
- [PowerMesh Server](https://github.com/PowerMesh-Project/PowerMesh-Server)

## License

PowerMesh Android source code is licensed under the GNU General Public License version 3 only (GPL-3.0-only). The current Android build does not depend on Google Play Services and therefore does not rely on the GMS linking exception for distribution of that build.

The retained [Linking Exception](LICENSE-EXCEPTION.md) documents additional permission for legacy GMS integration. Its presence does not mean that the current Android APK includes GMS. Third-party components remain subject to their respective license terms.

- [GPLv3 License](LICENSE)
- [Third-Party Notices](THIRD_PARTY_NOTICES.md)
- [Third-Party License Files](licenses/)

Corresponding source code for a release APK should be identified by the Git tag or commit specified for that release.

## Contributing

Bug reports, feature suggestions, and pull requests are welcome. Do not include private server URLs, credentials, or other sensitive information in public reports.

PowerMesh is an independent open-source project under active development.
