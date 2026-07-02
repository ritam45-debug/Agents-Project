package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.NutriViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiRecommendationsScreen(
    viewModel: NutriViewModel,
    modifier: Modifier = Modifier
) {
    val aiTips by viewModel.aiTips.collectAsState()
    val user by viewModel.userProfile.collectAsState()

    var activeSection by remember { mutableStateOf<String?>("diets") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFBFCFF)) // Clean Minimalism light ice background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // --- HEADER & BMI STATUS CARD ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Clinical AI Intelligence",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A) // Slate-900
                    )
                    Text(
                        text = "Tailored to your physical telemetry profiles",
                        fontSize = 13.sp,
                        color = Color(0xFF2563EB) // Primary Blue
                    )
                }

                // AI Refresh FAB
                IconButton(
                    onClick = { viewModel.generateAiTipsAndRecommendations() },
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEFF6FF)) // Blue-50
                        .testTag("refresh_ai_btn")
                ) {
                    if (aiTips.isLoading) {
                        CircularProgressIndicator(color = Color(0xFF2563EB), modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, "Regenerate Tips", tint = Color(0xFF2563EB))
                    }
                }
            }

            // BMI index summary panel
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)), // Slate-200
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Current BMI Index", fontSize = 12.sp, color = Color(0xFF64748B)) // Slate-500
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = String.format("%.1f", user?.bmi ?: 22.9f),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A) // Slate-900
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when (aiTips.bmiCategory) {
                                    "Normal Weight" -> Color(0xFFECFDF5) // Emerald-50
                                    "Underweight" -> Color(0xFFEFF6FF) // Blue-50
                                    else -> Color(0xFFFFF7ED) // Orange-50
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = aiTips.bmiCategory,
                            color = when (aiTips.bmiCategory) {
                                "Normal Weight" -> Color(0xFF10B981) // Emerald-500
                                "Underweight" -> Color(0xFF2563EB) // Blue-600
                                else -> Color(0xFFEA580C) // Orange-600
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Text(
                text = "Health & Nutrition Categories",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A) // Slate-900
            )

            // --- INTERACTIVE ACCORDION PANELS ---

            // 1. Food Diets
            AccordionCard(
                title = "AI Tips & Daily Diets",
                description = "Nutritional plans based on your BMI & intake limits.",
                icon = Icons.Default.RestaurantMenu,
                isOpen = activeSection == "diets",
                content = aiTips.dietPlan,
                testTag = "diets_header"
            ) {
                activeSection = if (activeSection == "diets") null else "diets"
            }

            // 2. Weight Solutions
            AccordionCard(
                title = "Gaining & Reducing Weight",
                description = "Evidence-based pathways to target surplus or loss.",
                icon = Icons.Default.ImportExport,
                isOpen = activeSection == "weight",
                content = aiTips.weightSolutions,
                testTag = "weight_header"
            ) {
                activeSection = if (activeSection == "weight") null else "weight"
            }

            // 3. Organ Beneficiary Food
            AccordionCard(
                title = "Healthy & Organ Beneficiary Foods",
                description = "Superfoods targeting arterial, liver, & renal wellness.",
                icon = Icons.Default.HealthAndSafety,
                isOpen = activeSection == "organs",
                content = aiTips.organBenefits,
                testTag = "organs_header"
            ) {
                activeSection = if (activeSection == "organs") null else "organs"
            }

            // 4. Deficit Exercises
            AccordionCard(
                title = "Daily Deficit / Gain Exercises",
                description = "Strategic walking goals & home-friendly exercises.",
                icon = Icons.Default.DirectionsRun,
                isOpen = activeSection == "exercises",
                content = aiTips.exercises,
                testTag = "exercises_header"
            ) {
                activeSection = if (activeSection == "exercises") null else "exercises"
            }

            // 5. Muscle Building Tips
            AccordionCard(
                title = "Muscle Building Protocols",
                description = "High-protein triggers, recovery sleep, & loading cycles.",
                icon = Icons.Default.FitnessCenter,
                isOpen = activeSection == "muscle",
                content = aiTips.muscleTips,
                testTag = "muscle_header"
            ) {
                activeSection = if (activeSection == "muscle") null else "muscle"
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun AccordionCard(
    title: String,
    description: String,
    icon: ImageVector,
    isOpen: Boolean,
    content: String,
    testTag: String,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (isOpen) Color(0xFF2563EB) else Color(0xFFE2E8F0)), // Slate-200 or Primary Blue
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .clickable { onToggle() }
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEFF6FF)), // Blue-50
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B)) // Slate-800
                        Text(text = description, fontSize = 11.sp, color = Color(0xFF64748B)) // Slate-500
                    }
                }
                Icon(
                    imageVector = if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color(0xFF64748B) // Slate-500
                )
            }

            AnimatedVisibility(
                visible = isOpen,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp, start = 8.dp)) {
                    Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(bottom = 12.dp)) // Slate-100
                    Text(
                        text = content.ifEmpty { "AI agent formatting specific advice for your goals..." },
                        fontSize = 13.sp,
                        color = Color(0xFF334155), // Slate-700
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}
