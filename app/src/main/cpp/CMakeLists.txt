cmake_minimum_required(VERSION 3.10.2)
project("voicenotes")

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Aggressive optimization flags for mobile performance
set(CMAKE_C_FLAGS_RELEASE "${CMAKE_C_FLAGS_RELEASE} -O3 -DNDEBUG -ffast-math -fno-finite-math-only")
set(CMAKE_CXX_FLAGS_RELEASE "${CMAKE_CXX_FLAGS_RELEASE} -O3 -DNDEBUG -ffast-math -fno-finite-math-only")
set(CMAKE_C_FLAGS_DEBUG "${CMAKE_C_FLAGS_DEBUG} -g -O1 -DDEBUG")
set(CMAKE_CXX_FLAGS_DEBUG "${CMAKE_CXX_FLAGS_DEBUG} -g -O1 -DDEBUG")

# Add general warnings and stability flags
add_compile_options(-Wall -Wextra -fno-strict-aliasing)

# Mobile-specific optimizations
if(ANDROID)
    # Architecture-specific optimizations
    if(ANDROID_ABI STREQUAL "arm64-v8a")
        add_compile_options(-march=armv8-a -mtune=cortex-a57)
    elseif(ANDROID_ABI STREQUAL "armeabi-v7a")
        # Android does not support hard-float ABI, so we use softfp (default)
        add_compile_options(-march=armv7-a -mfpu=neon)
    endif()

    # Additional mobile optimizations
    add_compile_options(
            -ftree-vectorize
            -fomit-frame-pointer
            -funroll-loops
            -finline-functions
            -ffunction-sections
            -fdata-sections
    )

    # Link-time optimizations
    set(CMAKE_C_FLAGS_RELEASE "${CMAKE_C_FLAGS_RELEASE} -flto")
    set(CMAKE_CXX_FLAGS_RELEASE "${CMAKE_CXX_FLAGS_RELEASE} -flto")
    set(CMAKE_EXE_LINKER_FLAGS_RELEASE "${CMAKE_EXE_LINKER_FLAGS_RELEASE} -flto -Wl,--gc-sections")
    set(CMAKE_SHARED_LINKER_FLAGS_RELEASE "${CMAKE_SHARED_LINKER_FLAGS_RELEASE} -flto -Wl,--gc-sections")
endif()

# Use FetchContent to download whisper.cpp
include(FetchContent)

# Configure whisper build options (optimized for mobile)
set(WHISPER_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(WHISPER_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(WHISPER_BUILD_SERVER OFF CACHE BOOL "" FORCE)
set(WHISPER_CUBLAS OFF CACHE BOOL "" FORCE)
set(WHISPER_CLBLAST OFF CACHE BOOL "" FORCE)
set(WHISPER_OPENVINO OFF CACHE BOOL "" FORCE)
set(WHISPER_METAL OFF CACHE BOOL "" FORCE)
set(WHISPER_COREML OFF CACHE BOOL "" FORCE)
set(WHISPER_OPENMP OFF CACHE BOOL "" FORCE)

# Enable NEON for ARM if available
if(ANDROID_ABI STREQUAL "arm64-v8a" OR ANDROID_ABI STREQUAL "armeabi-v7a")
    set(WHISPER_NO_AVX ON CACHE BOOL "" FORCE)
    set(WHISPER_NO_AVX2 ON CACHE BOOL "" FORCE)
    set(WHISPER_NO_F16C ON CACHE BOOL "" FORCE)
    set(WHISPER_NO_FMA ON CACHE BOOL "" FORCE)
endif()

FetchContent_Declare(
        whisper
        GIT_REPOSITORY https://github.com/ggerganov/whisper.cpp.git
        # Use a stable tag
        GIT_TAG v1.5.4
        GIT_SHALLOW TRUE
)

FetchContent_MakeAvailable(whisper)
FetchContent_GetProperties(whisper)
if(NOT whisper_POPULATED)
    FetchContent_Populate(whisper)
endif()

# Add your native library
add_library(voicenotes SHARED
        native_whisper.cpp
)

# Include whisper headers
target_include_directories(voicenotes PRIVATE
        ${whisper_SOURCE_DIR}
        ${whisper_SOURCE_DIR}/include
)

# Link with whisper and Android libraries
target_link_libraries(voicenotes
        whisper
        log
        android
)

# Android-specific properties
if(ANDROID)
    set_target_properties(voicenotes PROPERTIES
            ANDROID_ARM_MODE arm
    )

    # Strip symbols in release builds to reduce size
    if(CMAKE_BUILD_TYPE STREQUAL "Release")
        set_target_properties(voicenotes PROPERTIES
                LINK_FLAGS "-Wl,--strip-all"
        )
    endif()
endif()
