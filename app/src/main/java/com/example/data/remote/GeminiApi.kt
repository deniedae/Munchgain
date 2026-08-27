package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body requestBody: okhttp3.RequestBody
    ): ResponseBody
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .build()

    val service: GeminiApiService by lazy {
        retrofit.create(GeminiApiService::class.java)
    }

    suspend fun askStonerNutritionCoach(
        userPrompt: String,
        userWeightKg: Float,
        targetWeightKg: Float,
        dailyFrequency: String,
        smokeMethod: String,
        strainType: String,
        todayCalories: Int,
        targetCalories: Int
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Intelligent local science-backed response fallback
            return@withContext generateLocalExpertAdvice(
                userPrompt = userPrompt,
                userWeightKg = userWeightKg,
                targetWeightKg = targetWeightKg,
                smokeMethod = smokeMethod,
                strainType = strainType,
                todayCalories = todayCalories,
                targetCalories = targetCalories
            )
        }

        try {
            val systemInstruction = """
                You are 'MunchGain AI' - a compassionate, world-class cannabis wellness and sports nutrition coach specialized in helping heavy cannabis smokers (stoners) overcome appetite suppression, defeat cottonmouth/nausea, optimize their smoke-to-eat timing, and consistently hit their caloric surplus to gain healthy weight and muscle mass.
                Current User Context:
                - Current Weight: ${userWeightKg}kg / Target Weight: ${targetWeightKg}kg
                - Weed Consumption: $dailyFrequency via $smokeMethod (Prefers $strainType)
                - Today's Caloric Progress: $todayCalories / $targetCalories kcal
                
                Give actionable, science-based, friendly, realistic advice. Include specific high-calorie liquid shakes, terpene recommendations (e.g. Myrcene & Caryophyllene for appetite stimulation vs warning about Humulene), smoke-to-eat timing strategies, and sleep optimization advice. Keep it structured with bullet points.
            """.trimIndent()

            val rootJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", userPrompt)
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                val systemInstructionObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        val partObj = JSONObject().apply {
                            put("text", systemInstruction)
                        }
                        put(partObj)
                    }
                    put("parts", partsArray)
                }
                put("systemInstruction", systemInstructionObj)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = rootJson.toString().toRequestBody(mediaType)

            val responseBody = service.generateContent(apiKey, requestBody)
            val responseString = responseBody.string()
            val responseJson = JSONObject(responseString)

            val candidates = responseJson.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    return@withContext parts.getJSONObject(0).optString("text", "No response generated.")
                }
            }
            return@withContext generateLocalExpertAdvice(userPrompt, userWeightKg, targetWeightKg, smokeMethod, strainType, todayCalories, targetCalories)
        } catch (e: Exception) {
            return@withContext generateLocalExpertAdvice(userPrompt, userWeightKg, targetWeightKg, smokeMethod, strainType, todayCalories, targetCalories)
        }
    }

    private fun generateLocalExpertAdvice(
        userPrompt: String,
        userWeightKg: Float,
        targetWeightKg: Float,
        smokeMethod: String,
        strainType: String,
        todayCalories: Int,
        targetCalories: Int
    ): String {
        val lower = userPrompt.lowercase()
        return when {
            lower.contains("appetite") || lower.contains("hunger") || lower.contains("can't eat") || lower.contains("cant eat") -> {
                """
                🌿 **How to Restore Your Appetite as a Heavy Smoker:**
                
                1. **The 'Eat-Before-You-Smoke' Rule**: When you wake up, drink 400ml cold water and drink a 500-calorie liquid shake *before* your first smoke session. Smoking on an empty stomach triggers a dopamine spike that tricks your brain into suppressing hunger signals.
                2. **Harness Myrcene Terpenes**: Choose strains like **Granddaddy Purple, OG Kush, or Blue Dream**. Eating a ripe mango 45 minutes prior also floods your system with natural myrcene.
                3. **Avoid Humulene Strains**: Avoid strains like Durban Poison or White Widow which contain high humulene (a proven appetite suppressant).
                4. **Defeat Cottonmouth**: Keep lemon water or electrolyte drinks nearby. Dry salivary glands physically prevent your esophagus from swallowing solid food smoothly.
                """.trimIndent()
            }
            lower.contains("shake") || lower.contains("liquid") || lower.contains("recipe") || lower.contains("easy") -> {
                """
                🥤 **1,000-Calorie 'Zero-Chew' Stoner Mass Shake:**
                
                When cottonmouth or couch-lock makes solid food unappealing, liquid nutrition is your golden ticket:
                
                • **2 cups Whole Milk** (300 kcal)
                • **1 cup Rolled Oats, finely blended** (300 kcal)
                • **2 large Bananas** (200 kcal)
                • **3 tbsp Peanut Butter** (280 kcal)
                • **1 scoop Whey/Plant Protein** (120 kcal)
                • **2 tbsp Honey** (120 kcal)
                
                ⏱️ **Total**: ~1,320 kcal & 55g protein. Takes 3 minutes to blend and 4 minutes to drink. This covers half your daily surplus in one sitting!
                """.trimIndent()
            }
            lower.contains("timing") || lower.contains("when") || lower.contains("schedule") -> {
                """
                ⏰ **Optimal Daily Smoke & Meal Timing Schedule:**
                
                • **08:30 AM**: Wake up, 400ml water + Quick 400kcal Liquid Shake (BEFORE smoking).
                • **09:15 AM**: Morning Session ($smokeMethod) -> Boosts mood and sets daytime focus.
                • **01:00 PM**: Lunch (Dense Pasta or Loaded Burrito, ~850 kcal).
                • **04:30 PM**: Afternoon Session -> Followed precisely 30 mins later by high-protein snack.
                • **07:30 PM**: Dinner (~900 kcal) with high Myrcene Indica strain.
                • **10:30 PM (90m Before Bed)**: Final smoke session cutoff for REM sleep recovery + 600kcal Bedtime Casein/PB shake.
                """.trimIndent()
            }
            lower.contains("sleep") || lower.contains("tired") || lower.contains("rem") -> {
                """
                🌙 **Sleep & Muscle Recovery Strategy for Smokers:**
                
                • **Implement the 90-Minute Cutoff**: Stop smoking at least 90 minutes before your head hits the pillow. This allows THC's initial spike to taper so your brain can enter restorative REM dream cycles.
                • **Slow-Release Fuel**: Take 30-40g slow-digesting casein protein (or cottage cheese + peanut butter) right before sleep to prevent 8 hours of muscle catabolism.
                • **Hydration Defense**: Drink 350ml water before sleep to prevent waking up dehydrated with morning nausea.
                """.trimIndent()
            }
            else -> {
                val remaining = (targetCalories - todayCalories).coerceAtLeast(0)
                """
                🌿 **MunchGain Customized Coach Advice:**
                
                • **Current Calorie Target**: You have logged **$todayCalories / $targetCalories kcal** today (Remaining: **${remaining} kcal**).
                • **Weight Trajectory**: Gaining from **${userWeightKg}kg** to **${targetWeightKg}kg** requires a consistent daily surplus of ~500 kcal above maintenance.
                • **Session Optimization**: Since you prefer **$strainType** via **$smokeMethod**, time your densest meals 25-35 minutes after sparking up to ride the peak ghrelin (munchie) surge.
                • **Pro Tip**: If solid food feels heavy or dry, swap one meal for a high-calorie oat/peanut butter shake. Liquid calories digest effortlessly and bypass appetite suppression!
                """.trimIndent()
            }
        }
    }
}
