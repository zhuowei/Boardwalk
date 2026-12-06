# Boardwalk Reborn

Modernization project based on the original Boardwalk 1.2 source.

- App name: Boardwalk Reborn
- Android application ID: `net.zhuoweizhang.boardwalkreborn`
- Supported Android range: Android 8.0 (API 26) through Android 16 (API 36)
- UI: original Boardwalk UI/resources are retained
- Development branch: `reborn`
- Original backup: `backup/boardwalk-original-2026-12-06`

## Build migration status

The `reborn` branch adds a Gradle/AGP project under `app/`, uses SDK 36 / minSdk 26, and points Gradle at the original Java and resource directories. The installed APK ID is the requested new package. The old Java namespace `net.zhuoweizhang.boardwalk` is intentionally retained for this migration stage so legacy R references and JNI method names do not break all at once.

The native bridge has been changed to avoid direct references to private Dalvik VM internals, which are unavailable on modern Android ART. These methods are compatibility stubs, not a replacement Java runtime.

## Important: not launch-ready yet

This is the first migration scaffold, not a completed launcher port. The old game execution path still invokes `dalvikvm`, and the original LWJGL Android wrapper, aFileChooser and other sibling-project dependencies are not included as complete Gradle dependencies in this repository. A successful APK build and Minecraft launch have **not** been verified.

Next engineering tasks:
1. Bring in or replace the missing LWJGL Android wrapper and file chooser dependencies.
2. Replace the Dalvik-only game launch path with an ART-compatible Java runtime/launcher engine.
3. Port graphics, input and audio native components for modern Android and supported ABIs.
4. Replace deprecated authentication and storage flows.
5. Build and test on Android 8–16 devices.

## Attribution

This project derives from Boardwalk. Keep the original Apache-2.0 license and all third-party license notices. Original Boardwalk attribution is retained in the About screen.
