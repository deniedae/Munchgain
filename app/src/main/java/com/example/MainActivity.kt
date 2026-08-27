package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ProfileSetupDialog
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

sealed class Screen(val route: String, val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
    object Timing : Screen("timing", "Timing", Icons.Filled.Timer, Icons.Outlined.Timer)
    object Nutrition : Screen("nutrition", "Nutrition", Icons.Filled.Restaurant, Icons.Outlined.Restaurant)
    object Terpenes : Screen("terpenes", "Terpenes", Icons.Filled.LocalFlorist, Icons.Outlined.LocalFlorist)
    object Gains : Screen("gains", "Gains", Icons.Filled.TrendingUp, Icons.Outlined.TrendingUp)
    object Coach : Screen("coach", "AI Coach", Icons.Filled.SmartToy, Icons.Outlined.SmartToy)
}

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MunchGainApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MunchGainApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val profile by viewModel.userProfile.collectAsState()
    var showProfileDialog by remember { mutableStateOf(false) }

    val navigationItems = listOf(
        Screen.Home,
        Screen.Timing,
        Screen.Nutrition,
        Screen.Terpenes,
        Screen.Gains,
        Screen.Coach
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBackground,
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurfaceCard,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .border(
                        width = 1.dp,
                        color = DarkBorder,
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
            ) {
                navigationItems.forEach { screen ->
                    val isSelected = currentRoute == screen.route
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                                )
                            )
                        },
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldGreen,
                            selectedTextColor = AmberGlow,
                            unselectedIconColor = TextSecondaryDark,
                            unselectedTextColor = TextSecondaryDark,
                            indicatorColor = EmeraldDark.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToTimer = { navController.navigate(Screen.Timing.route) },
                        onNavigateToNutrition = { navController.navigate(Screen.Nutrition.route) },
                        onNavigateToTerpenes = { navController.navigate(Screen.Terpenes.route) },
                        onNavigateToCoach = { navController.navigate(Screen.Coach.route) },
                        onOpenProfile = { showProfileDialog = true }
                    )
                }

                composable(Screen.Timing.route) {
                    SmokeSessionScreen(viewModel = viewModel)
                }

                composable(Screen.Nutrition.route) {
                    NutritionScreen(viewModel = viewModel)
                }

                composable(Screen.Terpenes.route) {
                    TerpeneGuideScreen()
                }

                composable(Screen.Gains.route) {
                    AnalyticsScreen(viewModel = viewModel)
                }

                composable(Screen.Coach.route) {
                    AiCoachScreen(viewModel = viewModel)
                }
            }
        }
    }

    if (showProfileDialog && profile != null) {
        ProfileSetupDialog(
            initialProfile = profile!!,
            onDismiss = { showProfileDialog = false },
            onSave = { updated ->
                viewModel.saveProfile(updated)
                showProfileDialog = false
            },
            calculateSurplus = { w, h, a, s, act ->
                viewModel.calculateRecommendedCalorieTarget(w, h, a, s, act, surplusKcal = 500)
            }
        )
    }
}
