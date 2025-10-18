package com.example.wellnest4.data

data class Habit(
    val id: String,
    var name: String,
    var isCompletedToday: Boolean = false,
    var streak: Int = 0,
    var lastCompletedDateMillis: Long? = null
)

data class MoodEntry(
    val id: String,
    val timestampMillis: Long,
    val emoji: String,
    val note: String?
)


