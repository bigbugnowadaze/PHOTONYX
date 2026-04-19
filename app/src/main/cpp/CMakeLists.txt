cmake_minimum_required(VERSION 3.22.1)

project("smartcam_native")

add_library(
    smartcam_native
    SHARED
    native-lib.cpp
    burst_pipeline.cpp
)

target_compile_options(smartcam_native PRIVATE -O3 -ffast-math -ftree-vectorize)

find_library(log-lib log)

target_link_libraries(
    smartcam_native
    ${log-lib}
)
