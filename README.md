# Boardwalk Reborn

Modernization project based on the original Boardwalk source.

- App name: Boardwalk Reborn
- Android application ID: `net.zhuoweizhang.boardwalkreborn`
- Android support target: Android 8.0 (API 26) through Android 16 (API 36)
- UI: original Boardwalk UI and resources are retained
- Development branch: `reborn`

## SJ Launcher style Android project structure

```text
Boardwalk-Reborn/
├── app/
│   ├── build.gradle
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/
│           │   ├── dalvik/
│           │   └── net/
│           │       ├── minecraft/
│           │       └── zhuoweizhang/boardwalk/
│           ├── res/
│           ├── assets/
│           └── jni/
│               ├── CMakeLists.txt
│               ├── main.c
│               └── supporting native sources
├── arc_dns_injector/       # scaffold only
├── forge_installer/        # scaffold only
├── jre_lwjgl3glfw/         # scaffold only
├── native/                 # integration notes
├── scripts/
├── libs/
├── override_libs/
├── build.gradle
├── settings.gradle
└── gradle.properties
```

The active Gradle module is `:app`. The original Java package and namespace remain `net.zhuoweizhang.boardwalk` for compatibility while the installed application ID is `net.zhuoweizhang.boardwalkreborn`. The old root-level source folders are retained temporarily as migration backups; Gradle builds from `app/src/main`.

## Build and migration status

This is a source-layout migration, not a verified working launcher build. The legacy UI files have been copied into the standard Android module layout. Gradle/AndroidIDE build verification has not yet been run. The old game execution path still needs an ART-compatible runtime and launch implementation. Graphics, input, audio, storage, authentication, and Android 8–16 compatibility require further implementation and device testing.

Directories marked scaffold-only do not contain functional replacement components.

## Attribution

This project derives from Boardwalk. Keep the original Apache-2.0 license and all third-party license notices. Preserve upstream attribution for every imported component.
