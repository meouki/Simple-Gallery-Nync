# Nync Gallery

Personal fork of Simple Gallery (`com.nync.gallery`), modernized for Android 15–17. This release ships the `foss` variant as an installable APK.

> **Deep zoom fix:** the region decoder now opens local file paths directly instead of passing them to `ContentResolver`, which failed with "No content provider" on Android 15/16 and disabled deep zoom on high-resolution JPEG/PNG images. `NyncDeepZoom` logging is retained for verification.

## Changes in this build

### Removed legacy Simple Mobile Tools checks
- Disabled the "You are using a fake version of the app" dialog in `BaseSimpleActivity.onCreate()` and `startCustomizationActivity()`.
- Disabled the sideload / "App Corrupt" gate in `BaseSplashActivity.onCreate()`, `Activity.checkAppSideloading()`, and the five gallery activities that called it.
- Disabled `checkAppOnSDCard()` and the Compose `fakeVersionCheck()` path.
- Removed the obfuscated reversed-string fake-version check in `EditActivity.saveBitmapToFile()` that blocked saving images after 100 launches.
- Removed the `appLaunched()` sideloading call from `MainActivity`.
- No signature-verification checks (`GET_SIGNATURES` / `GET_SIGNING_CERTIFICATES`) exist in this project.

### Build wiring
- Enabled `includeBuild("../Simple-Commons")` with dependency substitution so the patched local Simple-Commons source is compiled instead of the prebuilt `mavenLocal()` AAR. CI applies the same patches to the pinned upstream commit.

### UI modernization (from the fork's earlier commit)
- Material 3 Expressive styling with Dynamic Colors and expressive corner shapes.
- Android 16-style Settings screen with rounded cards and `MaterialSwitch` toggles.
- "Theme" customizer with an RGB/hex color picker, presets, and primary/background/text/accent tabs.
- Expressive video player seekbar (pill track and thumb).

### Size optimization — 34.18 MB → 10.61 MB (-69%)
- `resourceConfigurations = en`: dropped ~50 unused locale string tables (`resources.arsc` 6.15 MB → 0.85 MB).
- `abiFilters = arm64-v8a`: dropped x86, x86_64, armeabi-v7a and mips native libraries (18.06 MB → 0.48 MB).
- Removed panorama VR support entirely: both VR SDK dependencies, the panorama activities, manifest entries, GPano detection hooks, layouts and drawable assets. `classes.dex` 8.12 MB → 7.25 MB.

## Known limitations
- **arm64-v8a only** — the APK will not run on x86/32-bit emulators or devices.
- **No GPano 360° viewing** — panorama photos/videos open as regular media.
- The proprietary flavor is not published because the IMG.LY `vesdk_android_license` / `pesdk_android_license` assets are not included in this fork.

## Install
Requires Android 15 (API 35) or newer. Download `nync-gallery-dd.mm.yy-HHMM-release.apk`, then allow installation from unknown apps when prompted.
