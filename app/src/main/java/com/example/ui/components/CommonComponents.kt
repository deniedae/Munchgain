package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
        action?.invoke()
    }
}

@Composable
fun CalorieProgressRing(
    consumedCalories: Int,
    targetCalories: Int,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp,
    strokeWidth: Dp = 12.dp
) {
    val progress = (consumedCalories.toFloat() / targetCalories.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1.25f)
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "CalorieRing")

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            // Background track
            drawCircle(
                color = Color(0xFF1E2D24),
                style = stroke,
                radius = (size.toPx() - strokeWidth.toPx()) / 2
            )
            // Progress arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(EmeraldGreen, AmberGlow, EmeraldGreen)
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress.coerceAtMost(1f),
                useCenter = false,
                style = stroke,
                topLeft = Offset(strokeWidth.toPx() / 2, strokeWidth.toPx() / 2),
                size = Size(size.toPx() - strokeWidth.toPx(), size.toPx() - strokeWidth.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$consumedCalories",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            )
            Text(
                text = "/ $targetCalories kcal",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextSecondaryDark
                )
            )
            Text(
                text = if (consumedCalories >= targetCalories) "SURPLUS HIT! 🔥" else "${targetCalories - consumedCalories} left",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (consumedCalories >= targetCalories) AmberGlow else Emerald80,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    currentGrams: Float,
    targetGrams: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = (currentGrams / targetGrams.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "MacroProgress")

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimaryDark
                )
            )
            Text(
                text = "${currentGrams.toInt()}g / ${targetGrams.toInt()}g",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondaryDark
                )
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF1F2E25))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun TerpeneChip(
    name: String,
    isAppetiteStimulant: Boolean = true,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val chipColor = if (isAppetiteStimulant) {
        when (name) {
            "Myrcene" -> TerpeneMyrcene
            "Caryophyllene", "Beta-Caryophyllene" -> TerpeneCaryo
            "Limonene" -> TerpeneLimonene
            else -> EmeraldGreen
        }
    } else {
        TerpeneHumulene
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) chipColor.copy(alpha = 0.3f) else DarkSurfaceVariant,
        border = BorderStroke(1.dp, if (isSelected) chipColor else Color(0xFF2A3D31)),
        modifier = Modifier
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(chipColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = TextPrimaryDark
                )
            )
            if (!isAppetiteStimulant) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "⚠️ Suppressant",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TerpeneHumulene,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                )
            }
        }
    }
}

@Composable
fun StrainTypeBadge(
    type: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (type.lowercase()) {
        "indica" -> IndicaPurple.copy(alpha = 0.2f) to IndicaPurple
        "sativa" -> SativaOrange.copy(alpha = 0.2f) to SativaOrange
        else -> HybridGreen.copy(alpha = 0.2f) to HybridGreen
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Text(
            text = type.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = textColor,
                fontSize = 10.sp
            ),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
