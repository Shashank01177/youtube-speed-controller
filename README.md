# YouTube Speed Controller (Android)

[![Android APK](https://github.com/Shashank01177/youtube-speed-controller/actions/workflows/android.yml/badge.svg)](https://github.com/Shashank01177/youtube-speed-controller/actions/workflows/android.yml)

**[⬇️ Download APK directly](https://github.com/Shashank01177/youtube-speed-controller/releases/latest/download/app-debug.apk)**

Download the APK directly to your Android device. No ZIP extraction is required.

A lightweight Android app that displays a floating playback-speed controller while the official YouTube app is open.

## Controller styles

Choose one of four appearances in the app:

1. **Modern Gradient**
2. **Cute Minimal**
3. **Modern Card**
4. **Floating Bubble**

The selected style is saved on the device and used by the floating controller.

## Features

- Floating controller over the YouTube Android app
- Increase/decrease playback speed in 0.25× steps
- Preset speeds from 0.5× to 3×
- Four selectable controller themes
- Controller is removed when you leave YouTube

> Playback-speed selection uses Android Accessibility UI nodes. YouTube can change its interface between app versions, so menu automation may not work on every version/device. The app does not modify or patch YouTube.

## Install

### Download APK

1. Click **[Download APK directly](https://github.com/Shashank01177/youtube-speed-controller/releases/latest/download/app-debug.apk)**.
2. Open the downloaded APK on your Android device and follow the installation prompts.

The APK is a debug build and may show an installation warning because it is not distributed through Google Play.

### Build locally

Requires JDK 17 and Gradle 8.9.

```bash
gradle assembleDebug
```

APK output:

```
app/build/outputs/apk/debug/app-debug.apk
```

## First-time setup

1. Install and open **YouTube Speed Controller**.
2. Select one of the four controller styles.
3. Tap **Enable floating controller**.
4. Allow **Display over other apps**.
5. In Android Accessibility settings, enable **YouTube Speed Controller**.
6. Open the official YouTube app. The floating controller should appear.

Android requires the overlay and accessibility permissions for these features. Accessibility access is used to detect when YouTube is open and interact with its playback-speed menu.

## Permissions

- `SYSTEM_ALERT_WINDOW`: displays the floating controller over YouTube.
- Accessibility service: detects the active app and attempts to select playback-speed options.

## Build automation

Every push or pull request targeting `main` runs the Android build workflow. Successful builds upload a debug APK artifact for 14 days.
