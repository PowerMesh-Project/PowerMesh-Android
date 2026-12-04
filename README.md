# PowerMesh

**繁體中文** | [English](README.en.md)

PowerMesh 是一款開源、以本機優先（Local-first）及自架服務為設計理念的 Android 電量監測應用程式，並提供實驗性的 Wear OS 支援。

透過統一的儀表板整合多台裝置的電量資訊，讓使用者自主掌握裝置資料。

## 發布狀態

- Android：v0.2.0 候選發布版本
- Wear OS：實驗性功能，暫緩開發
- v0.2.0 不提供 Wear OS APK

Wear OS 原始碼將保留供未來開發。目前的 Wear OS Release 版本存在已知的啟動相容性問題。

## 功能

### 電量監測

- 即時監測本機電量
- 電量百分比與充電狀態
- 電池電壓與溫度
- 裝置資訊
- 離線本機電量監測

### 跨裝置監測

- 自架伺服器整合
- 遠端裝置電量監測
- 自動與手動同步
- 可自訂的裝置儀表板
- 裝置重新命名
- 在線、閒置及離線狀態偵測
- 背景電量同步

### Wear OS（實驗性）

> 目前暫緩開發，以下功能尚未達到正式發布的穩定程度。

- 手錶電量監測
- 透過 Wear OS Data Layer 同步電量資料
- 錶面複雜功能（Complication）支援

### 開發者工具

- 可自訂伺服器 URL
- 伺服器連線測試
- HTTP 請求檢視
- 自訂 JSON 請求編輯器
- 手動執行 API 請求

### 其他功能

- 英文與繁體中文介面
- 可自訂監測設定
- 電量警示設定（實驗性）

## 系統架構

PowerMesh 採用自架伺服器架構。

```text
Android 手機 ──────────┐
Android 平板 ──────────┤
                       ├── PowerMesh Server
Linux 客戶端 ──────────┤
                       │
Wear OS ── Android ────┘
```

伺服器負責儲存電量遙測資料，並提供裝置資訊給已連線的客戶端。使用者可以自行運行伺服器，不必依賴集中式 PowerMesh 雲端服務。

## 系統需求

| 平台 | 最低需求 |
|---|---|
| Android | Android 8.0（API 26） |
| Wear OS（實驗性） | API 30 |
| 伺服器 | 相容的 PowerMesh Server |

目前 Wear OS Data Layer 同步需要 Google Play Services。

## 隱私與資料自主權

- 不需要 PowerMesh 帳號
- 本機電量監測可離線運作
- 使用者自行選擇伺服器
- 電量遙測資料傳送至設定的伺服器
- 不需要集中式 PowerMesh 雲端服務

遠端伺服器連線建議使用 HTTPS 或可信任的私人 VPN。

## 從原始碼編譯

需求：

- Android SDK 37
- 相容的 JDK 與 Android Gradle Plugin 環境

編譯 Android Debug APK：

```bash
./gradlew :app:assembleDebug
```

編譯 Wear OS（僅供實驗性開發）：

```bash
./gradlew :wear:assembleDebug
```

編譯 Android Release APK：

```bash
./gradlew :app:assembleRelease
```

Release APK 安裝前可能需要另外簽署。

## 技術堆疊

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

## 專案結構

```text
PowerMesh/
├── app/                    Android 應用程式
├── wear/                   Wear OS 應用程式
├── gradle/                 建置設定
├── licenses/               第三方授權文件
├── README.md               繁體中文文件
├── README.en.md            英文文件
├── LICENSE
├── LICENSE-EXCEPTION.md
└── THIRD_PARTY_NOTICES.md
```

## 開發路線圖

- [x] 本機電量監測
- [x] 自架伺服器整合
- [x] 跨裝置監測
- [x] 可自訂儀表板
- [x] 背景同步
- [ ] 穩定的 Wear OS 整合（暫緩開發）
- [x] 開發者工具
- [x] 英文與繁體中文
- [ ] 完整電量警示系統
- [ ] 藍牙周邊裝置整合
- [ ] Meshtastic 整合
- [ ] 探索不依賴 GMS 的同步方案
- [ ] 改善伺服器身分驗證
- [ ] 支援更多平台

## 開發理念

軟體應該讓每個人都能使用，也讓對技術感到好奇的人能夠理解其運作方式。

- 實用性與穩定性優先
- 開源開發
- 使用者控制權與資料自主權
- 本機優先架構
- 自架基礎設施
- 技術透明度
- 盡可能降低平台依賴
- 透過實驗與實作學習

優先採用開放技術與標準協定，但在功能與穩定性需要時，接受必要的專有 SDK。探索替代方案不應以犧牲現有功能為代價。

技術應該賦予使用者更多選擇，而不是將使用者限制在特定生態系中。

## 參與貢獻

歡迎程式碼貢獻、錯誤回報、功能建議與技術討論。

## 授權

PowerMesh 採用 GNU General Public License v3.0 only（GPL-3.0-only），並針對指定的 Google Play Services 函式庫提供額外連結許可。

- [GPL-3.0 授權](LICENSE)
- [額外連結許可](LICENSE-EXCEPTION.md)
- [第三方授權聲明](THIRD_PARTY_NOTICES.md)
- [依賴授權清單](licenses/DEPENDENCIES.md)

第三方元件仍適用各自的授權條款。組合二進位檔案的散布授權要求仍在審查中。
