cmake_minimum_required(VERSION 3.22.1)
project(mcland_bridge LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)

add_library(mcland_bridge SHARED
    mcland_bridge.cpp
)

find_library(android-lib android)
find_library(log-lib log)

target_link_libraries(mcland_bridge
    ${android-lib}
    ${log-lib}
)
