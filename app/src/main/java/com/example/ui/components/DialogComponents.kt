package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.UserProfile
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogMealDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        mealType: String,
        name: String,
        calories: Int,
        protein: Float,
        carbs: Float,
        fats: Float,
        isLiquid: Boolean,
        timing: String,
        easeScore: Int
    ) -> Unit
) {
    var mealType by remember { mutableStateOf("Munchie Snack") }
    var name by remember { mutableStateOf("") }
    var caloriesText by remember { mutableStateOf("650") }
    var proteinText by remember { mutableStateOf("30") }
    var carbsText by remember { mutableStateOf("70") }
    var fatsText by remember { mutableStateOf("25") }
    var isLiquid by remember { mutableStateOf(false) }
    var timing by remember { mutableStateOf("During Golden Window (30m)") }
    var easeScore by remember { mutableFloatStateOf(4f) }

    val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Munchie Snack", "Mass Gainer Shake", "Late Night Refuel")
    val timings = listOf("Before Smoking", "During Golden Window (30m)", "After High Faded", "Sober")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Log Meal / Mass Shake", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Meal or Shake Name") },
                    placeholder = { Text("e.g. Peanut Butter Banana Mass Shake") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Meal Type selector
                Text("Category", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    mealTypes.forEach { item ->
                        val isSelected = mealType == item
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) EmeraldDark.copy(alpha = 0.4f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSelected) EmeraldGreen else Color.Transparent),
                            modifier = Modifier.clickable { mealType = item }
                        ) {
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else TextSecondaryDark
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Calories & Protein
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Carbs & Fats
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = fatsText,
                        onValueChange = { fatsText = it },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Liquid Nutrition switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurfaceVariant, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Liquid Nutrition", fontWeight = FontWeight.SemiBold, color = TextPrimaryDark)
                        Text("Smoothies / shakes are easier to digest with cottonmouth", style = MaterialTheme.typography.bodySmall, color = TextSecondaryDark)
                    }
                    Switch(
                        checked = isLiquid,
                        onCheckedChange = { isLiquid = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = EmeraldGreen)
                    )
                }

                // Timing relative to smoke
                Text("Eaten Timing vs Cannabis", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    timings.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (timing == item) EmeraldDark.copy(alpha = 0.3f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (timing == item) EmeraldGreen else Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { timing = item }
                        ) {
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (timing == item) FontWeight.Bold else FontWeight.Normal,
                                    color = if (timing == item) Emerald80 else TextPrimaryDark
                                ),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                // Ease to eat rating
                Text("Ease to Eat / Swallowed (${easeScore.toInt()}/5)", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Slider(
                    value = easeScore,
                    onValueChange = { easeScore = it },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(thumbColor = AmberGlow, activeTrackColor = AmberGlow)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cals = caloriesText.toIntOrNull() ?: 600
                    val prot = proteinText.toFloatOrNull() ?: 30f
                    val carbs = carbsText.toFloatOrNull() ?: 60f
                    val fats = fatsText.toFloatOrNull() ?: 20f
                    val mealName = if (name.isBlank()) "$mealType" else name
                    onConfirm(mealType, mealName, cals, prot, carbs, fats, isLiquid, timing, easeScore.toInt())
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Save Meal", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondaryDark)
            }
        },
        containerColor = DarkSurfaceCard
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogSmokeSessionDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        method: String,
        strainName: String,
        strainType: String,
        terpenes: String,
        appetiteEffect: String,
        hungerBefore: Int,
        hungerAfter: Int,
        durationMin: Int,
        notes: String
    ) -> Unit
) {
    var method by remember { mutableStateOf("Bong") }
    var strainName by remember { mutableStateOf("Granddaddy Purple") }
    var strainType by remember { mutableStateOf("Indica") }
    var selectedTerpenes by remember { mutableStateOf(setOf("Myrcene", "Caryophyllene")) }
    var appetiteEffect by remember { mutableStateOf("Increased Appetite") }
    var hungerBefore by remember { mutableFloatStateOf(2f) }
    var hungerAfter by remember { mutableFloatStateOf(8f) }
    var durationMinText by remember { mutableStateOf("15") }
    var notes by remember { mutableStateOf("") }

    val methods = listOf("Bong", "Joint/Blunt", "Dry Herb Vape", "Dab / Concentrates", "Pipe", "Edible")
    val strainTypes = listOf("Indica", "Hybrid", "Sativa")
    val allTerpenes = listOf("Myrcene", "Caryophyllene", "Limonene", "Linalool", "Pinene", "Humulene")
    val appetiteEffects = listOf("Increased Appetite", "Suppressed Appetite", "Neutral / Forgot to Eat")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Log Smoke Session", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Method
                Text("Consumption Method", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    methods.forEach { item ->
                        val isSelected = method == item
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) EmeraldDark.copy(alpha = 0.4f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSelected) EmeraldGreen else Color.Transparent),
                            modifier = Modifier.clickable { method = item }
                        ) {
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else TextSecondaryDark
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Strain Name & Type
                OutlinedTextField(
                    value = strainName,
                    onValueChange = { strainName = it },
                    label = { Text("Strain Name") },
                    placeholder = { Text("e.g. OG Kush, GDP, Gelato") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    strainTypes.forEach { type ->
                        val isSelected = strainType == type
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) EmeraldDark.copy(alpha = 0.4f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSelected) EmeraldGreen else Color.Transparent),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { strainType = type }
                        ) {
                            Text(
                                text = type,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else TextSecondaryDark
                                ),
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                // Terpenes Selection
                Text("Dominant Terpenes", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allTerpenes.forEach { terpene ->
                        val isSelected = selectedTerpenes.contains(terpene)
                        TerpeneChip(
                            name = terpene,
                            isAppetiteStimulant = terpene != "Humulene",
                            isSelected = isSelected,
                            onClick = {
                                selectedTerpenes = if (isSelected) {
                                    selectedTerpenes - terpene
                                } else {
                                    selectedTerpenes + terpene
                                }
                            }
                        )
                    }
                }

                // Appetite Effect
                Text("Appetite Result", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    appetiteEffects.forEach { effect ->
                        val isSelected = appetiteEffect == effect
                        val accentColor = if (effect == "Suppressed Appetite") TerpeneHumulene else EmeraldGreen
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) accentColor.copy(alpha = 0.2f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSelected) accentColor else Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { appetiteEffect = effect }
                        ) {
                            Text(
                                text = effect,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else TextPrimaryDark
                                ),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                // Hunger Before vs After
                Text("Hunger Level Before Session (${hungerBefore.toInt()}/10)", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Slider(
                    value = hungerBefore,
                    onValueChange = { hungerBefore = it },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(thumbColor = Emerald80, activeTrackColor = Emerald80)
                )

                Text("Hunger Level After Session (${hungerAfter.toInt()}/10)", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Slider(
                    value = hungerAfter,
                    onValueChange = { hungerAfter = it },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(thumbColor = AmberGlow, activeTrackColor = AmberGlow)
                )

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (e.g. Cottonmouth severity, mood)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val duration = durationMinText.toIntOrNull() ?: 15
                    val terpString = selectedTerpenes.joinToString(", ")
                    onConfirm(
                        method,
                        if (strainName.isBlank()) "Standard $strainType" else strainName,
                        strainType,
                        terpString,
                        appetiteEffect,
                        hungerBefore.toInt(),
                        hungerAfter.toInt(),
                        duration,
                        notes
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Save Session", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondaryDark)
            }
        },
        containerColor = DarkSurfaceCard
    )
}

@Composable
fun LogWeightDialog(
    currentWeightKg: Float,
    onDismiss: () -> Unit,
    onConfirm: (weightKg: Float, notes: String) -> Unit
) {
    var weightText by remember { mutableStateOf(String.format("%.1f", currentWeightKg)) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Log Current Weight", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (e.g. Morning fasted, post-shake)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weightText.toFloatOrNull() ?: currentWeightKg
                    onConfirm(w, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGlow)
            ) {
                Text("Save Weight", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondaryDark)
            }
        },
        containerColor = DarkSurfaceCard
    )
}

@Composable
fun LogSleepWellnessDialog(
    currentSleep: Float = 7.5f,
    onDismiss: () -> Unit,
    onConfirm: (
        sleepHours: Float,
        sleepQuality: Int,
        appetiteRating: Int,
        energyLevel: Int,
        smokeCutoffFollowed: Boolean
    ) -> Unit
) {
    var sleepHours by remember { mutableFloatStateOf(currentSleep) }
    var sleepQuality by remember { mutableFloatStateOf(4f) }
    var appetiteRating by remember { mutableFloatStateOf(4f) }
    var energyLevel by remember { mutableFloatStateOf(4f) }
    var smokeCutoffFollowed by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Log Sleep & Daily Wellness", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Sleep Duration: ${String.format("%.1f", sleepHours)} Hours", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Slider(
                    value = sleepHours,
                    onValueChange = { sleepHours = it },
                    valueRange = 4f..12f,
                    steps = 15,
                    colors = SliderDefaults.colors(thumbColor = WaterBlue, activeTrackColor = WaterBlue)
                )

                Text("Sleep Quality (${sleepQuality.toInt()}/5 Stars)", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Slider(
                    value = sleepQuality,
                    onValueChange = { sleepQuality = it },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(thumbColor = AmberGlow, activeTrackColor = AmberGlow)
                )

                // 90 min cutoff
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurfaceVariant, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("90-Minute Smoke Cutoff", fontWeight = FontWeight.SemiBold, color = TextPrimaryDark)
                        Text("Stopped smoking 90m before bed to protect REM cycles", style = MaterialTheme.typography.bodySmall, color = TextSecondaryDark)
                    }
                    Switch(
                        checked = smokeCutoffFollowed,
                        onCheckedChange = { smokeCutoffFollowed = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = EmeraldGreen)
                    )
                }

                Text("Overall Appetite Today (${appetiteRating.toInt()}/5)", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Slider(
                    value = appetiteRating,
                    onValueChange = { appetiteRating = it },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(thumbColor = EmeraldGreen, activeTrackColor = EmeraldGreen)
                )

                Text("Energy Level (${energyLevel.toInt()}/5)", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Slider(
                    value = energyLevel,
                    onValueChange = { energyLevel = it },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(thumbColor = SativaOrange, activeTrackColor = SativaOrange)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(sleepHours, sleepQuality.toInt(), appetiteRating.toInt(), energyLevel.toInt(), smokeCutoffFollowed)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Save Wellness", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondaryDark)
            }
        },
        containerColor = DarkSurfaceCard
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupDialog(
    initialProfile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit,
    calculateSurplus: (Float, Float, Int, String, String) -> Int
) {
    var name by remember { mutableStateOf(initialProfile.name) }
    var heightText by remember { mutableStateOf(initialProfile.heightCm.toInt().toString()) }
    var currentWeightText by remember { mutableStateOf(initialProfile.currentWeightKg.toString()) }
    var targetWeightText by remember { mutableStateOf(initialProfile.targetWeightKg.toString()) }
    var ageText by remember { mutableStateOf(initialProfile.age.toString()) }
    var sex by remember { mutableStateOf(initialProfile.sex) }
    var activityLevel by remember { mutableStateOf(initialProfile.activityLevel) }
    var smokeFrequency by remember { mutableStateOf(initialProfile.dailySmokeFrequency) }
    var preferredMethod by remember { mutableStateOf(initialProfile.preferredMethod) }
    var preferredStrain by remember { mutableStateOf(initialProfile.preferredStrainType) }
    var timingStrategy by remember { mutableStateOf(initialProfile.timingStrategy) }

    val frequencies = listOf("1-2 times/day", "3-5 times/day", "Heavy (6+ times/day)", "Microdosing")
    val methods = listOf("Bong", "Joint/Blunt", "Dry Herb Vape", "Dab / Concentrates", "Cartridge / Pen", "Edibles")
    val strains = listOf("Indica", "Hybrid", "Sativa")
    val activityLevels = listOf("Sedentary", "Light", "Moderate", "Active", "Very Active")
    val strategies = listOf(
        "Timed Munchie Window (30m post-smoke)",
        "Eat Before Smoking",
        "Liquid Nutrition First",
        "High-Calorie Bedtime Meal"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Personalize Your MunchGain Plan", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Height & Age
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Current Weight & Target Weight
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = currentWeightText,
                        onValueChange = { currentWeightText = it },
                        label = { Text("Current Wt (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = targetWeightText,
                        onValueChange = { targetWeightText = it },
                        label = { Text("Target Wt (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Activity Level
                Text("Activity Level", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    activityLevels.forEach { lvl ->
                        val isSel = activityLevel == lvl
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) EmeraldDark.copy(alpha = 0.4f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSel) EmeraldGreen else Color.Transparent),
                            modifier = Modifier.clickable { activityLevel = lvl }
                        ) {
                            Text(
                                text = lvl,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) Color.White else TextSecondaryDark
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Smoking Frequency
                Text("Daily Cannabis Frequency", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    frequencies.forEach { freq ->
                        val isSel = smokeFrequency == freq
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) EmeraldDark.copy(alpha = 0.4f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSel) EmeraldGreen else Color.Transparent),
                            modifier = Modifier.clickable { smokeFrequency = freq }
                        ) {
                            Text(
                                text = freq,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) Color.White else TextSecondaryDark
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Consumption Method
                Text("Primary Consumption Method", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    methods.forEach { m ->
                        val isSel = preferredMethod == m
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) EmeraldDark.copy(alpha = 0.4f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSel) EmeraldGreen else Color.Transparent),
                            modifier = Modifier.clickable { preferredMethod = m }
                        ) {
                            Text(
                                text = m,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) Color.White else TextSecondaryDark
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Strain Preference
                Text("Preferred Strain Type", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    strains.forEach { st ->
                        val isSel = preferredStrain == st
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) EmeraldDark.copy(alpha = 0.4f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSel) EmeraldGreen else Color.Transparent),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { preferredStrain = st }
                        ) {
                            Text(
                                text = st,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) Color.White else TextSecondaryDark
                                ),
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                // Strategy
                Text("Preferred Feeding Strategy", style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    strategies.forEach { st ->
                        val isSel = timingStrategy == st
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) EmeraldDark.copy(alpha = 0.3f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSel) EmeraldGreen else Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { timingStrategy = st }
                        ) {
                            Text(
                                text = st,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) Emerald80 else TextPrimaryDark
                                ),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val h = heightText.toFloatOrNull() ?: 178f
                    val w = currentWeightText.toFloatOrNull() ?: 65f
                    val targetW = targetWeightText.toFloatOrNull() ?: (w + 8f)
                    val a = ageText.toIntOrNull() ?: 24
                    val calGoal = calculateSurplus(w, h, a, sex, activityLevel)
                    val proteinGoal = (w * 2.0f).toInt().coerceAtLeast(130)

                    val updated = initialProfile.copy(
                        name = if (name.isBlank()) "Gainer" else name,
                        heightCm = h,
                        currentWeightKg = w,
                        targetWeightKg = targetW,
                        age = a,
                        sex = sex,
                        activityLevel = activityLevel,
                        dailySmokeFrequency = smokeFrequency,
                        preferredMethod = preferredMethod,
                        preferredStrainType = preferredStrain,
                        dailyCalorieGoal = calGoal,
                        dailyProteinGoalGrams = proteinGoal,
                        dailyWaterGoalMl = 3200,
                        timingStrategy = timingStrategy,
                        isSetupComplete = true
                    )
                    onSave(updated)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Save & Calculate Plan", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondaryDark)
            }
        },
        containerColor = DarkSurfaceCard
    )
}
