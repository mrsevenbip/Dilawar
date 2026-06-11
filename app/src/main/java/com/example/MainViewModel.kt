package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CompletedDay
import com.example.data.DayPlan
import com.example.data.Exercise
import com.example.data.ProgressRepository
import com.example.data.UserProfile
import com.example.data.WorkoutData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    WELCOME,
    USER_INPUT,
    DASHBOARD,
    ACTIVE_WORKOUT,
    CELEBRATION
}

class MainViewModel(private val repository: ProgressRepository) : ViewModel() {

    // Screens State
    private val _currentScreen = MutableStateFlow(AppScreen.WELCOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // User Profile
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Completed Days List
    val completedDays: StateFlow<Set<Int>> = repository.completedDays
        .combine(MutableStateFlow(emptyList<CompletedDay>())) { days, _ -> 
            days.map { it.day }.toSet()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    // Active Day Selection (expanded visual preview)
    private val _expandedDay = MutableStateFlow<Int?>(null)
    val expandedDay: StateFlow<Int?> = _expandedDay.asStateFlow()

    // Active Workout properties
    private val _currentDayPlan = MutableStateFlow<DayPlan?>(null)
    val currentDayPlan: StateFlow<DayPlan?> = _currentDayPlan.asStateFlow()

    private val _currentExerciseIdx = MutableStateFlow(0)
    val currentExerciseIdx: StateFlow<Int> = _currentExerciseIdx.asStateFlow()

    private val _timerSeconds = MutableStateFlow(30)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    // Breathing guidance state (Inhale, Hold, Exhale, Hold)
    private val _breathingState = MutableStateFlow("Inhale")
    val breathingState: StateFlow<String> = _breathingState.asStateFlow()

    private val _breathingScale = MutableStateFlow(1f)
    val breathingScale: StateFlow<Float> = _breathingScale.asStateFlow()

    private var timerJob: Job? = null
    private var breathingJob: Job? = null

    init {
        // Automatically route user to Dashboard if profile is already configured,
        // or automatically provision default profile for 'Dilawar Khan Rongha' on first open.
        viewModelScope.launch {
            repository.userProfile.collect { profile ->
                if (profile == null) {
                    val defaultProfile = UserProfile(
                        id = 0,
                        name = "Dilawar Khan Rongha",
                        goal = "Build Muscle",
                        level = "Intermediate",
                        isCompleted = true,
                        weightKg = 78f,
                        heightCm = 178f
                    )
                    repository.saveProfile(defaultProfile)
                } else if (profile.isCompleted && _currentScreen.value == AppScreen.WELCOME) {
                    _currentScreen.value = AppScreen.DASHBOARD
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun setExpandedDay(dayId: Int?) {
        _expandedDay.value = dayId
    }

    // Save initial profile
    fun saveUserProfile(name: String, goal: String, level: String, weightKg: Float = 78f, heightCm: Float = 178f) {
        viewModelScope.launch {
            val profile = UserProfile(
                id = 0,
                name = name,
                goal = goal,
                level = level,
                isCompleted = true,
                weightKg = weightKg,
                heightCm = heightCm
            )
            repository.saveProfile(profile)
            _currentScreen.value = AppScreen.DASHBOARD
        }
    }

    // Update body params from Dashboard
    fun updateBmiProfile(weightKg: Float, heightCm: Float) {
        viewModelScope.launch {
            _currentScreen.value.let { 
                val current = userProfile.value
                if (current != null) {
                    val updated = current.copy(weightKg = weightKg, heightCm = heightCm)
                    repository.saveProfile(updated)
                }
            }
        }
    }

    // Save reminder time configuration
    fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            val current = userProfile.value
            if (current != null) {
                val updated = current.copy(
                    reminderEnabled = enabled,
                    reminderHour = hour,
                    reminderMinute = minute
                )
                repository.saveProfile(updated)
            }
        }
    }

    // Start Day's workout
    fun startWorkout(dayPlan: DayPlan) {
        _currentDayPlan.value = dayPlan
        _currentExerciseIdx.value = 0
        _currentScreen.value = AppScreen.ACTIVE_WORKOUT
        prepareExercise(dayPlan.exercises[0])
    }

    private fun prepareExercise(exercise: Exercise) {
        timerJob?.cancel()
        _timerSeconds.value = exercise.durationSeconds
        _isTimerRunning.value = true
        
        // Setup breathing machine if it's the rest / breathing exercise
        if (exercise.isRest) {
            startBreathingCycle()
        } else {
            stopBreathingCycle()
        }

        startTimerCountdown()
    }

    private fun startTimerCountdown() {
        timerJob = viewModelScope.launch {
            while (_timerSeconds.value > 0) {
                delay(1000)
                if (_isTimerRunning.value) {
                    _timerSeconds.value -= 1
                    
                    // Box Breathing ticking (changes every 4s)
                    val activeExercise = _currentDayPlan.value?.exercises?.getOrNull(_currentExerciseIdx.value)
                    if (activeExercise != null && activeExercise.isRest) {
                        updateBreathingPhase()
                    }
                }
            }
            // Timer finished
            nextExercise()
        }
    }

    private fun startBreathingCycle() {
        breathingJob?.cancel()
        _breathingState.value = "Inhale"
        _breathingScale.value = 1f
        breathingJob = viewModelScope.launch {
            while (true) {
                // Inhale 4s
                _breathingState.value = "Inhale"
                animateBreathingScale(1.5f, 4000)
                
                // Hold 4s
                _breathingState.value = "Hold"
                delay(4000)
                
                // Exhale 4s
                _breathingState.value = "Exhale"
                animateBreathingScale(1.0f, 4000)
                
                // Hold 4s
                _breathingState.value = "Hold"
                delay(4000)
            }
        }
    }

    private fun stopBreathingCycle() {
        breathingJob?.cancel()
    }

    private suspend fun animateBreathingScale(target: Float, durationMs: Long) {
        val steps = 40
        val stepTime = durationMs / steps
        val startScale = _breathingScale.value
        val diff = target - startScale
        for (i in 1..steps) {
            delay(stepTime)
            if (_isTimerRunning.value) {
                _breathingScale.value = startScale + (diff * (i.toFloat() / steps))
            }
        }
    }

    private fun updateBreathingPhase() {
        val currentTimer = _timerSeconds.value
        val cycleSecs = (30 - currentTimer) % 16
        _breathingState.value = when (cycleSecs) {
            in 0..3 -> "Inhale"
            in 4..7 -> "Hold"
            in 8..11 -> "Exhale"
            else -> "Hold"
        }
        _breathingScale.value = when (cycleSecs) {
            in 0..3 -> 1f + (cycleSecs / 3f) * 0.5f
            in 4..7 -> 1.5f
            in 8..11 -> 1.5f - ((cycleSecs - 8) / 3f) * 0.5f
            else -> 1f
        }
    }

    fun togglePlayPause() {
        _isTimerRunning.value = !_isTimerRunning.value
    }

    fun skipCurrentExercise() {
        nextExercise()
    }

    private fun nextExercise() {
        val plan = _currentDayPlan.value ?: return
        val nextIdx = _currentExerciseIdx.value + 1
        if (nextIdx < plan.exercises.size) {
            _currentExerciseIdx.value = nextIdx
            prepareExercise(plan.exercises[nextIdx])
        } else {
            // Entire Day Finished! Save progress
            viewModelScope.launch {
                repository.markDayCompleted(plan.dayNumber)
                stopBreathingCycle()
                _currentScreen.value = AppScreen.CELEBRATION
            }
        }
    }

    fun testResetAll() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }
    
    fun toggleDayCompletion(dayNumber: Int) {
        viewModelScope.launch {
            val completed = completedDays.value
            if (completed.contains(dayNumber)) {
                repository.removeCompletedDay(dayNumber)
            } else {
                repository.markDayCompleted(dayNumber)
            }
        }
    }
}

class MainViewModelFactory(private val repository: ProgressRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
