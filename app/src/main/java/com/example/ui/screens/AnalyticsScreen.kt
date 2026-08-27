package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyWellnessLog
import com.example.data.local.WeightLog
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsScreen(
    viewModel: MainViewModel
) {
    val weightLogs by viewModel.allWeightLogs.collectAsState()
    val allSessions by viewModel.allSmokeSessions.collectAsState()
    val recentWellness by viewModel.recentWellness.collectAsState()
    val profile by viewModel.userProfile.collectAsState()

    var showLogWeightDialog by remember { mutableStateOf(false) }
    var showLogWellnessDialog by remember { mutableStateOf(false) }

    val startWeight = weightLogs.firstOrNull()?.weightKg ?: profile?.currentWeightKg ?: 64f
    val currentWeight = weightLogs.lastOrNull()?.weightKg ?: profile?.currentWeightKg ?: 64f
    val targetWeight = profile?.targetWeightKg ?: 74f
    val weightGained = currentWeight - startWeight

    // Calculate appetite correlations
    val totalSessionsCount = allSessions.size
    val hungerBoostedCount = allSessions.count { it.appetiteEffect == "Increased Appetite" || it.hungerLevelAfter > it.hungerLevelBefore }
    val appetiteSuccessRate = if (totalSessionsCount > 0) ((hungerBoostedCount.toFloat() / totalSessionsCount) * 100).toInt() else 85

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Header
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
                            text = "Gains & Wellness Analytics",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Tracking weight trajectory & cannabis wellness correlations",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondaryDark)
                        )
                    }
                }
            }
        }

        // Weight Progress Summary Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Weight Mass Trajectory",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                            )
                            Text(
                                text = "Target: ${String.format("%.1f", targetWeight)} kg",
                                style = MaterialTheme.typography.bodySmall.copy(color = Emerald80)
                            )
                        }

                        Button(
                            onClick = { showLogWeightDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberGlow),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("+ Log Weight", color = Color.Black, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkSurfaceVariant, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Starting", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
                            Text("${String.format("%.1f", startWeight)} kg", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Current", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
                            Text("${String.format("%.1f", currentWeight)} kg", fontWeight = FontWeight.Bold, color = AmberGlow)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Gained", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
                            Text(
                                text = if (weightGained >= 0) "+${String.format("%.1f", weightGained)} kg" else "${String.format("%.1f", weightGained)} kg",
                                fontWeight = FontWeight.Bold,
                                color = if (weightGained >= 0) Emerald80 else TerpeneHumulene
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Visual Weight Trajectory Line Chart
                    WeightTrajectoryChart(
                        logs = weightLogs,
                        startWeight = startWeight,
                        currentWeight = currentWeight,
                        targetWeight = targetWeight
                    )
                }
            }
        }

        // Stoner Appetite & Habit Correlations
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(
                title = "Cannabis & Appetite Insights",
                subtitle = "How your smoking habits impact caloric intake"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InsightMetricCard(
                    title = "Munchie Hit Rate",
                    value = "$appetiteSuccessRate%",
                    subtitle = "Sessions with hunger spike",
                    color = AmberGlow,
                    modifier = Modifier.weight(1f)
                )
                InsightMetricCard(
                    title = "Top Appetite Terpene",
                    value = "Myrcene",
                    subtitle = "Consistently highest intake",
                    color = EmeraldGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InsightMetricCard(
                    title = "Pre-Smoke Shakes",
                    value = "100%",
                    subtitle = "Prevents fasted suppression",
                    color = WaterBlue,
                    modifier = Modifier.weight(1f)
                )
                InsightMetricCard(
                    title = "Sleep Cutoff Adherence",
                    value = "90m",
                    subtitle = "Protects restorative REM",
                    color = IndicaPurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sleep & Daily Wellness Section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                title = "Sleep & Daily Recovery",
                subtitle = "Rest is when growth hormone repairs muscle and builds mass",
                action = {
                    Button(
                        onClick = { showLogWellnessDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("+ Log Sleep", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (recentWellness.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No sleep/wellness logs recorded yet.", color = TextSecondaryDark)
                        Text("Log your nightly sleep to optimize REM recovery.", color = TextMutedDark, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(recentWellness) { wellness ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    WellnessItemCard(wellness = wellness)
                }
            }
        }
    }

    if (showLogWeightDialog) {
        LogWeightDialog(
            currentWeightKg = currentWeight,
            onDismiss = { showLogWeightDialog = false },
            onConfirm = { w, notes ->
                viewModel.logWeight(w, notes)
                showLogWeightDialog = false
            }
        )
    }

    if (showLogWellnessDialog) {
        LogSleepWellnessDialog(
            onDismiss = { showLogWellnessDialog = false },
            onConfirm = { hrs, qual, app, eng, cutoff ->
                viewModel.logSleepAndWellness(hrs, qual, app, eng, cutoff)
                showLogWellnessDialog = false
            }
        )
    }
}

@Composable
fun WeightTrajectoryChart(
    logs: List<WeightLog>,
    startWeight: Float,
    currentWeight: Float,
    targetWeight: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .background(DarkSurfaceVariant, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minW = (startWeight - 2f).coerceAtMost(currentWeight - 2f)
            val maxW = (targetWeight + 2f).coerceAtLeast(currentWeight + 2f)
            val range = (maxW - minW).coerceAtLeast(1f)

            // Target dashed line
            val targetY = size.height - ((targetWeight - minW) / range) * size.height
            drawLine(
                color = Emerald80.copy(alpha = 0.5f),
                start = Offset(0f, targetY),
                end = Offset(size.width, targetY),
                strokeWidth = 2.dp.toPx()
            )

            // Path for weight points
            val points = if (logs.isNotEmpty()) {
                logs.mapIndexed { idx, log ->
                    val x = if (logs.size > 1) (idx.toFloat() / (logs.size - 1)) * size.width else size.width / 2
                    val y = size.height - ((log.weightKg - minW) / range) * size.height
                    Offset(x, y)
                }
            } else {
                listOf(
                    Offset(0f, size.height - ((startWeight - minW) / range) * size.height),
                    Offset(size.width, size.height - ((currentWeight - minW) / range) * size.height)
                )
            }

            if (points.size >= 2) {
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = AmberGlow,
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // Draw points
            points.forEach { pt ->
                drawCircle(color = AmberGlow, radius = 4.dp.toPx(), center = pt)
                drawCircle(color = Color.Black, radius = 2.dp.toPx(), center = pt)
            }
        }

        // Labels
        Text(
            text = "Target ${String.format("%.1f", targetWeight)}kg",
            style = MaterialTheme.typography.labelSmall.copy(color = Emerald80, fontSize = 10.sp),
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

@Composable
fun InsightMetricCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(color = TextSecondaryDark)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = color
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(color = TextMutedDark, fontSize = 10.sp)
            )
        }
    }
}

@Composable
fun WellnessItemCard(wellness: DailyWellnessLog) {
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
            Column {
                Text(
                    text = "Date: ${wellness.date}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${wellness.sleepHours} hrs Sleep • Quality: ${wellness.sleepQuality}/5 • Appetite: ${wellness.overallAppetiteRating}/5",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
                )
            }

            if (wellness.smokeCutoffFollowed) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldDark.copy(alpha = 0.4f)
                ) {
                    Text(
                        text = "90m Cutoff ✓",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Emerald80,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
