package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.models.AchievementBadge
import com.example.models.UserProfile
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    totalWorkouts: Int,
    totalCaloriesBurned: Int,
    currentStreak: Int,
    waterIntakeToday: Int,
    waterGoal: Int,
    hasYoga: Boolean,
    hasGym: Boolean,
    hasRunning: Boolean,
    onUpdateProfile: (UserProfile) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBmi: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditProfileDialog by remember { mutableStateOf(false) }

    // Dynamically calculate which achievements are unlocked
    val badges = listOf(
        AchievementBadge(
            "1",
            "Ignition Start",
            "Begin your ultimate fitness track with FitFusion.",
            "rocket",
            true,
            1.0f,
            "1/1 Session"
        ),
        AchievementBadge(
            "2",
            "Aqua Centurion",
            "Hit your dehydration target of ${waterGoal}ml of fluid.",
            "water",
            waterIntakeToday >= waterGoal,
            (waterIntakeToday.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f),
            "$waterIntakeToday / $waterGoal ml"
        ),
        AchievementBadge(
            "3",
            "Streak Catalyst",
            "Log fitness activities for 3 consecutive days.",
            "streak",
            currentStreak >= 3,
            (currentStreak.toFloat() / 3f).coerceIn(0f, 1f),
            "$currentStreak / 3 Days"
        ),
        AchievementBadge(
            "4",
            "Vortex Shredder",
            "Log 5 workouts total in your history logs.",
            "trophy",
            totalWorkouts >= 5,
            (totalWorkouts.toFloat() / 5f).coerceIn(0f, 1f),
            "$totalWorkouts / 5 Sessions"
        ),
        AchievementBadge(
            "5",
            "Gravity Defier",
            "Complete a heavy Iron / Gym training session.",
            "gym",
            hasGym,
            if (hasGym) 1f else 0f,
            if (hasGym) "Unveiled" else "0/1 Session"
        ),
        AchievementBadge(
            "6",
            "Zen Flow State",
            "Log a Yoga activity to recover and flex muscle fibers.",
            "yoga",
            hasYoga,
            if (hasYoga) 1f else 0f,
            if (hasYoga) "Unveiled" else "0/1 Session"
        )
    )

    val unlockedCount = badges.count { it.isUnlocked }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ATHLETE PROFILE",
                    color = NeonGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Fitness Identity",
                    color = PureWhite,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Gear Icon to launch settings sheet
            IconButton(
                onClick = onOpenSettings,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = SurfaceCard,
                    contentColor = NeonGreen
                ),
                modifier = Modifier.border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings"
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Profile Avatar and Identity Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SurfaceCard, Color.Black.copy(alpha = 0.5f))
                    ),
                    RoundedCornerShape(18.dp)
                )
                .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Glow avatar
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(32.dp))
                        .border(1.dp, NeonGreen, RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar",
                        tint = NeonGreen,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userProfile.username,
                        color = PureWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(NeonGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = userProfile.fitnessLevel.uppercase(),
                                color = NeonGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { showEditProfileDialog = true },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = NeonGreen
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Profile"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Core Numeric Fitness Core Stats Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatsGridBlock(
                title = "WORKOUTS",
                value = "$totalWorkouts",
                sub = "Completed",
                icon = Icons.Default.FitnessCenter,
                tint = NeonGreen,
                modifier = Modifier.weight(1f)
            )
            StatsGridBlock(
                title = "FIRE KILLS",
                value = "$totalCaloriesBurned",
                sub = "Total Kcal",
                icon = Icons.Default.LocalFireDepartment,
                tint = BrightOrange,
                modifier = Modifier.weight(1f)
            )
            StatsGridBlock(
                title = "STREAK",
                value = "$currentStreak",
                sub = "Consecutive",
                icon = Icons.Default.FlashOn,
                tint = GymYellow,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BMI Card launcher
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard, RoundedCornerShape(16.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                .clickable { onOpenBmi() }
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonitorWeight,
                            contentDescription = "Weight",
                            tint = ElectricBlue
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "HEALTH INDEX (BMI)",
                            color = PureWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${userProfile.weightKg} kg  •  ${userProfile.heightCm} cm",
                            color = TextGray,
                            fontSize = 11.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = NeonGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Badges Section Headline
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "badge collection".uppercase(),
                color = PureWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "$unlockedCount / ${badges.size} UNLOCKED",
                color = NeonGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Custom Grid for badges
        // We use simple nested Rows since we are in a vertical scroll state
        badges.chunked(3).forEach { chunk ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                chunk.forEach { badge ->
                    BadgeGridItem(
                        badge = badge,
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Add phantom boxes if chunk length is < 3
                if (chunk.size < 3) {
                    repeat(3 - chunk.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp)) // Avoid navigation cutoff
    }

    // Modal Profile Edit
    if (showEditProfileDialog) {
        EditProfileDialog(
            profile = userProfile,
            onDismiss = { showEditProfileDialog = false },
            onSave = {
                onUpdateProfile(it)
                showEditProfileDialog = false
            }
        )
    }
}

@Composable
fun StatsGridBlock(
    title: String,
    value: String,
    sub: String,
    icon: ImageVector,
    tint: Color,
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
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                color = PureWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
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

@Composable
fun BadgeGridItem(
    badge: AchievementBadge,
    modifier: Modifier = Modifier
) {
    val opacity = if (badge.isUnlocked) 1.0f else 0.35f
    val glowTintColor = if (badge.isUnlocked) NeonGreen else GlassBorder

    val iconVector = when (badge.iconName) {
        "rocket" -> Icons.Default.RocketLaunch
        "water" -> Icons.Default.LocalActivity
        "streak" -> Icons.Default.OfflineBolt
        "trophy" -> Icons.Default.EmojiEvents
        "gym" -> Icons.Default.FitnessCenter
        else -> Icons.Default.AccessibilityNew
    }

    Box(
        modifier = modifier
            .height(130.dp)
            .background(SurfaceCard, RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = if (badge.isUnlocked) NeonGreen.copy(alpha = 0.4f) else GlassBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .border(
                        1.dp,
                        if (badge.isUnlocked) NeonGreen else Color.Transparent,
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = if (badge.isUnlocked) NeonGreen else TextGray,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = badge.title,
                color = if (badge.isUnlocked) PureWhite else OffWhite.copy(alpha = 0.4f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            
            Text(
                text = badge.description,
                color = TextGray,
                fontSize = 8.sp,
                lineHeight = 11.sp,
                maxLines = 2,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Small indicator label
            Text(
                text = badge.targetString,
                color = if (badge.isUnlocked) NeonGreen else TextGray,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var username by remember { mutableStateOf(profile.username) }
    var fitnessLevel by remember { mutableStateOf(profile.fitnessLevel) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight()
                .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(DarkBackground),
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SurfaceCard, DarkBackground)
                        )
                    )
                    .padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ATHLETE IDENTITY SECRETS",
                            color = NeonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Edit Athlete Profile",
                            color = PureWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.05f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = PureWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Input name
                Text(
                    text = "ATHLETE ALIAS / NAME",
                    color = PureWhite.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                TextField(
                    value = username,
                    onValueChange = { username = it },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = OffWhite,
                        focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.3f),
                        focusedIndicatorColor = NeonGreen,
                        unfocusedIndicatorColor = GlassBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Fitness level chips selector
                Text(
                    text = "FITNESS EXPERIENCE LEVEL",
                    color = PureWhite.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                val levels = listOf("Beginner", "Intermediate", "Advanced")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    levels.forEach { level ->
                        val isSel = fitnessLevel == level
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSel) NeonGreen.copy(alpha = 0.15f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSel) NeonGreen else GlassBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { fitnessLevel = level }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = level,
                                color = if (isSel) NeonGreen else OffWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Save Action Button
                Button(
                    onClick = {
                        onSave(profile.copy(username = username.trim(), fitnessLevel = fitnessLevel))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
                ) {
                    Text(
                        text = "LOCK IN PROFILE DISPATCH",
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
