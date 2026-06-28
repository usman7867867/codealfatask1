package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.AppNotification
import com.example.models.DailyGoals
import com.example.models.DailyStats
import com.example.models.UserProfile
import com.example.models.Workout
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.utils.FitFusionPrefs
import com.example.utils.NotificationHelper
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    private lateinit var prefs: FitFusionPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        prefs = FitFusionPrefs(applicationContext)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                ContentContainer(prefs = prefs)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContentContainer(prefs: FitFusionPrefs) {
    val context = LocalContext.current

    // Navigation Screens state
    var currentScreen by rememberSaveable { mutableStateOf("Splash") }

    // Domain database state layers loaded from Prefs
    var userProfile by remember { mutableStateOf(prefs.getUserProfile()) }
    var dailyGoals by remember { mutableStateOf(prefs.getDailyGoals()) }
    var dailyStats by remember { mutableStateOf(prefs.getDailyStats()) }
    var workoutsList by remember { mutableStateOf(prefs.getWorkouts()) }
    var notificationsList by remember { mutableStateOf(prefs.getNotifications()) }

    // Overlay triggers
    var activeWaterTrackerDialog by remember { mutableStateOf(false) }
    var activeBmiCalculatorDialog by remember { mutableStateOf(false) }
    var activeDailyGoalsDialog by remember { mutableStateOf(false) }
    var activeSettingsDialog by remember { mutableStateOf(false) }

    // Derived Workout statistics for today
    val workoutCountToday = remember(workoutsList) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        workoutsList.filter { it.date == todayStr }.size
    }
    
    val workoutMinutesToday = remember(workoutsList) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        workoutsList.filter { it.date == todayStr }.sumOf { it.durationMinutes }
    }

    val workoutCaloriesToday = remember(workoutsList) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        workoutsList.filter { it.date == todayStr }.sumOf { it.caloriesBurned }
    }

    // Checking logged categories for dynamic Badge completions in Profile
    val hasYoga = remember(workoutsList) { workoutsList.any { it.category.equals("Yoga", ignoreCase = true) } }
    val hasGym = remember(workoutsList) { workoutsList.any { it.category.equals("Gym", ignoreCase = true) } }
    val hasRunning = remember(workoutsList) { workoutsList.any { it.category.equals("Running", ignoreCase = true) } }

    val unreadNotificationsCount = remember(notificationsList) {
        notificationsList.count { !it.isRead }
    }

    // Helper functions
    val addSteps: (Int) -> Unit = { stepsIncrement ->
        val updatedStats = dailyStats.copy(steps = dailyStats.steps + stepsIncrement)
        dailyStats = updatedStats
        prefs.saveDailyStats(updatedStats)

        // Real background system notification on activity update
        NotificationHelper.showNotification(
            context,
            "Steps Registered! ⚡",
            "Logged +$stepsIncrement steps. Total: ${updatedStats.steps}/${dailyGoals.stepsGoal} steps.",
            "goals"
        )

        // Check if steps achieved target first time today
        if (updatedStats.steps >= dailyGoals.stepsGoal && (updatedStats.steps - stepsIncrement) < dailyGoals.stepsGoal) {
            val format = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val alert = AppNotification(
                UUID.randomUUID().toString(),
                "Steps Target Met! 🎉",
                "Fantastic! You met your steps target of ${dailyGoals.stepsGoal} steps today! Keep optimizing output.",
                format.format(Date()),
                false,
                "goals"
            )
            val updatedNotifs = listOf(alert) + notificationsList
            notificationsList = updatedNotifs
            prefs.saveNotifications(updatedNotifs)
            
            NotificationHelper.showNotification(
                context,
                "Steps Target Met! 🎉",
                "Outstanding! You met your target of ${dailyGoals.stepsGoal} steps today. Journey on!",
                "goals"
            )
            Toast.makeText(context, "Goal Achieved: Steps Target Met! 🎉", Toast.LENGTH_LONG).show()
        }
    }

    val addWater: (Int) -> Unit = { mlIncrement ->
        val oldIntake = dailyStats.waterIntake
        val newIntake = (dailyStats.waterIntake + mlIncrement).coerceAtLeast(0)
        val updatedStats = dailyStats.copy(waterIntake = newIntake)
        dailyStats = updatedStats
        prefs.saveDailyStats(updatedStats)

        // Real background system notification on activity update
        NotificationHelper.showNotification(
            context,
            "Fluid Logged! 💧",
            "Added +${mlIncrement}ml water. Total: ${newIntake}/${dailyGoals.waterGoal}ml.",
            "water"
        )

        // Check if water achieved target first time today
        if (newIntake >= dailyGoals.waterGoal && oldIntake < dailyGoals.waterGoal) {
            val format = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val alert = AppNotification(
                UUID.randomUUID().toString(),
                "Dehydration Target Overcome! 💧",
                "Congratulations! You fully completed your hydration target of ${dailyGoals.waterGoal}ml of water fluid intake today.",
                format.format(Date()),
                false,
                "water"
            )
            val updatedNotifs = listOf(alert) + notificationsList
            notificationsList = updatedNotifs
            prefs.saveNotifications(updatedNotifs)

            NotificationHelper.showNotification(
                context,
                "Hydration Completed! 💧",
                "Phenomenal! Your metabolic cells are 100% hydrated.",
                "water"
            )
            Toast.makeText(context, "Hydration Target Met! 💧", Toast.LENGTH_SHORT).show()
        }
    }

    val clearWater: () -> Unit = {
        val updatedStats = dailyStats.copy(waterIntake = 0)
        dailyStats = updatedStats
        prefs.saveDailyStats(updatedStats)
        
        NotificationHelper.showNotification(
            context,
            "Hydration Cleared 💧",
            "Daily fluid log reset to 0ml.",
            "water"
        )
    }

    val simulateRandomNotification: () -> Unit = {
        val randomAlertTitles = listOf(
            "Time to crush today's workout! 🔥",
            "Hydration reminder! 💧",
            "Consistence warning! ⚡",
            "Aesthetics update: 🧬"
        )
        val randomAlertMessages = listOf(
            "Push through your limits. High performance awaits you at the training floor today! Log a quick gym session.",
            "Water is the optimal fluid to fuel cells. Drink a quick 250ml glass now to maintain lean muscle hydration.",
            "Consistency is the true accelerator of biometric gains. Don't let your streak slip today!",
            "Did you know? Consistent cardio recovery exercises raise vascular capillary volumes and recovery metabolisms."
        )
        val randomTypes = listOf("workout", "water", "streak", "system")

        val index = (0..3).random()
        val format = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val alert = AppNotification(
            UUID.randomUUID().toString(),
            randomAlertTitles[index],
            randomAlertMessages[index],
            format.format(Date()),
            false,
            randomTypes[index]
        )

        val updatedNotifs = listOf(alert) + notificationsList
        notificationsList = updatedNotifs
        prefs.saveNotifications(updatedNotifs)
        Toast.makeText(context, "New Dispatch: ${alert.title}", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBackground,
        bottomBar = {
            if (currentScreen != "Splash" && currentScreen != "Onboarding") {
                FitFusionBottomNav(
                    currentScreen = currentScreen,
                    unreadAlertsCount = unreadNotificationsCount,
                    onTabSelected = { currentScreen = it }
                )
            }
        }
    ) { innerPadding ->
        
        // Handle Backstack Transitions gracefully with AnimatedContent
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "screenTransitions"
        ) { screen ->
            val screenModifier = Modifier.padding(innerPadding)
            
            when (screen) {
                "Splash" -> SplashScreen(onSplashFinished = { 
                    currentScreen = if (prefs.isOnboardingCompleted()) "Home" else "Onboarding" 
                })
                "Onboarding" -> OnboardingScreen(
                    onOnboardingFinished = { profile, goals, stats, waterOn, waterHour, waterMin, workoutOn, workoutHour, workoutMin ->
                        // Save profile
                        prefs.saveUserProfile(profile)
                        userProfile = profile
                        
                        // Save custom goals computed based on input
                        prefs.saveDailyGoals(goals)
                        dailyGoals = goals
                        
                        // Save fresh, clean daily statistics
                        prefs.saveDailyStats(stats)
                        dailyStats = stats
                        
                        // Save background alarm reminder details
                        prefs.setWaterReminderEnabled(waterOn)
                        prefs.setWaterReminderTime(waterHour, waterMin)
                        prefs.setWorkoutReminderEnabled(workoutOn)
                        prefs.setWorkoutReminderTime(workoutHour, workoutMin)
                        
                        // Cancel any previous and schedule new active reminders
                        if (waterOn) {
                            NotificationHelper.scheduleWaterReminder(context, waterHour, waterMin)
                        } else {
                            NotificationHelper.cancelWaterReminder(context)
                        }
                        
                        if (workoutOn) {
                            NotificationHelper.scheduleWorkoutReminder(context, workoutHour, workoutMin)
                        } else {
                            NotificationHelper.cancelWorkoutReminder(context)
                        }
                        
                        val alert = AppNotification(
                            UUID.randomUUID().toString(),
                            "Athlete Bio Formed! 🎉",
                            "Welcome, ${profile.username}! Goals: ${goals.stepsGoal} steps, ${goals.waterGoal}ml hydration, and ${goals.caloriesGoal} kcal physical output.",
                            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
                            false,
                            "system"
                        )
                        val updatedNotifs = listOf(alert)
                        notificationsList = updatedNotifs
                        prefs.saveNotifications(updatedNotifs)

                        NotificationHelper.showNotification(
                            context = context,
                            title = "Athlete Bio Formed! 🎉",
                            message = "Welcome, ${profile.username}! Daily targets of ${goals.stepsGoal} steps and ${goals.waterGoal}ml fluids are active.",
                            iconType = "system"
                        )
                        
                        // Clear pre-populated workouts for fresh profile
                        prefs.saveWorkouts(emptyList())
                        workoutsList = emptyList()
                        
                        prefs.setOnboardingCompleted(true)
                        currentScreen = "Home"
                    }
                )
                "Home" -> DashboardScreen(
                    userProfile = userProfile,
                    dailyGoals = dailyGoals,
                    dailyStats = dailyStats,
                    workoutMinutesToday = workoutMinutesToday,
                    workoutCaloriesToday = workoutCaloriesToday,
                    onAddSteps = addSteps,
                    onOpenWaterTracker = { activeWaterTrackerDialog = true },
                    onOpenBmiCalculator = { activeBmiCalculatorDialog = true },
                    onOpenDailyGoals = { activeDailyGoalsDialog = true },
                    modifier = screenModifier
                )
                "Progress" -> ProgressScreen(
                    workouts = workoutsList,
                    stepsGoal = dailyGoals.stepsGoal,
                    waterGoal = dailyGoals.waterGoal,
                    modifier = screenModifier
                )
                "Workout" -> WorkoutScreen(
                    workouts = workoutsList,
                    onAddWorkout = { newWorkout ->
                        prefs.addWorkout(newWorkout)
                        workoutsList = prefs.getWorkouts()
                        
                        // Increment streak if first workout of the day
                        if (workoutCountToday == 0) {
                            val newStats = dailyStats.copy(currentStreak = dailyStats.currentStreak + 1)
                            dailyStats = newStats
                            prefs.saveDailyStats(newStats)
                        }

                        // Emit success notification
                        val format = SimpleDateFormat("hh:mm a", Locale.getDefault())
                        val alert = AppNotification(
                            UUID.randomUUID().toString(),
                            "Session Logged! 🔥",
                            "Your session '${newWorkout.title}' representing ${newWorkout.durationMinutes} mins in ${newWorkout.category} was successfully locked in.",
                            format.format(Date()),
                            false,
                            "workout"
                        )
                        val updatedNotifs = listOf(alert) + notificationsList
                        notificationsList = updatedNotifs
                        prefs.saveNotifications(updatedNotifs)
                        
                        NotificationHelper.showNotification(
                            context,
                            "Active Session Logged! 🔥",
                            "Session '${newWorkout.title}' representing ${newWorkout.durationMinutes} mins loaded.",
                            "workout"
                        )
                    },
                    onEditWorkout = { updatedWorkout ->
                        prefs.updateWorkout(updatedWorkout)
                        workoutsList = prefs.getWorkouts()
                        
                        NotificationHelper.showNotification(
                            context,
                            "Workout Session Updated ⚡",
                            "Your changes for workout '${updatedWorkout.title}' were finalized.",
                            "workout"
                        )
                        Toast.makeText(context, "Session updated!", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteWorkout = { workoutId ->
                        prefs.deleteWorkout(workoutId)
                        workoutsList = prefs.getWorkouts()
                        
                        NotificationHelper.showNotification(
                            context,
                            "Workout Session Removed ❌",
                            "Successfully erased session from physical history records.",
                            "workout"
                        )
                        Toast.makeText(context, "Session wiped!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = screenModifier
                )
                "Notifications" -> NotificationsScreen(
                    notifications = notificationsList,
                    onSimulateNotification = simulateRandomNotification,
                    onClearAll = {
                        prefs.clearNotifications()
                        notificationsList = emptyList()
                    },
                    onMarkAllRead = {
                        prefs.markNotificationsAsRead()
                        notificationsList = prefs.getNotifications()
                    },
                    modifier = screenModifier
                )
                "Profile" -> ProfileScreen(
                    userProfile = userProfile,
                    totalWorkouts = workoutsList.size,
                    totalCaloriesBurned = workoutsList.sumOf { it.caloriesBurned },
                    currentStreak = dailyStats.currentStreak,
                    waterIntakeToday = dailyStats.waterIntake,
                    waterGoal = dailyGoals.waterGoal,
                    hasYoga = hasYoga,
                    hasGym = hasGym,
                    hasRunning = hasRunning,
                    onUpdateProfile = { updatedProfile ->
                        prefs.saveUserProfile(updatedProfile)
                        userProfile = updatedProfile
                        Toast.makeText(context, "Athlete Profile locked in!", Toast.LENGTH_SHORT).show()
                    },
                    onOpenSettings = { activeSettingsDialog = true },
                    onOpenBmi = { activeBmiCalculatorDialog = true },
                    modifier = screenModifier
                )
            }
        }

        // --- Dialog overlays render layers below ---
        // 1. Water Tracker Overlay Dialogue
        if (activeWaterTrackerDialog) {
            WaterTrackerDialog(
                waterIntakeMl = dailyStats.waterIntake,
                waterGoalMl = dailyGoals.waterGoal,
                onAddWater = addWater,
                onResetWater = clearWater,
                onDismiss = { activeWaterTrackerDialog = false }
            )
        }

        // 2. BMI Calculator Overlay Dialogue
        if (activeBmiCalculatorDialog) {
            BmiCalculatorDialog(
                initialHeightCm = userProfile.heightCm,
                initialWeightKg = userProfile.weightKg,
                onDismiss = { activeBmiCalculatorDialog = false },
                onSaveProfile = { newHeight, newWeight ->
                    val updated = userProfile.copy(heightCm = newHeight, weightKg = newWeight)
                    userProfile = updated
                    prefs.saveUserProfile(updated)
                    Toast.makeText(context, "Metrics updated!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // 3. Daily Goals Settings Overlay Dialogue
        if (activeDailyGoalsDialog) {
            DailyGoalsDialog(
                currentGoals = dailyGoals,
                onDismiss = { activeDailyGoalsDialog = false },
                onSaveGoals = { newGoals ->
                    prefs.saveDailyGoals(newGoals)
                    dailyGoals = newGoals
                    Toast.makeText(context, "Daily goals optimized!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // 4. Global Settings Overlay Dialogue
        if (activeSettingsDialog) {
            SettingsDialog(
                notificationsEnabled = prefs.isNotificationsEnabled(),
                onNotificationsToggled = { enabled ->
                    prefs.setNotificationsEnabled(enabled)
                    Toast.makeText(
                        context,
                        if (enabled) "Smart dispatches active!" else "Dispatches silent.",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onResetData = {
                    prefs.resetAllData()
                    
                    // Full state reset reflect
                    userProfile = prefs.getUserProfile()
                    dailyGoals = prefs.getDailyGoals()
                    dailyStats = prefs.getDailyStats()
                    workoutsList = prefs.getWorkouts()
                    notificationsList = prefs.getNotifications()
                    
                    // Return user directly to biometrics onboarding
                    currentScreen = "Onboarding"
                    Toast.makeText(context, "All records wiped! Biometrics initializing...", Toast.LENGTH_LONG).show()
                },
                onDismiss = { activeSettingsDialog = false }
            )
        }
    }
}

@Composable
fun FitFusionBottomNav(
    currentScreen: String,
    unreadAlertsCount: Int,
    onTabSelected: (String) -> Unit
) {
    val tabs = listOf(
        Triple("Home", Icons.Default.Home, Icons.Outlined.Home),
        Triple("Progress", Icons.Default.BarChart, Icons.Outlined.BarChart),
        Triple("Workout", Icons.Default.FitnessCenter, Icons.Outlined.FitnessCenter),
        Triple("Notifications", Icons.Default.Notifications, Icons.Outlined.Notifications),
        Triple("Profile", Icons.Default.Person, Icons.Outlined.Person)
    )

    NavigationBar(
        containerColor = SurfaceCard,
        contentColor = NeonGreen,
        tonalElevation = 8.dp,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .border(width = 0.5.dp, color = GlassBorder, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {
        tabs.forEach { (tabName, filledIcon, outlinedIcon) ->
            val isSelected = currentScreen == tabName
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tabName) },
                icon = {
                    Box {
                        Icon(
                            imageVector = if (isSelected) filledIcon else outlinedIcon,
                            contentDescription = tabName,
                            tint = if (isSelected) NeonGreen else TextGray,
                            modifier = Modifier.size(24.dp)
                        )
                        
                        // Active Notification Counter Badge tag
                        if (tabName == "Notifications" && unreadAlertsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-4).dp)
                                    .background(Color.Red, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "$unreadAlertsCount",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                },
                label = {
                    Text(
                        text = tabName,
                        color = if (isSelected) NeonGreen else TextGray,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NeonGreen,
                    unselectedIconColor = TextGray,
                    indicatorColor = NeonGreen.copy(alpha = 0.1f)
                )
            )
        }
    }
}
