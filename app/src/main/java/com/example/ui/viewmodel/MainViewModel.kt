package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.DailyWellnessLog
import com.example.data.local.MealLog
import com.example.data.local.SmokeSessionLog
import com.example.data.local.UserProfile
import com.example.data.local.WeightLog
import com.example.data.model.CatalogData
import com.example.data.model.RecipeItem
import com.example.data.remote.GeminiClient
import com.example.data.repository.MunchGainRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val isFromUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class SessionTimerState(
    val isRunning: Boolean = false,
    val elapsedSeconds: Int = 0,
    val targetTotalSeconds: Int = 60 * 60, // 60 mins full cycle
    val strainName: String = "Granddaddy Purple",
    val method: String = "Bong",
    val terpenes: String = "Myrcene, Caryophyllene"
) {
    val phaseTitle: String
        get() = when {
            elapsedSeconds < 15 * 60 -> "Phase 1: Inhale & Peak Cerebral (0-15m)"
            elapsedSeconds < 50 * 60 -> "🔥 Phase 2: THE GOLDEN MUNCHIE WINDOW - EAT NOW!"
            else -> "Phase 3: Satiety & Restful Digestion (50-60m)"
        }

    val phaseTip: String
        get() = when {
            elapsedSeconds < 15 * 60 -> "Drink 300ml water to fight dry mouth. Prepare your meal or shake on the counter so it's ready!"
            elapsedSeconds < 50 * 60 -> "Ghrelin hunger hormones are at maximum elevation! Consume your dense meal or liquid mass shake now."
            else -> "Great work fueling your body. Rest, digest, and let the nutrients absorb."
        }

    val progress: Float
        get() = (elapsedSeconds.toFloat() / targetTotalSeconds.toFloat()).coerceIn(0f, 1f)

    val formattedTime: String
        get() {
            val mins = elapsedSeconds / 60
            val secs = elapsedSeconds % 60
            return String.format("%02d:%02d", mins, secs)
        }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MunchGainRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = MunchGainRepository(db)
        initializeDefaultDataIfNeeded()
    }

    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val todayMeals: StateFlow<List<MealLog>> = repository.getTodayMeals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMeals: StateFlow<List<MealLog>> = repository.allMeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todaySmokeSessions: StateFlow<List<SmokeSessionLog>> = repository.getTodaySmokeSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSmokeSessions: StateFlow<List<SmokeSessionLog>> = repository.allSmokeSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayWellness: StateFlow<DailyWellnessLog?> = repository.getTodayWellness()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allWeightLogs: StateFlow<List<WeightLog>> = repository.allWeightLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentMeals: StateFlow<List<MealLog>> = repository.recentMeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentWellness: StateFlow<List<DailyWellnessLog>> = repository.recentWellness
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Session Timer state
    private val _sessionTimer = MutableStateFlow(SessionTimerState())
    val sessionTimer: StateFlow<SessionTimerState> = _sessionTimer.asStateFlow()
    private var timerJob: Job? = null

    // AI Coach Chat
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                isFromUser = false,
                text = "👋 What's up! I'm your MunchGain AI Nutrition & Cannabis Coach.\n\nWhether you're struggling with zero appetite when sober, forgetting to eat when baked, battling cottonmouth, or needing the fastest 1,000kcal shake recipes to gain healthy weight — ask me anything!"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private fun initializeDefaultDataIfNeeded() {
        viewModelScope.launch {
            // Check if profile exists, if not initialize with default
            val db = AppDatabase.getDatabase(getApplication())
            val existing = db.userDao().getUserProfileOnce()
            if (existing == null) {
                val initialProfile = UserProfile(
                    id = 1,
                    name = "Stoner Gainer",
                    heightCm = 178f,
                    currentWeightKg = 64f,
                    targetWeightKg = 74f,
                    age = 23,
                    sex = "Male",
                    activityLevel = "Moderate",
                    dailySmokeFrequency = "3-5 times/day",
                    preferredMethod = "Bong",
                    preferredStrainType = "Indica",
                    dailyCalorieGoal = 2950,
                    dailyProteinGoalGrams = 145,
                    dailyWaterGoalMl = 3200,
                    timingStrategy = "Timed Munchie Window (30m post-smoke)",
                    isSetupComplete = false
                )
                db.userDao().insertOrUpdateProfile(initialProfile)

                // Add sample initial weight log
                db.weightDao().insertWeightLog(
                    WeightLog(
                        timestamp = System.currentTimeMillis() - 7 * 86400000L,
                        weightKg = 63.2f,
                        notes = "Starting MunchGain journey"
                    )
                )
                db.weightDao().insertWeightLog(
                    WeightLog(
                        timestamp = System.currentTimeMillis() - 3 * 86400000L,
                        weightKg = 63.8f,
                        notes = "Drinking morning shakes before first bowl"
                    )
                )
                db.weightDao().insertWeightLog(
                    WeightLog(
                        timestamp = System.currentTimeMillis(),
                        weightKg = 64.0f,
                        notes = "Surplus consistent"
                    )
                )

                // Add sample meals for today demo
                db.mealDao().insertMeal(
                    MealLog(
                        timestamp = System.currentTimeMillis() - 3600000 * 4,
                        mealType = "Breakfast",
                        name = "Liquid Gold Morning Mass Shake",
                        calories = 850,
                        proteinGrams = 42f,
                        carbsGrams = 105f,
                        fatGrams = 28f,
                        isLiquidNutrition = true,
                        eatenTimingRelToSmoke = "Before Smoking",
                        easeToEatScore = 5
                    )
                )
                db.mealDao().insertMeal(
                    MealLog(
                        timestamp = System.currentTimeMillis() - 3600000 * 2,
                        mealType = "Lunch",
                        name = "Loaded Guacamole Quesadilla",
                        calories = 780,
                        proteinGrams = 38f,
                        carbsGrams = 60f,
                        fatGrams = 40f,
                        isLiquidNutrition = false,
                        eatenTimingRelToSmoke = "During Golden Window (30m)",
                        easeToEatScore = 4
                    )
                )

                // Add sample smoke session
                db.smokeSessionDao().insertSession(
                    SmokeSessionLog(
                        timestamp = System.currentTimeMillis() - 3600000 * 2 - 1800000,
                        method = "Bong",
                        strainName = "Granddaddy Purple",
                        strainType = "Indica",
                        dominantTerpenes = "Myrcene, Caryophyllene",
                        appetiteEffect = "Increased Appetite",
                        hungerLevelBefore = 2,
                        hungerLevelAfter = 9,
                        sessionDurationMinutes = 15,
                        notes = "30m golden window timed perfectly with Quesadilla"
                    )
                )
            }
        }
    }

    // Calorie & Nutrition Calculations
    fun calculateRecommendedCalorieTarget(
        weightKg: Float,
        heightCm: Float,
        age: Int,
        sex: String,
        activityLevel: String,
        surplusKcal: Int = 500
    ): Int {
        // Mifflin-St Jeor equation for BMR
        val bmr = if (sex.equals("Female", ignoreCase = true)) {
            (10 * weightKg) + (6.25f * heightCm) - (5 * age) - 161
        } else {
            (10 * weightKg) + (6.25f * heightCm) - (5 * age) + 5
        }

        val multiplier = when (activityLevel) {
            "Sedentary" -> 1.2f
            "Light" -> 1.375f
            "Moderate" -> 1.55f
            "Active" -> 1.725f
            "Very Active" -> 1.9f
            else -> 1.55f
        }

        val maintenance = bmr * multiplier
        return (maintenance + surplusKcal).toInt()
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveUserProfile(profile)
        }
    }

    fun logSmokeSession(
        method: String,
        strainName: String,
        strainType: String,
        dominantTerpenes: String,
        appetiteEffect: String,
        hungerBefore: Int,
        hungerAfter: Int,
        durationMin: Int,
        notes: String
    ) {
        viewModelScope.launch {
            repository.logSmokeSession(
                SmokeSessionLog(
                    timestamp = System.currentTimeMillis(),
                    method = method,
                    strainName = strainName,
                    strainType = strainType,
                    dominantTerpenes = dominantTerpenes,
                    appetiteEffect = appetiteEffect,
                    hungerLevelBefore = hungerBefore,
                    hungerLevelAfter = hungerAfter,
                    sessionDurationMinutes = durationMin,
                    notes = notes
                )
            )
        }
    }

    fun deleteSmokeSession(session: SmokeSessionLog) {
        viewModelScope.launch {
            repository.deleteSmokeSession(session)
        }
    }

    fun logMeal(
        mealType: String,
        name: String,
        calories: Int,
        proteinGrams: Float,
        carbsGrams: Float,
        fatGrams: Float,
        isLiquid: Boolean,
        timingRelToSmoke: String,
        easeScore: Int
    ) {
        viewModelScope.launch {
            repository.logMeal(
                MealLog(
                    timestamp = System.currentTimeMillis(),
                    mealType = mealType,
                    name = name,
                    calories = calories,
                    proteinGrams = proteinGrams,
                    carbsGrams = carbsGrams,
                    fatGrams = fatGrams,
                    isLiquidNutrition = isLiquid,
                    eatenTimingRelToSmoke = timingRelToSmoke,
                    easeToEatScore = easeScore
                )
            )
        }
    }

    fun logRecipeDirectly(recipe: RecipeItem, timingRelToSmoke: String = "During Golden Window (30m)") {
        logMeal(
            mealType = recipe.category,
            name = recipe.title,
            calories = recipe.calories,
            proteinGrams = recipe.proteinGrams,
            carbsGrams = recipe.carbsGrams,
            fatGrams = recipe.fatGrams,
            isLiquid = recipe.isLiquidNutrition,
            timingRelToSmoke = timingRelToSmoke,
            easeScore = 5
        )
    }

    fun deleteMeal(meal: MealLog) {
        viewModelScope.launch {
            repository.deleteMeal(meal)
        }
    }

    fun logWeight(weightKg: Float, notes: String = "") {
        viewModelScope.launch {
            repository.logWeight(weightKg, notes)
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.updateTodayWater(amountMl)
        }
    }

    fun logSleepAndWellness(
        sleepHours: Float,
        sleepQuality: Int,
        appetiteRating: Int,
        energyLevel: Int,
        smokeCutoffFollowed: Boolean
    ) {
        viewModelScope.launch {
            repository.updateSleepAndWellness(
                sleepHours = sleepHours,
                sleepQuality = sleepQuality,
                appetiteRating = appetiteRating,
                energyLevel = energyLevel,
                smokeCutoffFollowed = smokeCutoffFollowed
            )
        }
    }

    // Session Timer Controls
    fun startSessionTimer(strainName: String, method: String, terpenes: String) {
        _sessionTimer.value = SessionTimerState(
            isRunning = true,
            elapsedSeconds = 0,
            targetTotalSeconds = 60 * 60,
            strainName = strainName,
            method = method,
            terpenes = terpenes
        )
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_sessionTimer.value.isRunning && _sessionTimer.value.elapsedSeconds < _sessionTimer.value.targetTotalSeconds) {
                delay(1000)
                _sessionTimer.value = _sessionTimer.value.copy(
                    elapsedSeconds = _sessionTimer.value.elapsedSeconds + 1
                )
            }
        }
    }

    fun stopSessionTimerAndLog(hungerBefore: Int = 3, hungerAfter: Int = 8, appetiteEffect: String = "Increased Appetite") {
        val current = _sessionTimer.value
        timerJob?.cancel()
        if (current.isRunning) {
            logSmokeSession(
                method = current.method,
                strainName = current.strainName,
                strainType = "Indica",
                dominantTerpenes = current.terpenes,
                appetiteEffect = appetiteEffect,
                hungerBefore = hungerBefore,
                hungerAfter = hungerAfter,
                durationMin = (current.elapsedSeconds / 60).coerceAtLeast(1),
                notes = "Tracked via MunchGain live session timer"
            )
        }
        _sessionTimer.value = SessionTimerState(isRunning = false, elapsedSeconds = 0)
    }

    fun cancelSessionTimer() {
        timerJob?.cancel()
        _sessionTimer.value = SessionTimerState(isRunning = false, elapsedSeconds = 0)
    }

    // AI Coach Interaction
    fun askAiCoach(userPrompt: String) {
        if (userPrompt.isBlank()) return
        val currentProfile = userProfile.value
        val todayCals = todayMeals.value.sumOf { it.calories }
        val targetCals = currentProfile?.dailyCalorieGoal ?: 2800

        val userMsg = ChatMessage(isFromUser = true, text = userPrompt)
        _chatMessages.value = _chatMessages.value + userMsg

        _isAiThinking.value = true
        viewModelScope.launch {
            val responseText = GeminiClient.askStonerNutritionCoach(
                userPrompt = userPrompt,
                userWeightKg = currentProfile?.currentWeightKg ?: 65f,
                targetWeightKg = currentProfile?.targetWeightKg ?: 75f,
                dailyFrequency = currentProfile?.dailySmokeFrequency ?: "3-5 times/day",
                smokeMethod = currentProfile?.preferredMethod ?: "Bong",
                strainType = currentProfile?.preferredStrainType ?: "Indica",
                todayCalories = todayCals,
                targetCalories = targetCals
            )
            val aiMsg = ChatMessage(isFromUser = false, text = responseText)
            _chatMessages.value = _chatMessages.value + aiMsg
            _isAiThinking.value = false
        }
    }
}
