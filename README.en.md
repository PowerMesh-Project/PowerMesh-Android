# PowerMesh

[繁體中文](README.md) | **English**

An open-source, local-first, self-hosted battery monitoring application for Android, with experimental Wear OS support.

PowerMesh brings battery information from multiple devices into a unified dashboard, giving users greater control over their own device data.

## Release Status

- Android: v0.2.0 release candidate
- Wear OS: Experimental — development paused
- Wear OS APK is not included in the v0.2.0 release.

Wear OS source code is retained for future development. The current Wear OS release build has a known startup compatibility issue.

## Features

### Battery Monitoring

- Real-time local battery monitoring
- Battery level and charging status
- Battery voltage and temperature
- Device information
- Offline local battery monitoring

### Cross-Device Monitoring

- Self-hosted server integration
- Remote device battery monitoring
- Automatic and manual synchronization
- Customizable device dashboard
- Device renaming
- Online, idle and offline status detection
- Background battery synchronization

### Wear OS (Experimental)

> Development is currently paused. The following features are not considered production-ready.

- Watch battery monitoring
- Battery data synchronization through Wear OS Data Layer
- Watch face complication support

### Developer Tools

- Configurable server URL
- Server connection testing
- HTTP request inspection
- Custom JSON request editor
- Manual API request execution

### Other Features

- English and Traditional Chinese
- Configurable monitoring settings
- Battery alert configuration (experimental)

## Architecture

PowerMesh is designed around a self-hosted architecture.

```text
Android Phone ──────────┐
Android Tablet ─────────┤
                        ├── PowerMesh Server
Linux Client ───────────┤
                        │
Wear OS ── Android ─────┘
```

The server stores battery telemetry and makes device information available to connected clients. Users can operate their own server without relying on a centralized PowerMesh cloud service.

## Requirements

| Platform | Minimum requirement |
|---|---|
| Android | Android 8.0 (API 26) |
| Wear OS (Experimental) | API 30 |
| Server | Compatible PowerMesh Server |

Wear OS Data Layer synchronization currently requires Google Play Services.

## Privacy and Data Ownership

- No PowerMesh account required
- Local battery monitoring works offline
- Users choose their own server
- Battery telemetry is sent to the configured server
- No centralized PowerMesh cloud service required

HTTPS or a trusted private VPN is recommended for remote server connections.

## Build from Source

Requirements:

- Android SDK 37
- Compatible JDK and Android Gradle Plugin environment

Build Android debug APK:

```bash
./gradlew :app:assembleDebug
```

Build Wear OS (experimental development only):

```bash
./gradlew :wear:assembleDebug
```

Build Android release APK:

```bash
./gradlew :app:assembleRelease
```

Release APKs may require signing before installation.

## Technology Stack

- Kotlin
- Jetpack Compose
- Material 3
- AndroidX
- MVVM
- Kotlin Coroutines
- OkHttp
- REST API
- JSON
- Wear OS Data Layer

## Project Structure

```text
PowerMesh/
├── app/                    Android application
├── wear/                   Wear OS application
├── gradle/                 Build configuration
├── licenses/               Third-party licenses
├── README.md               Traditional Chinese documentation
├── README.en.md            English documentation
├── LICENSE
├── LICENSE-EXCEPTION.md
└── THIRD_PARTY_NOTICES.md
```

## Roadmap

- [x] Local battery monitoring
- [x] Self-hosted server integration
- [x] Cross-device monitoring
- [x] Customizable dashboard
- [x] Background synchronization
- [ ] Stable Wear OS integration (development paused)
- [x] Developer tools
- [x] English and Traditional Chinese
- [ ] Complete battery alert system
- [ ] Bluetooth accessory integration
- [ ] Meshtastic integration
- [ ] Explore GMS-independent synchronization
- [ ] Improved server authentication
- [ ] Additional platform support

## Development Philosophy

Software should be accessible to everyone, and understandable to those who are curious.

- Practicality and reliability first
- Open-source development
- User control and data ownership
- Local-first architecture
- Self-hosted infrastructure
- Technical transparency
- Platform independence where practical
- Learning through experimentation

Open technologies and standard protocols are preferred, while proprietary SDKs are accepted when necessary for functionality and reliability. Exploring alternatives should not come at the expense of existing functionality.

Technology should empower users rather than restrict them to a particular ecosystem.

## Contributing

Contributions, bug reports, feature suggestions, and technical discussions are welcome.

## License

PowerMesh is licensed under the GNU General Public License v3.0 only (GPL-3.0-only), with an additional linking permission for specified Google Play Services libraries.

- [GPL-3.0 License](LICENSE)
- [Linking Exception](LICENSE-EXCEPTION.md)
- [Third-Party Notices](THIRD_PARTY_NOTICES.md)
- [Dependency License Inventory](licenses/DEPENDENCIES.md)

Third-party components remain subject to their own licenses. Combined binary redistribution requirements remain under review.
