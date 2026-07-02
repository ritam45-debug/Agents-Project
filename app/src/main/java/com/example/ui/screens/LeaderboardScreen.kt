package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.NutriViewModel

@Composable
fun LeaderboardScreen(
    viewModel: NutriViewModel,
    modifier: Modifier = Modifier
) {
    val competitors by viewModel.competitors.collectAsState()
    val todayActivity by viewModel.todayActivity.collectAsState()

    val userSteps = todayActivity?.steps ?: 0
    val userWorkoutMin = todayActivity?.workoutMinutes ?: 0

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFBFCFF)) // Clean Minimalism light ice background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // --- HEADER ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Global Leaderboard",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A) // Slate-900
                        )
                        Text(
                            text = "Compete with global users synced from various tools",
                            fontSize = 13.sp,
                            color = Color(0xFF2563EB) // Primary Blue
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF7ED)) // Orange-50
                            .border(1.dp, Color(0xFFFFEDBA), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.EmojiEvents, "Trophy", tint = Color(0xFFEA580C), modifier = Modifier.size(20.dp)) // Orange-600
                    }
                }
            }

            // --- USER CURRENT STATUS SUMMARY CARD ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)), // Blue-50
                    border = BorderStroke(1.dp, Color(0xFFDBEAFE)), // Blue-100
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Your Current Standing", fontSize = 12.sp, color = Color(0xFF64748B)) // Slate-500
                            Spacer(modifier = Modifier.height(4.dp))
                            val userRank = competitors.firstOrNull { it.isCurrentUser }?.rank ?: 4
                            Text(
                                text = "Rank #$userRank Overall",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A) // Slate-900
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Steps", fontSize = 11.sp, color = Color(0xFF64748B))
                                Text("$userSteps", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB)) // Primary Blue
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Workout", fontSize = 11.sp, color = Color(0xFF64748B))
                                Text("$userWorkoutMin min", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD946EF)) // Fuchsia-500
                            }
                        }
                    }
                }
            }

            // --- COMPETITOR LIST ITEMS ---
            item {
                Text(
                    text = "Weekly Ranked Competitors",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A), // Slate-900
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(competitors) { competitor ->
                val cardBg = if (competitor.isCurrentUser) {
                    Color(0xFFEFF6FF) // Blue-50
                } else {
                    Color.White
                }
                val borderBrush = if (competitor.isCurrentUser) {
                    BorderStroke(1.5.dp, Color(0xFF2563EB)) // Primary Blue
                } else {
                    BorderStroke(1.dp, Color(0xFFE2E8F0)) // Slate-200
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leaderboard_row_${competitor.rank}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = borderBrush,
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Rank and Name
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Rank Number badge
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (competitor.rank) {
                                            1 -> Color(0xFFFEF08A) // Yellow-200
                                            2 -> Color(0xFFE2E8F0) // Slate-200
                                            3 -> Color(0xFFFFEDD5) // Orange-100
                                            else -> Color(0xFFF1F5F9) // Slate-100
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${competitor.rank}",
                                    color = when (competitor.rank) {
                                        1 -> Color(0xFF854D0E) // Yellow-800
                                        2 -> Color(0xFF475569) // Slate-600
                                        3 -> Color(0xFF9A3412) // Orange-800
                                        else -> Color(0xFF64748B) // Slate-500
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = competitor.name,
                                    color = if (competitor.isCurrentUser) Color(0xFF0F172A) else Color(0xFF1E293B),
                                    fontWeight = if (competitor.isCurrentUser) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (competitor.source) {
                                                    "Google Fit" -> Color(0xFF4285F4)
                                                    "Fitbit" -> Color(0xFF00B0B9)
                                                    "Apple Health" -> Color(0xFFE1306C)
                                                    else -> Color(0xFF2563EB)
                                                }
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = competitor.source,
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B) // Slate-500
                                    )
                                }
                            }
                        }

                        // Physical metrics comparison
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.DirectionsRun, null, tint = Color(0xFF2563EB), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${competitor.steps}",
                                        color = Color(0xFF1E293B),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                    Icon(Icons.Default.FitnessCenter, null, tint = Color(0xFFD946EF), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${competitor.workoutMin}m",
                                        color = Color(0xFF64748B),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
