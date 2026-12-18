# Volume Plus 1.0

A minimal offline Android volume enhancement prototype.

## Target device
- Redmi K50 Ultra (22081212C)
- HyperOS 3.0.4.0.VLFCNXM
- Android 15

## What it does
- Percentage selector from 100% to 200%.
- Uses Android `LoudnessEnhancer` with output mix session ID 0.
- No network permission, microphone, accessibility service, account, or analytics.

## Important platform limitation
Android does not guarantee that ordinary third-party apps can attach an audio effect to the global output mix. Session ID 0 may be rejected, ignored, or restricted by the OEM audio policy. If HyperOS blocks it, this APK cannot amplify arbitrary other apps' audio without system-level support. The app deliberately does not claim universal coverage of calls, notifications, games, and media.

## Safety
Gain is limited to 200% (about +6.02 dB). This is not a guarantee against speaker distortion or hardware overload. Start low and stop if you hear distortion or unusual speaker noise.

## Build
Open this folder in Android Studio or run:
`gradle :app:assembleDebug`

APK output:
`app/build/outputs/apk/debug/app-debug.apk`
