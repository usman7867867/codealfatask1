package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.models.Workout
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    workouts: List<Workout>,
    onAddWorkout: (Workout) -> Unit,
    onEditWorkout: (Workout) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var workoutToEdit by remember { mutableStateOf<Workout?>(null) }
    var workoutToConfirmDelete by remember { mutableStateOf<Workout?>(null) }

    val categories = listOf("All", "Gym", "Running", "Yoga", "Cardio", "Cycling", "Home Workout")

    val filteredWorkouts = if (selectedCategoryFilter == "All") {
        workouts
    } else {
        workouts.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Screen Header title
            Text(
                text = "WORKOUT DISPATCH",
                color = NeonGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "Fitness Activities",
                color = PureWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            // Category Filter Scroll Row
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedCategoryFilter).coerceAtLeast(0),
                edgePadding = 0.dp,
                containerColor = Color.Transparent,
                divider = {},
                indicator = {},
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategoryFilter == category
                    Tab(
                        selected = isSelected,
                        onClick = { selectedCategoryFilter = category },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) NeonGreen else GlassBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .background(
                                color = if (isSelected) NeonGreen.copy(alpha = 0.12f) else SurfaceCard.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = category.uppercase(),
                            color = if (isSelected) NeonGreen else OffWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Workouts History List
            if (filteredWorkouts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = "Empty",
                            tint = TextGray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "NO COMPLETED ACTIVITIES DETECTED",
                            color = PureWhite.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "Tap the glowing + button below to log your workout session.",
                            color = TextGray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredWorkouts, key = { it.id }) { workout ->
                        WorkoutCard(
                            workout = workout,
                            onEdit = { workoutToEdit = workout },
                            onDelete = { workoutToConfirmDelete = workout }
                        )
                    }
                }
            }
        }

        // Floating Action Button to Add Workout (Glowing overlay)
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = NeonGreen,
            contentColor = Color.Black,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
                .border(2.dp, AccentGreen, RoundedCornerShape(16.dp))
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Workout",
                modifier = Modifier.size(28.dp)
            )
        }

        // Add Dialog
        if (showAddDialog) {
            WorkoutLoggingDialog(
                onDismiss = { showAddDialog = false },
                onSave = {
                    onAddWorkout(it)
                    showAddDialog = false
                }
            )
        }

        // Edit Dialog
        if (workoutToEdit != null) {
            WorkoutLoggingDialog(
                existingWorkout = workoutToEdit,
                onDismiss = { workoutToEdit = null },
                onSave = {
                    onEditWorkout(it)
                    workoutToEdit = null
                }
            )
        }

        // Delete Confirm Dialog
        if (workoutToConfirmDelete != null) {
            AlertDialog(
                onDismissRequest = { workoutToConfirmDelete = null },
                containerColor = SurfaceCard,
                title = {
                    Text(
                        text = "DELETE SICK SESSION?",
                        color = Color.Red,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to remove '${workoutToConfirmDelete?.title}'? This will permanently wipe this logged track from your progress stats.",
                        color = OffWhite,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            workoutToConfirmDelete?.id?.let(onDeleteWorkout)
                            workoutToConfirmDelete = null
                        }
                    ) {
                        Text("DELETE", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { workoutToConfirmDelete = null }) {
                        Text("CANCEL", color = PureWhite)
                    }
                },
                modifier = Modifier.border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            )
        }
    }
}

@Composable
fun WorkoutCard(
    workout: Workout,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val categoryIcon = getCategoryIcon(workout.category)
    val intensityColor = when (workout.intensity.lowercase()) {
        "low" -> ElectricBlue
        "medium" -> BrightOrange
        else -> Color.Red
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceCard, RoundedCornerShape(16.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Glowing round icon container
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                    .border(1.dp, NeonGreen.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = workout.category,
                    tint = NeonGreen,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Title and Details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = workout.title,
                        color = PureWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Intensity pill
                    Box(
                        modifier = Modifier
                            .border(0.5.dp, intensityColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .background(intensityColor.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = workout.intensity.uppercase(),
                            color = intensityColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Mins",
                        tint = TextGray,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = " ${workout.durationMinutes} mins ",
                        color = TextGray,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "Kcal",
                        tint = BrightOrange,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = " ${workout.caloriesBurned} kcal",
                        color = TextGray,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "•  ${formatDisplayDate(workout.date)}",
                        color = TextGray,
                        fontSize = 11.sp
                    )
                }

                if (workout.notes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = workout.notes,
                        color = OffWhite.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Edit / Delete Actions
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = OffWhite,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Red.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutLoggingDialog(
    existingWorkout: Workout? = null,
    onDismiss: () -> Unit,
    onSave: (Workout) -> Unit
) {
    var title by remember { mutableStateOf(existingWorkout?.title ?: "") }
    var category by remember { mutableStateOf(existingWorkout?.category ?: "Gym") }
    var durationMinutes by remember { mutableStateOf(existingWorkout?.durationMinutes ?: 30) }
    var caloriesBurned by remember { mutableStateOf(existingWorkout?.caloriesBurned ?: 240) }
    var intensity by remember { mutableStateOf(existingWorkout?.intensity ?: "Medium") }
    var notes by remember { mutableStateOf(existingWorkout?.notes ?: "") }

    var isAddingCustomCalories by remember { mutableStateOf(existingWorkout != null) }
    var notesError by remember { mutableStateOf(false) }

    // Automatic smart kcal estimator factor
    val categoryKcalFactorMap = mapOf(
        "Gym" to 8f,
        "Running" to 11f,
        "Yoga" to 4f,
        "Cardio" to 9f,
        "Cycling" to 10f,
        "Home Workout" to 6f
    )

    // Recalculate Calories if not manually modifying
    LaunchedEffect(key1 = durationMinutes, key2 = category) {
        if (!isAddingCustomCalories) {
            val factor = categoryKcalFactorMap[category] ?: 8f
            caloriesBurned = (durationMinutes * factor).roundToInt()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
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
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "METRIC LOGGING SYSTEM",
                            color = NeonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = if (existingWorkout == null) "Log Workout Session" else "Edit Activity Session",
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

                // Title Input
                Text(
                    text = "SESSION HEADLINE / TITLE",
                    color = PureWhite.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text(text = "e.g. Morning Muscle Crusher", color = TextGray) },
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

                // Category Selection Blocks (Grid layout style spacing)
                Text(
                    text = "WORKOUT CATEGORY",
                    color = PureWhite.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                val categoriesList = listOf("Gym", "Running", "Yoga", "Cardio", "Cycling", "Home Workout")
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick split: Row 1 of Categories
                    Box(modifier = Modifier.weight(1f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            categoriesList.subList(0, 3).forEach { cat ->
                                CategorySelectCard(
                                    category = cat,
                                    isSelected = category == cat,
                                    onClick = { category = cat }
                                )
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            categoriesList.subList(3, 6).forEach { cat ->
                                CategorySelectCard(
                                    category = cat,
                                    isSelected = category == cat,
                                    onClick = { category = cat }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Duration Slider
                Text(
                    text = "SESSION DURATION: $durationMinutes MINS",
                    color = PureWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Slider(
                    value = durationMinutes.toFloat(),
                    onValueChange = { durationMinutes = it.toInt() },
                    valueRange = 5f..180f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonGreen,
                        activeTrackColor = NeonGreen,
                        inactiveTrackColor = Color.Gray.copy(alpha = 0.2f)
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Calories Section (Auto or manual)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CALORIES BURNED: $caloriesBurned KCAL",
                        color = PureWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    TextButton(
                        onClick = { isAddingCustomCalories = !isAddingCustomCalories }
                    ) {
                        Text(
                            text = if (isAddingCustomCalories) "AUTO CALCULATE" else "CUSTOMIZE KCAL",
                            color = NeonGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                
                if (isAddingCustomCalories) {
                    Slider(
                        value = caloriesBurned.toFloat(),
                        onValueChange = { caloriesBurned = it.toInt() },
                        valueRange = 20f..1500f,
                        colors = SliderDefaults.colors(
                            thumbColor = BrightOrange,
                            activeTrackColor = BrightOrange,
                            inactiveTrackColor = Color.Gray.copy(alpha = 0.2f)
                        )
                    )
                } else {
                    Text(
                        text = "Estimating ~${caloriesBurned} kcal based on $durationMinutes minutes of $category activity.",
                        color = TextGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Intensity Level Selector
                Text(
                    text = "INTENSITY PROFILE",
                    color = PureWhite.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val levels = listOf("Low", "Medium", "High")
                    levels.forEach { lvl ->
                        val isSel = intensity == lvl
                        val color = when (lvl) {
                            "Low" -> ElectricBlue
                            "Medium" -> BrightOrange
                            else -> Color.Red
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSel) color.copy(alpha = 0.15f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSel) color else GlassBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { intensity = lvl }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lvl.uppercase(),
                                color = if (isSel) color else OffWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Notes input
                Text(
                    text = "POST-SESSION REFLECTIONS / NOTES",
                    color = PureWhite.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                TextField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = { Text(text = "Felt amazing, muscle pumps, or heart racing kpi details...", color = TextGray) },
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
                        .height(84.dp)
                        .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                )

                Spacer(modifier = Modifier.height(26.dp))

                // Confirm Action Button
                Button(
                    onClick = {
                        val sessionTitle = if (title.trim().isEmpty()) {
                            "$category Workout Session"
                        } else {
                            title.trim()
                        }
                        
                        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val todayStr = formatter.format(Date())

                        val workout = Workout(
                            id = existingWorkout?.id ?: UUID.randomUUID().toString(),
                            title = sessionTitle,
                            category = category,
                            durationMinutes = durationMinutes,
                            caloriesBurned = caloriesBurned,
                            date = existingWorkout?.date ?: todayStr,
                            intensity = intensity,
                            notes = notes.trim()
                        )
                        onSave(workout)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
                ) {
                    Text(
                        text = if (existingWorkout == null) "ESTABLISH SESSION LOG" else "LOCK LOG ALTERATIONS",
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

@Composable
fun CategorySelectCard(
    category: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icon = getCategoryIcon(category)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                color = if (isSelected) NeonGreen.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.2f)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) NeonGreen else GlassBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) NeonGreen else TextGray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = category,
                color = if (isSelected) PureWhite else OffWhite,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
            )
        }
    }
}

fun getCategoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "gym" -> Icons.Default.FitnessCenter
        "running" -> Icons.Default.DirectionsRun
        "yoga" -> Icons.Default.SelfImprovement
        "cardio" -> Icons.Default.Favorite
        "cycling" -> Icons.Default.DirectionsBike
        else -> Icons.Default.Home
    }
}

fun formatDisplayDate(dateStr: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = parser.parse(dateStr) ?: return dateStr
        val formatter = SimpleDateFormat("MMM dd", Locale.getDefault())
        formatter.format(date)
    } catch (e: Exception) {
        dateStr
    }
}
