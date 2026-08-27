package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MealLog
import com.example.data.model.CatalogData
import com.example.data.model.RecipeItem
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun NutritionScreen(
    viewModel: MainViewModel
) {
    val todayMeals by viewModel.todayMeals.collectAsState()
    val allMeals by viewModel.allMeals.collectAsState()
    val profile by viewModel.userProfile.collectAsState()

    var selectedCategory by remember { mutableStateOf("All") }
    var expandedRecipeId by remember { mutableStateOf<String?>(null) }
    var showLogMealDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Mass Shake", "Quick Dense Meal", "Late Night Recovery")

    val filteredRecipes = if (selectedCategory == "All") {
        CatalogData.recipes
    } else {
        CatalogData.recipes.filter { it.category == selectedCategory }
    }

    val totalCals = todayMeals.sumOf { it.calories }
    val totalProtein = todayMeals.map { it.proteinGrams }.sum()
    val targetCals = profile?.dailyCalorieGoal ?: 2800

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Top Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(ForestGreen.copy(alpha = 0.4f), DarkBackground)
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Stoner Mass Nutrition",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "High-density shakes & meals designed for low appetite",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondaryDark)
                        )
                    }
                    Button(
                        onClick = { showLogMealDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Custom", color = Color.Black, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Today's Calorie Mini Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Today's Intake: $totalCals / $targetCals kcal",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                        )
                        Text(
                            text = "${totalProtein.toInt()}g Protein logged (${(targetCals - totalCals).coerceAtLeast(0)} kcal remaining)",
                            style = MaterialTheme.typography.bodySmall.copy(color = Emerald80)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AmberGlow.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "${((totalCals.toFloat() / targetCals.toFloat()) * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = AmberGlow
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldDark,
                            selectedLabelColor = Color.White,
                            containerColor = DarkSurfaceCard,
                            labelColor = TextSecondaryDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) EmeraldGreen else DarkBorder
                        )
                    )
                }
            }
        }

        // Section Title: Curated High-Density Recipes
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(
                title = "Curated Mass Building Catalog",
                subtitle = "Optimized for cottonmouth lubricity & zero-effort digestion"
            )
        }

        // Recipe Cards List
        items(filteredRecipes) { recipe ->
            val isExpanded = expandedRecipeId == recipe.id
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                RecipeDetailCard(
                    recipe = recipe,
                    isExpanded = isExpanded,
                    onToggleExpand = {
                        expandedRecipeId = if (isExpanded) null else recipe.id
                    },
                    onLogMeal = {
                        viewModel.logRecipeDirectly(recipe)
                    }
                )
            }
        }

        // Today's Logged Meals
        item {
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(title = "Logged Today")
            if (todayMeals.isEmpty()) {
                Text(
                    text = "No meals logged yet today.",
                    color = TextMutedDark,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        items(todayMeals) { meal ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                MealItemCard(meal = meal, onDelete = { viewModel.deleteMeal(meal) })
            }
        }
    }

    if (showLogMealDialog) {
        LogMealDialog(
            onDismiss = { showLogMealDialog = false },
            onConfirm = { type, name, cals, prot, carbs, fats, isLiq, timing, ease ->
                viewModel.logMeal(type, name, cals, prot, carbs, fats, isLiq, timing, ease)
                showLogMealDialog = false
            }
        )
    }
}

@Composable
fun RecipeDetailCard(
    recipe: RecipeItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onLogMeal: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, if (isExpanded) EmeraldDark else DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AmberGlow.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "${recipe.calories} KCAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = AmberGlow
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (recipe.isLiquidNutrition) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = WaterBlue.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "LIQUID SHAKE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = WaterBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                }

                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = TextSecondaryDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Macro summary line
            Text(
                text = "${recipe.proteinGrams.toInt()}g Protein • ${recipe.carbsGrams.toInt()}g Carbs • ${recipe.fatGrams.toInt()}g Fats • ${recipe.prepTimeMin}m Prep",
                style = MaterialTheme.typography.bodySmall.copy(color = Emerald80)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = recipe.description,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
            )

            // Expanded Details
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    HorizontalDivider(color = DarkBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Ingredients List:",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    recipe.ingredients.forEach { ing ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text("• ", color = EmeraldGreen, fontWeight = FontWeight.Bold)
                            Text(ing, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimaryDark))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Instructions:",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    recipe.instructions.forEach { step ->
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Stoner Pro-Tip Box
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ForestGreen.copy(alpha = 0.3f),
                        border = BorderStroke(1.dp, EmeraldDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Stars, contentDescription = null, tint = AmberGlow, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Stoner Tip: ${recipe.stonerProTip}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextPrimaryDark, fontSize = 12.sp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action: Log Button
            Button(
                onClick = onLogMeal,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Log this to Daily Surplus (+${recipe.calories} kcal)", color = Color.Black, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
