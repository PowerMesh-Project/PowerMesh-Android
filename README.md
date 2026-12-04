# PowerMesh

An open-source, local-first, self-hosted battery monitoring
application for Android, with experimental Wear OS support.

PowerMesh brings battery information from multiple devices
into a unified dashboard, giving users greater control
over their own device data.

## Release Status

- Android: v0.2.0 release candidate
- Wear OS: Experimental — development paused
- Wear OS APK is not included in the v0.2.0 release.

Wear OS source code is retained for future development.
The current release build has a known startup compatibility issue.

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

> Development is currently paused.
> The following features are not considered production-ready.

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

    Android Phone ──────────┐
    Android Tablet ─────────┤
                            ├── PowerMesh Server
    Linux Client ───────────┤
                            │
    Wear OS ── Android ────┘

The server stores battery telemetry and makes device
information available to connected clients.

Users can operate their own server without relying
on a centralized PowerMesh cloud service.

## Requirements

| Platform | Minimum requirement |
|---|---|
| Android | Android 8.0 (API 26) |
| Wear OS (Experimental) | API 30 |
| Server | Compatible PowerMesh Server |

Wear OS Data Layer synchronization currently requires
Google Play Services.

## Privacy

PowerMesh follows a local-first and self-hosted approach.

- No PowerMesh account required
- Local battery monitoring works offline
- Users choose their own server
- Battery telemetry is sent to the configured server
- No centralized PowerMesh cloud service required

HTTPS or a trusted private VPN is recommended for
remote server connections.

## Build from Source

Requirements:

- Android SDK 37
- Compatible JDK and Android Gradle Plugin environment

Build Android:

    ./gradlew :app:assembleDebug

Build Wear OS (experimental development only):

    ./gradlew :wear:assembleDebug

Build Android release:

    ./gradlew :app:assembleRelease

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

    PowerMesh/
    ├── app/                    Android application
    ├── wear/                   Wear OS application
    ├── gradle/                 Build configuration
    ├── licenses/               Third-party licenses
    ├── LICENSE
    ├── LICENSE-EXCEPTION.md
    └── THIRD_PARTY_NOTICES.md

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
- [ ] GMS-independent synchronization
- [ ] Improved server authentication
- [ ] Additional platform support

## 繁體中文

PowerMesh 是一款開源、以本機優先及自架服務為設計理念的
跨裝置電量監測應用程式。

PowerMesh 希望讓使用者能夠自由取得、管理及理解自己的裝置資訊，
而不必完全依賴特定廠商的封閉生態系。

### 發布狀態

- Android：v0.2.0 候選發布版本
- Wear OS：實驗性功能，暫緩開發
- v0.2.0 不提供 Wear OS APK

Wear OS 原始碼將繼續保留，待啟動相容性問題修復後再恢復開發。

### 主要功能

- 即時電量、電壓、溫度及充電狀態監測
- 自架伺服器與跨裝置電量同步
- 自訂裝置儀表板
- 裝置在線、閒置及離線狀態偵測
- 背景電量同步
- Wear OS 手錶支援（實驗性，暫緩開發）
- HTTP 請求檢視與 JSON 編輯器
- 英文及繁體中文介面

本機電量監測不需要網路連線。
跨裝置同步則可透過使用者自行架設的伺服器完成。

目前 Wear OS Data Layer 通訊仍依賴 Google Play Services，
未來將探索不依賴 GMS 的替代方案。

## Development Philosophy

Software should be accessible to everyone,
and understandable to those who are curious.

PowerMesh is built around the following principles:

- Open-source development
- User control and data ownership
- Local-first architecture
- Self-hosted infrastructure
- Technical transparency
- Platform independence
- Learning through experimentation

Technology should empower users rather than
restrict them to a particular ecosystem.

## Contributing

Contributions, bug reports, feature suggestions,
and technical discussions are welcome.

## License

PowerMesh is licensed under the GNU General Public License
v3.0 only (GPL-3.0-only), with an additional linking
permission for specified Google Play Services libraries.

- [GPL-3.0 License](LICENSE)
- [Linking Exception](LICENSE-EXCEPTION.md)
- [Third-Party Notices](THIRD_PARTY_NOTICES.md)
- [Dependency License Inventory](licenses/DEPENDENCIES.md)

Third-party components remain subject to their own licenses.
Combined binary redistribution requirements remain under review.
