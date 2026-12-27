cmake_minimum_required(VERSION 3.22.1)
project("remindo_espeak")

find_library(log-lib log)
include_directories(include)

add_library(nekospeak SHARED espeak_wrapper.c)
add_library(libespeak-ng SHARED IMPORTED)
set_target_properties(libespeak-ng PROPERTIES
    IMPORTED_LOCATION ${CMAKE_SOURCE_DIR}/../jniLibs/${ANDROID_ABI}/libttsespeak.so
)
target_link_libraries(nekospeak libespeak-ng ${log-lib})
