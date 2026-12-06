cmake_minimum_required(VERSION 3.22.1)

project(boardwalk_reborn_native LANGUAGES C)

# Boardwalk Reborn currently builds its ART compatibility bridge here.
# Android Gradle passes one ANDROID_ABI per build, covering:
# arm64-v8a, armeabi-v7a, x86 and x86_64.
if(NOT ANDROID)
    message(FATAL_ERROR "Boardwalk native libraries must be built with the Android NDK.")
endif()

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)
set(CMAKE_C_EXTENSIONS ON)

add_library(boardwalk SHARED
    main.c
)

target_compile_options(boardwalk PRIVATE
    -O2
    -Wall
    -Wextra
)

find_library(android-log-lib log REQUIRED)
find_library(android-lib android REQUIRED)

target_link_libraries(boardwalk PRIVATE
    ${android-log-lib}
    ${android-lib}
)

# The Android LWJGL 2 port is not yet vendored in this repository.
# Do not create a placeholder liblwjgl.so: the real port requires its
# generated JNI sources and Android-specific native implementation.
message(STATUS "Boardwalk ABI: ${ANDROID_ABI}")
message(STATUS "Building Boardwalk ART compatibility bridge")
