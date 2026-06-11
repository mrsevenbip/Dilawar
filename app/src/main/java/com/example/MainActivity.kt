package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import com.example.ui.components.WorkoutAnimationCharacter
import com.example.ui.components.BmiCalculatorCard
import com.example.ui.components.ReminderSettingsCard

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize Room DB & Repository
        val database = AppDatabase.getDatabase(this)
        val repository = ProgressRepository(database.progressDao())
        
        // Initialize Master ViewModel
        val viewModel = ViewModelProvider(
            this,
            MainViewModelFactory(repository)
        )[MainViewModel::class.java]

        setContent {
            MyApplicationTheme {
                FitHomeApp(viewModel)
            }
        }
    }
}

@Composable
fun FitHomeApp(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val completedDays by viewModel.completedDays.collectAsStateWithLifecycle()
    val expandedDay by viewModel.expandedDay.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_scaffold"),
        containerColor = BgDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF312E81).copy(alpha = 0.15f), // subtle indigo depth glow
                            BgDark
                        ),
                        radius = 2000f
                    )
                )
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    val springSpec = spring<Float>(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth },
                        animationSpec = spring(stiffness = Spring.StiffnessLow)
                    ) + fadeIn() togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> -fullWidth },
                        animationSpec = spring(stiffness = Spring.StiffnessLow)
                    ) + fadeOut()
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    AppScreen.WELCOME -> {
                        WelcomeScreen(
                            onStartClicked = { viewModel.navigateTo(AppScreen.USER_INPUT) }
                        )
                    }
                    AppScreen.USER_INPUT -> {
                        UserInputScreen(
                            onProfileSaved = { name, goal, level ->
                                viewModel.saveUserProfile(name, goal, level)
                            }
                        )
                    }
                    AppScreen.DASHBOARD -> {
                        DashboardScreen(
                            profile = profile,
                            completedDays = completedDays,
                            expandedDay = expandedDay,
                            onDayToggled = { dayId ->
                                if (expandedDay == dayId) {
                                    viewModel.setExpandedDay(null)
                                } else {
                                    viewModel.setExpandedDay(dayId)
                                }
                            },
                            onStartDayWorkout = { dayPlan ->
                                viewModel.startWorkout(dayPlan)
                            },
                            onResetProgress = {
                                viewModel.testResetAll()
                            },
                            onManualProgressToggle = { dayNum ->
                                viewModel.toggleDayCompletion(dayNum)
                            },
                            onUpdateBmi = { weight, height ->
                                viewModel.updateBmiProfile(weight, height)
                            },
                            onUpdateReminder = { enabled, hour, min ->
                                viewModel.updateReminderSettings(enabled, hour, min)
                            }
                        )
                    }
                    AppScreen.ACTIVE_WORKOUT -> {
                        val activeDayPlan by viewModel.currentDayPlan.collectAsStateWithLifecycle()
                        val currentExerciseIdx by viewModel.currentExerciseIdx.collectAsStateWithLifecycle()
                        val timerSeconds by viewModel.timerSeconds.collectAsStateWithLifecycle()
                        val isTimerRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
                        val breathingState by viewModel.breathingState.collectAsStateWithLifecycle()
                        val breathingScale by viewModel.breathingScale.collectAsStateWithLifecycle()

                        activeDayPlan?.let { dayPlan ->
                            ActiveWorkoutScreen(
                                dayPlan = dayPlan,
                                currentIdx = currentExerciseIdx,
                                timerSeconds = timerSeconds,
                                isRunning = isTimerRunning,
                                breathingState = breathingState,
                                breathingScale = breathingScale,
                                onPlayPauseToggle = { viewModel.togglePlayPause() },
                                onSkip = { viewModel.skipCurrentExercise() },
                                onQuit = { viewModel.navigateTo(AppScreen.DASHBOARD) }
                            )
                        } ?: Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = TealAccent)
                        }
                    }
                    AppScreen.CELEBRATION -> {
                        CelebrationScreen(
                            profile = profile,
                            onFinish = { viewModel.navigateTo(AppScreen.DASHBOARD) }
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 1: WELCOME SCREEN
// ==========================================
@Composable
fun WelcomeScreen(onStartClicked: () -> Unit) {
    var startFadeIn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        startFadeIn = true
    }

    val alphaAnim by animateFloatAsState(
        targetValue = if (startFadeIn) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, easing = EaseOutCubic),
        label = "fade"
    )

    val translationAnim by animateDpAsState(
        targetValue = if (startFadeIn) 0.dp else 40.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "slide"
    )

    // Pulsing "Get Started" Scale Animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .graphicsLayer(alpha = alphaAnim, translationY = translationAnim.value),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Branding & Icon Title
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // High Fidelity Icon Frame
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, Brush.linearGradient(listOf(TealAccent, IndigoPrimary)), RoundedCornerShape(24.dp))
                    .background(SlateMedium),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = TealAccent,
                    modifier = Modifier.size(48.dp)
                )
            }

            Text(
                text = "FitHome",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                color = TextLight,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "7-Day No-Equipment Workout Tracker",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = TealAccent,
                textAlign = TextAlign.Center
            )
        }

        // Catchy message
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            colors = CardDefaults.cardColors(containerColor = SlateMedium.copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, CardBorderColor),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "No Gym? No Excuses.",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Text(
                    text = "Designed specifically to sculpt muscle, boost metabolic burn, and increase dynamic flexibility. Track your completions, see daily instructions, and power through 30-second timers directly from home.",
                    fontSize = 14.sp,
                    color = SlateGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        }

        // Action Button
        Button(
            onClick = onStartClicked,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .scale(pulseScale)
                .testTag("get_started_button"),
            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "GET STARTED",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    color = Color.White
                )
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
    }
}

private fun Modifier.boxShadowModifier(): Modifier {
    return this
}

// ==========================================
// SCREEN 2: INTERACTIVE USER DATA PROFILE
// ==========================================
@Composable
fun UserInputScreen(onProfileSaved: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("Dilawar Khan Rongha") }
    var selectedGoal by remember { mutableStateOf("Build Muscle") }
    var sliderValue by remember { mutableStateOf(1f) } // 0=Beginner, 1=Intermediate, 2=Advanced

    val fitnessLevel = when (sliderValue.toInt()) {
        0 -> "Beginner"
        1 -> "Intermediate"
        else -> "Advanced"
    }

    val goalsList = listOf(
        Pair("Lose Weight", "Burn calories & boost metabolism"),
        Pair("Build Muscle", "Sculpt physique & tone power"),
        Pair("Stay Fit", "Enhance endurance & overall physical tone")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Heading
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Configure Setup",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            Text(
                text = "Tailor the 7-day routine to align with your personal biology.",
                fontSize = 14.sp,
                color = SlateGray
            )
        }

        // Section 1: Name Input
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Enter Your Name",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TealAccent,
                letterSpacing = 1.sp
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("e.g. Alex Henderson", color = SlateGray.copy(alpha = 0.5f)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight,
                    focusedBorderColor = IndigoPrimary,
                    unfocusedBorderColor = CardBorderColor,
                    focusedContainerColor = SlateMedium.copy(alpha = 0.5f),
                    unfocusedContainerColor = SlateMedium.copy(alpha = 0.3f),
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("username_input"),
                singleLine = true
            )
        }

        // Section 2: Goal Cards (animateFloatAsState on tap)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Select Fitness Goal",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TealAccent,
                letterSpacing = 1.sp
            )

            goalsList.forEach { (goalTitle, goalDesc) ->
                val isSelected = selectedGoal == goalTitle
                val cardScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.04f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "goalScale"
                )
                val strokeColor by animateColorAsState(
                    targetValue = if (isSelected) TealAccent else CardBorderColor,
                    animationSpec = tween(250),
                    label = "stroke"
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .scale(cardScale)
                        .clickable { selectedGoal = goalTitle }
                        .testTag("goal_card_$goalTitle"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) SlateMedium else SlateMedium.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(1.5.dp, strokeColor),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = goalTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) TealAccent else TextLight
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = goalDesc,
                                fontSize = 12.sp,
                                color = SlateGray
                            )
                        }
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedGoal = goalTitle },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = TealAccent,
                                unselectedColor = SlateGray
                            )
                        )
                    }
                }
            }
        }

        // Section 3: Fitness Level Slider
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Select Level",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealAccent,
                    letterSpacing = 1.sp
                )
                Text(
                    text = fitnessLevel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmberAccent
                )
            }

            // Custom Slider Layout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                    .background(SlateMedium.copy(alpha = 0.5f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 0f..2f,
                    steps = 1,
                    colors = SliderDefaults.colors(
                        activeTrackColor = TealAccent,
                        inactiveTrackColor = SlateGray.copy(alpha = 0.3f),
                        thumbColor = TealAccent,
                        activeTickColor = Colors.unspecified,
                        inactiveTickColor = Colors.unspecified
                    ),
                    modifier = Modifier.testTag("level_slider")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Beginner", fontSize = 11.sp, color = SlateGray)
                Text("Intermediate", fontSize = 11.sp, color = SlateGray)
                Text("Advanced", fontSize = 11.sp, color = SlateGray)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Transition Unlock Dashboard Button
        Button(
            onClick = {
                val finalName = name.ifBlank { "Champion" }
                onProfileSaved(finalName, selectedGoal, fitnessLevel)
            },
            enabled = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("unlock_dashboard_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = TealAccent,
                contentColor = BgDark
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "UNLOCK WORKOUT PLAN",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

// ==========================================
// SCREEN 3: 7-DAY INTERACTIVE DASHBOARD
// ==========================================
@Composable
fun DashboardScreen(
    profile: UserProfile?,
    completedDays: Set<Int>,
    expandedDay: Int?,
    onDayToggled: (Int) -> Unit,
    onStartDayWorkout: (DayPlan) -> Unit,
    onResetProgress: () -> Unit,
    onManualProgressToggle: (Int) -> Unit,
    onUpdateBmi: (Float, Float) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit
) {
    val userName = profile?.name ?: "Athlete"
    val userGoal = profile?.goal ?: "Build Muscle"
    val userLevel = profile?.level ?: "Intermediate"

    // Calculate next active, unlocked, and completed days
    val completedCount = completedDays.size
    val totalDays = 7
    val progressPercent = if (totalDays > 0) completedCount.toFloat() / totalDays.toFloat() else 0f

    // Next active day is the first uncompleted day
    val activeDay = (1..7).firstOrNull { it !in completedDays } ?: 8

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Top Branding Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Welcome, $userName",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Goal: $userGoal • Level: $userLevel",
                    fontSize = 12.sp,
                    color = TealAccent,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SlateMedium)
                    .border(1.dp, CardBorderColor, CircleShape)
                    .clickable { onResetProgress() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset Progress",
                    tint = AmberAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Progress Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateMedium),
            border = BorderStroke(1.dp, CardBorderColor),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1.5f)) {
                    Text(
                        text = "Weekly Progress",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$completedCount of 7 Days Completed",
                        fontSize = 13.sp,
                        color = SlateGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Simple progress loading indicator
                    LinearProgressIndicator(
                        progress = progressPercent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = TealAccent,
                        trackColor = SlateMedium.copy(alpha = 1f)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Custom Percentage Ring
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(64.dp)
                ) {
                    Canvas(modifier = Modifier.size(64.dp)) {
                        drawCircle(
                            color = BgDark,
                            radius = size.minDimension / 2,
                            style = Stroke(width = 6.dp.toPx())
                        )
                        drawArc(
                            color = TealAccent,
                            startAngle = -90f,
                            sweepAngle = progressPercent * 360f,
                            useCenter = false,
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "${(progressPercent * 100).toInt()}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextLight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Personal BMI Tracker Card
        BmiCalculatorCard(
            profile = profile,
            onUpdateBmi = onUpdateBmi
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Personal Daily Reminder Card
        ReminderSettingsCard(
            profile = profile,
            onUpdateReminder = onUpdateReminder
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "7-Day Home Routine",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = SlateGray,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )

        // Vertical List of Workout Days
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(WorkoutData.sevenDayPlan) { day ->
                val isCompleted = day.dayNumber in completedDays
                val isActiveDay = day.dayNumber == activeDay
                val isUnlocked = day.dayNumber <= activeDay || isCompleted
                val isExpanded = expandedDay == day.dayNumber

                // Upcoming transparency/shroud details
                val cardAlpha = if (isUnlocked) 1f else 0.45f

                // State-driven outline colors
                val borderStroke = when {
                    isActiveDay -> BorderStroke(2.dp, TealAccent)
                    isCompleted -> BorderStroke(1.dp, GreenSuccess.copy(alpha = 0.6f))
                    else -> BorderStroke(1.dp, CardBorderColor)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(cardAlpha)
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )
                        .testTag("day_card_${day.dayNumber}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActiveDay) SlateMedium else SlateMedium.copy(alpha = 0.6f)
                    ),
                    border = borderStroke,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = isUnlocked) { onDayToggled(day.dayNumber) }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Day Badge
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(if (isActiveDay) TealAccent else SlateMedium)
                                        .border(
                                            1.dp,
                                            if (isActiveDay) TealAccent else CardBorderColor,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${day.dayNumber}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isActiveDay) BgDark else TextLight
                                    )
                                }

                                Column {
                                    Text(
                                        text = day.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActiveDay) TealAccent else TextLight
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = day.category,
                                            fontSize = 11.sp,
                                            color = SlateGray,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "•",
                                            fontSize = 10.sp,
                                            color = SlateGray
                                        )
                                        Text(
                                            text = "${day.durationMinutes}m",
                                            fontSize = 11.sp,
                                            color = SlateGray
                                        )
                                    }
                                }
                            }

                            // Completion / Unlocked Indicator
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Completed",
                                        tint = GreenSuccess,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .border(1.dp, GreenSuccess, CircleShape)
                                            .padding(2.dp)
                                            .clickable { onManualProgressToggle(day.dayNumber) }
                                    )
                                } else if (!isUnlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = SlateGray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    // Custom visual state for Active Day
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(TealAccent)
                                    )
                                }
                            }
                        }

                        // Expanded Exercises Detail & "Start Workout" Button
                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = CardBorderColor, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "EXERCISE LIST (${day.exercises.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TealAccent,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                day.exercises.forEachIndexed { idx, ex ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "${idx + 1}.",
                                                fontSize = 12.sp,
                                                color = SlateGray,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = ex.name,
                                                fontSize = 13.sp,
                                                color = TextLight,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Text(
                                            text = "${ex.durationSeconds}s",
                                            fontSize = 12.sp,
                                            color = AmberAccent,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { onStartDayWorkout(day) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("start_workout_button_${day.dayNumber}"),
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (isCompleted) "RE-RUN WORKOUT" else "START WORKOUT",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 4: ACTIVE WORKOUT SESSION WITH TIMERS
// ==========================================
@Composable
fun ActiveWorkoutScreen(
    dayPlan: DayPlan,
    currentIdx: Int,
    timerSeconds: Int,
    isRunning: Boolean,
    breathingState: String,
    breathingScale: Float,
    onPlayPauseToggle: () -> Unit,
    onSkip: () -> Unit,
    onQuit: () -> Unit
) {
    val exercise = dayPlan.exercises.getOrNull(currentIdx) ?: return
    val totalSeconds = exercise.durationSeconds

    // Progress float
    val progressFloat = if (totalSeconds > 0) timerSeconds.toFloat() / totalSeconds.toFloat() else 0f

    // Spring scaling when timer pulses or ticks
    val clockPulseScale by animateFloatAsState(
        targetValue = if (isRunning && timerSeconds % 2 == 0) 1.02f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "pulseClock"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // App top control banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = dayPlan.title,
                    fontSize = 13.sp,
                    color = TealAccent,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Exercise ${currentIdx + 1} of ${dayPlan.exercises.size}",
                    fontSize = 11.sp,
                    color = SlateGray,
                    fontWeight = FontWeight.Medium
                )
            }

            IconButton(
                onClick = onQuit,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SlateMedium)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Quit Workout",
                    tint = TextLight
                )
            }
        }

        // Mid Panel: Exercise Details / Visualizer
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Main Active Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateMedium.copy(alpha = 0.7f)),
                border = BorderStroke(1.5.dp, CardBorderColor),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = exercise.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextLight,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = exercise.description,
                        fontSize = 13.sp,
                        color = SlateGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Dynamic tips or steps (uses AnimatedVisibility for layout smoothness!)
                    AnimatedVisibility(
                        visible = exercise.instructions.isNotEmpty(),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BgDark.copy(alpha = 0.5f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "INSTRUCTIONS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealAccent,
                                letterSpacing = 0.8.sp
                            )
                            exercise.instructions.forEachIndexed { i, inst ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "•",
                                        color = AmberAccent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = inst,
                                        color = TextLight,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            WorkoutAnimationCharacter(
                exerciseName = exercise.name,
                isRunning = isRunning,
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )

            Spacer(modifier = Modifier.weight(0.1f))

            // Interactive Circle Timer or Breathing rings
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(200.dp)
                    .scale(clockPulseScale)
            ) {
                if (exercise.isRest) {
                    // Custom breathing visualizer expanding and contracting with breathingScale
                    Box(
                        modifier = Modifier
                            .size(160.dp * breathingScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        TealAccent.copy(alpha = 0.25f * (2f - breathingScale)),
                                        Color.Transparent
                                    )
                                )
                            )
                            .border(3.dp, TealAccent, CircleShape)
                    )

                    // Floating core text
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = breathingState.uppercase(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = TealAccent,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${timerSeconds}s left",
                            fontSize = 13.sp,
                            color = SlateGray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    // Standard countdown progress track
                    Canvas(modifier = Modifier.size(170.dp)) {
                        // Background full track circle
                        drawCircle(
                            color = SlateMedium,
                            radius = size.minDimension / 2,
                            style = Stroke(width = 10.dp.toPx())
                        )
                        // Progress ring running down
                        drawArc(
                            color = IndigoPrimary,
                            startAngle = -90f,
                            sweepAngle = progressFloat * 360f,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Highlight accents on starting/ending tip
                        drawCircle(
                            color = TealAccent,
                            radius = 6.dp.toPx(),
                            center = center
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$timerSeconds",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Black,
                            color = TextLight
                        )
                        Text(
                            text = "SECONDS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealAccent,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.weight(0.1f))
        }

        // Bottom Operations Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reset Workout / Skip button
            FilledIconButton(
                onClick = onQuit,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = SlateMedium),
                modifier = Modifier.size(54.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Return to Dashboard",
                    tint = TextLight
                )
            }

            // Central Play / Pause Button with smoothly toggling Crossfade Icon
            Button(
                onClick = onPlayPauseToggle,
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .testTag("play_pause_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) AmberAccent else TealAccent,
                    contentColor = BgDark
                ),
                shape = CircleShape
            ) {
                Crossfade(targetState = isRunning, label = "iconCrossfade") { running ->
                    if (running) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.size(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.width(6.dp).fillMaxHeight().background(BgDark, RoundedCornerShape(2.dp)))
                            Box(modifier = Modifier.width(6.dp).fillMaxHeight().background(BgDark, RoundedCornerShape(2.dp)))
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            // Skip exercise
            FilledIconButton(
                onClick = onSkip,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = SlateMedium),
                modifier = Modifier
                    .size(54.dp)
                    .testTag("skip_exercise_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Skip Exercise",
                    tint = TextLight
                )
            }
        }
    }
}

// ==========================================
// SCREEN 5: WORKOUT COMPLETE CELEBRATION
// ==========================================
@Composable
fun CelebrationScreen(
    profile: UserProfile?,
    onFinish: () -> Unit
) {
    val userName = profile?.name ?: "Champion"
    val userGoal = profile?.goal ?: "Build Muscle"

    var launchAnim by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        launchAnim = true
    }

    val scaleCheck by animateFloatAsState(
        targetValue = if (launchAnim) 1f else 0.4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scaleCheck"
    )

    val customCongratName = when (userGoal) {
        "Lose Weight" -> "Excellent cardio burn, $userName! Keep shedding calories toward your dream shape!"
        "Build Muscle" -> "Phenomenal push, $userName! Your muscles are tearing and growing stronger!"
        else -> "Outstanding consistency, $userName! Way to keep your body active and energized!"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Large Victory Ring & checkmark
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(scaleCheck)
                    .clip(CircleShape)
                    .border(3.dp, GreenSuccess, CircleShape)
                    .background(SlateMedium),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Victory Completed",
                    tint = GreenSuccess,
                    modifier = Modifier.size(84.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "WORKOUT COMPLETE!",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TealAccent,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = customCongratName,
                    fontSize = 15.sp,
                    color = TextLight,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Summary details card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            colors = CardDefaults.cardColors(containerColor = SlateMedium.copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, CardBorderColor),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Session", fontSize = 11.sp, color = SlateGray, fontWeight = FontWeight.Bold)
                    Text("Recorded", fontSize = 15.sp, color = AmberAccent, fontWeight = FontWeight.ExtraBold)
                }
                Divider(
                    modifier = Modifier
                        .height(30.dp)
                        .width(1.dp),
                    color = CardBorderColor
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Power Gain", fontSize = 11.sp, color = SlateGray, fontWeight = FontWeight.Bold)
                    Text("+100 XP", fontSize = 15.sp, color = TealAccent, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Return button
        Button(
            onClick = onFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("celebration_back_button"),
            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "CONTINUE TO DASHBOARD",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                color = Color.White
            )
        }
    }
}

// Ease out function helper for visual transitions
private val EaseOutCubic: Easing = Easing { fraction ->
    val t = fraction - 1f
    t * t * t + 1f
}

// Fake object to support colors utility missing import
object Colors {
    val unspecified = Color.Transparent
}
