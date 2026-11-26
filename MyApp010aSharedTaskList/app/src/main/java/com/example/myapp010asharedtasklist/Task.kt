package com.example.myapp010asharedtasklist

data class Task(
    val title: String = "",
    val completed: Boolean = false,
    // priorita: "low", "medium" nebo "high", staré úkoly bez priority budou "medium"
    val priority: String = "medium"
)
