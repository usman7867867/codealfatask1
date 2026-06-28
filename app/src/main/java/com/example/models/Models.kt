package com.example.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Workout(
    val id: String,
    val title: String,
    val category: String, // Gym, Running, Yoga, Cardio, Cycling, Home Workout
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val date: String, // YYYY-MM-DD
    val intensity: String, // Low, Medium, High
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
data class DailyGoals(
    val stepsGoal: Int = 10000,
    val caloriesGoal: Int = 2500,
    val workoutGoal: Int = 60, // minutes
    val waterGoal: Int = 2500 // ml
)

@JsonClass(generateAdapter = true)
data class DailyStats(
    val steps: Int = 4230,
    val waterIntake: Int = 750, // ml
    val currentStreak: Int = 3
)

@JsonClass(generateAdapter = true)
data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val isRead: Boolean = false,
    val iconType: String // workout, water, streak, badge, system, goals
)

@JsonClass(generateAdapter = true)
data class UserProfile(
    val username: String = "Hamza Fitness",
    val fitnessLevel: String = "Intermediate", // Beginner, Intermediate, Advanced
    val weightKg: Float = 70.0f,
    val heightCm: Float = 175.0f,
    val gender: String = "Male"
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String, // name of icon/badge
    val isUnlocked: Boolean,
    val progress: Float = 0f, // 0.0 to 1.0
    val targetString: String = ""
)
