package com.example.data

data class Exercise(
    val name: String,
    val durationSeconds: Int,
    val description: String,
    val isRest: Boolean = false,
    val instructions: List<String> = emptyList()
)

data class DayPlan(
    val dayNumber: Int,
    val title: String,
    val category: String, // e.g. "Upper Body", "Core", "Active Rest"
    val durationMinutes: Int,
    val difficulty: String, // "Easy", "Medium", "Hard"
    val exercises: List<Exercise>
)

object WorkoutData {
    val sevenDayPlan: List<DayPlan> = listOf(
        DayPlan(
            dayNumber = 1,
            title = "Chest & Triceps",
            category = "Upper Body Strength",
            durationMinutes = 15,
            difficulty = "Medium",
            exercises = listOf(
                Exercise(
                    name = "Standard Push-ups",
                    durationSeconds = 30,
                    description = "Excellent core and chest developer using your own bodyweight.",
                    instructions = listOf(
                        "Start in a high plank position with hands slightly wider than shoulders.",
                        "Keep your legs straight and body aligned from head to heels.",
                        "Lower your chest to the floor by bending your elbows.",
                        "Push back up to the starting position explosively."
                    )
                ),
                Exercise(
                    name = "Incline Push-ups",
                    durationSeconds = 30,
                    description = "Target the lower chest chest of fibers with high-quality form.",
                    instructions = listOf(
                        "Find an elevated sturdy surface like a sofa, heavy chair, or sturdy ledge.",
                        "Place hands on the edge, body straight in diagonal plank.",
                        "Bend elbows to lower your chest toward the elevated surface.",
                        "Push forcefully until your arms are fully extended."
                    )
                ),
                Exercise(
                    name = "Tricep Bench/Chair Dips",
                    durationSeconds = 30,
                    description = "Sculpts and strengthens the back of the arms directly.",
                    instructions = listOf(
                        "Sit on the edge of a chair or bed, place hands flat beside your hips.",
                        "Slide your hips off the chair with legs bent or flat in front.",
                        "Bend your elbows to 90 degrees, lowering your body down.",
                        "Push through your palms to rise back to starting stance."
                    )
                ),
                Exercise(
                    name = "Plank Taps",
                    durationSeconds = 30,
                    description = "Develops high rotational shoulder strength and tight core stability.",
                    instructions = listOf(
                        "Begin in a standard rigid push-up position.",
                        "Keep hips as stable and level as possible.",
                        "Tap your left shoulder with your right hand, then put it back.",
                        "Tap your right shoulder with your left hand, and alternate."
                    )
                )
            )
        ),
        DayPlan(
            dayNumber = 2,
            title = "Back & Biceps",
            category = "Pull Strength",
            durationMinutes = 15,
            difficulty = "Medium",
            exercises = listOf(
                Exercise(
                    name = "Doorframe Rows",
                    durationSeconds = 30,
                    description = "A wonderful pulling exercise using a standard sturdy doorframe.",
                    instructions = listOf(
                        "Stand facing the outer edge/profile of a sturdy doorframe.",
                        "Hold the inner trim with both hands, placing feet near the base.",
                        "Lean back fully so your weight is supported by your straight arms.",
                        "Pull your chest forward toward the frame by squeezing your upper back."
                    )
                ),
                Exercise(
                    name = "Superman Hold",
                    durationSeconds = 30,
                    description = "Strengthens your lower back, lower traps, and glute muscles.",
                    instructions = listOf(
                        "Lie flat on your stomach, arms extended out in front of you.",
                        "Simultaneously lift your arms, chest, and legs off the floor.",
                        "Squeeze your glutes and lower back muscles tightly.",
                        "Hold the elevated posture, breathing smoothly."
                    )
                ),
                Exercise(
                    name = "Reverse Angels",
                    durationSeconds = 30,
                    description = "Relieves tension and targets upper back, rhomboids, and rear delts.",
                    instructions = listOf(
                        "Lie prone on the floor, forehead resting lightly or elevated.",
                        "Raise your hands off the floor, palms facing downward.",
                        "Slowly sweep your hands in a wide arc from index fingers together to your thighs.",
                        "Keep shoulders retracted and active down throughout the process."
                    )
                ),
                Exercise(
                    name = "Wall Sit Hold",
                    durationSeconds = 30,
                    description = "Builds pure quad endurance and core compression under static tension.",
                    instructions = listOf(
                        "Lean flat against a smooth wall, sliding down into a squat.",
                        "Your thighs should be strictly parallel to the floor (90 degrees).",
                        "Keep your back flat and hands resting by your sides or chest.",
                        "Breathe deeply and hold this posture firmly."
                    )
                )
            )
        ),
        DayPlan(
            dayNumber = 3,
            title = "Legs & Core",
            category = "Lower Body & Abs",
            durationMinutes = 15,
            difficulty = "Hard",
            exercises = listOf(
                Exercise(
                    name = "Bodyweight Squats",
                    durationSeconds = 30,
                    description = "Fundamental compound lower-body tracker for glutes and quads.",
                    instructions = listOf(
                        "Stand straight with feet shoulder-width apart.",
                        "Hinge hips back and bend knees, keeping chest high.",
                        "Go until thighs are parallel to ground or slightly deeper.",
                        "Push back through your heels to stand tall."
                    )
                ),
                Exercise(
                    name = "Alternative Lunges",
                    durationSeconds = 30,
                    description = "Single-leg isolation training that builds stability and balance.",
                    instructions = listOf(
                        "Stand with feet hip-width width apart.",
                        "Step your right foot far forward, bending both knees to 90 degrees.",
                        "Squeeze front quad and push off to return to launch position.",
                        "Alternate legs dynamically."
                    )
                ),
                Exercise(
                    name = "Glute Bridges",
                    durationSeconds = 30,
                    description = "Activates the posterior train, low-back, and glute complex.",
                    instructions = listOf(
                        "Lie on your back with knees bent and feet flat on the floor.",
                        "Drive through your heels to raise your hips upwards.",
                        "Squeeze glutes intensely at the top for maximum engagement.",
                        "Lower back down under strict control."
                    )
                ),
                Exercise(
                    name = "Form Crunch",
                    durationSeconds = 30,
                    description = "Isolates the upper abs with focused muscle contraction.",
                    instructions = listOf(
                        "Lie on your back with knees bent and hands resting behind head.",
                        "Contract your abs to curl shoulders up off the floor.",
                        "Do not pull your neck; rely entirely on upper abs.",
                        "Lower with deliberate resistance."
                    )
                )
            )
        ),
        DayPlan(
            dayNumber = 4,
            title = "Active Rest & Breath",
            category = "Active Rest",
            durationMinutes = 10,
            difficulty = "Easy",
            exercises = listOf(
                Exercise(
                    name = "Cohesive Light Stretches",
                    durationSeconds = 30,
                    description = "Promotes blood flow and releases tension in tired muscles.",
                    instructions = listOf(
                        "Stitch together light arm sweeps and torso twists.",
                        "Do overhead reaches and light forward bends.",
                        "Perform slow neck circles to reduce built-up tension.",
                        "Focus on dynamic, effortless fluidity."
                    )
                ),
                Exercise(
                    name = "Box Breathing Cycle",
                    durationSeconds = 30,
                    description = "Pulsing mental and neural rest pattern to reset autonomic tone.",
                    instructions = listOf(
                        "Inhale smoothly through the nose for 4 seconds.",
                        "Hold the full breath calmly for 4 seconds.",
                        "Exhale completely through mouth for 4 seconds.",
                        "Hold empty lungs calmly for 4 seconds."
                    ),
                    isRest = true
                ),
                Exercise(
                    name = "Quad & Hip Opener",
                    durationSeconds = 30,
                    description = "Releases tightness from sitting or heavy exercise.",
                    instructions = listOf(
                        "Step into a low half-kneeling lunge.",
                        "Squeeze glutes as you tilt pelvis forward.",
                        "Feel a gorgeous opening sensation on front of hip.",
                        "Hold comfortably for 15 seconds, then swap sides."
                    )
                )
            )
        ),
        DayPlan(
            dayNumber = 5,
            title = "Shoulders & Abs",
            category = "Sculpt & Stability",
            durationMinutes = 15,
            difficulty = "Medium",
            exercises = listOf(
                Exercise(
                    name = "Pike Push-ups",
                    durationSeconds = 30,
                    description = "A phenomenal direct anterior-deltoid builder mimicking handstands.",
                    instructions = listOf(
                        "Start in a high plank, then lift hips high, keeping back straight (V-shape).",
                        "Look toward your toes to maintain neutral neck posture.",
                        "Lower the crown of your head diagonal toward the hands.",
                        "Push through your palms to return to original V position."
                    )
                ),
                Exercise(
                    name = "Arm Circles",
                    durationSeconds = 30,
                    description = "Active dynamic isometric endurance for traps and lateral deltoids.",
                    instructions = listOf(
                        "Stand with arms stretched straight to your sides.",
                        "Keep them parallel to the floor and shoulders retracted.",
                        "Make small controlled circular rotations forward.",
                        "Alternate directions halfway through the set."
                    )
                ),
                Exercise(
                    name = "Standard Plank Hold",
                    durationSeconds = 30,
                    description = "Develops robust full abdominal core wall endurance.",
                    instructions = listOf(
                        "Rest on your forearms with elbows inline with shoulders.",
                        "Extend legs straight behind, balls of feet pushing down.",
                        "Keep your hips tucked, abs contracted, breathing deep.",
                        "Do not allow the lower back to sag downward."
                    )
                ),
                Exercise(
                    name = "Bicycle Crunches",
                    durationSeconds = 30,
                    description = "Direct rotational obliques stimulation to carve abdominal sides.",
                    instructions = listOf(
                        "Lie flat, hands behind ears, knees bent in tabletop position.",
                        "Extend left leg straight while twisting trunk to tap left elbow to right knee.",
                        "Return and cycle to alternate right leg and right elbow to left knee.",
                        "Maintain a controlled, rhythmic pace."
                    )
                )
            )
        ),
        DayPlan(
            dayNumber = 6,
            title = "Cardio Burn",
            category = "High Intensity",
            durationMinutes = 15,
            difficulty = "Hard",
            exercises = listOf(
                Exercise(
                    name = "Jumping Jacks",
                    durationSeconds = 30,
                    description = "Classic aerobic conditioner to spike cardiovascular output.",
                    instructions = listOf(
                        "Start standing with hands relaxed by side.",
                        "Jump feet out wide while swinging arms overhead.",
                        "Immediately return to start stance and maintain rhythm.",
                        "Stay light and bouncy on the balls of your feet."
                    )
                ),
                Exercise(
                    name = "High Knees",
                    durationSeconds = 30,
                    description = "Rapid explosive leg cycles focused on rapid fat oxidation.",
                    instructions = listOf(
                        "Run dynamically in place, driving knees to hip level.",
                        "Ensure arms pump in lockstep rhythm to guide torque.",
                        "Keep a straight upright stance, minimizing backwards lean.",
                        "Squeeze your core as you elevate each knee."
                    )
                ),
                Exercise(
                    name = "Mountain Climbers",
                    durationSeconds = 30,
                    description = "High rate abdominal contraction under rapid cardiovascular stress.",
                    instructions = listOf(
                        "Begin in standard rigid high push-up position.",
                        "Rapidly drive your right knee toward your chest.",
                        "As you return the right foot, pull the left knee in.",
                        "Move as swiftly as comfortable while keeping hands level."
                    )
                ),
                Exercise(
                    name = "Squat Hold Pulses",
                    durationSeconds = 30,
                    description = "Burns muscle glycogen and builds quad cellular endurance.",
                    instructions = listOf(
                        "Sit into a deep bodyweight squat stance.",
                        "With thighs nearly parallel, pulse up and down 2 inches.",
                        "Never stand fully straight, keep continuous tension.",
                        "Embrace the warm lactic burn."
                    )
                )
            )
        ),
        DayPlan(
            dayNumber = 7,
            title = "Recovery Stretch",
            category = "Flexibility & Restoration",
            durationMinutes = 12,
            difficulty = "Easy",
            exercises = listOf(
                Exercise(
                    name = "Cobra To Child's Pose",
                    durationSeconds = 30,
                    description = "Releases pressure in spine, spine column, lower back & shoulders.",
                    instructions = listOf(
                        "Lie flat, hands beside hips, press up to gently lift chest into Cobra.",
                        "Hold for a brief moment, breathing outward.",
                        "Push hips all the way back onto heels into Child's Pose.",
                        "Breathe into your back and alternate fluidly."
                    )
                ),
                Exercise(
                    name = "Hamstring Fold",
                    durationSeconds = 30,
                    description = "Releases posterior stiffness and back of leg tension.",
                    instructions = listOf(
                        "Sit upright with legs fully extended forward.",
                        "Inhale to create length in your upper body.",
                        "Exhale and fold forward from hips, reaching for shins or toes.",
                        "Relax your neck and breathe into the deep hamstring stretch."
                    )
                ),
                Exercise(
                    name = "Spinal Twist Decompression",
                    durationSeconds = 30,
                    description = "Stretches chest, spinal column, and obliques.",
                    instructions = listOf(
                        "Lie on your back with knees tucked close to chest.",
                        "Drop both knees gently to the left side.",
                        "Extend your right arm flat on floor to the right, looking right.",
                        "Take full soothing breaths, then switch sides."
                    )
                )
            )
        )
    )
}
