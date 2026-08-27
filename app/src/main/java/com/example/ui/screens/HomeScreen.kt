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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyWellnessLog
import com.example.data.local.MealLog
import com.example.data.local.SmokeSessionLog
import com.example.data.local.UserProfile
import com.example.data.model.CatalogData
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SessionTimerState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToTimer: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToTerpenes: () -> Unit,
    onNavigateToCoach: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val todayMeals by viewModel.todayMeals.collectAsState()
    val todaySessions by viewModel.todaySmokeSessions.collectAsState()
    val todayWellness by viewModel.todayWellness.collectAsState()
    val timerState by viewModel.sessionTimer.collectAsState()

    var showLogMealDialog by remember { mutableStateOf(false) }
    var showLogSessionDialog by remember { mutableStateOf(false) }
    var showLogWeightDialog by remember { mutableStateOf(false) }

    val consumedCalories = todayMeals.sumOf { it.calories }
    val totalProtein = todayMeals.map { it.proteinGrams }.sum()
    val totalCarbs = todayMeals.map { it.carbsGrams }.sum()
    val totalFats = todayMeals.map { it.fatGrams }.sum()
    val targetCalories = profile?.dailyCalorieGoal ?: 2800
    val targetProtein = profile?.dailyProteinGoalGrams?.toFloat() ?: 140f
    val currentWater = todayWellness?.waterMl ?: 0
    val targetWater = profile?.dailyWaterGoalMl ?: 3000

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // 1. Header with greeting and profile badge
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(ForestGreen.copy(alpha = 0.5f), DarkBackground)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "MunchGain",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Emerald80
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AmberGlow.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, AmberGlow.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "MASS BULK",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = AmberGlow,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Welcome back, ${profile?.name ?: "Stoner"}! Let's fuel up.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextSecondaryDark
                            )
                        )
                    }

                    // Profile avatar/settings icon
                    Surface(
                        shape = CircleShape,
                        color = DarkSurfaceCard,
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { onOpenProfile() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile Settings",
                                tint = Emerald80
                            )
                        }
                    }
                }
            }
        }

        // 2. Active Session Banner (if running) OR Quick Timer Card
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                if (timerState.isRunning) {
                    ActiveTimerBanner(
                        timerState = timerState,
                        onStopSession = { viewModel.stopSessionTimerAndLog() },
                        onViewDetails = onNavigateToTimer
                    )
                } else {
                    StartTimerPromoCard(
                        onStartTimer = onNavigateToTimer,
                        preferredStrain = profile?.preferredStrainType ?: "Indica",
                        preferredMethod = profile?.preferredMethod ?: "Bong"
                    )
                }
            }
        }

        // 3. Daily Calorie & Nutrition Surplus Hub
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Daily Calorie Surplus Target",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                            )
                            Text(
                                text = "Goal: +500 kcal surplus to gain mass",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondaryDark
                                )
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (consumedCalories >= targetCalories) AmberGlow.copy(alpha = 0.2f) else EmeraldGreen.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (consumedCalories >= targetCalories) "🔥 GOAL MET" else "IN PROGRESS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (consumedCalories >= targetCalories) AmberGlow else Emerald80
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalorieProgressRing(
                            consumedCalories = consumedCalories,
                            targetCalories = targetCalories,
                            size = 130.dp
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MacroProgressBar(
                                label = "Protein",
                                currentGrams = totalProtein,
                                targetGrams = targetProtein,
                                color = ProteinRed
                            )
                            MacroProgressBar(
                                label = "Carbs",
                                currentGrams = totalCarbs,
                                targetGrams = (targetCalories * 0.5f / 4f),
                                color = CarbsYellow
                            )
                            MacroProgressBar(
                                label = "Fats",
                                currentGrams = totalFats,
                                targetGrams = (targetCalories * 0.25f / 9f),
                                color = FatsGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Weight progress pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkSurfaceVariant, RoundedCornerShape(10.dp))
                            .clickable { showLogWeightDialog = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Scale, contentDescription = null, tint = AmberGlow, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Current: ${profile?.currentWeightKg ?: 65f} kg → Target: ${profile?.targetWeightKg ?: 75f} kg",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextPrimaryDark,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                        Text(
                            text = "+ Log Wt",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AmberGlow,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // 4. Quick Actions Bar
        item {
            SectionHeader(title = "Quick Actions")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    icon = Icons.Default.Add,
                    label = "Log Meal",
                    sublabel = "Food/Shake",
                    color = EmeraldGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { showLogMealDialog = true }
                )
                QuickActionButton(
                    icon = Icons.Default.LocalFireDepartment,
                    label = "Log Smoke",
                    sublabel = "Session",
                    color = AmberGlow,
                    modifier = Modifier.weight(1f),
                    onClick = { showLogSessionDialog = true }
                )
                QuickActionButton(
                    icon = Icons.Default.WaterDrop,
                    label = "+350ml",
                    sublabel = "Hydrate",
                    color = WaterBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.addWater(350) }
                )
                QuickActionButton(
                    icon = Icons.Default.SmartToy,
                    label = "AI Coach",
                    sublabel = "Tips",
                    color = IndicaPurple,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToCoach
                )
            }
        }

        // 5. Hydration & Cottonmouth Defense Card
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(WaterBlue.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = WaterBlue)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Cottonmouth Defense",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                            )
                            Text(
                                text = "$currentWater / $targetWater ml consumed today",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondaryDark
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = { viewModel.addWater(250) },
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = WaterBlue.copy(alpha = 0.15f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("+250ml", color = WaterBlue, style = MaterialTheme.typography.labelSmall)
                        }
                        FilledTonalButton(
                            onClick = { viewModel.addWater(500) },
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = WaterBlue.copy(alpha = 0.25f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("+500ml", color = WaterBlue, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 6. Curated Quick 1,000kcal Mass Shakes Carousel
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(
                title = "Zero-Chew Mass Shakes",
                subtitle = "Easy to down when high or struggling to eat",
                action = {
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Emerald80,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.clickable { onNavigateToNutrition() }
                    )
                }
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CatalogData.recipes.filter { it.isLiquidNutrition }) { recipe ->
                    ShakeRecipeCard(
                        recipe = recipe,
                        onLogDirectly = { viewModel.logRecipeDirectly(recipe) }
                    )
                }
            }
        }

        // 7. Today's Timeline of Weed & Food Sessions
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(title = "Today's Cannabis & Nutrition Timeline")

            if (todayMeals.isEmpty() && todaySessions.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = TextMutedDark, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No meals or smoke sessions logged today",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondaryDark)
                        )
                        Text(
                            text = "Track your first session or shake to start gaining!",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMutedDark)
                        )
                    }
                }
            }
        }

        // List today's meals
        items(todayMeals) { meal ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                MealItemCard(meal = meal, onDelete = { viewModel.deleteMeal(meal) })
            }
        }

        // List today's sessions
        items(todaySessions) { session ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                SmokeSessionItemCard(session = session, onDelete = { viewModel.deleteSmokeSession(session) })
            }
        }

        // 8. Stoner Science Tip of the Day
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, EmeraldDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { onNavigateToTerpenes() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AmberGlow, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "💡 Stoner Pro-Tip: Pre-Meal Smoking",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = AmberGlow
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Always prep or blend your shake BEFORE sparking up. When the 30-minute ghrelin peak hits, you won't get stuck on the couch.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextPrimaryDark
                            )
                        )
                    }
                }
            }
        }
    }

    // Dialogs
    if (showLogMealDialog) {
        LogMealDialog(
            onDismiss = { showLogMealDialog = false },
            onConfirm = { type, name, cals, prot, carbs, fats, isLiq, timing, ease ->
                viewModel.logMeal(type, name, cals, prot, carbs, fats, isLiq, timing, ease)
                showLogMealDialog = false
            }
        )
    }

    if (showLogSessionDialog) {
        LogSmokeSessionDialog(
            onDismiss = { showLogSessionDialog = false },
            onConfirm = { method, name, stType, terps, effect, before, after, dur, notes ->
                viewModel.logSmokeSession(method, name, stType, terps, effect, before, after, dur, notes)
                showLogSessionDialog = false
            }
        )
    }

    if (showLogWeightDialog) {
        LogWeightDialog(
            currentWeightKg = profile?.currentWeightKg ?: 65f,
            onDismiss = { showLogWeightDialog = false },
            onConfirm = { w, notes ->
                viewModel.logWeight(w, notes)
                showLogWeightDialog = false
            }
        )
    }
}

@Composable
fun ActiveTimerBanner(
    timerState: SessionTimerState,
    onStopSession: () -> Unit,
    onViewDetails: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(alpha = 0.6f)),
        border = BorderStroke(1.5.dp, AmberGlow),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetails() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(AmberGlow)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LIVE SESSION TIMER",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = AmberGlow
                        )
                    )
                }

                Text(
                    text = timerState.formattedTime,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = timerState.phaseTitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Text(
                text = timerState.phaseTip,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Emerald80
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { timerState.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = AmberGlow,
                trackColor = DeepJungle
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onStopSession,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGlow),
                    border = BorderStroke(1.dp, AmberGlow),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Finish & Log Meal", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StartTimerPromoCard(
    onStartTimer: () -> Unit,
    preferredStrain: String,
    preferredMethod: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onStartTimer() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(EmeraldGreen.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = EmeraldGreen)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Smoke-to-Eat Timing Window",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                    Text(
                        text = "Start session to count down the 30m munchie peak",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondaryDark
                        )
                    )
                }
            }

            Button(
                onClick = onStartTimer,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Start", color = Color.Black, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    sublabel: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkSurfaceCard,
        border = BorderStroke(1.dp, DarkBorder),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextSecondaryDark,
                    fontSize = 10.sp
                )
            )
        }
    }
}

@Composable
fun ShakeRecipeCard(
    recipe: com.example.data.model.RecipeItem,
    onLogDirectly: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier.width(260.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = AmberGlow.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${recipe.calories} KCAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = AmberGlow,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "${recipe.prepTimeMin} min prep",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondaryDark)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = recipe.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${recipe.proteinGrams.toInt()}g Protein • ${recipe.carbsGrams.toInt()}g Carbs • ${recipe.fatGrams.toInt()}g Fats",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Emerald80,
                    fontSize = 11.sp
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onLogDirectly,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Log this Shake", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MealItemCard(meal: MealLog, onDelete: () -> Unit) {
    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
    val timeStr = sdf.format(Date(meal.timestamp))

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (meal.isLiquidNutrition) WaterBlue.copy(alpha = 0.2f) else EmeraldGreen.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (meal.isLiquidNutrition) Icons.Default.LocalDrink else Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = if (meal.isLiquidNutrition) WaterBlue else EmeraldGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = meal.name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = timeStr,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMutedDark)
                        )
                    }
                    Text(
                        text = "${meal.calories} kcal • ${meal.proteinGrams.toInt()}g protein • ${meal.eatenTimingRelToSmoke}",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = TextMutedDark, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun SmokeSessionItemCard(session: SmokeSessionLog, onDelete: () -> Unit) {
    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
    val timeStr = sdf.format(Date(session.timestamp))

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, AmberDark.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(AmberGlow.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = AmberGlow,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = session.strainName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        StrainTypeBadge(type = session.strainType)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = timeStr,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMutedDark)
                        )
                    }
                    Text(
                        text = "${session.method} • Hunger ${session.hungerLevelBefore}/10 → ${session.hungerLevelAfter}/10 (${session.appetiteEffect})",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = TextMutedDark, modifier = Modifier.size(18.dp))
            }
        }
    }
}
