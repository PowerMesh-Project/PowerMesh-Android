## [Unreleased]

### Added

#### Battery Alerts
- Configurable battery alert rules for local and remote devices.
- Custom battery thresholds and comparison conditions.
- Custom notification titles and messages.
- Global battery alert toggle independent of background monitoring.
- Battery alert evaluation during foreground and background monitoring.
- Persistent alert rules and runtime trigger states.
- Automatic re-arming when battery alert conditions are no longer met.
- Immediate alert evaluation after saving a rule or enabling battery alerts.

#### Developer Tools
- Connection Logs for monitoring HTTP API requests.
- INFO, WARN and ERROR log levels.
- HTTP status codes and request duration tracking.
- Log filtering, copying and clearing.
- Persistent connection logs with automatic file rotation.
- Automatic restoration of recent logs on application startup.

### Changed

- Redesigned Connection Logs with a lightweight, console-style interface.
- Simplified connection log timestamps to second-level precision.
- Standardized back navigation using a reusable BackButton component.
- Improved English and Traditional Chinese localization.
- Separated battery alert notification permissions from background monitoring controls.

### Fixed

- Prevented repeated battery notifications while an alert condition remains satisfied.
- Reset alert trigger states immediately when battery alerts are disabled.
- Prevented stale remote battery data from triggering alerts.
- Preserved alert trigger states across application restarts.
- Prevented denied notification permissions from incorrectly enabling battery alerts.
- Isolated manually edited JSON requests from automatic battery telemetry synchronization.
- Preserved connection log clearing across application restarts.
