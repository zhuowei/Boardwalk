# Boardwalk Reborn

A modernization effort based on the original Boardwalk 1.2 Android Minecraft Java launcher.

## Project identity
- App name: Boardwalk Reborn
- Android application ID: `net.zhuoweizhang.boardwalkreborn`
- Android target range: Android 8 (API 26) through Android 16 (API 36)
- UI direction: preserve the original Boardwalk UI
- Engine direction: modernize runtime, native bridge, rendering and launch pipeline
- Development branch: `reborn`
- Original source backup: `backup/boardwalk-original-2026-12-06`

## Build migration scaffold
The `reborn` branch adds a Gradle settings file and Android application module. It references the original Java and resource folders so the existing UI can be retained during engine migration.

The Gradle namespace temporarily remains `net.zhuoweizhang.boardwalk` to preserve existing Java `R` references and JNI method names. The installed APK application ID is `net.zhuoweizhang.boardwalkreborn`. Moving all Java classes and JNI symbols to the new namespace is a separate migration step.

Build requirements: JDK 17, Gradle 8.13, Android SDK Platform 36 and CMake 3.22.1.

## Native compatibility status
The original native implementation accessed private Dalvik VM internals (`libdvm.so`, `gDvm`, `DvmGlobals`). These are unavailable on modern Android ART. The Reborn branch replaces those accesses with safe compatibility stubs and retains the environment-variable JNI helper. This is a migration scaffold, not yet a complete Minecraft runtime or renderer port.

## Remaining work
1. Resolve old external Android modules and dependencies.
2. Replace the Dalvik-based game execution path with an ART-compatible Java runtime and launch engine.
3. Port/update LWJGL, OpenGL, input and audio for Android 8–16.
4. Modernize game-directory and scoped-storage handling.
5. Implement current Minecraft metadata, download and supported authentication flows.
6. Build and test on Android 8, 10, 12, 14, 15 and 16.

## Attribution and licensing
This project is derived from Boardwalk. Preserve the original Apache-2.0 license and all third-party license notices. The original Boardwalk copyright attribution remains.
