package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.models.DailyGoals
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyGoalsDialog(
    currentGoals: DailyGoals,
    onDismiss: () -> Unit,
    onSaveGoals: (DailyGoals) -> Unit
) {
    var stepsGoal by remember { mutableStateOf(currentGoals.stepsGoal.toString()) }
    var caloriesGoal by remember { mutableStateOf(currentGoals.caloriesGoal.toString()) }
    var waterGoal by remember { mutableStateOf(currentGoals.waterGoal.toString()) }
    var workoutGoal by remember { mutableStateOf(currentGoals.workoutGoal.toString()) }

    var stepsError by remember { mutableStateOf(false) }
    var caloriesError by remember { mutableStateOf(false) }
    var waterError by remember { mutableStateOf(false) }
    var workoutError by remember { mutableStateOf(false) }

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
                            text = "TARGET OPTIMIZATION",
                            color = NeonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Adjust Daily Goals",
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

                // Inputs
                // Steps
                GoalInputField(
                    label = "DAILY STEPS TARGET",
                    value = stepsGoal,
                    placeholder = "10000",
                    isError = stepsError,
                    onValueChange = {
                        stepsGoal = it
                        stepsError = it.trim().toIntOrNull() == null || it.trim().toInt() <= 0
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Calories
                GoalInputField(
                    label = "DAILY CALORIES TARGET (kcal)",
                    value = caloriesGoal,
                    placeholder = "2500",
                    isError = caloriesError,
                    onValueChange = {
                        caloriesGoal = it
                        caloriesError = it.trim().toIntOrNull() == null || it.trim().toInt() <= 0
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Water
                GoalInputField(
                    label = "DAILY WATER TARGET (ml)",
                    value = waterGoal,
                    placeholder = "2500",
                    isError = waterError,
                    onValueChange = {
                        waterGoal = it
                        waterError = it.trim().toIntOrNull() == null || it.trim().toInt() <= 0
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Workout Minutes
                GoalInputField(
                    label = "DAILY WORKOUT TARGET (minutes)",
                    value = workoutGoal,
                    placeholder = "60",
                    isError = workoutError,
                    onValueChange = {
                        workoutGoal = it
                        workoutError = it.trim().toIntOrNull() == null || it.trim().toInt() <= 0
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Action buttons
                Button(
                    onClick = {
                        val s = stepsGoal.trim().toIntOrNull() ?: 10000
                        val c = caloriesGoal.trim().toIntOrNull() ?: 2500
                        val wa = waterGoal.trim().toIntOrNull() ?: 2500
                        val wo = workoutGoal.trim().toIntOrNull() ?: 60

                        if (s > 0 && c > 0 && wa > 0 && wo > 0) {
                            onSaveGoals(DailyGoals(s, c, wo, wa))
                            onDismiss()
                        } else {
                            stepsError = s <= 0
                            caloriesError = c <= 0
                            waterError = wa <= 0
                            workoutError = wo <= 0
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
                ) {
                    Text(
                        text = "LOCK IN NEW TARGETS",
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalInputField(
    label: String,
    value: String,
    placeholder: String,
    isError: Boolean,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = PureWhite.copy(alpha = 0.7f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(text = placeholder, color = TextGray) },
            singleLine = true,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = TextFieldDefaults.colors(
                focusedTextColor = PureWhite,
                unfocusedTextColor = OffWhite,
                focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                unfocusedContainerColor = Color.Black.copy(alpha = 0.3f),
                focusedIndicatorColor = NeonGreen,
                unfocusedIndicatorColor = GlassBorder,
                errorIndicatorColor = Color.Red,
                focusedLabelColor = NeonGreen
            ),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = if (isError) Color.Red.copy(alpha = 0.5f) else GlassBorder,
                    shape = RoundedCornerShape(10.dp)
                )
                .clip(RoundedCornerShape(10.dp))
        )
    }
}
