package com.example.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val prefs = FitFusionPrefs(context.applicationContext)

        when (action) {
            Intent.ACTION_BOOT_COMPLETED, "android.intent.action.QUICKBOOT_POWERON" -> {
                // Phone restarted, restore active background alarms
                rescheduleAlarms(context, prefs)
            }
            "com.example.ACTION_WATER_REMINDER" -> {
                if (prefs.isNotificationsEnabled() && prefs.isWaterReminderEnabled()) {
                    NotificationHelper.showNotification(
                        context = context,
                        title = "Water Reminder 💧",
                        message = "Staying hydrated feeds healthy muscles and keeps metabolism high! Log a quick glass of water now.",
                        iconType = "water"
                    )
                }
                // Reschedule for next day same time
                if (prefs.isWaterReminderEnabled()) {
                    NotificationHelper.scheduleWaterReminder(
                        context = context,
                        hour = prefs.getWaterReminderHour(),
                        minute = prefs.getWaterReminderMinute()
                    )
                }
            }
            "com.example.ACTION_WORKOUT_REMINDER" -> {
                if (prefs.isNotificationsEnabled() && prefs.isWorkoutReminderEnabled()) {
                    NotificationHelper.showNotification(
                        context = context,
                        title = "Workout Reminder 🔥",
                        message = "Time to elevate your physical fitness! Lock in your high intensity session and secure that hot streak.",
                        iconType = "workout"
                    )
                }
                // Reschedule for next day same time
                if (prefs.isWorkoutReminderEnabled()) {
                    NotificationHelper.scheduleWorkoutReminder(
                        context = context,
                        hour = prefs.getWorkoutReminderHour(),
                        minute = prefs.getWorkoutReminderMinute()
                    )
                }
            }
        }
    }

    private fun rescheduleAlarms(context: Context, prefs: FitFusionPrefs) {
        if (prefs.isWaterReminderEnabled()) {
            NotificationHelper.scheduleWaterReminder(
                context,
                prefs.getWaterReminderHour(),
                prefs.getWaterReminderMinute()
            )
        }
        if (prefs.isWorkoutReminderEnabled()) {
            NotificationHelper.scheduleWorkoutReminder(
                context,
                prefs.getWorkoutReminderHour(),
                prefs.getWorkoutReminderMinute()
            )
        }
    }
}
