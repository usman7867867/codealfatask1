package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BmiCalculatorDialog(
    initialHeightCm: Float,
    initialWeightKg: Float,
    onDismiss: () -> Unit,
    onSaveProfile: (Float, Float) -> Unit
) {
    var height by remember { mutableStateOf(initialHeightCm) }
    var weight by remember { mutableStateOf(initialWeightKg) }

    // Calculate BMI
    val heightM = height / 100f
    val bmi = if (heightM > 0) weight / (heightM * heightM) else 0f
    val formattedBmi = String.format("%.1f", bmi)

    // BMI Category and suggestions
    val (category, color, advice) = when {
        bmi < 18.5f -> Triple(
            "Underweight",
            ElectricBlue,
            "Increase your daily calorie target with clean macronutrients to build quality lean mass. Focus on progressive strength training."
        )
        bmi < 25.0f -> Triple(
            "Optimal Mass",
            NeonGreen,
            "Your BMI is perfectly optimal! Keep crushing your goals and prioritize core conditioning, hydration, and clean recovery."
        )
        bmi < 30.0f -> Triple(
            "Overweight",
            BrightOrange,
            "Focus on lean aerobic conditioning, high-intensity intervals (HIIT), and slightly shaving down carb intake. Maintain a slight deficit."
        )
        else -> Triple(
            "Obese Range",
            Color.Red,
            "Prioritize consistent aerobic fitness, active walking routines, and a structured nutrition deficit. Drink at least 3L of water daily."
        )
    }

    val animatedIndicatorColor by animateColorAsState(targetValue = color, label = "categoryColor")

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
                            text = "METRIC ANALYZER",
                            color = NeonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "BMI Index Calculator",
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

                // Interactive Sliders
                // Height Slider
                Text(
                    text = "HEIGHT: ${height.roundToInt()} cm",
                    color = PureWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = height,
                    onValueChange = { height = it },
                    valueRange = 100f..220f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonGreen,
                        activeTrackColor = NeonGreen,
                        inactiveTrackColor = Color.Gray.copy(alpha = 0.2f)
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Weight Slider
                Text(
                    text = "WEIGHT: ${weight.roundToInt()} kg",
                    color = PureWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = weight,
                    onValueChange = { weight = it },
                    valueRange = 30f..150f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonGreen,
                        activeTrackColor = NeonGreen,
                        inactiveTrackColor = Color.Gray.copy(alpha = 0.2f)
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Glowing BMI Result Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .border(1.dp, animatedIndicatorColor.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Glowing score circle
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .border(2.dp, animatedIndicatorColor, RoundedCornerShape(100.dp))
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = formattedBmi,
                                    color = animatedIndicatorColor,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "BMI",
                                    color = animatedIndicatorColor.copy(alpha = 0.6f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Category & advice
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.uppercase(),
                                color = animatedIndicatorColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = advice,
                                color = OffWhite,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Apply Parameters Button
                Button(
                    onClick = {
                        onSaveProfile(height, weight)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
                ) {
                    Text(
                        text = "SAVE & SYNC METRICS",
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
