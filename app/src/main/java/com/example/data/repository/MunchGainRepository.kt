package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.DailyWellnessLog
import com.example.data.local.MealLog
import com.example.data.local.SmokeSessionLog
import com.example.data.local.UserProfile
import com.example.data.local.WeightLog
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MunchGainRepository(private val database: AppDatabase) {

    val userProfile: Flow<UserProfile?> = database.userDao().getUserProfile()

    val allSmokeSessions: Flow<List<SmokeSessionLog>> = database.smokeSessionDao().getAllSessions()

    val recentSmokeSessions: Flow<List<SmokeSessionLog>> = database.smokeSessionDao().getRecentSessions()

    val allMeals: Flow<List<MealLog>> = database.mealDao().getAllMeals()

    val recentMeals: Flow<List<MealLog>> = database.mealDao().getRecentMeals()

    val allWeightLogs: Flow<List<WeightLog>> = database.weightDao().getAllWeightLogs()

    val latestWeightLog: Flow<WeightLog?> = database.weightDao().getLatestWeightLog()

    val recentWellness: Flow<List<DailyWellnessLog>> = database.wellnessDao().getRecentWellness()

    fun getTodayStartTimestamp(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun getTodayMeals(): Flow<List<MealLog>> {
        return database.mealDao().getMealsSince(getTodayStartTimestamp())
    }

    fun getTodaySmokeSessions(): Flow<List<SmokeSessionLog>> {
        return database.smokeSessionDao().getSessionsSince(getTodayStartTimestamp())
    }

    fun getTodayWellness(): Flow<DailyWellnessLog?> {
        return database.wellnessDao().getWellnessForDate(getTodayDateString())
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        database.userDao().insertOrUpdateProfile(profile)
    }

    suspend fun logSmokeSession(session: SmokeSessionLog): Long {
        return database.smokeSessionDao().insertSession(session)
    }

    suspend fun deleteSmokeSession(session: SmokeSessionLog) {
        database.smokeSessionDao().deleteSession(session)
    }

    suspend fun logMeal(meal: MealLog): Long {
        return database.mealDao().insertMeal(meal)
    }

    suspend fun deleteMeal(meal: MealLog) {
        database.mealDao().deleteMeal(meal)
    }

    suspend fun logWeight(weightKg: Float, notes: String = ""): Long {
        val id = database.weightDao().insertWeightLog(
            WeightLog(
                timestamp = System.currentTimeMillis(),
                weightKg = weightKg,
                notes = notes
            )
        )
        // Also update current weight in profile if it exists
        val currentProfile = database.userDao().getUserProfileOnce()
        if (currentProfile != null) {
            database.userDao().insertOrUpdateProfile(currentProfile.copy(currentWeightKg = weightKg))
        }
        return id
    }

    suspend fun updateTodayWater(amountMlToAdd: Int) {
        val today = getTodayDateString()
        val current = database.wellnessDao().getWellnessForDateOnce(today) ?: DailyWellnessLog(date = today, waterMl = 0)
        val newWater = (current.waterMl + amountMlToAdd).coerceAtLeast(0)
        database.wellnessDao().insertOrUpdateWellness(current.copy(waterMl = newWater))
    }

    suspend fun updateSleepAndWellness(
        sleepHours: Float,
        sleepQuality: Int,
        appetiteRating: Int,
        energyLevel: Int,
        smokeCutoffFollowed: Boolean
    ) {
        val today = getTodayDateString()
        val current = database.wellnessDao().getWellnessForDateOnce(today) ?: DailyWellnessLog(date = today, waterMl = 0)
        database.wellnessDao().insertOrUpdateWellness(
            current.copy(
                sleepHours = sleepHours,
                sleepQuality = sleepQuality,
                overallAppetiteRating = appetiteRating,
                energyLevel = energyLevel,
                smokeCutoffFollowed = smokeCutoffFollowed
            )
        )
    }
}
