# PowerMesh Android

[繁體中文](README.md) | [English](README.en.md)

![License](https://img.shields.io/badge/License-GPL--3.0--only-blue)
![Platform](https://img.shields.io/badge/Platform-Android-green)
![Architecture](https://img.shields.io/badge/Architecture-GMS--free-green)

PowerMesh 是一套以自架服務為核心的跨平台電量監控系統。Android Client 負責收集、同步及顯示裝置電量資訊，讓使用者透過自己的伺服器掌握各個裝置的電力狀態。

本專案以自主控制、開放原始碼及降低對專有服務的依賴為設計方向。

## 功能

- **裝置監控**：顯示本機及遠端裝置的電量、充電狀態與可用的電力資訊。
- **電量同步**：透過 HTTP API 將裝置資訊同步至自架 PowerMesh Server。
- **裝置管理**：檢視裝置詳細資訊及刪除不需要的裝置紀錄。
- **Meshtastic**：透過 BLE 取得支援節點的電量資訊（實驗性）。
- **電量警報**：支援本機與遠端裝置、自訂門檻、比較條件及通知內容，並提供重複通知防護、規則持久化及過期遠端資料過濾。
- **Connection Logs**：記錄 HTTP API 連線、狀態碼與耗時，支援 INFO、WARN、ERROR 篩選、複製、清除、持久化及自動輪替。
- **設定與關於**：設定 Server URL、檢查連線及查看應用程式版本資訊。

## 系統架構

```mermaid
flowchart LR
    M[Meshtastic Node] <-->|BLE| A[Android Client]
    A <-->|HTTP API| S[PowerMesh Server]
    L[Linux Client] -->|HTTP API| S
    T[Other Android Devices] <-->|HTTP API| S
    S --- D[(SQLite)]
```

PowerMesh Server 可部署於個人伺服器、Home Lab 或其他受信任的主機。Android Client 與 Linux Client 透過 Server 交換電量資訊。

建議在區域網路內使用，或透過 WireGuard 等 VPN 安全地遠端連線。VPN 並非 App 內建功能，也不是區域網路使用的必要條件。請勿直接將未受保護的 HTTP API 暴露於公網。

## GMS-free 架構

目前 Android 建置已移除 Google Play Services 的 Wearable 依賴，Release Runtime Classpath 不再包含 GMS 函式庫。核心功能使用 Android Framework、AndroidX、Jetpack Compose、BLE 與 HTTP API。

Wear OS Data Layer 整合目前停用，舊 `wear/` 模組保留於原始碼中，但不參與目前 Android 建置，也不提供 Wear OS APK。

尚未完成所有無 GMS 裝置的實機相容性測試。

## 安裝與使用

1. 部署 [PowerMesh Server](https://github.com/PowerMesh-Project/PowerMesh-Server)。
2. 從 [GitHub Releases](https://github.com/PowerMesh-Project/PowerMesh-Android/releases) 下載可用的正式 APK。
3. 安裝 App，並於設定頁面填入 Server URL。
4. 確認手機可透過區域網路或 VPN 連線至 Server。
5. 依需求授予通知及藍牙等功能所需權限。

Server URL 範例：`http://192.168.1.100:8000`（請替換為自己的位址）。

## 從原始碼建置

需求：Android Studio 或相容的 JDK、Android SDK，以及專案內附的 Gradle Wrapper。最低 Android 版本為 Android 8.0（API 26）。

```bash
git clone https://github.com/PowerMesh-Project/PowerMesh-Android.git
cd PowerMesh-Android
./gradlew :app:assembleDebug
```

Debug APK 位於 `app/build/outputs/apk/debug/`。

正式發布建置：

```bash
./gradlew :app:lintRelease :app:assembleRelease
```

正式散布前須完成 APK 簽署；私密簽署金鑰不得提交至儲存庫。

## 專案結構

```text
PowerMesh-Android/
├── app/                    # Android Client
├── wear/                   # 舊 Wear OS 模組（停用）
├── gradle/                 # Gradle Wrapper 與 Version Catalog
├── licenses/               # 第三方授權及依賴紀錄
├── LICENSE                 # GPLv3 授權全文
├── LICENSE-EXCEPTION.md    # 舊 GMS 整合的額外連結許可
├── THIRD_PARTY_NOTICES.md  # 第三方授權聲明
├── README.md
└── README.en.md
```

## PowerMesh 生態系

- [PowerMesh Project](https://github.com/PowerMesh-Project)
- [PowerMesh Android](https://github.com/PowerMesh-Project/PowerMesh-Android)
- [PowerMesh Linux](https://github.com/PowerMesh-Project/PowerMesh-Linux)
- [PowerMesh Server](https://github.com/PowerMesh-Project/PowerMesh-Server)

## 授權

PowerMesh Android 原始碼採用 GNU General Public License v3.0 only（GPL-3.0-only）。目前 Android 建置不依賴 Google Play Services，因此不需要依靠 GMS 連結例外來散布該建置。

儲存庫保留的 [Linking Exception](LICENSE-EXCEPTION.md) 記錄舊 GMS 整合的額外許可，不代表目前 Android APK 包含 GMS。第三方元件仍適用各自的授權條款。

- [GPLv3 授權全文](LICENSE)
- [第三方授權聲明](THIRD_PARTY_NOTICES.md)
- [第三方授權文件](licenses/)

正式 APK 的對應原始碼應以其發布版本所指定的 Git Tag 或 Commit 為準。

## 貢獻

歡迎透過 Issues 回報問題、提出功能建議，或透過 Pull Requests 參與開發。請勿在公開回報中包含私人 Server URL、憑證或其他敏感資訊。

PowerMesh 是持續開發中的個人開源專案。
