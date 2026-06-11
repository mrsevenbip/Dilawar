package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.UserProfile
import com.example.receiver.ReminderManager
import com.example.ui.theme.*

@Composable
fun ReminderSettingsCard(
    profile: UserProfile?,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val initialEnabled = profile?.reminderEnabled ?: false
    val initialHour = profile?.reminderHour ?: 8
    val initialMinute = profile?.reminderMinute ?: 0

    var isReminderOn by remember(initialEnabled) { mutableStateOf(initialEnabled) }
    var hour by remember(initialHour) { mutableStateOf(initialHour) }
    var minute by remember(initialMinute) { mutableStateOf(initialMinute) }

    // Check runtime permission state for Android 13+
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

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
        if (isGranted) {
            // Re-apply alarm if toggling on succeeded
            onUpdateReminder(true, hour, minute)
            ReminderManager.setDailyAlarm(context, hour, minute)
        } else {
            // Permission denied -> turn switch off to prevent confusion
            isReminderOn = false
            onUpdateReminder(false, hour, minute)
            ReminderManager.cancelAlarm(context)
        }
    }

    // Helper triggered on change
    fun applyChange(newEnabled: Boolean, newHour: Int, newMinute: Int) {
        if (newEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onUpdateReminder(true, newHour, newMinute)
                ReminderManager.setDailyAlarm(context, newHour, newMinute)
            }
        } else {
            onUpdateReminder(false, newHour, newMinute)
            ReminderManager.cancelAlarm(context)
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
            // Row Header with Switch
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
                            .background(TealAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Reminders",
                            tint = TealAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Daily Routine Alarm",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight
                        )
                        Text(
                            text = "Friendly push when workout time hits",
                            fontSize = 11.sp,
                            color = SlateGray
                        )
                    }
                }

                Switch(
                    checked = isReminderOn,
                    onCheckedChange = { checked ->
                        isReminderOn = checked
                        applyChange(checked, hour, minute)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TealAccent,
                        checkedTrackColor = TealAccent.copy(alpha = 0.4f),
                        uncheckedThumbColor = SlateGray,
                        uncheckedTrackColor = BgDark
                    )
                )
            }

            // Expandable Time Selection
            AnimatedVisibility(
                visible = isReminderOn,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    HorizontalDivider(color = CardBorderColor, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Set Workout Time",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Time tuning selectors (H / Min)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Hour controller
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(BgDark.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Hour", fontSize = 11.sp, color = SlateGray, fontWeight = FontWeight.SemiBold)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                TextButton(
                                    onClick = {
                                        hour = if (hour == 0) 23 else hour - 1
                                        applyChange(true, hour, minute)
                                    },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.width(36.dp)
                                ) {
                                    Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TealAccent)
                                }
                                Text(
                                    text = String.format("%02d", hour),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextLight,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                TextButton(
                                    onClick = {
                                        hour = if (hour == 23) 0 else hour + 1
                                        applyChange(true, hour, minute)
                                    },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.width(36.dp)
                                ) {
                                    Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TealAccent)
                                }
                            }
                        }

                        // Minute controller
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(BgDark.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Minute", fontSize = 11.sp, color = SlateGray, fontWeight = FontWeight.SemiBold)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                TextButton(
                                    onClick = {
                                        minute = if (minute == 0) 55 else ((minute - 5) / 5) * 5
                                        applyChange(true, hour, minute)
                                    },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.width(36.dp)
                                ) {
                                    Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TealAccent)
                                }
                                Text(
                                    text = String.format("%02d", minute),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextLight,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                TextButton(
                                    onClick = {
                                        minute = if (minute >= 55) 0 else ((minute + 5) / 5) * 5
                                        applyChange(true, hour, minute)
                                    },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.width(36.dp)
                                ) {
                                    Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TealAccent)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Clean localized 12h display status banner
                    val amPm = if (hour >= 12) "PM" else "AM"
                    val displayHour = when {
                        hour == 0 -> 12
                        hour > 12 -> hour - 12
                        else -> hour
                    }
                    val timeString = String.format("%d:%02d %s", displayHour, minute, amPm)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(TealAccent.copy(alpha = 0.10f))
                            .border(0.5.dp, TealAccent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Daily reminder scheduled at $timeString",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TealAccent
                        )
                    }

                    // Warning if SDK is >= 33 and check failed
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Error",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Notifications not enabled. Tap switcher to authorize.",
                                fontSize = 11.sp,
                                color = Color(0xFFEF4444),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
