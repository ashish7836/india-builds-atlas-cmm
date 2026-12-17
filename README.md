# India Builds Atlas — Compose Multiplatform (iOS + desktop)

The India Builds Atlas app built with **Compose Multiplatform**: one Kotlin codebase for the UI,
running on **iOS** and on the **desktop JVM**. Same five screens, same bundled dataset, same dark
premium look as the Android app.

- **Bundle ID:** `com.indiabuilds.atlas` (set in `iosApp/Configuration/Config.xcconfig`)
- **Deployment target:** iOS 15.0+
- **Compose Multiplatform:** 1.7.3 (Material 3) · **Kotlin:** 2.1.0 · **Gradle:** 8.11.1
- **Data:** 1,313 projects · 48 sectors · 34 programmes · 33 partnerships · 62 route corridors ·
  225 places · 36 state polygons — all bundled, fully offline

---

## Which repository holds what

| Repository | Contents |
|---|---|
| **`india-builds-atlas-cmm`** ← this one | The **Compose Multiplatform** project: shared Kotlin/Compose UI (`composeApp/`), iOS target, desktop preview and tests, Xcode project (`iosApp/`), Gradle wrapper, `.ipa` build script, and the Android APK in `apk/android/` |
| [`india-builds-atlas-swift-ios`](https://github.com/ashish7836/india-builds-atlas-swift-ios) | The **native SwiftUI** app — Swift only, no Kotlin |
| [`india-builds-claude-android`](https://github.com/ashish7836/india-builds-claude-android) | The **Android** app (Jetpack Compose) that `apk/android/` here was built from |

All SwiftUI code lives in `india-builds-atlas-swift-ios`. This repository is Kotlin, plus the 29-line
Swift bootstrap that every Compose Multiplatform iOS app needs to launch —
`iosApp/iosApp/iOSApp.swift` and `iosApp/iosApp/ContentView.swift`. They are the entry point for the
Kotlin UI, not a SwiftUI implementation of the app.

---

## ⚠️ About the binaries

| Platform | File format | In this repo? |
|---|---|---|
| **Android** | `.apk` | ✅ `apk/android/IndiaBuildsAtlas-v5-debug-1.0.apk` |
| **iOS** | `.ipa` — **there is no such thing as an "iOS APK"** | ❌ cannot be produced here |

**An APK is an Android package; iOS never uses it.** iPhone apps ship as an `.ipa`, a signed bundle
built by Xcode with the iOS SDK on macOS. It cannot be cross-compiled from Linux — Kotlin/Native itself
refuses to build Apple targets on a non-Apple host (Gradle reports: *"The following Kotlin/Native
targets cannot be built on this machine and are disabled"*), and signing needs an Apple developer
certificate and provisioning profile tied to your account.

So this repository ships the **iOS source project**, which you build into an `.ipa` on a Mac (§3).

The Android APK in `apk/android/` was built from the separate Android project
(`india-builds-claude-android`), not from this module. This module targets iOS and desktop only —
§7 shows how to add an Android target so one codebase produces both apps.

---

## 1. Repository layout

```
india-builds-atlas-cmm/
├── README.md
├── .gitignore
├── apk/
│   └── android/
│       └── IndiaBuildsAtlas-v5-debug-1.0.apk    Android build (8.3 MB, com.indiabuilds.atlas.v5)
├── settings.gradle.kts                root project "IndiaBuildsAtlasIOS", includes :composeApp
├── build.gradle.kts                   plugin versions (Kotlin 2.1.0, Compose 1.7.3)
├── gradle.properties
├── gradlew / gradlew.bat              Gradle wrapper 8.11.1
├── gradle/wrapper/                    wrapper jar + properties
├── composeApp/
│   ├── build.gradle.kts               targets: iosX64, iosArm64, iosSimulatorArm64, desktop JVM
│   └── src/
│       ├── commonMain/                ← the shared app: all screens, data, theme
│       │   ├── composeResources/files/
│       │   │   ├── atlas_all.json     440 KB — 1,313 projects, 48 sectors, 34 programmes, 33 partners
│       │   │   ├── india_geo.json      72 KB — 36 state polygons for the map
│       │   │   └── places.json         17 KB — 225 places for search and map labels
│       │   └── kotlin/com/indiabuilds/atlas/
│       │       ├── App.kt             entry composable + loading/error screens
│       │       ├── data/
│       │       │   ├── Data.kt        models, Status enum, map projection, JSON loading
│       │       │   ├── ViewModel.kt   state: filters, search, density, nearby, theme
│       │       │   ├── Collections.kt Explore collections and tiles
│       │       │   └── Assets.kt      reads bundled JSON through Compose resources
│       │       ├── platform/Platform.kt   expect: openMaps / shareText
│       │       └── ui/
│       │           ├── AtlasApp.kt    shell: aurora background, top bar, floating nav
│       │           ├── Theme.kt       dark + light schemes, typography
│       │           ├── Common.kt      cards, pills, donut, project card, animations
│       │           ├── HomeScreen.kt  hero, stats, donut, collections, sectors, states
│       │           ├── ExploreScreen.kt  collections, collection detail, deals, programmes
│       │           ├── ProjectsScreen.kt search + filters + list
│       │           ├── MapScreen.kt   Canvas map: pan/zoom/fit, clusters, routes, density, labels
│       │           ├── Sheets.kt      project detail sheet + filter sheet
│       │           └── MoreScreen.kt  theme toggle, contents, legend, about
│       ├── iosMain/                   ← iOS specifics
│       │   ├── MainViewController.kt  ComposeUIViewController entry for Swift
│       │   └── Platform.ios.kt        Apple Maps, UIActivityViewController
│       ├── desktopMain/               ← desktop preview (any OS, incl. Linux)
│       │   ├── main.kt                window
│       │   └── Platform.desktop.kt
│       └── desktopTest/
│           ├── AtlasDataTest.kt       asserts the bundled data parses to the expected counts
│           └── RenderTest.kt          renders the app offscreen to build/home.png
├── scripts/
│   ├── make_ipa.sh                    archive + export an .ipa (macOS only)
│   └── ExportOptions.plist            export method: development / ad-hoc / app-store-connect
└── iosApp/
    ├── Configuration/Config.xcconfig  TEAM_ID, BUNDLE_ID, APP_NAME
    ├── iosApp/
    │   ├── iOSApp.swift               @main SwiftUI app
    │   ├── ContentView.swift          wraps MainViewController in a UIViewControllerRepresentable
    │   └── Info.plist
    └── iosApp.xcodeproj/
        ├── project.pbxproj             Xcode project; runs Gradle to build the Kotlin framework
        └── xcshareddata/xcschemes/iosApp.xcscheme   shared scheme (needed by xcodebuild)
```

---

## 2. Android build in `apk/android/`

| Property | Value |
|---|---|
| File | `IndiaBuildsAtlas-v5-debug-1.0.apk` |
| Package | `com.indiabuilds.atlas.v5` |
| Version | 1.0-v5 (versionCode 1) |
| Size | 8,320,419 bytes |
| MD5 | `f214a1f3613b10901afb31f2f8e19d1c` |
| Min / target SDK | 26 (Android 8.0) / 34 |
| Signature | debug key, APK Signature Scheme v2 |

Install by copying it to the phone and allowing "install from unknown sources", or:

```bash
adb install IndiaBuildsAtlas-v5-debug-1.0.apk
```

If the phone offers **"Update"** instead of "Install", it already has this package under a different
signing key — uninstall that copy first (`adb uninstall com.indiabuilds.atlas.v5`).

The Android source for this APK lives in `ashish7836/india-builds-claude-android`.

---

## 3. Building the iOS app (needs a Mac)

**You need:** macOS, Xcode 15+, JDK 17.

```bash
git clone https://github.com/ashish7836/india-builds-atlas-cmm.git
cd india-builds-atlas-cmm
open iosApp/iosApp.xcodeproj
```

1. Select the `iosApp` target → **Signing & Capabilities** → choose your **Team** (or set `TEAM_ID`
   in `iosApp/Configuration/Config.xcconfig`).
2. Choose a simulator or a connected iPhone → **Run** (⌘R).

The first build runs `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`, which compiles the
Kotlin/Native framework and embeds it. Expect a slow first build while the Kotlin/Native toolchain
downloads; later builds are incremental.

**Command line — simulator:**

```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator -configuration Debug build
```

**Producing an installable `.ipa`** — this is the iOS equivalent of the APK, and there is a script for
it. Put your Apple Team ID in `iosApp/Configuration/Config.xcconfig` (`TEAM_ID=XXXXXXXXXX`), then on
your Mac:

```bash
./scripts/make_ipa.sh                    # development export, installs on registered devices
METHOD=ad-hoc ./scripts/make_ipa.sh      # ad-hoc
METHOD=app-store-connect ./scripts/make_ipa.sh
```

It archives the project and exports `build/ipa/*.ipa`. Manually, the same steps are:

- *Xcode 15+:* **Product → Archive**, then in the Organizer choose **Distribute App → Ad Hoc** or
  **Development** → Export. That writes an `.ipa`.
- *Command line:* `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Release -archivePath build/Atlas.xcarchive archive`, then `xcodebuild -exportArchive -archivePath build/Atlas.xcarchive -exportPath build/ipa -exportOptionsPlist ExportOptions.plist`.
- To install on a phone without a paid developer account, use a free Apple ID (7-day provisioning) or
  distribute via **TestFlight**.

---

## 4. Desktop preview (works on any OS, including Linux)

```bash
./gradlew :composeApp:run          # opens the same UI in a window
./gradlew :composeApp:desktopTest  # data tests + offscreen render to build/home.png
```

This is the fastest way to look at the UI without a Mac.

---

## 5. Screens

| Tab | Contents |
|---|---|
| **Home** | Drifting hero with the total count, status split and tricolour bar; search shortcut; stat tiles; status donut; collection carousel; under-construction rail; sectors grouped with bars; top states |
| **Explore** | Six collections — Defence & deals, Startups, Government labs, Deep-tech radar, Electric vehicles, Infrastructure pipeline — each with sub-tabs, plus Global deals and National programmes |
| **Projects** | Sticky search over names, states and sectors; status and type filter pills; live result count; project cards |
| **Map** | Canvas map of India: pinch and pan, double-tap and button zoom, camera fly-to, Fit, clusters, state density shading, route lines (solid / long dash / dots by status), state and city labels, tap-to-pick carousel |
| **More** | Dark/light toggle, what is inside, map legend, about |

Tapping any project opens a detail sheet: gradient header, mini-map with the project pin and route,
key facts, "Open in Maps", Share, and a nearby-projects rail.

---

## 6. Port notes — what differs from the Android app

The UI is the same Compose code; only the platform edges changed.

| Area | Android app | This module |
|---|---|---|
| Entry | `MainActivity` + `setContent` | `MainViewController()` (`ComposeUIViewController`) hosted in SwiftUI |
| Assets | `context.assets.open(...)` | Compose resources: `Res.readBytes("files/...")` |
| JSON | `org.json` | `kotlinx.serialization` `JsonElement` parsing |
| Map labels | `android.graphics.Paint` + `nativeCanvas` | `TextMeasurer` + `DrawScope.drawText` |
| Open in Maps | `geo:` intent | Apple Maps URL (`maps.apple.com`) |
| Share | `Intent.ACTION_SEND` | `UIActivityViewController` |
| System bars | `statusBarsPadding()` etc. | same modifiers, mapped to safe areas |
| Back | `BackHandler` | on-screen back button in Explore |

---

## 7. Adding an Android target (optional, next step)

Today this module builds iOS and desktop; the Android app is a separate project. To make one codebase
produce both, add an Android target to `composeApp/build.gradle.kts`:

```kotlin
plugins {
    id("com.android.application")        // plus AGP in the root build file
    id("org.jetbrains.kotlin.multiplatform")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    androidTarget { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }
    // …existing iOS and desktop targets
}
android {
    namespace = "com.indiabuilds.atlas"
    compileSdk = 34
    defaultConfig { applicationId = "com.indiabuilds.atlas"; minSdk = 26; targetSdk = 34 }
}
```

Then move `MainActivity` into `androidMain`, and `./gradlew :composeApp:assembleDebug` produces the APK
from the same shared UI.

---

## 8. Verification status

**Checked on the machine that produced this repository (Linux, no Xcode):**

- `./gradlew :composeApp:compileKotlinDesktop` — the entire shared UI compiles (Kotlin 2.1.0,
  Compose Multiplatform 1.7.3).
- `./gradlew :composeApp:desktopTest` — data tests pass: 1,313 items, 48 sectors, 34 programmes,
  33 partners, 62 route corridors, 225 places, 36 state polygons; status counts 621 Operational,
  412 Under construction, 206 Proposed, 74 Partly operational.
- Offscreen render at 1170×2532 drew the app shell correctly — aurora background, "Overview" top bar
  with the tricolour mark and "As of 15 December 2026", and the floating pill navigation.
- The Android APK was verified separately: signature valid (v2), zipalign OK, manifest and bundled
  assets present.

**Not verified — check these on a Mac:**

- The iOS build itself: this project has never been compiled with Xcode or run on a simulator/device.
  The Xcode project follows the standard Compose Multiplatform template, but the first `xcodebuild`
  is the real test.
- The scrolling content area came out **empty** in the offscreen render (the chrome drew, the body did
  not). That may be a single-frame timing artefact of headless rendering, or a layout issue in the tab
  container — confirm on a simulator before trusting the screens.
- Touch behaviour on the map (pinch, tap-to-pick) — untested, no touch input available.

---

## 9. Data

Bundled snapshot dated **15 December 2026**. The app makes no network requests: there is no
`INTERNET` usage anywhere in the shared code, and the map is drawn from `india_geo.json` rather than
tile servers. Statuses, figures and dates can change — verify with official sources before relying
on them.
