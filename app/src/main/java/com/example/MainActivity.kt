package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AiRecommendationsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.NutriViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: NutriViewModel = viewModel()
                val user by viewModel.userProfile.collectAsState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (user == null) {
                        // Loading spinner during database initialization
                        BoxWithLoading()
                    } else if (!user!!.isLoggedIn) {
                        // Launch Onboarding / Simulated Authentication wizard first
                        OnboardingScreen(
                            viewModel = viewModel,
                            onComplete = {
                                // Transition into the main flow
                            }
                        )
                    } else {
                        // Main App Container with Bottom Navigation Tabs
                        MainAppContent(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun BoxWithLoading() {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        CircularProgressIndicator(color = Color(0xFF2563EB)) // Clean Minimalist Primary Blue
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: NutriViewModel) {
    var selectedTab by remember { mutableStateOf("tracker") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = Color.White, // Clean white container
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = selectedTab == "tracker",
                    onClick = { selectedTab = "tracker" },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Tracker") },
                    label = { Text("Tracker", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2563EB), // Primary Blue
                        selectedTextColor = Color(0xFF2563EB),
                        indicatorColor = Color(0xFFEFF6FF), // Blue-50 pill indicator
                        unselectedIconColor = Color(0xFF64748B), // Slate-500
                        unselectedTextColor = Color(0xFF64748B)
                    ),
                    modifier = Modifier.testTag("tab_tracker")
                )

                NavigationBarItem(
                    selected = selectedTab == "tips",
                    onClick = { selectedTab = "tips" },
                    icon = { Icon(Icons.Default.TipsAndUpdates, contentDescription = "AI Tips") },
                    label = { Text("AI Tips", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2563EB),
                        selectedTextColor = Color(0xFF2563EB),
                        indicatorColor = Color(0xFFEFF6FF),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B)
                    ),
                    modifier = Modifier.testTag("tab_tips")
                )

                NavigationBarItem(
                    selected = selectedTab == "leaderboard",
                    onClick = { selectedTab = "leaderboard" },
                    icon = { Icon(Icons.Default.Leaderboard, contentDescription = "Leaderboard") },
                    label = { Text("Leaderboard", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2563EB),
                        selectedTextColor = Color(0xFF2563EB),
                        indicatorColor = Color(0xFFEFF6FF),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B)
                    ),
                    modifier = Modifier.testTag("tab_leaderboard")
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                "tracker" -> {
                    DashboardScreen(viewModel = viewModel)
                }
                "tips" -> {
                    AiRecommendationsScreen(viewModel = viewModel)
                }
                "leaderboard" -> {
                    LeaderboardScreen(viewModel = viewModel)
                }
            }
        }
    }
}
