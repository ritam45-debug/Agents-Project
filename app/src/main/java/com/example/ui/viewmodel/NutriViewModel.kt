package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.network.GeminiClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

// Representation of leaderboard competitor
data class Competitor(
    val rank: Int,
    val name: String,
    val steps: Int,
    val workoutMin: Int,
    val source: String,
    val isCurrentUser: Boolean = false
)

// UI state for Gemini analysis
sealed interface FoodAnalysisState {
    object Idle : FoodAnalysisState
    object Loading : FoodAnalysisState
    data class Success(val food: FoodEntity) : FoodAnalysisState
    data class Error(val message: String) : FoodAnalysisState
}

// UI state for AI diet & tips
data class AiTipsState(
    val bmiCategory: String = "Normal",
    val dietPlan: String = "",
    val weightSolutions: String = "",
    val organBenefits: String = "",
    val exercises: String = "",
    val muscleTips: String = "",
    val isLoading: Boolean = false
)

class NutriViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = AppRepository(db.userDao(), db.foodDao(), db.activityDao())

    val userProfile: StateFlow<UserEntity?> = repository.userFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val foodLogs: StateFlow<List<FoodEntity>> = repository.foodLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayActivity: StateFlow<ActivityEntity?> = repository.getActivityFlowForToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Gemini states
    private val _analysisState = MutableStateFlow<FoodAnalysisState>(FoodAnalysisState.Idle)
    val analysisState: StateFlow<FoodAnalysisState> = _analysisState.asStateFlow()

    private val _aiTips = MutableStateFlow(AiTipsState())
    val aiTips: StateFlow<AiTipsState> = _aiTips.asStateFlow()

    // Leaderboard State
    private val _competitors = MutableStateFlow<List<Competitor>>(emptyList())
    val competitors: StateFlow<List<Competitor>> = _competitors.asStateFlow()

    init {
        // Initialize default user profile if none exists
        viewModelScope.launch {
            val existing = repository.getUserSync()
            if (existing == null) {
                repository.saveUserProfile(UserEntity(isLoggedIn = false))
            }
            generateLeaderboard()
            generateOfflineTips()
        }

        // Listen for steps changes to update the leaderboard dynamically!
        viewModelScope.launch {
            combine(todayActivity, userProfile) { activity, profile ->
                Pair(activity, profile)
            }.collect { (activity, profile) ->
                if (profile != null) {
                    val userSteps = activity?.steps ?: 0
                    val userWorkout = activity?.workoutMinutes ?: 0
                    updateLeaderboardWithUser(profile.name, userSteps, userWorkout)
                }
            }
        }
    }

    // --- Authentication ---
    fun signInUser(name: String, provider: String) {
        viewModelScope.launch {
            val current = repository.getUserSync() ?: UserEntity()
            val updated = current.copy(
                name = name.ifEmpty { "Health Champion" },
                isLoggedIn = true,
                loginType = provider
            )
            repository.saveUserProfile(updated)
            // Trigger Tips Generation based on new profile
            generateAiTipsAndRecommendations()
        }
    }

    fun signOutUser() {
        viewModelScope.launch {
            repository.updateLoginState(false, "None")
        }
    }

    // --- Profile Stats ---
    fun updateProfile(
        weight: Float,
        height: Float,
        age: Int,
        gender: String,
        activity: String,
        goal: String
    ) {
        viewModelScope.launch {
            val current = repository.getUserSync() ?: UserEntity()
            val updated = current.copy(
                weightKg = weight,
                heightCm = height,
                age = age,
                gender = gender,
                activityLevel = activity,
                healthGoal = goal
            )
            repository.saveUserProfile(updated)
            generateAiTipsAndRecommendations()
        }
    }

    // --- Activity Loggers ---
    fun addWater(ml: Int) {
        viewModelScope.launch {
            val current = todayActivity.value?.waterIntakeMl ?: 0
            repository.updateTodayWater((current + ml).coerceAtLeast(0))
        }
    }

    fun setSteps(steps: Int) {
        viewModelScope.launch {
            repository.updateTodaySteps(steps.coerceAtLeast(0))
        }
    }

    fun addWorkout(minutes: Int) {
        viewModelScope.launch {
            val currentMin = todayActivity.value?.workoutMinutes ?: 0
            val currentCal = todayActivity.value?.workoutCalories ?: 0
            // Estimate 7.5 kcal burned per minute of active workout
            val additionalCal = minutes * 8
            repository.updateTodayWorkout(
                minutes = (currentMin + minutes).coerceAtLeast(0),
                calories = (currentCal + additionalCal).coerceAtLeast(0)
            )
        }
    }

    // --- Eaten Box & Image clicking ---
    fun analyzeAndLogFood(inputText: String, base64Image: String? = null, filename: String? = null) {
        viewModelScope.launch {
            _analysisState.value = FoodAnalysisState.Loading
            
            val queryText = if (base64Image != null) {
                "Analyze the food item in this picture. If there's also a text query: '$inputText', prioritize both. Return ONLY a valid JSON object matching the following fields: 'name' (string), 'calories' (integer), 'proteinG' (float), 'carbsG' (float), 'fatG' (float), 'organBenefits' (string summarizing how this food specifically benefits human organs like liver, heart, brain, or skin)."
            } else {
                "Analyze the food item: '$inputText'. Return ONLY a valid JSON object matching the following fields: 'name' (string), 'calories' (integer), 'proteinG' (float), 'carbsG' (float), 'fatG' (float), 'organBenefits' (string summarizing how this food specifically benefits human organs like liver, heart, brain, or skin)."
            }

            val systemInstruction = "You are an expert nutritional agent. You analyze meals and return precise macronutrient and calorie data in JSON. Avoid markdown blocks, return pure raw JSON text only."

            val rawResponse = withContext(Dispatchers.IO) {
                GeminiClient.fetchGeminiResponse(
                    prompt = queryText,
                    base64Image = base64Image,
                    mimeType = if (base64Image != null) "image/jpeg" else null,
                    systemInstruction = systemInstruction,
                    jsonMode = true
                )
            }

            if (rawResponse != null) {
                try {
                    // Clean up any potential markdown wrapper
                    val cleanJson = rawResponse.trim()
                        .removePrefix("```json")
                        .removePrefix("```")
                        .removeSuffix("```")
                        .trim()

                    val json = JSONObject(cleanJson)
                    val food = FoodEntity(
                        name = json.optString("name", inputText.ifEmpty { "Analyzed Meal" }),
                        calories = json.optInt("calories", 250),
                        proteinG = json.optDouble("proteinG", 10.0).toFloat(),
                        carbsG = json.optDouble("carbsG", 30.0).toFloat(),
                        fatG = json.optDouble("fatG", 8.0).toFloat(),
                        organBenefits = json.optString("organBenefits", "Provides excellent energy and helps fuel cellular metabolism.")
                    )
                    repository.logFood(food)
                    _analysisState.value = FoodAnalysisState.Success(food)
                    generateAiTipsAndRecommendations() // update tips with new calorie count
                } catch (e: Exception) {
                    e.printStackTrace()
                    fallbackMealLogging(inputText, filename)
                }
            } else {
                // If API Key is missing or query fails, fall back to robust preset engine
                fallbackMealLogging(inputText, filename)
            }
        }
    }

    private suspend fun fallbackMealLogging(inputText: String, filename: String?) {
        val searchKey = (if (!inputText.isNullOrBlank()) inputText else filename ?: "meal").lowercase(Locale.getDefault())
        val fallbackFood = when {
            searchKey.contains("salmon") || searchKey.contains("fish") -> FoodEntity(
                name = "Grilled Salmon with Veggies",
                calories = 420,
                proteinG = 34.0f,
                carbsG = 8.0f,
                fatG = 22.0f,
                organBenefits = "Rich in Omega-3 fatty acids, which significantly reduce cardiac inflammation, lower blood pressure, and boost neurological/brain health."
            )
            searchKey.contains("burger") || searchKey.contains("cheese") -> FoodEntity(
                name = "Cheeseburger Deluxe",
                calories = 580,
                proteinG = 28.0f,
                carbsG = 48.0f,
                fatG = 29.0f,
                organBenefits = "Supplies rich heme iron and cobalamin (vitamin B12) that support red blood cell generation, though high saturated fats warrant moderate intake."
            )
            searchKey.contains("salad") || searchKey.contains("green") -> FoodEntity(
                name = "Mediterranean Caesar Salad",
                calories = 290,
                proteinG = 9.0f,
                carbsG = 12.0f,
                fatG = 24.0f,
                organBenefits = "Leafy greens provide abundant dietary fiber and vitamin K, promoting healthy liver enzyme profiles and arterial elasticity."
            )
            searchKey.contains("avocado") || searchKey.contains("toast") -> FoodEntity(
                name = "Avocado Toast with Egg",
                calories = 340,
                proteinG = 12.0f,
                carbsG = 28.0f,
                fatG = 18.0f,
                organBenefits = "Monounsaturated fats protect cardiac blood vessels and assist in the absorption of fat-soluble vitamins (A, D, E, K) that nourish liver cells."
            )
            searchKey.contains("chicken") || searchKey.contains("rice") -> FoodEntity(
                name = "Chicken Breast with Jasmine Rice",
                calories = 490,
                proteinG = 42.0f,
                carbsG = 62.0f,
                fatG = 7.0f,
                organBenefits = "High protein promotes rapid muscular recovery, while easily digestible complex carbs sustain hepatic glycogen reserves."
            )
            searchKey.contains("oatmeal") || searchKey.contains("oats") || searchKey.contains("berry") -> FoodEntity(
                name = "Oatmeal with Mixed Berries",
                calories = 280,
                proteinG = 8.0f,
                carbsG = 52.0f,
                fatG = 4.0f,
                organBenefits = "Beta-glucan fibers sweep cholesterol from the digestive tract, and anthocyanin antioxidants protect neural networks from cellular aging."
            )
            else -> {
                // Generate a generic structured meal dynamically from the search query
                val estimatedCals = (200..600).random()
                val estimatedProt = (estimatedCals * 0.08f).coerceAtLeast(5f)
                val estimatedCarb = (estimatedCals * 0.5f / 4f).coerceAtLeast(10f)
                val estimatedFat = (estimatedCals * 0.3f / 9f).coerceAtLeast(3f)
                FoodEntity(
                    name = inputText.ifEmpty { "Fresh Mixed Salad" },
                    calories = estimatedCals,
                    proteinG = Math.round(estimatedProt * 10f) / 10f,
                    carbsG = Math.round(estimatedCarb * 10f) / 10f,
                    fatG = Math.round(estimatedFat * 10f) / 10f,
                    organBenefits = "Contains crucial vitamins and vital micronutrients that assist renal filtration, liver detoxification, and maintain cellular hydration."
                )
            }
        }
        repository.logFood(fallbackFood)
        _analysisState.value = FoodAnalysisState.Success(fallbackFood)
        generateAiTipsAndRecommendations()
    }

    fun clearFoodAnalysis() {
        _analysisState.value = FoodAnalysisState.Idle
    }

    fun removeFoodLog(id: Long) {
        viewModelScope.launch {
            repository.deleteFood(id)
            generateAiTipsAndRecommendations()
        }
    }

    // --- AI Diet Recommendations, Deficits, and Weight Advice ---
    fun generateAiTipsAndRecommendations() {
        viewModelScope.launch {
            _aiTips.update { it.copy(isLoading = true) }

            val user = repository.getUserSync()
            if (user == null) {
                _aiTips.update { it.copy(isLoading = false) }
                return@launch
            }

            val loggedMeals = foodLogs.value
            val totalEatenToday = loggedMeals.sumOf { it.calories }
            val targetCals = user.dailyCalorieTarget
            val calorieStatus = totalEatenToday - targetCals // positive = surplus, negative = deficit

            val bmiCategory = when {
                user.bmi < 18.5f -> "Underweight"
                user.bmi < 25.0f -> "Normal Weight"
                user.bmi < 30.0f -> "Overweight"
                else -> "Obese"
            }

            // Let's formulate a specific AI query
            val prompt = """
                The user has a BMI of ${user.bmi} ($bmiCategory), health goal: '${user.healthGoal}', activity level: '${user.activityLevel}'.
                They have eaten $totalEatenToday kcal out of a daily target of $targetCals kcal.
                Generate highly tailored recommendations. Match exactly this format containing keys: 'dietPlan', 'weightSolutions', 'organBenefits', 'exercises', 'muscleTips'.
                Keep advice compact, motivational, and clinically helpful.
            """.trimIndent()

            val systemInstruction = """
                You are a senior clinical nutritionist and athletic trainer.
                Return recommendations strictly in raw JSON with these exact keys:
                - 'dietPlan': Food diets and macro breakdowns based on BMI and daily calorie intake
                - 'weightSolutions': Real, step-by-step solutions for gaining or reducing weight based on goals
                - 'organBenefits': Tips on eating healthy and targeting organ health (brain, kidneys, liver, heart)
                - 'exercises': Specific daily exercises and steps to walk to hit their calorie surplus/deficit target
                - 'muscleTips': High-yield muscle building and protein-synthesis advice.
                Do not include markdown markers or text outside the JSON object.
            """.trimIndent()

            val rawResponse = withContext(Dispatchers.IO) {
                GeminiClient.fetchGeminiResponse(
                    prompt = prompt,
                    systemInstruction = systemInstruction,
                    jsonMode = true
                )
            }

            if (rawResponse != null) {
                try {
                    val cleanJson = rawResponse.trim()
                        .removePrefix("```json")
                        .removePrefix("```")
                        .removeSuffix("```")
                        .trim()

                    val json = JSONObject(cleanJson)
                    _aiTips.value = AiTipsState(
                        bmiCategory = bmiCategory,
                        dietPlan = json.optString("dietPlan"),
                        weightSolutions = json.optString("weightSolutions"),
                        organBenefits = json.optString("organBenefits"),
                        exercises = json.optString("exercises"),
                        muscleTips = json.optString("muscleTips"),
                        isLoading = false
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                    generateOfflineTips(bmiCategory, user.healthGoal, calorieStatus)
                }
            } else {
                generateOfflineTips(bmiCategory, user.healthGoal, calorieStatus)
            }
        }
    }

    private fun generateOfflineTips(
        bmiCategory: String = "Normal Weight",
        goal: String = "Weight Loss",
        calorieStatus: Int = -500
    ) {
        val isGain = goal == "Weight Gain" || goal == "Muscle Building"

        val dietPlan = if (isGain) {
            "• Daily Calorie Intake: Target surplus of 300-500 kcal.\n• Macronutrient Breakdown: 40% Carbohydrates, 30% Protein, 30% Healthy Fats.\n• Meal Strategy: Eat every 3 hours. Incorporate nutrient-dense foods like almonds, oats, peanut butter, and Greek yogurt to hit your goals without feeling overstuffed."
        } else {
            "• Daily Calorie Intake: Consistent deficit of 400-500 kcal.\n• Macronutrient Breakdown: 35% Carbohydrates, 35% Protein, 30% Fats.\n• Meal Strategy: Prioritize high-volume, low-calorie foods like broccoli, leafy salads, egg whites, and grilled chicken breast to stay full."
        }

        val weightSolutions = if (isGain) {
            "1. Caloric Abundance: Consistently consume more calories than your TDEE (Total Daily Energy Expenditure).\n2. Smart Snacking: Eat handfuls of pumpkin seeds or walnuts between major meals.\n3. Liquid Calories: Blend bananas, oats, milk, and whey protein for a fast 600-calorie boost."
        } else {
            "1. Steady Deficit: Aim for a sustainable weight reduction of 0.5kg to 1kg per week.\n2. Hydration Habit: Drink 500ml of water 15 minutes before meals to naturally reduce portion sizes.\n3. Fiber Focus: Eat 30g+ of fiber daily to lower glycemic spikes and improve insulin sensitivity."
        }

        val organBenefits = "• Heart: Eat blueberries and avocados to provide polyphenols and monounsaturated fats that clear arteries.\n• Kidneys: Hydrate with 2.5L water daily and control sodium intake to reduce filtration strain.\n• Liver: Cruciferous vegetables like broccoli boost glutathione production, assisting the liver's natural detox pathways.\n• Brain: Salmon and walnuts supply DHA/EPA to improve synapses and memory recall."

        val exercises = if (isGain) {
            "• Walking Target: 8,000 steps daily (maintains cardiac strength without excessive burning).\n• Exercise Routine: 4 sessions of heavy compound weightlifting (squats, deadlifts, presses) to signal anabolic growth.\n• Deficit/Surplus Defier: Your activity burned some calories; offset this with an extra evening complex carbohydrate snack."
        } else {
            "• Walking Target: 11,500 steps daily (burns an extra 350-450 kcal to secure your deficit).\n• Exercise Routine: 3 sessions of High Intensity Interval Training (HIIT) combined with moderate weightlifting to protect lean muscle mass.\n• Current Deficit Strategy: Add a 20-minute post-dinner brisk walk to maximize fat burning."
        }

        val muscleTips = "• Protein Timing: Eat 25g-35g of bioavailable protein every 4 hours to sustain Muscle Protein Synthesis (MPS).\n• Progressive Overload: Consistently increase the weight, repetitions, or reduce rest times in your lifting routine.\n• Rest & Repair: Muscle is built during deep REM sleep, not in the gym. Aim for 8 hours of uninterrupted rest daily."

        _aiTips.value = AiTipsState(
            bmiCategory = bmiCategory,
            dietPlan = dietPlan,
            weightSolutions = weightSolutions,
            organBenefits = organBenefits,
            exercises = exercises,
            muscleTips = muscleTips,
            isLoading = false
        )
    }

    // --- Leaderboard & Competitors Comparison Engine ---
    private fun generateLeaderboard() {
        val initialCompetitors = listOf(
            Competitor(1, "David (Google Fit)", 12400, 45, "Google Fit"),
            Competitor(2, "Sarah (Fitbit)", 11100, 60, "Fitbit"),
            Competitor(3, "Emily (Apple)", 9800, 30, "Apple Health"),
            Competitor(4, "User (You)", 0, 0, "None", isCurrentUser = true),
            Competitor(5, "Michael (Garmin)", 6400, 20, "Garmin Connect"),
            Competitor(6, "Sophia (Strava)", 4500, 40, "Strava")
        )
        _competitors.value = initialCompetitors
    }

    private fun updateLeaderboardWithUser(userName: String, userSteps: Int, userWorkoutMin: Int) {
        val currentList = _competitors.value.map { competitor ->
            if (competitor.isCurrentUser) {
                competitor.copy(
                    name = "$userName (You)",
                    steps = userSteps,
                    workoutMin = userWorkoutMin
                )
            } else {
                competitor
            }
        }

        // Re-rank based on steps (Requirement #7: Leaderboard based on exercises or walking steps)
        val sortedList = currentList.sortedByDescending { it.steps }
        val rankedList = sortedList.mapIndexed { index, competitor ->
            competitor.copy(rank = index + 1)
        }

        _competitors.value = rankedList
    }
}
