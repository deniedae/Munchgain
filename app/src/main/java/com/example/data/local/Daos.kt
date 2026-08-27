package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)
}

@Dao
interface SmokeSessionDao {
    @Query("SELECT * FROM smoke_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<SmokeSessionLog>>

    @Query("SELECT * FROM smoke_sessions WHERE timestamp >= :startTime ORDER BY timestamp DESC")
    fun getSessionsSince(startTime: Long): Flow<List<SmokeSessionLog>>

    @Query("SELECT * FROM smoke_sessions ORDER BY timestamp DESC LIMIT 5")
    fun getRecentSessions(): Flow<List<SmokeSessionLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SmokeSessionLog): Long

    @Delete
    suspend fun deleteSession(session: SmokeSessionLog)
}

@Dao
interface MealDao {
    @Query("SELECT * FROM meals ORDER BY timestamp DESC")
    fun getAllMeals(): Flow<List<MealLog>>

    @Query("SELECT * FROM meals WHERE timestamp >= :startTime ORDER BY timestamp DESC")
    fun getMealsSince(startTime: Long): Flow<List<MealLog>>

    @Query("SELECT * FROM meals ORDER BY timestamp DESC LIMIT 10")
    fun getRecentMeals(): Flow<List<MealLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealLog): Long

    @Delete
    suspend fun deleteMeal(meal: MealLog)
}

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_logs ORDER BY timestamp ASC")
    fun getAllWeightLogs(): Flow<List<WeightLog>>

    @Query("SELECT * FROM weight_logs ORDER BY timestamp DESC LIMIT 1")
    fun getLatestWeightLog(): Flow<WeightLog?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(weightLog: WeightLog): Long

    @Delete
    suspend fun deleteWeightLog(weightLog: WeightLog)
}

@Dao
interface WellnessDao {
    @Query("SELECT * FROM daily_wellness WHERE date = :date LIMIT 1")
    fun getWellnessForDate(date: String): Flow<DailyWellnessLog?>

    @Query("SELECT * FROM daily_wellness WHERE date = :date LIMIT 1")
    suspend fun getWellnessForDateOnce(date: String): DailyWellnessLog?

    @Query("SELECT * FROM daily_wellness ORDER BY date DESC LIMIT 30")
    fun getRecentWellness(): Flow<List<DailyWellnessLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateWellness(log: DailyWellnessLog)
}
