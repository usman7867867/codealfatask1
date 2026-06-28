package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.DailyGoals
import com.example.models.DailyStats
import com.example.models.UserProfile
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    userProfile: UserProfile,
    dailyGoals: DailyGoals,
    dailyStats: DailyStats,
    workoutMinutesToday: Int,
    workoutCaloriesToday: Int,
    onAddSteps: (Int) -> Unit,
    onOpenWaterTracker: () -> Unit,
    onOpenBmiCalculator: () -> Unit,
    onOpenDailyGoals: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Current date label
    val dateLabel = remember {
        val formatter = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault())
        formatter.format(Date())
    }

    // Motivational quote state
    val quotes = listOf(
        "No limits, only milestones. Smash through them! 🔥",
        "The body achieves what the mind believes. Power up! 💪",
        "Pain is momentary, physical glory is forever. Cruse on!",
        "Optimized hydrations fuel active engines. Drink up! 💧",
        "Consistency is the true accelerator of gains. Keep pushing!",
        "A 30-minute workout is only 2% of your day. No excuses. 🏋️",
        "Progress lies outside comfort zones. Power through today!"
    )
    val randomQuote = remember { quotes.shuffled().first() }

    // Stepper anim progress
    val progress = (dailyStats.steps.toFloat() / dailyGoals.stepsGoal.toFloat()).coerceIn(0f, 1f)
    val progressAnimation = remember { Animatable(0f) }
    LaunchedEffect(key1 = dailyStats.steps, key2 = dailyGoals.stepsGoal) {
        progressAnimation.animateTo(
            targetValue = progress,
            animationSpec = tween(1200, easing = FastOutSlowInEasing)
        )
    }

    // Celebration message banner overlay
    var showCelebration by remember { mutableStateOf(false) }
    LaunchedEffect(key1 = dailyStats.steps) {
        if (dailyStats.steps >= dailyGoals.stepsGoal) {
            showCelebration = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header Greeting & Animated Logo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = dateLabel.uppercase(),
                    color = NeonGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Welcome back, ${userProfile.username.split(" ").firstOrNull() ?: "HAMZA"}",
                    color = PureWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Streak Pill Indicator
            Box(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .border(1.dp, GymYellow, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = "Streak",
                        tint = GymYellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${dailyStats.currentStreak} DAYS",
                        color = PureWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Circular steps gauge core dashboard
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SurfaceCard, Color.Black.copy(alpha = 0.5f))
                    ),
                    RoundedCornerShape(24.dp)
                )
                .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Canvas ring
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 12.dp.toPx()
                        val w = size.width
                        val h = size.height
                        
                        // Background Ring Track
                        drawArc(
                            color = Color.Black.copy(alpha = 0.3f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(strokePx / 2, strokePx / 2),
                            size = Size(w - strokePx, h - strokePx),
                            style = Stroke(width = strokePx)
                        )

                        // Glowing Neon Green Active Ring Segment
                        drawArc(
                            color = NeonGreen,
                            startAngle = -90f,
                            sweepAngle = progressAnimation.value * 360f,
                            useCenter = false,
                            topLeft = Offset(strokePx / 2, strokePx / 2),
                            size = Size(w - strokePx, h - strokePx),
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    // Centred Step numerical text logs
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${dailyStats.steps}",
                            color = PureWhite,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "target: ${dailyGoals.stepsGoal}".uppercase(),
                            color = TextGray,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        
                        // Percentage progress label
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .background(NeonGreen.copy(alpha = 0.15f), RoundedCornerShape(30.dp))
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${(progress * 100).roundToInt()}% DONE",
                                color = NeonGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Steps addition actions buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onAddSteps(1000) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "+1,000 STEPS",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Button(
                        onClick = { onAddSteps(2500) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.05f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = "+2,500 STEPS",
                            color = PureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        // Active Goals Celebration Banner
        AnimatedVisibility(visible = showCelebration) {
            Box(
                modifier = Modifier
                    .fillPaddingAndMargin()
                    .background(NeonGreen.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                    .border(1.dp, NeonGreen, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Success",
                        tint = NeonGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "COMPETENCE UNLOCKED!",
                            color = NeonGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "You reached your steps target of ${dailyGoals.stepsGoal} steps today! Absolutely spectacular crushing! 🎉",
                            color = SafeWhite,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                    IconButton(onClick = { showCelebration = false }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = NeonGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily glassmorphic cards grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Calories card
            StatsCardBlock(
                title = "ENERGY OUT",
                value = "$workoutCaloriesToday kcal",
                target = "target ${dailyGoals.caloriesGoal}",
                icon = Icons.Default.LocalFireDepartment,
                color = BrightOrange,
                modifier = Modifier.weight(1f)
            )
            // Duration cardio card
            StatsCardBlock(
                title = "ACTIVE LIFE",
                value = "$workoutMinutesToday mins",
                target = "target ${dailyGoals.workoutGoal}",
                icon = Icons.Default.Schedule,
                color = GymYellow,
                modifier = Modifier.weight(1f)
            )
            // Water tracker card (Launcher trigger)
            StatsCardBlock(
                title = "HYDRATION",
                value = "${dailyStats.waterIntake} ml",
                target = "target ${dailyGoals.waterGoal}",
                icon = Icons.Default.Waves,
                color = ElectricBlue,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onOpenWaterTracker() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sub-screen / overlay cards launching section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // BMI Index launcher
            LauncherCardBlock(
                title = "HEIGHT & WEIGHT METRIC",
                label = "BMI Index Analzyer",
                sub = "Dynamic calculations",
                icon = Icons.Default.MonitorWeight,
                tint = ElectricBlue,
                onClick = onOpenBmiCalculator,
                modifier = Modifier.weight(1f)
            )

            // Adjust Daily Goals launcher
            LauncherCardBlock(
                title = "CALIBRATION OPTIMIZER",
                label = "Adjust Goals",
                sub = "Refine steps & kcal",
                icon = Icons.Default.FilterList,
                tint = GymYellow,
                onClick = onOpenDailyGoals,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quote of the day box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard, RoundedCornerShape(14.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = "ATHLETIC QUOTE OF THE SECTOR",
                    color = NeonGreen,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "\"$randomQuote\"",
                    color = OffWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp)) // Avoid navigation cutoff
    }
}

@Composable
fun StatsCardBlock(
    title: String,
    value: String,
    target: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(SurfaceCard, RoundedCornerShape(14.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Column {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                color = PureWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
            Text(
                text = title,
                color = PureWhite.copy(alpha = 0.5f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = target.uppercase(),
                color = TextGray,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun LauncherCardBlock(
    title: String,
    label: String,
    sub: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(SurfaceCard, RoundedCornerShape(14.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = label,
                color = PureWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = title,
                color = PureWhite.copy(alpha = 0.5f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = sub,
                color = TextGray,
                fontSize = 8.sp
            )
        }
    }
}

// Custom padding helpers
fun Modifier.fillPaddingAndMargin(): Modifier = this
    .fillMaxWidth()
    .padding(vertical = 12.dp)

val SafeWhite = Color(0xFFF2F2F2)
