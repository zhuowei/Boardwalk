cmake_minimum_required(VERSION 3.22.1)
project(boardwalk_reborn_native C)

add_library(boardwalk SHARED main.c)

find_library(log-lib log)
target_link_libraries(boardwalk PRIVATE ${log-lib})
