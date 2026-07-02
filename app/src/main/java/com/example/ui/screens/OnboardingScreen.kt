package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.NutriViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: NutriViewModel,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var weightStr by remember { mutableStateOf("72") }
    var heightStr by remember { mutableStateOf("176") }
    var ageStr by remember { mutableStateOf("26") }
    var gender by remember { mutableStateOf("Male") }
    var activityLevel by remember { mutableStateOf("Moderately Active") }
    var healthGoal by remember { mutableStateOf("Weight Loss") }

    // Navigation and status
    var currentStep by remember { mutableStateOf(1) } // 1: Login choice, 2: Profile parameters
    var syncProvider by remember { mutableStateOf<String?>(null) }
    var isSyncing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val activityLevels = listOf("Sedentary", "Lightly Active", "Moderately Active", "Very Active")
    val healthGoals = listOf("Weight Loss", "Weight Gain", "Maintain", "Muscle Building")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFBFCFF), // Clean Minimalism light ice background
                        Color(0xFFFFFFFF)
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Logo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "NutriAgent Logo",
                    tint = Color(0xFF2563EB), // Active Primary Blue
                    modifier = Modifier.size(54.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "NutriAgent AI",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A) // Slate-900
                )
                Text(
                    text = "Your clinical-grade AI nutrition assistant",
                    fontSize = 14.sp,
                    color = Color(0xFF475569), // Slate-600
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Step Content Box
            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                if (currentStep == 1) {
                    // Step 1: Sign-In Panel
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Connect Wellness Accounts",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A) // Slate-900
                        )
                        Text(
                            text = "Import physical telemetry and daily activities instantly, or continue with standard credentials.",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B), // Slate-500
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Auth Buttons
                        AuthButton(
                            title = "Sync Google Fit",
                            icon = Icons.Default.DirectionsRun,
                            color = Color(0xFF4285F4),
                            tag = "google_fit_btn"
                        ) {
                            scope.launch {
                                syncProvider = "Google Fit"
                                isSyncing = true
                                delay(1800)
                                name = "Alexander"
                                weightStr = "78"
                                heightStr = "182"
                                ageStr = "28"
                                gender = "Male"
                                activityLevel = "Moderately Active"
                                healthGoal = "Muscle Building"
                                isSyncing = false
                                currentStep = 2
                            }
                        }

                        AuthButton(
                            title = "Sync Fitbit Pro",
                            icon = Icons.Default.MonitorWeight,
                            color = Color(0xFF00B0B9),
                            tag = "fitbit_btn"
                        ) {
                            scope.launch {
                                syncProvider = "Fitbit"
                                isSyncing = true
                                delay(1800)
                                name = "Sophia"
                                weightStr = "62"
                                heightStr = "168"
                                ageStr = "24"
                                gender = "Female"
                                activityLevel = "Lightly Active"
                                healthGoal = "Weight Loss"
                                isSyncing = false
                                currentStep = 2
                            }
                        }

                        AuthButton(
                            title = "Continue with Facebook",
                            icon = Icons.Default.Share,
                            color = Color(0xFF1877F2),
                            tag = "fb_btn"
                        ) {
                            scope.launch {
                                syncProvider = "Facebook"
                                isSyncing = true
                                delay(1200)
                                name = "David Miller"
                                isSyncing = false
                                currentStep = 2
                            }
                        }

                        AuthButton(
                            title = "Login with Instagram",
                            icon = Icons.Default.CameraAlt,
                            color = Color(0xFFE1306C),
                            tag = "instagram_btn"
                        ) {
                            scope.launch {
                                syncProvider = "Instagram"
                                isSyncing = true
                                delay(1200)
                                name = "Emily Green"
                                isSyncing = false
                                currentStep = 2
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color(0xFFE2E8F0) // Slate-200
                        )

                        // Email sign in option
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Or Enter Your Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF64748B)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF1E293B),
                                focusedBorderColor = Color(0xFF2563EB),
                                unfocusedBorderColor = Color(0xFFCBD5E1),
                                focusedLabelColor = Color(0xFF2563EB),
                                unfocusedLabelColor = Color(0xFF64748B)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("name_input")
                        )

                        Button(
                            onClick = { currentStep = 2 },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2563EB), // Primary Blue
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .height(50.dp)
                                .testTag("email_continue_btn")
                        ) {
                            Text("Setup Physical Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Step 2: Physical Metrics Collection
                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Configure Physical Metrics",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A) // Slate-900
                        )
                        Text(
                            text = "Your metrics are used to calculate real BMI indices, healthy calorie targets, and recommended deficits.",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B) // Slate-500
                        )

                        // Weight / Height Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = weightStr,
                                onValueChange = { weightStr = it },
                                label = { Text("Weight (kg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("weight_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color(0xFF0F172A),
                                    unfocusedTextColor = Color(0xFF1E293B),
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = Color(0xFF2563EB),
                                    unfocusedLabelColor = Color(0xFF64748B)
                                )
                            )

                            OutlinedTextField(
                                value = heightStr,
                                onValueChange = { heightStr = it },
                                label = { Text("Height (cm)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("height_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color(0xFF0F172A),
                                    unfocusedTextColor = Color(0xFF1E293B),
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = Color(0xFF2563EB),
                                    unfocusedLabelColor = Color(0xFF64748B)
                                )
                            )
                        }

                        // Age / Gender Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = ageStr,
                                onValueChange = { ageStr = it },
                                label = { Text("Age (Years)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("age_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color(0xFF0F172A),
                                    unfocusedTextColor = Color(0xFF1E293B),
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = Color(0xFF2563EB),
                                    unfocusedLabelColor = Color(0xFF64748B)
                                )
                            )

                            // Simple Gender Toggle
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Gender", fontSize = 12.sp, color = Color(0xFF64748B))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .padding(top = 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFF1F5F9)) // Slate-100
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (gender == "Male") Color(0xFF2563EB) else Color.Transparent)
                                            .clickable { gender = "Male" },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "Male",
                                            color = if (gender == "Male") Color.White else Color(0xFF475569),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (gender == "Female") Color(0xFF2563EB) else Color.Transparent)
                                            .clickable { gender = "Female" },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "Female",
                                            color = if (gender == "Female") Color.White else Color(0xFF475569),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Activity Level Selector
                        Text("Weekly Activity Level", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .height(54.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF1F5F9)) // Slate-100
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            activityLevels.forEach { level ->
                                val isSelected = activityLevel == level
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFFDBEAFE) else Color.Transparent) // Blue-100
                                        .clickable { activityLevel = level }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        level.replace(" Active", ""),
                                        color = if (isSelected) Color(0xFF2563EB) else Color(0xFF475569),
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        // Health Goals Selector
                        Text("Physical Health Goal", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            healthGoals.forEach { goal ->
                                val isSelected = healthGoal == goal
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) Color(0xFFEFF6FF) else Color(0xFFF8FAFC)) // Blue-50 or Slate-50
                                        .clickable { healthGoal = goal }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = when (goal) {
                                                "Weight Loss" -> Icons.Default.TrendingDown
                                                "Weight Gain" -> Icons.Default.TrendingUp
                                                "Muscle Building" -> Icons.Default.FitnessCenter
                                                else -> Icons.Default.Equalizer
                                            },
                                            contentDescription = null,
                                            tint = if (isSelected) Color(0xFF2563EB) else Color(0xFF64748B),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            goal,
                                            color = if (isSelected) Color(0xFF0F172A) else Color(0xFF475569),
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 14.sp
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF2563EB),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Submit Button
                        Button(
                            onClick = {
                                val w = weightStr.toFloatOrNull() ?: 70f
                                val h = heightStr.toFloatOrNull() ?: 175f
                                val a = ageStr.toIntOrNull() ?: 25
                                viewModel.updateProfile(
                                    weight = w,
                                    height = h,
                                    age = a,
                                    gender = gender,
                                    activity = activityLevel,
                                    goal = healthGoal
                                )
                                viewModel.signInUser(name, syncProvider ?: "Credentials")
                                onComplete()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2563EB), // Primary Blue
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("complete_profile_btn")
                        ) {
                            Text("Calculate Calorie Plan & Launch", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Footer Steps Indicator
            Row(
                modifier = Modifier.padding(bottom = 16.dp, top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(height = 6.dp, width = 24.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (currentStep == 1) Color(0xFF2563EB) else Color(0xFFE2E8F0))
                )
                Box(
                    modifier = Modifier
                        .size(height = 6.dp, width = 24.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (currentStep == 2) Color(0xFF2563EB) else Color(0xFFE2E8F0))
                )
            }
        }

        // Animated Sync Overlay
        AnimatedVisibility(
            visible = isSyncing,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.95f)), // Clean white background overlay
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(color = Color(0xFF2563EB), modifier = Modifier.size(60.dp))
                    Text(
                        text = "Connecting secure channel...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A) // Slate-900
                    )
                    Text(
                        text = "Fetching telemetry stats from $syncProvider cloud API...",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B) // Slate-500
                    )
                }
            }
        }
    }
}

@Composable
fun AuthButton(
    title: String,
    icon: ImageVector,
    color: Color,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable { onClick() }
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1E293B) // Slate-800 text
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8), // Slate-400
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
