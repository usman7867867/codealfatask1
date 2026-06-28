package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.models.DailyGoals
import com.example.models.DailyStats
import com.example.models.UserProfile
import com.example.ui.components.FitFusionLogo
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    modifier: Modifier = Modifier,
    onOnboardingFinished: (
        profile: UserProfile,
        goals: DailyGoals,
        stats: DailyStats,
        waterReminderEnabled: Boolean,
        waterHour: Int,
        waterMinute: Int,
        workoutReminderEnabled: Boolean,
        workoutHour: Int,
        workoutMinute: Int
    ) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Form attributes
    var name by remember { mutableStateOf("") }
    var heightInput by remember { mutableStateOf("170") }
    var weightInput by remember { mutableStateOf("70") }
    val goalsList = listOf(
        Pair("Weight Loss", "Focus on caloric deficit and high cardiovascular conditioning."),
        Pair("Weight Gain", "Emphasis on high nutritional mass and muscular surplus."),
        Pair("Build Muscle", "Optimize hypertrophy via progressive resistance load."),
        Pair("Maintain Fitness", "Support overall endurance, mobility and metabolic health.")
    )
    var selectedGoalIdx by remember { mutableStateOf(0) }

    // Reminders settings
    var waterReminderEnabled by remember { mutableStateOf(true) }
    var waterHour by remember { mutableStateOf(8) }  // 8 AM
    var waterMinute by remember { mutableStateOf(0) }
    var waterAmPm by remember { mutableStateOf("AM") }

    var workoutReminderEnabled by remember { mutableStateOf(true) }
    var workoutHour by remember { mutableStateOf(6) } // 6 PM
    var workoutMinute by remember { mutableStateOf(0) }
    var workoutAmPm by remember { mutableStateOf("PM") }

    // Permission Handler
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasNotificationPermission = granted
        }
    )

    // Trigger permission dialog on start
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // Branding Section
            FitFusionLogo(
                modifier = Modifier.size(110.dp),
                enableAnimation = false
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "BIOMETRICS INITIALIZATION",
                color = NeonGreen,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("onboarding_title")
            )

            Text(
                text = "Configure your official athlete file safely below. No fake details allowed.",
                color = TextGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // Section 1: Demographics Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, GlassBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. PERSONAL BIOMETRICS",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // ATHLETE NAME
                    Text(
                        text = "ATHLETE NAME",
                        color = NeonGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text("Enter full name...", color = TextGray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = OffWhite,
                            focusedBorderColor = NeonGreen,
                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                            focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("onboarding_name_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // HEIGHT (cm)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "HEIGHT (CM)",
                                color = NeonGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            OutlinedTextField(
                                value = heightInput,
                                onValueChange = { heightInput = it.filter { char -> char.isDigit() } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = OffWhite,
                                    focusedBorderColor = NeonGreen,
                                    unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                                    focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_height_input")
                            )
                        }

                        // WEIGHT (kg)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WEIGHT (KG)",
                                color = NeonGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            OutlinedTextField(
                                value = weightInput,
                                onValueChange = { weightInput = it.filter { char -> char.isDigit() || char == '.' } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = OffWhite,
                                    focusedBorderColor = NeonGreen,
                                    unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                                    focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_weight_input")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 2: Fitness Goal Selection
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, GlassBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "2. CHOOSE FITNESS FOCUS GOAL",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    goalsList.forEachIndexed { idx, item ->
                        val isSel = selectedGoalIdx == idx
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) NeonGreen.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.2f))
                                .border(
                                    width = if (isSel) 1.dp else 0.5.dp,
                                    color = if (isSel) NeonGreen else Color.Gray.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedGoalIdx = idx }
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = isSel,
                                    onClick = { selectedGoalIdx = idx },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = NeonGreen,
                                        unselectedColor = TextGray
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = item.first.uppercase(),
                                        color = if (isSel) NeonGreen else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = item.second,
                                        color = if (isSel) OffWhite else TextGray,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Normal,
                                        lineHeight = 12.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 3: Smart Background Reminders
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, GlassBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "3. SMART BACKGROUND REMINDERS",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "Receive localized background prompts directly at these precise user-selected timings.",
                        color = TextGray,
                        fontSize = 9.sp,
                        lineHeight = 12.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // WATER FLUID REMINDER
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = ElectricBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "DAILY WATER REMINDER",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Switch(
                            checked = waterReminderEnabled,
                            onCheckedChange = { waterReminderEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonGreen,
                                checkedTrackColor = NeonGreen.copy(alpha = 0.3f),
                                uncheckedThumbColor = TextGray,
                                uncheckedTrackColor = Color.Black
                            )
                        )
                    }

                    AnimatedVisibility(visible = waterReminderEnabled) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "TRIGGER AT: ${String.format("%02d", waterHour)}:${String.format("%02d", waterMinute)} $waterAmPm",
                                color = NeonGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Hour Selector
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (waterHour > 1) waterHour-- else waterHour = 12 },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = null, tint = NeonGreen)
                                    }
                                    Text(
                                        text = "$waterHour h",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { if (waterHour < 12) waterHour++ else waterHour = 1 },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = NeonGreen)
                                    }
                                }

                                // Minute Selector
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            waterMinute = (waterMinute - 15).let { if (it < 0) 45 else it }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = null, tint = NeonGreen)
                                    }
                                    Text(
                                        text = "${String.format("%02d", waterMinute)} m",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = {
                                            waterMinute = (waterMinute + 15).let { if (it > 45) 0 else it }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = NeonGreen)
                                    }
                                }

                                // AM/PM Selector
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(NeonGreen.copy(alpha = 0.2f))
                                        .clickable { waterAmPm = if (waterAmPm == "AM") "PM" else "AM" }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = waterAmPm,
                                        color = NeonGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // WORKOUT ATHLETE REMINDER
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = NeonGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "DAILY WORKOUT ALERT",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Switch(
                            checked = workoutReminderEnabled,
                            onCheckedChange = { workoutReminderEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonGreen,
                                checkedTrackColor = NeonGreen.copy(alpha = 0.3f),
                                uncheckedThumbColor = TextGray,
                                uncheckedTrackColor = Color.Black
                            )
                        )
                    }

                    AnimatedVisibility(visible = workoutReminderEnabled) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "TRIGGER AT: ${String.format("%02d", workoutHour)}:${String.format("%02d", workoutMinute)} $workoutAmPm",
                                color = NeonGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Hour Selector
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (workoutHour > 1) workoutHour-- else workoutHour = 12 },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = null, tint = NeonGreen)
                                    }
                                    Text(
                                        text = "$workoutHour h",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { if (workoutHour < 12) workoutHour++ else workoutHour = 1 },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = NeonGreen)
                                    }
                                }

                                // Minute Selector
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            workoutMinute = (workoutMinute - 15).let { if (it < 0) 45 else it }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = null, tint = NeonGreen)
                                    }
                                    Text(
                                        text = "${String.format("%02d", workoutMinute)} m",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = {
                                            workoutMinute = (workoutMinute + 15).let { if (it > 45) 0 else it }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = NeonGreen)
                                    }
                                }

                                // AM/PM Selector
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(NeonGreen.copy(alpha = 0.2f))
                                        .clickable { workoutAmPm = if (workoutAmPm == "AM") "PM" else "AM" }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = workoutAmPm,
                                        color = NeonGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Action: Lock In Details & Proceed
            Button(
                onClick = {
                    val athleteName = name.trim().ifEmpty { "Elite Athlete" }
                    val parsedHeight = heightInput.toFloatOrNull() ?: 170.0f
                    val parsedWeight = weightInput.toFloatOrNull() ?: 70.0f
                    val selectedGoal = goalsList[selectedGoalIdx].first

                    val computedProfile = UserProfile(
                        username = athleteName,
                        heightCm = parsedHeight,
                        weightKg = parsedWeight,
                        fitnessLevel = "Beginner"
                    )

                    // Computations based on user data & goal
                    val finalStepsGoal = when (selectedGoal) {
                        "Weight Loss" -> 11000
                        "Weight Gain" -> 6000
                        "Build Muscle" -> 8000
                        else -> 8000
                    }

                    // Water intake fluid math: weightKg * 35ml with variations per goal (increased for building muscle)
                    val baseFluid = (parsedWeight * 35).toInt()
                    val finalWaterGoal = when(selectedGoal) {
                        "Weight Loss" -> (baseFluid + 200).coerceAtLeast(2500)
                        "Build Muscle", "Weight Gain" -> (baseFluid + 500).coerceAtLeast(3000)
                        else -> baseFluid.coerceAtLeast(2000)
                    }

                    val finalCalorieGoal = when (selectedGoal) {
                        "Weight Loss" -> 2400
                        "Weight Gain" -> 2800
                        "Build Muscle" -> 2600
                        else -> 2300
                    }

                    val finalGoals = DailyGoals(
                        stepsGoal = finalStepsGoal,
                        waterGoal = finalWaterGoal,
                        caloriesGoal = finalCalorieGoal,
                        workoutGoal = 45
                    )

                    // Clear any raw mock logs from stats, starting fresh of fake history
                    val finalStats = DailyStats(
                        steps = 0,
                        waterIntake = 0,
                        currentStreak = 0
                    )

                    // Standard values converted to 24-hour clocks for system AlarmManager registrations
                    val wHour24 = convertTo24Hour(waterHour, waterAmPm)
                    val outHour24 = convertTo24Hour(workoutHour, workoutAmPm)

                    onOnboardingFinished(
                        computedProfile,
                        finalGoals,
                        finalStats,
                        waterReminderEnabled,
                        wHour24,
                        waterMinute,
                        workoutReminderEnabled,
                        outHour24,
                        workoutMinute
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_continue_button"),
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "INITIALIZE JOURNEY",
                    color = Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

private fun convertTo24Hour(hour: Int, amPm: String): Int {
    if (amPm == "AM") {
        return if (hour == 12) 0 else hour
    } else {
        return if (hour == 12) 12 else hour + 12
    }
}
