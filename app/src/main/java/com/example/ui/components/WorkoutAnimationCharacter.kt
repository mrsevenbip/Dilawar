package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WorkoutAnimationCharacter(
    exerciseName: String,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    // 60fps local ticker that pauses elegantly when isRunning is false
    var animationTime by remember { mutableStateOf(0f) }

    LaunchedEffect(isRunning, exerciseName) {
        if (isRunning) {
            val fps = 60
            val frameMs = 1000L / fps
            while (true) {
                delay(frameMs)
                animationTime += 0.05f
            }
        }
    }

    // Categorize exercises into movement types
    val moveType = remember(exerciseName) {
        when (exerciseName) {
            "Standard Push-ups", "Incline Push-ups" -> "PUSH_UP"
            "Tricep Bench/Chair Dips" -> "DIP"
            "Plank Taps", "Standard Plank Hold" -> "PLANK"
            "Doorframe Rows" -> "ROW"
            "Superman Hold", "Reverse Angels" -> "BACK_ARCH"
            "Wall Sit Hold" -> "WALL_SIT"
            "Bodyweight Squats", "Squat Hold Pulses" -> "SQUAT"
            "Alternative Lunges", "Quad & Hip Opener" -> "LUNGE"
            "Glute Bridges" -> "BRIDGE"
            "Form Crunch", "Bicycle Crunches" -> "CRUNCH"
            "Jumping Jacks" -> "JUMPING_JACK"
            "High Knees", "Mountain Climbers" -> "RUNNING"
            "Cobra To Child's Pose", "Hamstring Fold", "Spinal Twist Decompression", "Cohesive Light Stretches", "Box Breathing Cycle" -> "CALM_POSE"
            else -> "CALM_POSE"
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(SlateMedium.copy(alpha = 0.4f))
            .border(1.dp, CardBorderColor, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(180.dp)
                .padding(16.dp)
        ) {
            val w = size.width
            val h = size.height

            // Common dynamic phase variable between 0f and 1f
            // Cycle time maps smoothly
            val sinCycle = sin(animationTime)
            val p = (sinCycle + 1f) / 2f // 0 to 1

            // Base coordinates & colors
            val characterColor = TealAccent
            val accentColor = IndigoPrimary
            val supportColor = SlateGray.copy(alpha = 0.6f)
            val glowColor1 = TealAccent.copy(alpha = 0.3f)
            val glowColor2 = IndigoPrimary.copy(alpha = 0.3f)

            // Dynamic connection functions to reduce boilerplate
            fun drawVectorLine(start: Offset, end: Offset, color: Color, strokeWidth: Float = 14f) {
                // Secondary glow pass for cyber neon aura
                drawLine(
                    color = color.copy(alpha = 0.25f),
                    start = start,
                    end = end,
                    strokeWidth = strokeWidth * 2.2f,
                    cap = StrokeCap.Round
                )
                // Crisp foreground pass
                drawLine(
                    color = color,
                    start = start,
                    end = end,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }

            fun drawJointCircle(center: Offset, radius: Float = 9f) {
                drawCircle(
                    color = Color.White,
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = TealAccent,
                    radius = radius * 1.5f,
                    center = center,
                    style = Stroke(width = 3f)
                )
            }

            // Draw floor reference line for realism
            drawLine(
                color = supportColor,
                start = Offset(0f, h * 0.85f),
                end = Offset(w, h * 0.85f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )

            when (moveType) {
                "PUSH_UP" -> {
                    // Oscillating shoulder height for pushup depth
                    val groundY = h * 0.85f
                    val inclineShift = if (exerciseName == "Incline Push-ups") 30f else 0f
                    
                    val feet = Offset(w * 0.15f, groundY)
                    val hands = Offset(w * 0.75f, groundY - inclineShift)
                    
                    // Shoulder moves up and down
                    val shoulderY = (groundY - 55f - inclineShift) + (p * 28f)
                    val shoulder = Offset(w * 0.72f, shoulderY)
                    
                    val hipY = (groundY - 35f - (inclineShift * 0.5f)) + (p * 15f)
                    val hip = Offset(w * 0.43f, hipY)
                    
                    val head = Offset(w * 0.85f, shoulderY - 15f)
                    
                    // Draw supporting block for incline
                    if (exerciseName == "Incline Push-ups") {
                        drawRect(
                            color = supportColor,
                            topLeft = Offset(w * 0.70f, groundY - 30f),
                            size = androidx.compose.ui.geometry.Size(30f, 30f)
                        )
                    }

                    // Draw body lines
                    drawVectorLine(feet, hip, characterColor)
                    drawVectorLine(hip, shoulder, characterColor)
                    
                    // Arms bend
                    if (p > 0.5f) {
                        val elbow = Offset(w * 0.65f, groundY - 10f - inclineShift)
                        drawVectorLine(shoulder, elbow, accentColor)
                        drawVectorLine(elbow, hands, accentColor)
                        drawJointCircle(elbow)
                    } else {
                        drawVectorLine(shoulder, hands, accentColor)
                    }

                    // Joints & Head
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(feet)
                    drawJointCircle(hip)
                    drawJointCircle(shoulder)
                }

                "DIP" -> {
                    val groundY = h * 0.85f
                    // Draw chair frame
                    drawLine(supportColor, Offset(w * 0.7f, groundY), Offset(w * 0.75f, groundY - 45f), 6f)
                    drawLine(supportColor, Offset(w * 0.75f, groundY - 45f), Offset(w * 0.85f, groundY - 45f), 6f)
                    
                    // Body moves vertically
                    val dy = p * 28f
                    val hips = Offset(w * 0.58f, groundY - 42f + dy)
                    val shoulder = Offset(w * 0.58f, groundY - 80f + dy)
                    val head = Offset(w * 0.58f, groundY - 102f + dy)
                    val knees = Offset(w * 0.35f, groundY - 35f + (dy * 0.5f))
                    val feet = Offset(w * 0.35f, groundY)
                    
                    // Draw chair pivot point hand reference
                    val hand = Offset(w * 0.75f, groundY - 45f)

                    // Draw trunk, thighs, shins
                    drawVectorLine(shoulder, hips, characterColor)
                    drawVectorLine(hips, knees, characterColor)
                    drawVectorLine(knees, feet, characterColor)
                    
                    // Arm connects shoulder to chair hand
                    val elbow = Offset(w * 0.68f, groundY - 65f + (dy * 0.7f))
                    drawVectorLine(shoulder, elbow, accentColor)
                    drawVectorLine(elbow, hand, accentColor)

                    // Draw head & joint visualizers
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(shoulder)
                    drawJointCircle(hips)
                    drawJointCircle(knees)
                    drawJointCircle(feet)
                    drawJointCircle(elbow)
                }

                "PLANK" -> {
                    val groundY = h * 0.85f
                    val feet = Offset(w * 0.15f, groundY)
                    val hands = Offset(w * 0.75f, groundY)
                    
                    // Smooth stable body outline
                    val shoulder = Offset(w * 0.75f, groundY - 50f)
                    val hip = Offset(w * 0.45f, groundY - 32f)
                    val head = Offset(w * 0.85f, groundY - 58f)

                    drawVectorLine(feet, hip, characterColor)
                    drawVectorLine(hip, shoulder, characterColor)

                    // Arm 1 (Supporting/Ground contact)
                    drawVectorLine(shoulder, hands, accentColor)

                    // Arm 2 (Dynamic Tap movement during Plank Taps)
                    if (exerciseName == "Plank Taps") {
                        val isTapping = p > 0.5f
                        val hand2 = if (isTapping) {
                            Offset(w * 0.75f, groundY - 45f) // touched shoulder
                        } else {
                            Offset(w * 0.68f, groundY) // standard on ground
                        }
                        drawVectorLine(shoulder, hand2, supportColor)
                        drawJointCircle(hand2, 6f)
                    }

                    // Head & Joints
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(feet)
                    drawJointCircle(hip)
                    drawJointCircle(shoulder)
                }

                "ROW" -> {
                    val groundY = h * 0.85f
                    // Draw Doorframe frame reference
                    drawLine(supportColor, Offset(w * 0.8f, groundY - 110f), Offset(w * 0.8f, groundY), 8f)
                    
                    val feet = Offset(w * 0.45f, groundY)
                    val hand = Offset(w * 0.8f, groundY - 55f)
                    
                    // Lean angle fluctuates
                    val leanMultiplier = 0.5f + (p * 0.5f) // leans back and pulls close
                    val shoulder = Offset(w * (0.45f + (leanMultiplier * 0.28f)), groundY - 70f + (p * 15f))
                    val hip = Offset(w * (0.42f + (leanMultiplier * 0.15f)), groundY - 35f + (p * 8f))
                    val head = Offset(shoulder.x + 8f, shoulder.y - 18f)

                    drawVectorLine(feet, hip, characterColor)
                    drawVectorLine(hip, shoulder, characterColor)
                    
                    // Draw arm pulling frame
                    val elbow = Offset(shoulder.x + 12f + (p * 8f), shoulder.y + 12f - (p * 10f))
                    drawVectorLine(shoulder, elbow, accentColor)
                    drawVectorLine(elbow, hand, accentColor)

                    // Details
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(feet)
                    drawJointCircle(hip)
                    drawJointCircle(shoulder)
                    drawJointCircle(elbow)
                }

                "BACK_ARCH" -> {
                    // Superman / Reverse Angels
                    val groundY = h * 0.8f
                    val pelvis = Offset(w * 0.5f, groundY)
                    
                    // Head and legs arch upwards during active peak cycle
                    val archOffset = p * 25f
                    val shoulder = Offset(w * 0.73f, groundY - 12f - archOffset)
                    val head = Offset(w * 0.84f, groundY - 20f - (archOffset * 1.3f))
                    val knees = Offset(w * 0.28f, groundY - 6f - archOffset)
                    val feet = Offset(w * 0.12f, groundY - archOffset)

                    // Draw arched spine & lower limbs
                    drawVectorLine(pelvis, shoulder, characterColor)
                    drawVectorLine(pelvis, knees, characterColor)
                    drawVectorLine(knees, feet, characterColor)

                    // Draw Superman arms flying forward
                    val hand = Offset(w * 0.94f, groundY - 30f - (archOffset * 1.5f))
                    drawVectorLine(shoulder, hand, accentColor)

                    // Details
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(pelvis)
                    drawJointCircle(shoulder)
                    drawJointCircle(knees)
                    drawJointCircle(feet)
                }

                "SQUAT" -> {
                    val groundY = h * 0.85f
                    val feet = Offset(w * 0.5f, groundY)
                    
                    // Depth displacement
                    val isPulseSquat = exerciseName == "Squat Hold Pulses"
                    val multiplier = if (isPulseSquat) 0.75f + (p * 0.2f) else p
                    
                    val hipsY = groundY - 45f + (multiplier * 35f)
                    val hipsX = w * (0.5f - (multiplier * 0.16f)) // push hips back
                    val hips = Offset(hipsX, hipsY)
                    
                    val kneesY = groundY - 30f - (multiplier * 4f)
                    val kneesX = w * (0.5f + (multiplier * 0.12f)) // knees slide forward slightly
                    val knees = Offset(kneesX, kneesY)
                    
                    val shoulderY = groundY - 95f + (multiplier * 32f)
                    val shoulder = Offset(hipsX + 8f, shoulderY)
                    val head = Offset(shoulder.x, shoulderY - 18f)

                    // Draw spine, thighs, squatted shins
                    drawVectorLine(feet, knees, characterColor, 15f)
                    drawVectorLine(knees, hips, characterColor, 15f)
                    drawVectorLine(hips, shoulder, characterColor, 15f)
                    
                    // Counterbalancing arms extended outward
                    val armExtendX = shoulder.x + 35f
                    val hand = Offset(armExtendX, shoulderY - 8f)
                    drawVectorLine(shoulder, hand, accentColor, 12f)

                    // Details
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(feet)
                    drawJointCircle(knees)
                    drawJointCircle(hips)
                    drawJointCircle(shoulder)
                }

                "LUNGE" -> {
                    val groundY = h * 0.85f
                    
                    // Front and Back leg positions
                    val frontFoot = Offset(w * 0.65f, groundY)
                    val backFootPointY = groundY - 5f
                    val backFoot = Offset(w * 0.22f, backFootPointY)
                    
                    // Descend hips and pivot knees
                    val lungeDepthY = p * 34f
                    val hips = Offset(w * 0.4f, groundY - 46f + lungeDepthY)
                    val shoulder = Offset(w * 0.4f, groundY - 90f + lungeDepthY)
                    val head = Offset(w * 0.42f, groundY - 110f + lungeDepthY)

                    val frontKnee = Offset(w * 0.58f + (p * 5f), groundY - 32f + (lungeDepthY * 0.4f))
                    val backKnee = Offset(w * 0.3f, groundY - 18f + (lungeDepthY * 0.9f))

                    // Draw posture structure lines
                    drawVectorLine(shoulder, hips, characterColor)
                    
                    // Front Leg
                    drawVectorLine(hips, frontKnee, characterColor)
                    drawVectorLine(frontKnee, frontFoot, characterColor)
                    
                    // Back Leg
                    drawVectorLine(hips, backKnee, supportColor)
                    drawVectorLine(backKnee, backFoot, supportColor)

                    // Hands resting calmly on waist/chest
                    val hand = Offset(w * 0.48f, shoulder.y + 15f)
                    drawVectorLine(shoulder, hand, accentColor, 10f)

                    // Details
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(frontFoot)
                    drawJointCircle(backFoot)
                    drawJointCircle(frontKnee)
                    drawJointCircle(backKnee)
                    drawJointCircle(hips)
                    drawJointCircle(shoulder)
                }

                "WALL_SIT" -> {
                    val groundY = h * 0.85f
                    // Draw Wall Line
                    drawLine(supportColor, Offset(w * 0.38f, groundY - 110f), Offset(w * 0.38f, groundY), 6f)
                    
                    // Static deep angle positioning
                    val hips = Offset(w * 0.38f, groundY - 42f)
                    val shoulder = Offset(w * 0.38f, groundY - 84f)
                    val head = Offset(w * 0.38f, groundY - 104f)
                    val knees = Offset(w * 0.62f, groundY - 42f)
                    val feet = Offset(w * 0.62f, groundY)

                    // Draw body skeleton sitting against wall
                    drawVectorLine(shoulder, hips, characterColor)
                    drawVectorLine(hips, knees, characterColor)
                    drawVectorLine(knees, feet, characterColor)

                    // Arms crossed calmly
                    val hand = Offset(w * 0.48f, groundY - 75f)
                    drawVectorLine(shoulder, hand, accentColor)

                    // Details
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(feet)
                    drawJointCircle(knees)
                    drawJointCircle(hips)
                    drawJointCircle(shoulder)
                }

                "BRIDGE" -> {
                    val groundY = h * 0.82f
                    val head = Offset(w * 0.18f, groundY)
                    val shoulder = Offset(w * 0.3f, groundY)
                    val feet = Offset(w * 0.78f, groundY)
                    
                    // Lift bridge pelvis
                    val bridgePelvisY = groundY - (p * 45f)
                    val hips = Offset(w * 0.52f, bridgePelvisY)
                    val knees = Offset(w * 0.72f, bridgePelvisY - 4f)

                    // Bridge core lines
                    drawVectorLine(shoulder, hips, characterColor)
                    drawVectorLine(hips, knees, characterColor)
                    drawVectorLine(knees, feet, characterColor)

                    // Arms resting straight on floor support
                    drawVectorLine(shoulder, Offset(w * 0.55f, groundY), accentColor)

                    // Details
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(shoulder)
                    drawJointCircle(hips)
                    drawJointCircle(knees)
                    drawJointCircle(feet)
                }

                "CRUNCH" -> {
                    val groundY = h * 0.82f
                    val flatPelvis = Offset(w * 0.43f, groundY)
                    
                    // Crunches bend torso forward
                    val liftAngleY = groundY - 12f - (p * 26f)
                    val liftAngleX = w * (0.35f + (p * 0.08f))
                    val shoulder = Offset(liftAngleX, liftAngleY)
                    val head = Offset(liftAngleX - 10f - (p * 5f), liftAngleY - 15f)

                    if (exerciseName == "Bicycle Crunches") {
                        // Alternate cycles for bicycling legs
                        val cycleVal1 = sin(animationTime * 1.5f)
                        val cycleVal2 = -sin(animationTime * 1.5f)
                        
                        val knee1Y = groundY - 32f + (cycleVal1 * 12f)
                        val knee1X = w * (0.68f + (cycleVal1 * 0.06f))
                        val knee1 = Offset(knee1X, knee1Y)
                        val foot1 = Offset(knee1X + 22f, groundY - 10f + (cycleVal1 * 10f))

                        val knee2Y = groundY - 15f + (cycleVal2 * 12f)
                        val knee2X = w * (0.58f + (cycleVal2 * 0.08f))
                        val knee2 = Offset(knee2X, knee2Y)
                        val foot2 = Offset(knee2X + 25f, groundY - 5f)

                        drawVectorLine(flatPelvis, knee1, characterColor)
                        drawVectorLine(knee1, foot1, characterColor)
                        drawVectorLine(flatPelvis, knee2, supportColor)
                        drawVectorLine(knee2, foot2, supportColor)

                        // Draw arm cycling (elbow pointing forward to knee)
                        val elbow = Offset(shoulder.x + 18f, shoulder.y - 4f)
                        drawVectorLine(shoulder, elbow, accentColor)
                        
                        drawJointCircle(knee1)
                        drawJointCircle(knee2)
                    } else {
                        // Regular crunch legs up bent
                        val knee = Offset(w * 0.68f, groundY - 40f)
                        val feet = Offset(w * 0.76f, groundY)
                        drawVectorLine(flatPelvis, knee, characterColor)
                        drawVectorLine(knee, feet, characterColor)
                        
                        // Hand behind head support
                        val handBehind = Offset(head.x - 8f, head.y + 10f)
                        drawVectorLine(shoulder, handBehind, accentColor)
                        
                        drawJointCircle(knee)
                        drawJointCircle(feet)
                    }

                    // Lower spine
                    drawVectorLine(flatPelvis, shoulder, characterColor)

                    // Head
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(flatPelvis)
                    drawJointCircle(shoulder)
                }

                "JUMPING_JACK" -> {
                    val groundY = h * 0.85f
                    val centerHips = Offset(w * 0.5f, groundY - 55f)
                    val shoulder = Offset(w * 0.5f, groundY - 95f)
                    val head = Offset(w * 0.5f, groundY - 114f)

                    // Legs contract / expand
                    val legWidthX = 14f + (p * 32f)
                    val foot1 = Offset(w * 0.5f - legWidthX, groundY)
                    val foot2 = Offset(w * 0.5f + legWidthX, groundY)

                    // Arms rotate fully overhead
                    val armAngleInRad = -0.5f + (p * 2.5f) // arc sweep upward
                    val arm1X = w * 0.5f - (sin(armAngleInRad) * 45f)
                    val arm1Y = (groundY - 95f) - (cos(armAngleInRad) * 45f)
                    val hand1 = Offset(arm1X, arm1Y)

                    val arm2X = w * 0.5f + (sin(armAngleInRad) * 45f)
                    val arm2Y = (groundY - 95f) - (cos(armAngleInRad) * 45f)
                    val hand2 = Offset(arm2X, arm2Y)

                    drawVectorLine(shoulder, centerHips, characterColor)
                    drawVectorLine(centerHips, foot1, characterColor)
                    drawVectorLine(centerHips, foot2, characterColor)
                    
                    drawVectorLine(shoulder, hand1, accentColor)
                    drawVectorLine(shoulder, hand2, accentColor)

                    // Details
                    drawCircle(color = Color.White, radius = 10f, center = head)
                    drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                    drawJointCircle(centerHips)
                    drawJointCircle(shoulder)
                    drawJointCircle(foot1)
                    drawJointCircle(foot2)
                }

                "RUNNING" -> {
                    val groundY = h * 0.85f
                    
                    // Alternate legs cycling rapidly
                    val runCycle1 = sin(animationTime * 2f)
                    val runCycle2 = -sin(animationTime * 2f)

                    val hips = Offset(w * 0.5f, groundY - 55f)
                    val shoulder = Offset(w * 0.5f + (runCycle1 * 3f), groundY - 95f)
                    val head = Offset(w * 0.52f + (runCycle1 * 4f), groundY - 113f)

                    val isMountainClimber = exerciseName == "Mountain Climbers"

                    if (isMountainClimber) {
                        // Horizontal plank run
                        val plankHips = Offset(w * 0.35f, groundY - 35f)
                        val plankShoulder = Offset(w * 0.7f, groundY - 50f)
                        val plankHead = Offset(w * 0.82f, groundY - 56f)
                        val handsPlank = Offset(w * 0.7f, groundY)

                        drawVectorLine(plankShoulder, plankHips, characterColor)
                        drawVectorLine(plankShoulder, handsPlank, accentColor)

                        // Tucked knee alternate
                        val activeKneeX = w * (0.35f + (runCycle1 + 1f) * 0.15f)
                        val activeKneeY = groundY - 12f - ((runCycle1 + 1f) * 10f)
                        drawVectorLine(plankHips, Offset(activeKneeX, activeKneeY), characterColor)
                        drawVectorLine(Offset(activeKneeX, activeKneeY), Offset(activeKneeX - 5f, groundY), characterColor)

                        val trailKneeX = w * (0.35f + (runCycle2 + 1f) * 0.15f)
                        val trailKneeY = groundY - 12f - ((runCycle2 + 1f) * 10f)
                        drawVectorLine(plankHips, Offset(trailKneeX, trailKneeY), supportColor)
                        drawVectorLine(Offset(trailKneeX, trailKneeY), Offset(trailKneeX - 5f, groundY), supportColor)

                        drawCircle(color = Color.White, radius = 10f, center = plankHead)
                        drawCircle(color = characterColor, radius = 14f, center = plankHead, style = Stroke(width = 3f))
                        drawJointCircle(plankShoulder)
                        drawJointCircle(plankHips)
                    } else {
                        // High Knees standing running
                        val activeLimb1 = (runCycle1 + 1f) / 2f // 0 to 1
                        val activeLimb2 = (runCycle2 + 1f) / 2f

                        // Back knee standard, Front knee drives up to 90deg high hip
                        val knee1 = Offset(w * 0.4f, groundY - 18f)
                        val foot1 = Offset(w * 0.44f, groundY)

                        val knee2Y = groundY - 12f - (activeLimb2 * 32f)
                        val knee2X = w * (0.5f + (runCycle2 * 0.08f))
                        val knee2 = Offset(knee2X, knee2Y)
                        val foot2 = Offset(knee2X + 8f, knee2Y + 22f)

                        drawVectorLine(shoulder, hips, characterColor)
                        drawVectorLine(hips, knee1, supportColor)
                        drawVectorLine(knee1, foot1, supportColor)
                        drawVectorLine(hips, knee2, characterColor)
                        drawVectorLine(knee2, foot2, characterColor)

                        // Arms pump
                        val hand1 = Offset(w * 0.38f, groundY - 80f)
                        val hand2 = Offset(w * 0.62f, groundY - 65f)
                        drawVectorLine(shoulder, hand1, accentColor)
                        drawVectorLine(shoulder, hand2, supportColor)

                        drawCircle(color = Color.White, radius = 10f, center = head)
                        drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                        drawJointCircle(hips)
                        drawJointCircle(shoulder)
                        drawJointCircle(knee2)
                    }
                }

                "CALM_POSE" -> {
                    // Slow wave breathing posture
                    val groundY = h * 0.85f
                    val cycleTime = sin(animationTime * 0.5f) // slow stretch speed
                    val cycleScale = (cycleTime + 1f) / 2f

                    if (exerciseName == "Cobra To Child's Pose") {
                        val isCobra = cycleTime > 0
                        if (isCobra) {
                            // High arched look
                            val pelvis = Offset(w * 0.4f, groundY - 10f)
                            val shoulder = Offset(w * 0.68f, groundY - 65f)
                            val head = Offset(w * 0.74f, groundY - 82f)
                            val feet = Offset(w * 0.15f, groundY)

                            drawVectorLine(feet, pelvis, characterColor)
                            drawVectorLine(pelvis, shoulder, characterColor)
                            drawVectorLine(shoulder, Offset(w * 0.68f, groundY), accentColor) // arms pushing up

                            drawCircle(color = Color.White, radius = 10f, center = head)
                            drawCircle(color = characterColor, radius = 14f, center = head, style = Stroke(width = 3f))
                        } else {
                            // Tucked child pose look
                            val childCenter = Offset(w * 0.35f, groundY - 18f)
                            val childHead = Offset(w * 0.55f, groundY - 12f)
                            drawVectorLine(Offset(w * 0.18f, groundY), childCenter, characterColor)
                            drawVectorLine(childCenter, childHead, characterColor)
                            
                            drawCircle(color = Color.White, radius = 10f, center = childHead)
                            drawCircle(color = characterColor, radius = 14f, center = childHead, style = Stroke(width = 3f))
                        }
                    } else {
                        // Smooth upright breathing expand
                        val lungsExpandHeight = 4f * cycleScale
                        val hips = Offset(w * 0.5f, groundY - 26f)
                        val shoulder = Offset(w * 0.5f, groundY - 78f - lungsExpandHeight)
                        val head = Offset(w * 0.5f, groundY - 98f - lungsExpandHeight)

                        // Legs crossed/sitting flat
                        drawVectorLine(Offset(w * 0.36f, groundY), Offset(w * 0.5f, groundY - 12f), characterColor)
                        drawVectorLine(Offset(w * 0.64f, groundY), Offset(w * 0.5f, groundY - 12f), characterColor)
                        drawVectorLine(Offset(w * 0.5f, groundY - 12f), hips, characterColor)
                        drawVectorLine(hips, shoulder, characterColor)

                        // Arms resting outward in a meditative circle
                        val hand1 = Offset(w * 0.38f, groundY - 45f)
                        val hand2 = Offset(w * 0.62f, groundY - 45f)
                        drawVectorLine(shoulder, hand1, accentColor)
                        drawVectorLine(shoulder, hand2, accentColor)

                        drawCircle(color = Color.White, radius = 12f, center = head)
                        drawCircle(color = characterColor, radius = 16f, center = head, style = Stroke(width = 3f))
                    }
                }
            }
        }

        // Live Exercise visual dynamic watermark
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .background(SlateMedium, RoundedCornerShape(8.dp))
                .border(0.5.dp, CardBorderColor, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "LIVE MOTION DEMO",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TealAccent,
                letterSpacing = 0.5.sp
            )
        }
    }
}
