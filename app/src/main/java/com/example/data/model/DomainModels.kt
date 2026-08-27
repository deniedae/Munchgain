package com.example.data.model

data class TerpeneInfo(
    val name: String,
    val isAppetiteStimulant: Boolean,
    val appetiteImpactDescription: String,
    val aromaFlavor: String,
    val howItWorks: String,
    val topStrains: List<String>,
    val tipsForGaining: String
)

data class RecipeItem(
    val id: String,
    val title: String,
    val category: String, // "Mass Shake", "Quick Dense Meal", "High-Calorie Snack", "Late Night Recovery"
    val calories: Int,
    val proteinGrams: Float,
    val carbsGrams: Float,
    val fatGrams: Float,
    val prepTimeMin: Int,
    val isLiquidNutrition: Boolean,
    val description: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    val stonerProTip: String
)

data class StrainGuideItem(
    val name: String,
    val type: String, // "Indica", "Sativa", "Hybrid"
    val dominantTerpenes: List<String>,
    val appetiteRating: Int, // 1 to 10
    val sleepRating: Int, // 1 to 10
    val cottonmouthLevel: String, // Low, Moderate, High
    val bestTimeToConsume: String, // "30m before dinner", "Pre-bed recovery", "Late afternoon bulk"
    val description: String,
    val weightGainVerdict: String
)

data class ScienceArticle(
    val id: String,
    val title: String,
    val category: String, // "Biology & CB1", "Terpenes", "Meal Timing", "Sleep & REM", "Liquid Calories"
    val readTimeMin: Int,
    val summary: String,
    val keyTakeaways: List<String>,
    val fullContent: String
)

object CatalogData {
    val terpenes = listOf(
        TerpeneInfo(
            name = "Myrcene",
            isAppetiteStimulant = true,
            appetiteImpactDescription = "🔥 #1 Munchie Inducer & Couch-Lock Enhancer",
            aromaFlavor = "Earthy, musky, herbal, cloves, ripe mangoes",
            howItWorks = "Increases blood-brain barrier permeability, allowing cannabinoids like THC to bind faster and stronger to CB1 receptors in the hypothalamus, triggering intense ghrelin (hunger hormone) release.",
            topStrains = listOf("Granddaddy Purple", "OG Kush", "Blue Dream", "Grape Ape", "Bubba Kush"),
            tipsForGaining = "Eating fresh mangoes 45 minutes before smoking increases myrcene levels and amplifies munchie onset."
        ),
        TerpeneInfo(
            name = "Beta-Caryophyllene",
            isAppetiteStimulant = true,
            appetiteImpactDescription = "🌿 Gut-Soothing & Digestion Enhancer",
            aromaFlavor = "Spicy, peppery, woody, cloves",
            howItWorks = "Directly binds to peripheral CB2 receptors throughout the gastrointestinal tract, easing stomach tension, nausea, and gut cramping so you can comfortably eat dense meals.",
            topStrains = listOf("Girl Scout Cookies", "Death Star", "Sour Diesel", "Chemdawg", "Gelato"),
            tipsForGaining = "Great for stoners who get nervous stomach or nausea when trying to eat in the morning."
        ),
        TerpeneInfo(
            name = "Limonene",
            isAppetiteStimulant = true,
            appetiteImpactDescription = "🍋 Mood Lifter & Appetite Primer",
            aromaFlavor = "Citrus, lemon, orange, fresh zesty",
            howItWorks = "Reduces anxiety and sensory overload while promoting gastric motility and reducing acid reflux. Elevated mood stimulates food anticipation.",
            topStrains = listOf("Super Lemon Haze", "Wedding Cake", "Do-Si-Dos", "Banana OG", "Tangie"),
            tipsForGaining = "Ideal for daytime meals. Helps defeat the lethargic 'I don't want to get up to cook' feeling."
        ),
        TerpeneInfo(
            name = "Humulene",
            isAppetiteStimulant = false,
            appetiteImpactDescription = "⚠️ APPETITE SUPPRESSANT (Weight Loss Terpene)",
            aromaFlavor = "Hoppy, earthy, woody, herbal",
            howItWorks = "Suppresses the CB1 receptor pathway responsible for triggering ghrelin release. Frequently used in diet strains (like THCV-heavy cuts) because it quashes food cravings.",
            topStrains = listOf("Durban Poison", "White Widow", "GSC (phenotypes with high humulene)", "Headband"),
            tipsForGaining = "AVOID or minimize strains high in Humulene if your goal is gaining weight. Check lab test terpene profiles!"
        ),
        TerpeneInfo(
            name = "Linalool",
            isAppetiteStimulant = true,
            appetiteImpactDescription = "🌙 Deep Relaxation & Nighttime Recovery",
            aromaFlavor = "Floral, lavender, sweet spice",
            howItWorks = "Reduces cortisol (stress hormone) and muscle tension, preparing the parasympathetic 'Rest & Digest' nervous system state where nutrient absorption peaks.",
            topStrains = listOf("Do-Si-Dos", "Kosher Kush", "Zkittlez", "Lavender Kush", "Amnesia Haze"),
            tipsForGaining = "Pair with a slow-digesting bedtime mass shake (casein, peanut butter) to fuel muscle synthesis all night."
        ),
        TerpeneInfo(
            name = "Pinene",
            isAppetiteStimulant = true,
            appetiteImpactDescription = "🌲 Mental Clarity & Memory Retention",
            aromaFlavor = "Pine, fresh needles, rosemary",
            howItWorks = "Inhibits acetylcholinesterase, counteracting short-term memory fog from THC. Neutral to mild positive impact on digestive blood flow.",
            topStrains = listOf("Jack Herer", "Dutch Treat", "Romulan", "Big Smooth"),
            tipsForGaining = "Helps you stay focused and remember your scheduled meal times instead of getting distracted."
        )
    )

    val recipes = listOf(
        RecipeItem(
            id = "shake_liquid_gold",
            title = "1,000 kcal Liquid Gold Mass Shake",
            category = "Mass Shake",
            calories = 1050,
            proteinGrams = 48f,
            carbsGrams = 120f,
            fatGrams = 42f,
            prepTimeMin = 3,
            isLiquidNutrition = true,
            description = "The ultimate cheat code for heavy smokers. Bypasses dry throat, zero chewing required, and drinks down smoothly in under 4 minutes.",
            ingredients = listOf(
                "2 cups (480ml) Whole Milk (or Oat Milk)",
                "1 cup (80g) Rolled Oats (blended fine)",
                "2 large Bananas (fresh or frozen)",
                "3 tbsp (48g) Creamy Natural Peanut Butter",
                "1 scoop Whey or Plant Protein Powder (Vanilla or Chocolate)",
                "2 tbsp (30g) Pure Honey or Maple Syrup",
                "1 tbsp Olive Oil or Coconut Oil (for clean calorie density)"
            ),
            instructions = listOf(
                "1. Add oats to blender first and pulse into fine powder for 20 seconds.",
                "2. Pour in milk, bananas, peanut butter, protein powder, honey, and oil.",
                "3. Blend on high speed for 60 seconds until creamy and lump-free.",
                "4. Drink 20 minutes after your smoke session or right before smoking!"
            ),
            stonerProTip = "Keep pre-measured oat & protein bags in your pantry so when you're stoned, all you do is dump and blend!"
        ),
        RecipeItem(
            id = "shake_mango_myrcene",
            title = "Mango Myrcene Appetite Monster Shake",
            category = "Mass Shake",
            calories = 780,
            proteinGrams = 32f,
            carbsGrams = 110f,
            fatGrams = 24f,
            prepTimeMin = 4,
            isLiquidNutrition = true,
            description = "Harnesses natural mango terpenes (Myrcene) to synergize with your endocannabinoid system and supercharge hunger hormones.",
            ingredients = listOf(
                "1.5 cups Frozen Sweet Mango Chunks (High Myrcene)",
                "1 cup Whole Milk or Coconut Milk",
                "0.75 cup Greek Yogurt (Whole Milk)",
                "2 tbsp Chia Seeds or Flaxseed meal",
                "2 tbsp Honey",
                "1 scoop Vanilla Protein Powder"
            ),
            instructions = listOf(
                "1. Place all ingredients into a blender.",
                "2. Blend for 45 seconds until velvety smooth.",
                "3. Enjoy 30 minutes before your planned smoke session for maximum terpene synergy."
            ),
            stonerProTip = "Mango contains abundant myrcene. Drinking this before smoking primes your CB1 receptors for massive munchies."
        ),
        RecipeItem(
            id = "meal_loaded_quesadilla",
            title = "Loaded Stoned Gainer Quesadilla",
            category = "Quick Dense Meal",
            calories = 890,
            proteinGrams = 52f,
            carbsGrams = 62f,
            fatGrams = 48f,
            prepTimeMin = 8,
            isLiquidNutrition = false,
            description = "Crispy, cheesy, and calorie-packed. Soft texture with guacamole makes it easy to swallow without getting stuck in dry cottonmouth.",
            ingredients = listOf(
                "2 Large Flour Tortillas",
                "1.5 cups Shredded Cheddar & Monterey Jack Cheese",
                "1 cup Cooked Shredded Chicken (or seasoned ground beef)",
                "0.5 cup Black Beans (rinsed)",
                "0.5 Fresh Avocado (mashed with pinch of salt)",
                "3 tbsp Sour Cream (for dipping)"
            ),
            instructions = listOf(
                "1. Heat skillet over medium heat with butter or oil.",
                "2. Place tortilla, layer cheese, chicken, beans, and top with second tortilla.",
                "3. Cook 3 min per side until golden brown and melted.",
                "4. Slice into 4 wedges, serve with guacamole and sour cream."
            ),
            stonerProTip = "Sour cream and guacamole lubricate every bite, making swallowing effortless even if your mouth is dry."
        ),
        RecipeItem(
            id = "meal_creamy_garlic_pasta",
            title = "Creamy Garlic Butter Salmon / Chicken Pasta",
            category = "Quick Dense Meal",
            calories = 960,
            proteinGrams = 46f,
            carbsGrams = 98f,
            fatGrams = 44f,
            prepTimeMin = 12,
            isLiquidNutrition = false,
            description = "Comfort food royalty. Heavy cream and parmesan deliver effortless surplus calories with high protein.",
            ingredients = listOf(
                "120g Fettuccine or Penne Pasta",
                "150g Grilled Chicken Breast or Canned Salmon",
                "0.5 cup Heavy Cream",
                "2 tbsp Salted Butter",
                "0.5 cup Grated Parmesan Cheese",
                "2 cloves Minced Garlic",
                "Fresh cracked black pepper"
            ),
            instructions = listOf(
                "1. Boil pasta in salted water until al dente.",
                "2. In a skillet, melt butter with garlic for 1 minute.",
                "3. Pour in heavy cream and parmesan, stirring until smooth and thick.",
                "4. Toss hot pasta and chicken into the sauce. Garnish with black pepper."
            ),
            stonerProTip = "Saucier meals are 10x easier to eat when high compared to dry chicken and rice!"
        ),
        RecipeItem(
            id = "shake_bedtime_anabolic",
            title = "Bedtime Anabolic Sleep & Mass Elixir",
            category = "Late Night Recovery",
            calories = 620,
            proteinGrams = 40f,
            carbsGrams = 55f,
            fatGrams = 26f,
            prepTimeMin = 2,
            isLiquidNutrition = true,
            description = "Rich in slow-release casein protein and natural magnesium to fuel muscle recovery throughout the 8 hours of sleep.",
            ingredients = listOf(
                "1 cup Whole Milk or Almond Milk",
                "0.75 cup Cottage Cheese or Casein Protein",
                "2 tbsp Almond Butter",
                "1 tbsp Honey",
                "0.5 tsp Pure Vanilla Extract",
                "Pinch of Cinnamon"
            ),
            instructions = listOf(
                "1. Blend all ingredients together until smooth.",
                "2. Drink 30 minutes before sleep after concluding your final smoke session of the night."
            ),
            stonerProTip = "Prevents morning catabolism so you don't wake up feeling hollow and under-fueled."
        )
    )

    val strains = listOf(
        StrainGuideItem(
            name = "Granddaddy Purple (GDP)",
            type = "Indica",
            dominantTerpenes = listOf("Myrcene", "Pinene", "Caryophyllene"),
            appetiteRating = 10,
            sleepRating = 9,
            cottonmouthLevel = "Moderate",
            bestTimeToConsume = "30m before dinner / Evening mass meal",
            description = "The gold standard for appetite stimulation. Packed with myrcene and linalool, GDP consistently unleashes voracious munchies and full-body relaxation.",
            weightGainVerdict = "⭐ Top Recommendation for Weight Gain"
        ),
        StrainGuideItem(
            name = "OG Kush",
            type = "Hybrid (Indica-Dominant)",
            dominantTerpenes = listOf("Myrcene", "Limonene", "Caryophyllene"),
            appetiteRating = 9,
            sleepRating = 8,
            cottonmouthLevel = "High",
            bestTimeToConsume = "Late afternoon or post-workout",
            description = "Legendary strain with a potent terpene trio that stimulates dopamine, eases nervous stomach, and triggers massive hunger.",
            weightGainVerdict = "⭐ Excellent for breaking daytime appetite suppression"
        ),
        StrainGuideItem(
            name = "Bubba Kush",
            type = "Indica",
            dominantTerpenes = listOf("Caryophyllene", "Myrcene", "Limonene"),
            appetiteRating = 9,
            sleepRating = 10,
            cottonmouthLevel = "Moderate",
            bestTimeToConsume = "1 hour before bedtime mass snack",
            description = "Heavy tranquilizing indica. High caryophyllene content calms gut inflammation and facilitates effortless late-night eating.",
            weightGainVerdict = "⭐ Best for Night Owls & Restorative Sleep"
        ),
        StrainGuideItem(
            name = "Durban Poison",
            type = "Sativa",
            dominantTerpenes = listOf("Terpinolene", "Myrcene", "Humulene"),
            appetiteRating = 2,
            sleepRating = 2,
            cottonmouthLevel = "Moderate",
            bestTimeToConsume = "Not recommended for weight gain goals",
            description = "Pure South African sativa rich in THCV and Humulene. Strongly suppresses appetite and boosts energetic focus.",
            weightGainVerdict = "⚠️ WARNING: Suppresses appetite! Avoid when trying to gain mass."
        ),
        StrainGuideItem(
            name = "Blue Dream",
            type = "Hybrid",
            dominantTerpenes = listOf("Myrcene", "Pinene", "Caryophyllene"),
            appetiteRating = 8,
            sleepRating = 6,
            cottonmouthLevel = "Low",
            bestTimeToConsume = "Midday with a dense liquid shake",
            description = "Balanced, uplifting cerebral high paired with gentle physical relaxation. Doesn't cause couch-lock paralysis so you can actually walk to the kitchen.",
            weightGainVerdict = "⭐ Great for functional daytime eating"
        )
    )

    val articles = listOf(
        ScienceArticle(
            id = "why_weed_suppresses_hunger",
            title = "The Science: Why Heavy Cannabis Use Kills Your Natural Appetite",
            category = "Biology & CB1",
            readTimeMin = 4,
            summary = "Understand CB1 receptor downregulation, ghrelin blunting, and how to reset your hunger signals without quitting.",
            keyTakeaways = listOf(
                "Constant high THC downregulates CB1 receptors in the hypothalamus, weakening natural hunger cues when sober.",
                "Smoking when already starving triggers a temporary dopamine spike that can trick the brain into ignoring stomach emptiness.",
                "The fix: Eat a dense base meal BEFORE you light up, or drink liquid calories during the 30-min peak."
            ),
            fullContent = """
                When you first started smoking cannabis, you probably got intense munchies. But after months or years of heavy daily consumption, many stoners notice the exact opposite: they have ZERO appetite when sober, or they smoke and suddenly forget to eat entirely.
                
                Why does this happen?
                
                1. CB1 Receptor Downregulation:
                THC mimics anandamide (your body's native endocannabinoid) and binds to CB1 receptors in the hypothalamus, the hunger control center. Chronic over-stimulation causes the brain to temporarily decrease CB1 density. As a result, your body stops releasing ghrelin (the hunger hormone) on its own schedule.
                
                2. Satiety Misinterpretation & Dopamine:
                Inhaling concentrated smoke delivers a fast rush of dopamine and elevates blood glucose slightly via hepatic glycogen release. This gives your brain a brief illusion of satiety, masking severe caloric deficit.
                
                3. The Cottonmouth Barrier:
                Cannabinoids bind to submandibular and parotid salivary glands, drastically reducing saliva production. Dry foods become unpalatable, triggering sub-conscious food aversion.
                
                The 3 Golden Rules to Reverse It:
                • Rule 1: Always drink 300ml water before smoking to protect saliva production.
                • Rule 2: Eat your heaviest meal BEFORE the first session of the day, or immediately at the 30-minute munchie peak.
                • Rule 3: Use dense liquid shakes (oats, peanut butter, milk) which don't require saliva or heavy chewing.
            """.trimIndent()
        ),
        ScienceArticle(
            id = "smoke_to_eat_window",
            title = "The 'Smoke-to-Eat' Golden Window Protocol",
            category = "Meal Timing",
            readTimeMin = 3,
            summary = "Master the precise pharmacokinetics of inhaled THC to maximize nutrient intake and avoid couch-lock starvation.",
            keyTakeaways = listOf(
                "Peak THC in blood occurs at 10-15 minutes; peak munchie ghrelin release hits at 30-45 minutes.",
                "After 60-90 minutes, lethargy and CB1 desensitization set in, making food preparation feel like a chore.",
                "Prep your food BEFORE you spark up. When the timer hits 30 minutes, eat immediately."
            ),
            fullContent = """
                The number one mistake heavy smokers make is smoking first, and then trying to figure out what to cook once they are already baked. 
                
                By the time you get off the couch, look in the fridge, and get overwhelmed, the high has shifted into lethargy and your appetite window has slammed shut.
                
                The Golden Window Timeline:
                • Minute 0: Smoke session begins. Hydrate with cold water.
                • Minute 10-15: Peak cerebral effect. Food aromas become ultra-enticing.
                • Minute 20-45 (THE GOLDEN WINDOW): Ghrelin surges. Olfactory and taste receptors are amplified by 40%. This is the prime time to consume 700-1,000 calories effortlessly.
                • Minute 60+: High transitions into physical heavy sedation. Cooking feels impossible.
                
                Pro Stoner Strategy:
                Keep your meal or mass shake ready on the counter BEFORE lighting your bong or joint. Set the MunchGain session timer, and dive in right at the 25-minute mark!
            """.trimIndent()
        ),
        ScienceArticle(
            id = "terpenes_appetite_guide",
            title = "Terpenes 101: Which Strains Make You Starving vs Starving for Air",
            category = "Terpenes",
            readTimeMin = 4,
            summary = "A deep dive into Myrcene, Caryophyllene, and why Humulene is secretly sabotaging your weight gain goals.",
            keyTakeaways = listOf(
                "Myrcene is the #1 terpene for stimulating extreme appetite.",
                "Humulene actively blocks CB1 appetite pathways and acts as an anorectic (appetite suppressant).",
                "Always check dispensary lab test certificates for high Myrcene and Caryophyllene."
            ),
            fullContent = """
                Not all weed is created equal for weight gain. Two strains with identical 25% THC can have completely opposite effects on your stomach. The secret lies in the Terpene Profile:
                
                🔥 The Mass Gainers:
                • Myrcene: Lowers the blood-brain barrier resistance and directly supercharges THC's interaction with the hunger center. Look for strains with >0.5% Myrcene (Granddaddy Purple, OG Kush, Blue Dream).
                • Beta-Caryophyllene: A dietary terpene that binds to CB2 receptors in your gut, easing nervous cramps and helping you process high-fat calories without nausea.
                
                ⚠️ The Appetite Suppressant:
                • Humulene: Found in hops, sage, and strains like Durban Poison. Humulene quashes appetite signals. While great for dieters, it is the mortal enemy of anyone trying to gain healthy weight!
            """.trimIndent()
        ),
        ScienceArticle(
            id = "sleep_opt_for_stoners",
            title = "Sleep & Recovery: How to Protect REM Sleep While Smoking Daily",
            category = "Sleep & REM",
            readTimeMin = 4,
            summary = "THC helps you fall asleep fast, but can blunt REM sleep. Here is how to optimize nightly recovery and muscle mass gain.",
            keyTakeaways = listOf(
                "THC increases slow-wave (deep) sleep but reduces REM dream sleep if smoked immediately before sleeping.",
                "Implement a 90-minute smoke cutoff before sleep for maximum growth hormone and REM restorative cycles.",
                "Take 40g slow-digesting casein/milk protein before bed to fuel overnight muscle synthesis."
            ),
            fullContent = """
                Weight gain and muscle repair happen predominantly during stages 3 and 4 of deep sleep when human growth hormone (HGH) surges.
                
                While cannabis is famous for knocking people out, smoking right as your head hits the pillow impairs REM sleep cycles, causing you to wake up feeling groggy and unrefreshed.
                
                The 4-Step Bedtime Optimization Protocol:
                1. 90-Minute Cutoff: Complete your final smoke session 90 minutes before your planned bedtime.
                2. Hydrate: Drink 400ml water with electrolytes to avoid waking up with a parched throat.
                3. The Overnight Fuel: Drink a cottage cheese or casein protein shake (30-40g protein) with 2 tbsp peanut butter. Casein takes 6-7 hours to digest, continuously releasing amino acids to build mass all night.
                4. Temperature: Keep your bedroom cool (65-68°F / 18-20°C) to offset cannabis-induced fluctuations in thermoregulation.
            """.trimIndent()
        )
    )
}
