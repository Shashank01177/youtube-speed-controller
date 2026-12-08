# YouTube Speed Controller

A native Android floating controller prototype for the official YouTube app.

## Features
- Four selectable controller appearances: Modern Gradient, Cute Minimal, Modern Card, and Floating Bubble.
- Floating minus / current-speed / plus control.
- Expandable speed presets (0.5× to 3×).
- Accessibility-service integration that detects when YouTube is foregrounded and attempts to interact with the playback-speed menu.
- GitHub Actions workflow builds a debug APK on pushes to `main`.

## Build
The workflow uses JDK 17, Android SDK, and Gradle 8.9. Open **Actions → Android APK** and download the `youtube-speed-controller-debug-apk` artifact after a successful run.

To build locally with Gradle 8.9 installed:

```bash
gradle assembleDebug
```

## Install and setup
1. Install the debug APK on your Android phone.
2. Open the app and choose one of the four themes.
3. Grant **Display over other apps** permission.
4. Enable **YouTube Speed Controller** under Android Accessibility settings.
5. Open the official YouTube app.

## Important compatibility note
This is an initial implementation. YouTube does not expose a public API for third-party apps to control its in-app playback speed. The controller therefore uses Android's accessibility interface to locate and activate YouTube's visible speed controls. YouTube's interface and accessibility labels vary by app version, language, account, and device. Some preset values may not be offered by YouTube, and speed changes are not guaranteed until tested on the target phone. The overlay can appear over YouTube, but the double-tap gesture integration and robust playback-speed synchronization still need device testing.

The app does not modify or patch the YouTube APK.
