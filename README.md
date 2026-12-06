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

## Cleanup and migration status

Unused duplicate module configuration and empty component-placeholder files were removed. Original root-level source/resource/JNI folders are intentionally retained as a safety backup until the AndroidIDE build is verified. They are not configured as active app source directories.

This is not yet a verified working launcher build. The legacy game execution path still needs an ART-compatible runtime and launch implementation. Graphics, input, audio, storage, authentication, and Android 8–16 compatibility require further implementation and device testing.

## Attribution

This project derives from Boardwalk. Keep the original Apache-2.0 license and all third-party license notices. Preserve upstream attribution for every imported component.
