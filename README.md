# Boardwalk Reborn

Modernization project based on the original Boardwalk source.

- App name: Boardwalk Reborn
- Android application ID: `net.zhuoweizhang.boardwalkreborn`
- Android support target: Android 8.0 (API 26) through Android 16 (API 36)
- UI: original Boardwalk UI/resources are retained
- Development branch: `reborn`

## Android project structure

```text
Boardwalk-Reborn/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/
│       │   ├── dalvik/
│       │   └── net/
│       │       ├── minecraft/
│       │       └── zhuoweizhang/boardwalk/
│       ├── res/
│       ├── assets/
│       └── jni/
├── libs/
├── override_libs/
├── build.gradle
├── settings.gradle
└── gradle.properties
```

The active Gradle module is `:app`. The legacy Java namespace remains `net.zhuoweizhang.boardwalk` to preserve existing Java imports and JNI symbols. The installed application ID is `net.zhuoweizhang.boardwalkreborn`.

## Structure migration

The original Java, resources, assets, JNI source, and manifest are now kept in the Android app module under `app/src/main/`. The duplicate root-level copies have been removed after confirming that their Git tree contents exactly matched the copies in `app/src/main/`. No `legacy-backup/` folder is used.

The existing launcher source and UI have been retained. This migration only consolidates the project layout; it does not upgrade the game engine or establish that the app builds or launches successfully. AndroidIDE/Gradle build verification is still required.

## Attribution

This project derives from Boardwalk. Keep the original Apache-2.0 license and all third-party license notices. Preserve upstream attribution for every imported component.
