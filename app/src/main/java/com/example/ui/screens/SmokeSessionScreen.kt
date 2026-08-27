package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SmokeSessionLog
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SessionTimerState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmokeSessionScreen(
    viewModel: MainViewModel
) {
    val timerState by viewModel.sessionTimer.collectAsState()
    val allSessions by viewModel.allSmokeSessions.collectAsState()
    val profile by viewModel.userProfile.collectAsState()

    var showLogSessionDialog by remember { mutableStateOf(false) }

    // Pre-start configuration states
    var selectedMethod by remember { mutableStateOf(profile?.preferredMethod ?: "Bong") }
    var inputStrain by remember { mutableStateOf("Granddaddy Purple") }
    var selectedTerpenes by remember { mutableStateOf(setOf("Myrcene", "Caryophyllene")) }

    val methods = listOf("Bong", "Joint/Blunt", "Dry Herb Vape", "Dab / Rosin", "Pipe", "Edible")
    val allTerpenes = listOf("Myrcene", "Caryophyllene", "Limonene", "Linalool", "Pinene", "Humulene")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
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
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Smoke-to-Eat Timing Protocol",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Time your sessions to hit peak ghrelin hunger",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondaryDark)
                            )
                        }
                        IconButton(onClick = { showLogSessionDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Manual Log", tint = Emerald80)
                        }
                    }
                }
            }
        }

        // Live Timer Section
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                border = BorderStroke(1.5.dp, if (timerState.isRunning) AmberGlow else DarkBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (timerState.isRunning) {
                        // Big Circular Timer Dial
                        Box(
                            modifier = Modifier.size(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(200.dp)) {
                                val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                drawCircle(
                                    color = Color(0xFF1B2C21),
                                    style = stroke,
                                    radius = (size.width - 14.dp.toPx()) / 2
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        colors = listOf(AmberGlow, EmeraldGreen, AmberGlow)
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = 360f * timerState.progress,
                                    useCenter = false,
                                    style = stroke,
                                    topLeft = Offset(7.dp.toPx(), 7.dp.toPx()),
                                    size = Size(size.width - 14.dp.toPx(), size.height - 14.dp.toPx())
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = timerState.formattedTime,
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        fontSize = 38.sp
                                    )
                                )
                                Text(
                                    text = "${timerState.strainName} • ${timerState.method}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Emerald80,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Phase Alert Badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ForestGreen.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, AmberGlow),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = timerState.phaseTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = AmberGlow
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = timerState.phaseTip,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextPrimaryDark)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Actions: Stop and Log vs Cancel
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.cancelSessionTimer() },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondaryDark)
                            ) {
                                Text("Cancel")
                            }

                            Button(
                                onClick = { viewModel.stopSessionTimerAndLog(hungerBefore = 3, hungerAfter = 8, appetiteEffect = "Increased Appetite") },
                                modifier = Modifier.weight(1.5f),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                            ) {
                                Text("Finish & Log", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // Pre-Start Setup Card
                        Text(
                            text = "Start a Smoke & Feeding Session",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "We will guide your water intake and notify you at the 25-45 minute peak munchie window to eat.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondaryDark,
                                textAlign = TextAlign.Center
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Method selection
                        Text(
                            text = "Consumption Method",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondaryDark,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            methods.forEach { method ->
                                val isSelected = selectedMethod == method
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) EmeraldDark.copy(alpha = 0.4f) else DarkSurfaceVariant,
                                    border = BorderStroke(1.dp, if (isSelected) EmeraldGreen else Color.Transparent),
                                    modifier = Modifier.clickable { selectedMethod = method }
                                ) {
                                    Text(
                                        text = method,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.White else TextSecondaryDark
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Strain input
                        OutlinedTextField(
                            value = inputStrain,
                            onValueChange = { inputStrain = it },
                            label = { Text("Strain Name") },
                            placeholder = { Text("e.g. Granddaddy Purple, OG Kush") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Terpenes Selection
                        Text(
                            text = "Dominant Terpenes in Strain",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondaryDark,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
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

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                val terpString = selectedTerpenes.joinToString(", ")
                                viewModel.startSessionTimer(
                                    strainName = if (inputStrain.isBlank()) "Indica" else inputStrain,
                                    method = selectedMethod,
                                    terpenes = terpString
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Smoke & Eat Timer", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Protocol Science Timeline Explainer
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(title = "The 3-Phase Pharmacokinetics Protocol")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimelinePhaseCard(
                    phaseNumber = 1,
                    timeRange = "0 - 15 Minutes",
                    title = "Inhale & Cerebral Peak",
                    description = "THC floods bloodstream. Cottonmouth begins. Action: Drink 300ml cold water and place your blended mass shake or prepared meal on the counter.",
                    color = WaterBlue
                )
                TimelinePhaseCard(
                    phaseNumber = 2,
                    timeRange = "15 - 45 Minutes (GOLDEN WINDOW)",
                    title = "Ghrelin Surge & Taste Elevation",
                    description = "Hypothalamus CB1 stimulation triggers massive appetite. Food tastes 40% richer. Action: Eat your dense 800-1,000 kcal meal immediately now before couch-lock begins!",
                    color = AmberGlow
                )
                TimelinePhaseCard(
                    phaseNumber = 3,
                    timeRange = "45 - 90 Minutes",
                    title = "Satiety, Parasympathetic Rest & Digestion",
                    description = "High transitions into heavy physical relaxation. Your digestive tract absorbs nutrients in the 'Rest & Digest' state without feeling bloated.",
                    color = EmeraldGreen
                )
            }
        }

        // History of Smoke Sessions
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                title = "Session Logs & Appetite Response",
                subtitle = "Track how different strains and methods affect your hunger"
            )

            if (allSessions.isEmpty()) {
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
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No smoke sessions logged yet.", color = TextSecondaryDark)
                        Text("Start a live timer or log past sessions above.", color = TextMutedDark, fontSize = 12.sp)
                    }
                }
            }
        }

        items(allSessions) { session ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                SessionDetailCard(session = session, onDelete = { viewModel.deleteSmokeSession(session) })
            }
        }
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
}

@Composable
fun TimelinePhaseCard(
    phaseNumber: Int,
    timeRange: String,
    title: String,
    description: String,
    color: Color
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$phaseNumber",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                    Text(
                        text = timeRange,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = color,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
                )
            }
        }
    }
}

@Composable
fun SessionDetailCard(session: SmokeSessionLog, onDelete: () -> Unit) {
    val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    val dateStr = sdf.format(Date(session.timestamp))
    val isAppetiteGained = session.hungerLevelAfter > session.hungerLevelBefore

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, if (session.appetiteEffect == "Suppressed Appetite") TerpeneHumulene.copy(alpha = 0.5f) else DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = session.strainName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StrainTypeBadge(type = session.strainType)
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = TextMutedDark, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${session.method} • $dateStr • ${session.sessionDurationMinutes} min session",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
            )

            if (session.dominantTerpenes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Terpenes: ${session.dominantTerpenes}",
                    style = MaterialTheme.typography.labelSmall.copy(color = Emerald80)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hunger level shift bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurfaceVariant, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hunger: ${session.hungerLevelBefore}/10 → ${session.hungerLevelAfter}/10",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isAppetiteGained) AmberGlow else TextSecondaryDark
                    )
                )
                Text(
                    text = session.appetiteEffect,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (session.appetiteEffect == "Suppressed Appetite") TerpeneHumulene else EmeraldGreen
                    )
                )
            }

            if (session.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "\"${session.notes}\"",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondaryDark,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                )
            }
        }
    }
}
