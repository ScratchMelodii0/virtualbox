cmake_minimum_required(VERSION 3.22.1)
project(vbox_android_bridge)

add_library(vbox-android SHARED
    vbox_android_jni.cpp
)

find_library(log-lib log)

target_link_libraries(vbox-android
    ${log-lib}
)
