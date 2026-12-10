# Third-Party Notices

PowerMesh Android is licensed under [GPL-3.0-only](LICENSE). Third-party components retain their respective licenses and copyright notices.

## Android release (v0.3.1)

The resolved `:app:releaseRuntimeClasspath` contains no Google Play Services (`com.google.android.gms`) dependencies. Wear OS Data Layer integration is disabled. This statement describes the dependency graph, not a verification of the final APK.

| Component family | Primary license (inventory classification) |
|---|---|
| AndroidX and Jetpack Compose | Apache-2.0 |
| Kotlin standard library and kotlinx libraries | Apache-2.0 |
| JetBrains annotations | Apache-2.0 |
| OkHttp 4.12.0 and Okio 3.6.0 | Apache-2.0 |
| Guava ListenableFuture 1.0 | Apache-2.0 |
| JSpecify 1.0.0 | Apache-2.0 |

The primary license classification does not supersede separately licensed embedded components or upstream notices.

- [Apache License 2.0](licenses/Apache-2.0.txt)
- [Resolved dependency and license inventory](licenses/DEPENDENCIES.md)
- [Release runtime report](licenses/audit/v0.3.1-android-runtime.txt)
- [Collected upstream license and notice files](licenses/third-party/)
- [OkHttp Public Suffix NOTICE](licenses/third-party/com.squareup.okhttp3/okhttp/4.12.0/okhttp3__internal__publicsuffix__NOTICE)

Guava ListenableFuture: Copyright (C) 2007 The Guava Authors (attribution retained from the previous inventory).

## Historical Wear OS integration

The [Google Play Services linking exception](LICENSE-EXCEPTION.md) is retained for historical integration code. It is not needed for the current Android runtime dependency graph. Historical license records do not imply inclusion in the current APK.

## Source and scope

The corresponding source and build instructions must accompany the binary distribution or be made available as required by GPLv3. This inventory is based on the resolved Gradle report and previously collected license records; it is not an independent verification of every upstream notice or the final binary.
