# Boardwalk Reborn

Modernization project based on the original Boardwalk 1.2 source.

- App name: Boardwalk Reborn
- Android application ID: `net.zhuoweizhang.boardwalkreborn`
- Supported Android range: Android 8.0 (API 26) through Android 16 (API 36)
- UI: original Boardwalk UI/resources are retained
- Development branch: `reborn`
- Original backup: `backup/boardwalk-original-2026-12-06`

## Pojav-style source layout

```text
Boardwalk-Reborn/
├── app_boardwalkreborn/    # Main Android application module
├── arc_dns_injector/       # Optional network component (scaffold only)
├── forge_installer/        # Forge integration (scaffold only)
├── jre_lwjgl3glfw/         # LWJGL/GLFW integration (scaffold only)
├── native/                 # Native component planning
├── jni/                    # Existing Boardwalk JNI sources (preserved)
├── src/                    # Existing Boardwalk Java sources (preserved)
├── res/                    # Existing Boardwalk UI resources (preserved)
├── assets/                 # Existing assets (preserved)
├── libs/                   # Existing bundled Java libraries
├── override_libs/          # Existing Minecraft library overrides
├── scripts/                # Build/development scripts (scaffold only)
├── build.gradle
├── settings.gradle
└── gradle.properties
```

The structure is intentionally similar to PojavLauncher: one clearly named Android app module with sibling component directories. The old Boardwalk source directories remain in place for now; this avoids risky mass moves while the source is being audited.

## Build configuration

The active Gradle module is `:app_boardwalkreborn`. It uses compileSdk/targetSdk 36 and minSdk 26. The requested application ID is configured separately from the legacy Java namespace.

## Migration status

This is a source-organization and build-configuration scaffold, not a completed launcher port. Component directories marked scaffold-only do not contain working Pojav components. No new runtime, LWJGL implementation, renderer, or Forge installer has been imported by this change.

The old game execution path still needs an ART-compatible runtime/launch implementation. Graphics, input, audio, storage, authentication, and Android 8–16 compatibility require implementation and device testing before release.

## Attribution

This project derives from Boardwalk. Keep the original Apache-2.0 license and all third-party license notices. Preserve upstream attribution for every imported component.
