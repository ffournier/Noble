cmake_minimum_required(VERSION 3.22.1)
project(noble_engine LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

option(NOBLE_USE_LADYBIRD "Link against cross-compiled Ladybird LibWebView libraries" OFF)
set(LADYBIRD_SOURCE_DIR "" CACHE PATH "Path to Ladybird source tree")
set(LADYBIRD_BUILD_DIR "" CACHE PATH "Path to Android-built Ladybird static libraries")

add_library(noble_engine SHARED
    NobleEngineBridge.cpp
    noble_jni.cpp
)

target_include_directories(noble_engine PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
)

find_library(log-lib log)
find_library(android-lib android)

if(NOBLE_USE_LADYBIRD)
    if(NOT EXISTS "${LADYBIRD_SOURCE_DIR}/Libraries/LibWebView/ViewImplementation.h")
        message(FATAL_ERROR "NOBLE_USE_LADYBIRD=ON requires valid LADYBIRD_SOURCE_DIR")
    endif()
    if(NOT EXISTS "${LADYBIRD_BUILD_DIR}")
        message(FATAL_ERROR "NOBLE_USE_LADYBIRD=ON requires valid LADYBIRD_BUILD_DIR")
    endif()

    target_compile_definitions(noble_engine PRIVATE NOBLE_LADYBIRD_ENABLED=1)
    target_include_directories(noble_engine PRIVATE
        "${LADYBIRD_SOURCE_DIR}"
        "${LADYBIRD_SOURCE_DIR}/Libraries"
        "${LADYBIRD_SOURCE_DIR}/Services"
        "${LADYBIRD_BUILD_DIR}"
        "${LADYBIRD_BUILD_DIR}/Libraries"
    )
    target_link_directories(noble_engine PRIVATE
        "${LADYBIRD_BUILD_DIR}/lib"
        "${LADYBIRD_BUILD_DIR}/Libraries"
    )
    target_link_libraries(noble_engine
        webview
        web
        gfx
        core
        url
        requests
        ak
        ${log-lib}
        ${android-lib}
    )
else()
    target_compile_definitions(noble_engine PRIVATE NOBLE_LADYBIRD_ENABLED=0)
    target_link_libraries(noble_engine
        ${log-lib}
        ${android-lib}
    )
endif()
