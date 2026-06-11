package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun BmiCalculatorCard(
    profile: UserProfile?,
    onUpdateBmi: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentWeight = profile?.weightKg ?: 78f
    val currentHeight = profile?.heightCm ?: 178f

    var isEditing by remember { mutableStateOf(false) }
    
    // Local copy of input values during editing, to allow smooth real-time visual updates
    var tempWeight by remember(currentWeight) { mutableStateOf(currentWeight) }
    var tempHeight by remember(currentHeight) { mutableStateOf(currentHeight) }

    // BMI Calculation (on the temporary values for instant feedback during editing)
    val heightInM = tempHeight / 100f
    val bmi = if (heightInM > 0f) tempWeight / (heightInM * heightInM) else 0f
    val formattedBmi = String.format("%.1f", bmi)

    // BMI Classification & styling
    val (statusLabel, statusColor, adviceText) = remember(bmi) {
        when {
            bmi < 18.5f -> Triple(
                "Underweight",
                TealAccent,
                "Focus on strength & power days. Prioritize steady, controlled movements and proper hydration/nutrition."
            )
            bmi < 25f -> Triple(
                "Normal",
                GreenSuccess,
                "Perfect fitness baseline! All routine days fully optimized. Maintain this active balance."
            )
            bmi < 30f -> Triple(
                "Overweight",
                AmberAccent,
                "High-burn activated! We recommend adding active jumping jack or running pacing to day workouts to maximize metabolic effect."
            )
            else -> Triple(
                "Obese",
                Color(0xFFEF4444),
                "Joint-safe adaptation active. Modify high-impact moves (like deep jump squats or heavy lunges) to steady holds or bodyweight wall sits."
            )
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateMedium),
        border = BorderStroke(1.dp, CardBorderColor),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
                .animateContentSize(
                    animationSpec = spring(stiffness = androidx.compose.animation.core.Spring.StiffnessLow)
                )
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "BMI Info",
                            tint = statusColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Body Stats & BMI Adjuster",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                }

                // Edit/Save toggle action button
                TextButton(
                    onClick = {
                        if (isEditing) {
                            // Save
                            onUpdateBmi(tempWeight, tempHeight)
                            isEditing = false
                        } else {
                            isEditing = true
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = TealAccent)
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                        contentDescription = if (isEditing) "Save BMI" else "Edit BMI",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isEditing) "Save" else "Adjust",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body content display
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1.2f)) {
                    Text(
                        text = "Current BMI",
                        fontSize = 11.sp,
                        color = SlateGray,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formattedBmi,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextLight
                        )
                        Box(
                            modifier = Modifier
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(statusColor.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = statusLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Weight: $tempWeight kg • Height: ${tempHeight.toInt()} cm",
                        fontSize = 12.sp,
                        color = SlateGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Personalized Advice box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgDark.copy(alpha = 0.5f))
                    .border(0.5.dp, CardBorderColor, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = adviceText,
                    fontSize = 12.sp,
                    color = TextLight.copy(alpha = 0.85f),
                    lineHeight = 16.sp
                )
            }

            // Editable region animated
            AnimatedVisibility(
                visible = isEditing,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .background(BgDark.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    // Weight slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "Weight",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight
                        )
                        Text(
                            text = "${String.format("%.1f", tempWeight)} kg",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealAccent
                        )
                    }
                    Slider(
                        value = tempWeight,
                        onValueChange = { tempWeight = (it * 10f).roundToInt() / 10f },
                        valueRange = 30f..150f,
                        colors = SliderDefaults.colors(
                            activeTrackColor = TealAccent,
                            inactiveTrackColor = SlateMedium,
                            thumbColor = TealAccent
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Height slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "Height",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight
                        )
                        Text(
                            text = "${tempHeight.toInt()} cm",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealAccent
                        )
                    }
                    Slider(
                        value = tempHeight,
                        onValueChange = { tempHeight = it.roundToInt().toFloat() },
                        valueRange = 100f..220f,
                        colors = SliderDefaults.colors(
                            activeTrackColor = TealAccent,
                            inactiveTrackColor = SlateMedium,
                            thumbColor = TealAccent
                        )
                    )
                }
            }
        }
    }
}
