package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 0,
    val name: String,
    val goal: String, // "Lose Weight", "Build Muscle", "Stay Fit"
    val level: String, // "Beginner", "Intermediate", "Advanced"
    val isCompleted: Boolean = false,
    val weightKg: Float = 78f,
    val heightCm: Float = 178f,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0
)

@Entity(tableName = "completed_days")
data class CompletedDay(
    @PrimaryKey val day: Int, // 1 to 7
    val completedAt: Long = System.currentTimeMillis()
)
