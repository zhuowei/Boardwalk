cmake_minimum_required(VERSION 3.22.1)

project(boardwalk_reborn_native LANGUAGES C)

# Build for Android only. Gradle configures one ABI per CMake invocation:
# arm64-v8a, armeabi-v7a, x86 and x86_64.
if(NOT ANDROID)
    message(FATAL_ERROR "Boardwalk native libraries must be built with the Android NDK.")
endif()

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)
set(CMAKE_C_EXTENSIONS ON)

find_library(android-log-lib log REQUIRED)
find_library(android-lib android REQUIRED)

# Boardwalk ART compatibility bridge.
add_library(boardwalk SHARED
    main.c
)

target_compile_options(boardwalk PRIVATE
    -O2
    -Wall
    -Wextra
)

target_link_libraries(boardwalk PRIVATE
    ${android-log-lib}
    ${android-lib}
)

# PojavLauncher GL4ES (MIT): OpenGL 2.x -> OpenGL ES translation.
# Keep Boardwalk's existing Java loadLibrary("glshim") contract by naming
# the GL4ES shared object libglshim.so. GL4ES is built from the pinned
# source submodule for the same ABI as the app.
set(ANDROID ON CACHE BOOL "Build GL4ES for Android" FORCE)
set(NOX11 ON CACHE BOOL "Do not build X11 support" FORCE)
set(NO_GBM ON CACHE BOOL "Do not build GBM support" FORCE)
set(DEFAULT_ES 2 CACHE STRING "Use the GLES2 backend" FORCE)
set(USE_ANDROID_LOG ON CACHE BOOL "Use Android logging" FORCE)
set(EGL_WRAPPER OFF CACHE BOOL "Do not build an EGL wrapper" FORCE)

if(NOT EXISTS "${CMAKE_CURRENT_SOURCE_DIR}/gl4es/CMakeLists.txt")
    message(FATAL_ERROR
        "GL4ES source is missing. Run: git submodule update --init --recursive")
endif()

set(BOARDWALK_NATIVE_OUTPUT_DIR "${CMAKE_CURRENT_BINARY_DIR}")
add_subdirectory(gl4es)

if(NOT TARGET GL)
    message(FATAL_ERROR "GL4ES did not define its expected GL target.")
endif()

# GL4ES upstream defaults to libGL.so.1 and a source-tree output directory.
# Override both so Android's System.loadLibrary("glshim") can load it and
# Gradle packages the ABI-specific output correctly.
set_target_properties(GL PROPERTIES
    OUTPUT_NAME "glshim"
    SUFFIX ".so"
    LIBRARY_OUTPUT_DIRECTORY "${BOARDWALK_NATIVE_OUTPUT_DIR}"
)

# GL4ES upstream uses the plain target_link_libraries signature;
# keep the same signature here for CMake compatibility.
target_link_libraries(GL
    ${android-log-lib}
    ${android-lib}
    m
)

message(STATUS "Boardwalk ABI: ${ANDROID_ABI}")
message(STATUS "Building Boardwalk ART bridge and GL4ES renderer")
