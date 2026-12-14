# DualScreenshot

An Android 15 LSPosed module that replaces the existing power/volume ringer gesture with a native screenshot, preserving the original screenshot chord and normal button behavior.

## Install

Download the `DualScreenshot-apk` artifact from [GitHub Actions](https://github.com/voidnullvalue/doublescreenshot/actions), extract `DualScreenshot.apk`, and install it. Enable DualScreenshot in LSPosed and select only System Framework (`android`). Keep the stock ringer gesture enabled (`su -c 'settings put secure volume_hush_gesture 1'`) and reboot.

Test both power/volume combinations, normal buttons, the alert slider, screenshot preview and sharing. Disable the module and reboot to undo. Know your root manager's recovery procedure before enabling a system-server module.

## Build

Run `bash test.sh` for JVM mock tests. With JDK 17+, Android SDK platform 35 and build-tools 35.0.0 on PATH, run `ANDROID_PLATFORM_JAR="$ANDROID_HOME/platforms/android-35/android.jar" bash build.sh`. The APK is written to `build/DualScreenshot.apk`.

CI builds, signs and verifies an installable test APK. By default each clean runner generates a new signing key, so updates across runs may require uninstalling the previous APK. Local builds reuse their local key. Do not use the CI test certificate as a production release identity.

## Implementation

Hooks `PhoneWindowManager.handleRingerChordGesture()` and calls `handleScreenShot(int)` with source 1. On unsupported SDK or missing methods, leaves stock behavior intact. Compile-only Xposed stubs are never packaged. This module requires LSPosed; it does not bypass Android screenshot policy. Device validation is still required.

[Android 15 framework source](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android15-release/services/core/java/com/android/server/policy/PhoneWindowManager.java).
