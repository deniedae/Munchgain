package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Smoker",
    val heightCm: Float = 178f,
    val currentWeightKg: Float = 65f,
    val targetWeightKg: Float = 75f,
    val age: Int = 24,
    val sex: String = "Male",
    val activityLevel: String = "Moderate",
    val dailySmokeFrequency: String = "3-5 times/day",
    val preferredMethod: String = "Bong",
    val preferredStrainType: String = "Indica",
    val dailyCalorieGoal: Int = 2800,
    val dailyProteinGoalGrams: Int = 140,
    val dailyWaterGoalMl: Int = 3000,
    val timingStrategy: String = "Timed Munchie Window (30m post-smoke)",
    val isSetupComplete: Boolean = false
)

@Entity(tableName = "smoke_sessions")
data class SmokeSessionLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val method: String = "Bong", // Bong, Joint, Vape, Dab, Pipe, Edible
    val strainName: String = "OG Kush",
    val strainType: String = "Indica", // Indica, Sativa, Hybrid
    val dominantTerpenes: String = "Myrcene, Caryophyllene", // Comma-separated
    val appetiteEffect: String = "Increased Appetite", // Increased Appetite, Suppressed Appetite, Neutral
    val hungerLevelBefore: Int = 3, // 1-10
    val hungerLevelAfter: Int = 8, // 1-10
    val sessionDurationMinutes: Int = 15,
    val notes: String = ""
)

@Entity(tableName = "meals")
data class MealLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val mealType: String = "Munchie Snack", // Breakfast, Lunch, Dinner, Snack, Mass Gainer Shake, Late Night Refuel
    val name: String = "Peanut Butter Mass Shake",
    val calories: Int = 750,
    val proteinGrams: Float = 35f,
    val carbsGrams: Float = 85f,
    val fatGrams: Float = 30f,
    val isLiquidNutrition: Boolean = true,
    val eatenTimingRelToSmoke: String = "During Golden Window (30m)", // Before Smoking, During Golden Window (30m), After High Faded, Sober
    val easeToEatScore: Int = 5 // 1-5 (easy to down with dry mouth)
)

@Entity(tableName = "weight_logs")
data class WeightLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val weightKg: Float,
    val notes: String = ""
)

@Entity(tableName = "daily_wellness")
data class DailyWellnessLog(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val waterMl: Int = 0,
    val sleepHours: Float = 7.5f,
    val sleepQuality: Int = 4, // 1-5
    val overallAppetiteRating: Int = 4, // 1-5
    val energyLevel: Int = 4, // 1-5
    val smokeCutoffFollowed: Boolean = true // Stopped smoking 90m before sleep for better REM
)
