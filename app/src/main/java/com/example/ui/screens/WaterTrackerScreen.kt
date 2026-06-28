package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.roundToInt
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterTrackerDialog(
    waterIntakeMl: Int,
    waterGoalMl: Int,
    onAddWater: (Int) -> Unit,
    onResetWater: () -> Unit,
    onDismiss: () -> Unit
) {
    val progress = (waterIntakeMl.toFloat() / waterGoalMl.toFloat()).coerceIn(0f, 1f)
    
    // Wave animation offset using InfiniteTransition
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveOffset"
    )

    // Fluid rise animation
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "fluidRise"
    )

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
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "HYDRATION DISPATCH",
                            color = NeonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Daily Water Intake",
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

                Spacer(modifier = Modifier.height(24.dp))

                // Animated Fluid Glass Canvas
                Box(
                    modifier = Modifier
                        .size(width = 160.dp, height = 220.dp)
                        .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                        .border(1.dp, ElectricBlue.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        
                        // Draw glass outline bounds (slightly tapered)
                        val bottomWidthOffset = w * 0.15f
                        val glassPath = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(bottomWidthOffset, h)
                            lineTo(w - bottomWidthOffset, h)
                            lineTo(w, 0f)
                        }
                        
                        // Draw glass base line/stroke
                        drawPath(
                            path = glassPath,
                            color = ElectricBlue.copy(alpha = 0.3f),
                            style = Stroke(width = 3.dp.toPx())
                        )

                        // Draw water inside glass (cut with a clip bounds)
                        val fillHeight = h * animatedProgress
                        if (fillHeight > 0) {
                            val waterPath = Path().apply {
                                val topY = h - fillHeight
                                moveTo(bottomWidthOffset * (1 - animatedProgress), topY)
                                
                                // Draw a sinus-curve wave
                                val waveSteps = 40
                                val stepSize = w / waveSteps
                                for (i in 0..waveSteps) {
                                    val currX = i * stepSize
                                    // Math.sin for fluid motion
                                    val waveY = topY + Math.sin((i * 0.3 + waveOffset).toDouble()).toFloat() * 6.dp.toPx() * (1f - animatedProgress).coerceAtLeast(0.1f)
                                    lineTo(currX, waveY)
                                }
                                
                                // Right tapered bound
                                lineTo(w - bottomWidthOffset * (1 - animatedProgress), h)
                                lineTo(bottomWidthOffset * (1 - animatedProgress), h)
                                close()
                            }
                            
                            // Fill water with beautiful electric fluid gradient
                            drawPath(
                                path = waterPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(ElectricBlue, NeonCyan.copy(alpha = 0.4f))
                                )
                            )
                        }
                    }

                    // Numeric percentage overlay text
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(progress * 100).roundToInt()}%",
                            color = PureWhite,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "$waterIntakeMl / $waterGoalMl ml",
                            color = ElectricBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Core Increment Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WaterLogButton(
                        label = "+250ml",
                        sub = "Glass",
                        icon = Icons.Default.LocalDrink,
                        onClick = { onAddWater(250) },
                        modifier = Modifier.weight(1f)
                    )
                    WaterLogButton(
                        label = "+500ml",
                        sub = "Bottle",
                        icon = Icons.Default.Opacity,
                        onClick = { onAddWater(500) },
                        modifier = Modifier.weight(1f)
                    )
                    WaterLogButton(
                        label = "+750ml",
                        sub = "Flask",
                        icon = Icons.Default.Opacity,
                        onClick = { onAddWater(750) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Adjustment actions (Minus water, or reset)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Undo last drop
                    TextButton(
                        onClick = { onAddWater(-250) },
                        enabled = waterIntakeMl > 0,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = TextGray,
                            disabledContentColor = TextGray.copy(alpha = 0.2f)
                        )
                    ) {
                        Text(
                            text = "UNDO LAST (-250ml)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    // Reset completely for the day
                    IconButton(
                        onClick = onResetWater,
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = Color.Red.copy(alpha = 0.7f),
                            containerColor = Color.Red.copy(alpha = 0.05f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restore,
                            contentDescription = "Reset fluid intake"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WaterLogButton(
    label: String,
    sub: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(SurfaceCard, RoundedCornerShape(12.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                color = PureWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = sub,
                color = TextGray,
                fontSize = 8.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}
