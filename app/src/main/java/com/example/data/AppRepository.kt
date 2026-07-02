package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class AppRepository(
    private val userDao: UserDao,
    private val foodDao: FoodDao,
    private val activityDao: ActivityDao
) {
    val userFlow: Flow<UserEntity?> = userDao.getUserFlow()
    val foodLogsFlow: Flow<List<FoodEntity>> = foodDao.getAllFoodsFlow()

    fun getActivityFlowForToday(): Flow<ActivityEntity?> {
        return activityDao.getActivityFlow(getTodayDateString())
    }

    suspend fun getUserSync(): UserEntity? = userDao.getUserSync()

    suspend fun saveUserProfile(user: UserEntity) {
        // Automatically calculate BMI and daily calorie target
        val calculatedBmi = calculateBmi(user.weightKg, user.heightCm)
        val calculatedCalorieTarget = calculateCalorieTarget(user)
        val updatedUser = user.copy(
            bmi = calculatedBmi,
            dailyCalorieTarget = calculatedCalorieTarget
        )
        userDao.insertUser(updatedUser)
    }

    suspend fun updateLoginState(isLoggedIn: Boolean, loginType: String) {
        val currentUser = userDao.getUserSync()
        if (currentUser == null) {
            userDao.insertUser(UserEntity(isLoggedIn = isLoggedIn, loginType = loginType))
        } else {
            userDao.updateLoginState(isLoggedIn, loginType)
        }
    }

    suspend fun logFood(food: FoodEntity) {
        foodDao.insertFood(food)
    }

    suspend fun deleteFood(id: Long) {
        foodDao.deleteFood(id)
    }

    suspend fun clearAllFoods() {
        foodDao.clearAllFoods()
    }

    suspend fun updateTodaySteps(steps: Int) {
        val today = getTodayDateString()
        val currentActivity = activityDao.getActivitySync(today) ?: ActivityEntity(date = today)
        activityDao.insertActivity(currentActivity.copy(steps = steps))
    }

    suspend fun updateTodayWater(waterMl: Int) {
        val today = getTodayDateString()
        val currentActivity = activityDao.getActivitySync(today) ?: ActivityEntity(date = today)
        activityDao.insertActivity(currentActivity.copy(waterIntakeMl = waterMl))
    }

    suspend fun updateTodayWorkout(minutes: Int, calories: Int) {
        val today = getTodayDateString()
        val currentActivity = activityDao.getActivitySync(today) ?: ActivityEntity(date = today)
        activityDao.insertActivity(
            currentActivity.copy(
                workoutMinutes = minutes,
                workoutCalories = calories
            )
        )
    }

    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun calculateBmi(weightKg: Float, heightCm: Float): Float {
        if (heightCm <= 0f) return 0f
        val heightM = heightCm / 100.0f
        return weightKg / (heightM * heightM)
    }

    private fun calculateCalorieTarget(user: UserEntity): Int {
        // Harris-Benedict Formula
        val bmr = if (user.gender.lowercase(Locale.getDefault()) == "male") {
            88.362f + (13.397f * user.weightKg) + (4.799f * user.heightCm) - (5.677f * user.age)
        } else {
            447.593f + (9.247f * user.weightKg) + (3.098f * user.heightCm) - (4.330f * user.age)
        }

        val activityMultiplier = when (user.activityLevel) {
            "Sedentary" -> 1.2f
            "Lightly Active" -> 1.375f
            "Moderately Active" -> 1.55f
            "Very Active" -> 1.725f
            else -> 1.2f
        }

        val maintenanceCalories = bmr * activityMultiplier

        val targetAdjusted = when (user.healthGoal) {
            "Weight Loss" -> maintenanceCalories - 500f
            "Weight Gain" -> maintenanceCalories + 500f
            "Muscle Building" -> maintenanceCalories + 300f
            "Maintain" -> maintenanceCalories
            else -> maintenanceCalories
        }

        return targetAdjusted.coerceAtLeast(1200f).toInt()
    }
}
