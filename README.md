python3 <<'PY'
from pathlib import Path

zh = Path("README.md")
en = Path("README.en.md")

text = zh.read_text()

text = text.replace(
    "Android：v0.2.0 候選發布版本",
    "Android：v0.3.0"
)
text = text.replace(
    "v0.2.0 不提供 Wear OS APK",
    "v0.3.0 不提供 Wear OS APK"
)

text = text.replace(
    "### Wear OS（實驗性）",
    """### 電量警報（Battery Alerts）

- 本機與遠端裝置電量警報
- 自訂電量門檻與比較條件
- 自訂通知標題與內容
- 前景與背景警報判斷
- 獨立的全域警報開關
- 警報規則與觸發狀態持久化
- 重複通知防護
- 條件解除後自動重新待命
- 儲存規則或啟用警報後立即判斷
- 過期遠端電量資料過濾

### Wear OS（實驗性）"""
)

text = text.replace(
    "### 其他功能",
    """### 連線日誌（Connection Logs）

- 即時 HTTP API 連線紀錄
- INFO、WARN、ERROR 日誌等級
- HTTP 狀態碼與請求耗時
- 日誌篩選、複製與清除
- 純文字 Console 介面
- 本機日誌持久化
- 自動檔案輪替
- 最近 500 筆日誌顯示
- 最大 4 MiB 日誌檔案儲存空間
- 無效日誌紀錄容錯

### 其他功能"""
)

text = text.replace(
    "- 電量警示設定（實驗性）",
    "- 應用程式版本資訊與 GitHub 專案連結"
)

text = text.replace(
    "- [ ] 完整電量警示系統",
    """- [x] 電量警報系統
- [x] 即時 API 連線日誌
- [x] 日誌持久化與自動輪替
- [x] 應用程式版本資訊"""
)

zh.write_text(text)

text = en.read_text()

text = text.replace(
    "Android: v0.2.0 release candidate",
    "Android: v0.3.0"
)
text = text.replace(
    "Wear OS APK is not included in the v0.2.0 release.",
    "Wear OS APK is not included in the v0.3.0 release."
)

text = text.replace(
    "### Wear OS (Experimental)",
    """### Battery Alerts

- Battery alerts for local and remote devices
- Configurable battery thresholds and comparison conditions
- Custom notification titles and messages
- Foreground and background alert evaluation
- Independent global battery alert toggle
- Persistent alert rules and runtime trigger states
- Duplicate notification prevention
- Automatic re-arming when conditions are no longer met
- Immediate evaluation after saving rules or enabling alerts
- Stale remote battery data filtering

### Wear OS (Experimental)"""
)

text = text.replace(
    "### Other Features",
    """### Connection Logs

- Real-time HTTP API connection logs
- INFO, WARN and ERROR log levels
- HTTP status codes and request duration tracking
- Log filtering, copying and clearing
- Plain-text console interface
- Local log persistence
- Automatic log file rotation
- Display of the latest 500 log entries
- Maximum log file storage of 4 MiB
- Malformed log entry recovery

### Other Features"""
)

text = text.replace(
    "- Battery alert configuration (experimental)",
    "- Application version information and GitHub repository link"
)

text = text.replace(
    "- [ ] Complete battery alert system",
    """- [x] Battery alert system
- [x] Real-time API connection logs
- [x] Log persistence and automatic rotation
- [x] Application version information"""
)

en.write_text(text)

print("Updated README.md and README.en.md")
PY
