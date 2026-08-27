package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.MealLog
import com.example.data.local.SmokeSessionLog
import com.example.data.local.UserProfile
import com.example.data.model.CatalogData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testAppName() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("MunchGain", appName)
    }

    @Test
    fun testCatalogDataAvailable() {
        assertTrue("Terpenes catalog should not be empty", CatalogData.terpenes.isNotEmpty())
        assertTrue("Recipes catalog should not be empty", CatalogData.recipes.isNotEmpty())
        assertTrue("Strains catalog should not be empty", CatalogData.strains.isNotEmpty())
        assertTrue("Articles catalog should not be empty", CatalogData.articles.isNotEmpty())

        val myrcene = CatalogData.terpenes.find { it.name == "Myrcene" }
        assertNotNull(myrcene)
        assertTrue(myrcene!!.isAppetiteStimulant)

        val humulene = CatalogData.terpenes.find { it.name == "Humulene" }
        assertNotNull(humulene)
        assertTrue("Humulene is an appetite suppressant", !humulene!!.isAppetiteStimulant)
    }

    @Test
    fun testDatabaseProfileAndLogs() = runBlocking {
        val profile = UserProfile(
            id = 1,
            name = "Test Stoner",
            heightCm = 180f,
            currentWeightKg = 65f,
            targetWeightKg = 75f,
            age = 22,
            sex = "Male",
            activityLevel = "Moderate",
            dailySmokeFrequency = "3-5 times/day",
            preferredMethod = "Bong",
            preferredStrainType = "Indica",
            dailyCalorieGoal = 3000,
            dailyProteinGoalGrams = 150,
            dailyWaterGoalMl = 3500,
            timingStrategy = "Timed Munchie Window",
            isSetupComplete = true
        )
        db.userDao().insertOrUpdateProfile(profile)
        val loadedProfile = db.userDao().getUserProfile().first()
        assertEquals("Test Stoner", loadedProfile?.name)
        assertEquals(3000, loadedProfile?.dailyCalorieGoal)

        // Insert Meal
        val meal = MealLog(
            timestamp = System.currentTimeMillis(),
            mealType = "Mass Shake",
            name = "Liquid Gold",
            calories = 1050,
            proteinGrams = 48f,
            carbsGrams = 120f,
            fatGrams = 42f,
            isLiquidNutrition = true,
            eatenTimingRelToSmoke = "During Golden Window",
            easeToEatScore = 5
        )
        db.mealDao().insertMeal(meal)
        val meals = db.mealDao().getAllMeals().first()
        assertEquals(1, meals.size)
        assertEquals(1050, meals[0].calories)

        // Insert Smoke Session
        val session = SmokeSessionLog(
            timestamp = System.currentTimeMillis(),
            method = "Bong",
            strainName = "Granddaddy Purple",
            strainType = "Indica",
            dominantTerpenes = "Myrcene",
            appetiteEffect = "Increased Appetite",
            hungerLevelBefore = 2,
            hungerLevelAfter = 9,
            sessionDurationMinutes = 15,
            notes = "Great munchies"
        )
        db.smokeSessionDao().insertSession(session)
        val sessions = db.smokeSessionDao().getAllSessions().first()
        assertEquals(1, sessions.size)
        assertEquals(9, sessions[0].hungerLevelAfter)
    }
}
