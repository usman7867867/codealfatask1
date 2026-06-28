package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.models.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.text.SimpleDateFormat
import java.util.*

class FitFusionPrefs(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("fitfusion_shared_prefs", Context.MODE_PRIVATE)
    
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val workoutListAdapter = moshi.adapter<List<Workout>>(
        Types.newParameterizedType(List::class.java, Workout::class.java)
    )
    
    private val notificationListAdapter = moshi.adapter<List<AppNotification>>(
        Types.newParameterizedType(List::class.java, AppNotification::class.java)
    )

    private val profileAdapter = moshi.adapter(UserProfile::class.java)
    private val goalsAdapter = moshi.adapter(DailyGoals::class.java)
    private val statsAdapter = moshi.adapter(DailyStats::class.java)

    init {
        // Initialize with default or mock data if it's the first run
        if (!prefs.contains("initialized")) {
            initDefaultSettings()
        }
    }

    private fun initDefaultSettings() {
        val editor = prefs.edit()
        editor.putBoolean("initialized", true)
        editor.putBoolean("notifications_enabled", true)
        editor.putBoolean("dark_mode", true)
        editor.apply()

        saveUserProfile(UserProfile())
        saveDailyGoals(DailyGoals())
        saveDailyStats(DailyStats(steps = 4230, waterIntake = 750, currentStreak = 3))

        // Prepopulate interesting fitness workouts
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        val list = mutableListOf<Workout>()
        calendar.add(Calendar.DAY_OF_YEAR, -4)
        list.add(Workout(UUID.randomUUID().toString(), "Evening Cardio Fusion", "Cardio", 45, 380, dateFormat.format(calendar.time), "Medium", "Felt energized, great pacing!"))
        
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        list.add(Workout(UUID.randomUUID().toString(), "Yoga Recovery", "Yoga", 30, 120, dateFormat.format(calendar.time), "Low", "Perfect for restoring leg muscles."))
        
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        list.add(Workout(UUID.randomUUID().toString(), "Heavy Leg Day", "Gym", 60, 520, dateFormat.format(calendar.time), "High", "Squats, lunges, and calf raises. Absolute burner!"))
        
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        list.add(Workout(UUID.randomUUID().toString(), "Morning Trail Run", "Running", 35, 410, dateFormat.format(calendar.time), "High", "Pushed hard on the hills today. Improved split!"))
        
        calendar.add(Calendar.DAY_OF_YEAR, 1) // Today
        list.add(Workout(UUID.randomUUID().toString(), "Core Dev Home Session", "Home Workout", 20, 150, dateFormat.format(calendar.time), "Medium", "Planks and crunches! Quick & solid."))
        
        saveWorkouts(list)

        // Prepopulate notification logs
        val notifications = listOf(
            AppNotification(
                UUID.randomUUID().toString(),
                "Time to crush today's workout! 🔥",
                "Your streak is at 3 days. Power through a Home Session or Cardio and raise it to 4!",
                getFormattedTime(0),
                false,
                "workout"
            ),
            AppNotification(
                UUID.randomUUID().toString(),
                "Hydration Reminder 💧",
                "You're at 750ml of your 2500ml daily target. Drink a glass of water now to stay optimized!",
                getFormattedTime(-1),
                true,
                "water"
            ),
            AppNotification(
                UUID.randomUUID().toString(),
                "First Badge Unlocked! 🎉",
                "Congratulations! You unlocked the 'Streak Starter' badge for logging 3 days consecutively.",
                getFormattedTime(-2),
                false,
                "badge"
            )
        )
        saveNotifications(notifications)
    }

    private fun getFormattedTime(minuteOffset: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MINUTE, minuteOffset)
        val format = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return format.format(calendar.time)
    }

    // Workouts
    fun getWorkouts(): List<Workout> {
        val json = prefs.getString("workouts_list", null) ?: return emptyList()
        return try {
            workoutListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveWorkouts(workouts: List<Workout>) {
        prefs.edit().putString("workouts_list", workoutListAdapter.toJson(workouts)).apply()
    }

    fun addWorkout(workout: Workout) {
        val current = getWorkouts().toMutableList()
        current.add(0, workout) // add at top
        saveWorkouts(current)
    }

    fun updateWorkout(updatedWorkout: Workout) {
        val current = getWorkouts().map { if (it.id == updatedWorkout.id) updatedWorkout else it }
        saveWorkouts(current)
    }

    fun deleteWorkout(id: String) {
        val current = getWorkouts().filter { it.id != id }
        saveWorkouts(current)
    }

    // AppNotifications
    fun getNotifications(): List<AppNotification> {
        val json = prefs.getString("notifications_list", null) ?: return emptyList()
        return try {
            notificationListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveNotifications(notifications: List<AppNotification>) {
        prefs.edit().putString("notifications_list", notificationListAdapter.toJson(notifications)).apply()
    }

    fun addNotification(notification: AppNotification) {
        val current = getNotifications().toMutableList()
        current.add(0, notification)
        saveNotifications(current)
    }

    fun markNotificationsAsRead() {
        val current = getNotifications().map { it.copy(isRead = true) }
        saveNotifications(current)
    }

    fun clearNotifications() {
        saveNotifications(emptyList())
    }

    // UserProfile
    fun getUserProfile(): UserProfile {
        val json = prefs.getString("user_profile", null) ?: return UserProfile()
        return try {
            profileAdapter.fromJson(json) ?: UserProfile()
        } catch (e: Exception) {
            UserProfile()
        }
    }

    fun saveUserProfile(profile: UserProfile) {
        prefs.edit().putString("user_profile", profileAdapter.toJson(profile)).apply()
    }

    // DailyGoals
    fun getDailyGoals(): DailyGoals {
        val json = prefs.getString("daily_goals", null) ?: return DailyGoals()
        return try {
            goalsAdapter.fromJson(json) ?: DailyGoals()
        } catch (e: Exception) {
            DailyGoals()
        }
    }

    fun saveDailyGoals(goals: DailyGoals) {
        prefs.edit().putString("daily_goals", goalsAdapter.toJson(goals)).apply()
    }

    // DailyStats
    fun getDailyStats(): DailyStats {
        val json = prefs.getString("daily_stats", null) ?: return DailyStats()
        return try {
            statsAdapter.fromJson(json) ?: DailyStats()
        } catch (e: Exception) {
            DailyStats()
        }
    }

    fun saveDailyStats(stats: DailyStats) {
        prefs.edit().putString("daily_stats", statsAdapter.toJson(stats)).apply()
    }

    // Toggles and global settings
    fun isNotificationsEnabled(): Boolean {
        return prefs.getBoolean("notifications_enabled", true)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
    }

    fun isDarkModeEnabled(): Boolean {
        return prefs.getBoolean("dark_mode", true)
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    // Onboarding Completed Tracker
    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean("onboarding_completed", false)
    }

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean("onboarding_completed", completed).apply()
    }

    // Water Reminder Preferences
    fun isWaterReminderEnabled(): Boolean {
        return prefs.getBoolean("water_reminder_enabled", false)
    }

    fun setWaterReminderEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("water_reminder_enabled", enabled).apply()
    }

    fun getWaterReminderHour(): Int {
        return prefs.getInt("water_reminder_hour", 10) // 10 AM default
    }

    fun getWaterReminderMinute(): Int {
        return prefs.getInt("water_reminder_minute", 0)
    }

    fun setWaterReminderTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt("water_reminder_hour", hour)
            .putInt("water_reminder_minute", minute)
            .apply()
    }

    // Workout Reminder Preferences
    fun isWorkoutReminderEnabled(): Boolean {
        return prefs.getBoolean("workout_reminder_enabled", false)
    }

    fun setWorkoutReminderEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("workout_reminder_enabled", enabled).apply()
    }

    fun getWorkoutReminderHour(): Int {
        return prefs.getInt("workout_reminder_hour", 18) // 6 PM default
    }

    fun getWorkoutReminderMinute(): Int {
        return prefs.getInt("workout_reminder_minute", 0)
    }

    fun setWorkoutReminderTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt("workout_reminder_hour", hour)
            .putInt("workout_reminder_minute", minute)
            .apply()
    }

    fun resetAllData() {
        prefs.edit().clear().apply()
        initDefaultSettings()
    }
}
