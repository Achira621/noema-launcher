# NOEMA Launcher

An anti-autopilot Android home launcher built around **Observe → Think → Predict**.

Every navigation transition shifts the interface topology, app coordinates, and control docking so muscle memory cannot take over. Non-emergency apps pass through a fast, local, offline cognitive gate designed to sharpen observation, reasoning, planning, and real-world calibration.

## Core Philosophy

1. **OBSERVE** — Rotating non-conventional topologies (`T0-MTX`, `T1-INV`, `T2-LST`, `T3-DRF`), dynamic coordinate drift, and visual anomaly detection before unlocking gated apps.
2. **THINK** — Procedural local puzzles scaled by tier & calibration score: arithmetic sequences, alternating dual-rule deltas, modular constraint elimination, and 2×2 **spatial rotation**.
3. **PREDICT** — Conditional prerequisite chains on focus-gated apps, explicit intent + exit-time predictions, Focus Budget (`AP`) economy, and calibration scoring backed by optional `UsageStatsManager` tracking.

## Safety

- **Zero-Friction Emergency Bypass**: Phone dialers, emergency apps, and clock/alarm apps are permanently anchored and never incur cognitive gates or AP costs.
- **100% Offline-First**: No `INTERNET` permission. All state, prediction history, and puzzles run locally on-device.

## Features

- Native **Kotlin + Jetpack Compose** Android `HOME` launcher (`compileSdk = 35`, `minSdk = 26`).
- Executive `AnimatedContent` transitions across routes, gate phases, and rotating layout topologies.
- **Command / Coordinate Filter Bar** (`CMD > app, coord, or category`).
- **Conditional App Chains** (real-world Field Mode check-in or utility prerequisite before high-friction apps unlock in Tier 2/3).
- **Field Mode** journal for real-world Observe → Think → Predict practice (+1 AP).
- Three difficulty tiers: **Tier 1 Intentional**, **Tier 2 Tactician**, **Tier 3 Zero Autopilot** (hidden labels).

## Download & In-Place Updates

Download the latest APK directly from the [GitHub Releases](https://github.com/Achira621/noema-launcher/releases/latest) page.

To ensure Android **updates the app in-place** (keeping your Focus AP, calibration score, history, and category overrides without uninstalling):
- Every release keeps the same `applicationId` (`com.noema.launcher`).
- `versionCode` strictly increases on each release.
- Releases are signed with the same persistent keystore (configured in `app/build.gradle.kts` via `NOEMA_KEYSTORE_*` environment variables / GitHub Actions Secrets: `NOEMA_KEYSTORE_BASE64`, `NOEMA_KEYSTORE_PASSWORD`, `NOEMA_KEY_ALIAS`, `NOEMA_KEY_PASSWORD`).

To publish a new release automatically via GitHub Actions:
```bash
git tag v0.3.0 && git push --tags
```

## Build & Test

```bash
gradle testDebugUnitTest assembleDebug --offline --no-daemon
```
*(Requires Android SDK configured in `local.properties`.)*

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
