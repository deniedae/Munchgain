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
import com.example.data.model.CatalogData
import com.example.data.model.ScienceArticle
import com.example.data.model.StrainGuideItem
import com.example.data.model.TerpeneInfo
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun TerpeneGuideScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Terpenes & Appetite", "Top Strains", "Science & Biology")

    var expandedArticleId by remember { mutableStateOf<String?>(null) }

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
                Column {
                    Text(
                        text = "Cannabis & Terpene Science",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Why some strains make you starve and others kill your appetite",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondaryDark)
                    )
                }
            }
        }

        // Tabs
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkSurfaceCard,
                contentColor = Emerald80,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) AmberGlow else TextSecondaryDark,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        when (selectedTab) {
            0 -> {
                // Tab 0: Terpenes
                item {
                    SectionHeader(
                        title = "Terpene Appetite Guide",
                        subtitle = "Target these aromatic compounds for intense munchies"
                    )
                }

                items(CatalogData.terpenes) { terpene ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        TerpeneDetailCard(terpene = terpene)
                    }
                }
            }
            1 -> {
                // Tab 1: Strains
                item {
                    SectionHeader(
                        title = "Weight Gain Strain Catalog",
                        subtitle = "Rated by munchie potency & cottonmouth level"
                    )
                }

                items(CatalogData.strains) { strain ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        StrainCard(strain = strain)
                    }
                }
            }
            2 -> {
                // Tab 2: Science & Biology
                item {
                    SectionHeader(
                        title = "Endocannabinoid Research Library",
                        subtitle = "Evidence-based strategies to protect hunger signals"
                    )
                }

                items(CatalogData.articles) { article ->
                    val isExpanded = expandedArticleId == article.id
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        ArticleCard(
                            article = article,
                            isExpanded = isExpanded,
                            onToggle = {
                                expandedArticleId = if (isExpanded) null else article.id
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TerpeneDetailCard(terpene: TerpeneInfo) {
    val accentColor = if (terpene.isAppetiteStimulant) {
        when (terpene.name) {
            "Myrcene" -> TerpeneMyrcene
            "Beta-Caryophyllene" -> TerpeneCaryo
            "Limonene" -> TerpeneLimonene
            else -> EmeraldGreen
        }
    } else {
        TerpeneHumulene
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, if (!terpene.isAppetiteStimulant) TerpeneHumulene.copy(alpha = 0.6f) else DarkBorder),
        modifier = Modifier.fillMaxWidth()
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
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = terpene.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accentColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = if (terpene.isAppetiteStimulant) "APPETITE BOOSTER" else "⚠️ SUPPRESSANT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = terpene.appetiteImpactDescription,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = if (terpene.isAppetiteStimulant) AmberGlow else TerpeneHumulene
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Aroma: ${terpene.aromaFlavor}",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = terpene.howItWorks,
                style = MaterialTheme.typography.bodySmall.copy(color = TextPrimaryDark)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Strains & Pro tip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DarkSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Top Strains: ${terpene.topStrains.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Emerald80,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "💡 ${terpene.tipsForGaining}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondaryDark,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun StrainCard(strain: StrainGuideItem) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strain.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StrainTypeBadge(type = strain.type)
                    }
                    Text(
                        text = "Terpenes: ${strain.dominantTerpenes.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall.copy(color = Emerald80)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Ratings Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurfaceVariant, RoundedCornerShape(10.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Appetite Score", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
                    Text(
                        text = "${strain.appetiteRating}/10",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (strain.appetiteRating >= 7) AmberGlow else TerpeneHumulene
                        )
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sleep Score", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
                    Text(
                        text = "${strain.sleepRating}/10",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = WaterBlue
                        )
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Dry Mouth", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
                    Text(
                        text = strain.cottonmouthLevel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strain.description,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Ideal Timing: ${strain.bestTimeToConsume}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Emerald80
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = strain.weightGainVerdict,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (strain.appetiteRating >= 7) AmberGlow else TerpeneHumulene
                )
            )
        }
    }
}

@Composable
fun ArticleCard(
    article: ScienceArticle,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, if (isExpanded) EmeraldGreen.copy(alpha = 0.5f) else DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ForestGreen.copy(alpha = 0.4f)
                    ) {
                        Text(
                            text = "${article.category.uppercase()} • ${article.readTimeMin} MIN READ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Emerald80,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                }

                IconButton(onClick = onToggle) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = TextSecondaryDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
            )

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = DarkBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Key Takeaways:",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = AmberGlow
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    article.keyTakeaways.forEach { takeaway ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text("✓ ", color = AmberGlow, fontWeight = FontWeight.Bold)
                            Text(takeaway, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimaryDark))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = article.fullContent,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondaryDark,
                            lineHeight = 20.sp
                        )
                    )
                }
            }
        }
    }
}
