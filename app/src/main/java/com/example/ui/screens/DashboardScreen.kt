package com.example.ui.screens

import android.graphics.Bitmap
import android.util.Base64
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FoodEntity
import com.example.ui.viewmodel.FoodAnalysisState
import com.example.ui.viewmodel.NutriViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Food presets for image scanning simulation
data class FoodPreset(
    val name: String,
    val icon: String,
    val searchKey: String,
    val calories: Int,
    val imageDescription: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: NutriViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.userProfile.collectAsState()
    val logs by viewModel.foodLogs.collectAsState()
    val todayActivity by viewModel.todayActivity.collectAsState()
    val analysisState by viewModel.analysisState.collectAsState()

    var eatenQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    // Camera Simulation State
    var selectedPresetForScan by remember { mutableStateOf<FoodPreset?>(null) }
    var isCameraActive by remember { mutableStateOf(false) }
    var isScanningMode by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(0f) }

    // Quick slider input values
    var waterInputValue by remember { mutableStateOf(250) }
    var stepSliderValue by remember { mutableStateOf(todayActivity?.steps?.toFloat() ?: 0f) }

    val foodPresets = listOf(
        FoodPreset("Grilled Salmon", "🐟", "salmon", 420, "Fresh atlantic grilled salmon on a slate plate with green asparagus spears."),
        FoodPreset("Avocado Toast", "🥑", "avocado", 340, "Rustic sourdough bread sliced, spread with coarse mashed avocado and topped with a poached egg."),
        FoodPreset("Cheeseburger", "🍔", "burger", 580, "Charbroiled beef patty with melted cheddar cheese on a sesame bun."),
        FoodPreset("Healthy Salad", "🥗", "salad", 290, "Large salad bowl containing spinach, cherry tomatoes, cucumbers, olives, and feta cheese."),
        FoodPreset("Chicken Rice", "🍗", "chicken", 490, "Tender shredded chicken breast over yellow jasmine rice side with steamed broccoli."),
        FoodPreset("Oatmeal Berries", "🥣", "oatmeal", 280, "Warm oatmeal bowl topped with raspberries, blueberries, and chia seeds.")
    )

    // Sync sliders on initialization
    LaunchedEffect(todayActivity?.steps) {
        if (todayActivity != null) {
            stepSliderValue = todayActivity!!.steps.toFloat()
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- HEADER TITLE ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hello, ${user?.name ?: "Champion"}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A) // Slate-900
                        )
                        Text(
                            text = "Calories constituent agent is active",
                            fontSize = 13.sp,
                            color = Color(0xFF2563EB) // Primary Blue
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEFF6FF)) // Blue-50
                            .border(1.dp, Color(0xFFDBEAFE), CircleShape), // Blue-100
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user?.loginType?.take(2)?.uppercase() ?: "CR",
                            color = Color(0xFF2563EB), // Blue-600
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // --- PROGRESS CALORIES CARD ---
            item {
                val dailyTarget = user?.dailyCalorieTarget ?: 2000
                val totalEaten = logs.sumOf { it.calories }
                val remaining = (dailyTarget - totalEaten).coerceAtLeast(0)
                val burnWorkout = todayActivity?.workoutCalories ?: 0
                val netRemaining = remaining + burnWorkout

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)), // Slate-200
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Custom Concentric Ring Progress Drawing
                        Box(
                            modifier = Modifier.size(110.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val percentage = (totalEaten.toFloat() / dailyTarget.toFloat()).coerceIn(0f, 1.2f)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Background circle
                                drawCircle(
                                    color = Color(0xFFF1F5F9), // Slate-100 background ring
                                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                )
                                // Progress Arc
                                drawArc(
                                    color = Color(0xFF2563EB), // Primary Blue progress arc
                                    startAngle = -90f,
                                    sweepAngle = percentage * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$totalEaten",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A) // Slate-900
                                )
                                Text(
                                    text = "eaten",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B) // Slate-500
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(24.dp))

                        // Stats Detail Block
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF2563EB)))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Target: ", fontSize = 13.sp, color = Color(0xFF64748B))
                                Text("$dailyTarget kcal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFF43F5E))) // Rose-500
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Workout Burn: ", fontSize = 13.sp, color = Color(0xFF64748B))
                                Text("+$burnWorkout kcal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF43F5E))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF10B981))) // Emerald-500
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Net Remaining: ", fontSize = 13.sp, color = Color(0xFF64748B))
                                Text("$netRemaining kcal", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                            }
                        }
                    }
                }
            }

            // --- TEXT ANALYSIS BOX ("What have we eaten?") ---
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "What have you eaten?",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0F172A) // Slate-900
                    )

                    OutlinedTextField(
                        value = eatenQuery,
                        onValueChange = { eatenQuery = it },
                        placeholder = { Text("e.g. Avocado sandwich with cold milk, or 2 chocolate chip cookies", color = Color(0xFF94A3B8)) }, // Slate-400
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (eatenQuery.isNotEmpty()) {
                                        viewModel.analyzeAndLogFood(eatenQuery)
                                        eatenQuery = ""
                                        focusManager.clearFocus()
                                    }
                                },
                                modifier = Modifier.testTag("analyze_text_button")
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send to AI", tint = Color(0xFF2563EB)) // Primary Blue
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            if (eatenQuery.isNotEmpty()) {
                                viewModel.analyzeAndLogFood(eatenQuery)
                                eatenQuery = ""
                                focusManager.clearFocus()
                            }
                        }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A), // Slate-900
                            unfocusedTextColor = Color(0xFF1E293B), // Slate-800
                            focusedBorderColor = Color(0xFF2563EB), // Primary Blue
                            unfocusedBorderColor = Color(0xFFCBD5E1) // Slate-300
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("eaten_textbox")
                    )
                }
            }

            // --- CLICK FOOD PRESETS TO SIMULATE CAMERA SCANNING ---
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Click to Snap & Scan Food Photo",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A) // Slate-900
                        )
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color(0xFF2563EB), // Primary Blue
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "Clicking a preset simulates pointing your camera at the plate and snapping a high-resolution photo for complete AI calorie analysis.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B) // Slate-500
                    )

                    // Grid Layout of Preset Foods
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        foodPresets.take(3).forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(76.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)) // Slate-200
                                    .clickable {
                                        selectedPresetForScan = preset
                                        isCameraActive = true
                                    }
                                    .testTag("preset_${preset.searchKey}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(preset.icon, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(preset.name, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B)) // Slate-800
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        foodPresets.drop(3).forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(76.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)) // Slate-200
                                    .clickable {
                                        selectedPresetForScan = preset
                                        isCameraActive = true
                                    }
                                    .testTag("preset_${preset.searchKey}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(preset.icon, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(preset.name, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B)) // Slate-800
                                }
                            }
                        }
                    }
                }
            }

            // --- LOADING AND SUCCESS CARDS FOR GEMINI FEEDBACK ---
            item {
                AnimatedVisibility(
                    visible = analysisState != FoodAnalysisState.Idle,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    when (val state = analysisState) {
                        is FoodAnalysisState.Loading -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)), // Blue-50
                                border = BorderStroke(1.dp, Color(0xFFDBEAFE)) // Blue-100
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(color = Color(0xFF2563EB), modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text("AI Agent Analyzing Eaten Food...", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B), fontSize = 14.sp)
                                        Text("Reading calorie constituents and organ benefits...", color = Color(0xFF64748B), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        is FoodAnalysisState.Success -> {
                            val food = state.food
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)), // Emerald-50
                                border = BorderStroke(1.dp, Color(0xFFD1FAE5)) // Emerald-100
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CheckCircle, "Success", tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(food.name, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 16.sp)
                                        }
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Close",
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier
                                                .clickable { viewModel.clearFoodAnalysis() }
                                                .size(20.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Macro table
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MacroBadge("Calories", "${food.calories} kcal", Color(0xFFEFF6FF), Color(0xFF2563EB), Modifier.weight(1f))
                                        MacroBadge("Protein", "${food.proteinG}g", Color(0xFFECFDF5), Color(0xFF10B981), Modifier.weight(1f))
                                        MacroBadge("Carbs", "${food.carbsG}g", Color(0xFFFFF7ED), Color(0xFFEA580C), Modifier.weight(1f))
                                        MacroBadge("Fat", "${food.fatG}g", Color(0xFFFDF2F8), Color(0xFFDB2777), Modifier.weight(1f))
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Organ benefits statement (Requirement 3: Organ beneficiary food)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White)
                                            .border(1.dp, Color(0xFFD1FAE5), RoundedCornerShape(10.dp))
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(Icons.Default.HealthAndSafety, "Organ Health", tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("Organ Beneficiary Impact:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF065F46))
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(food.organBenefits, fontSize = 12.sp, color = Color(0xFF1E293B))
                                        }
                                    }
                                }
                            }
                        }
                        is FoodAnalysisState.Error -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)), // Red-50
                                border = BorderStroke(1.dp, Color(0xFFFEE2E2)) // Red-100
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Error, null, tint = Color(0xFFEF4444))
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(state.message, color = Color(0xFF991B1B))
                                }
                            }
                        }
                        else -> {}
                    }
                }
            }

            // --- WATER, STEPS & WORKOUT TRACKERS (Requirements 4: deficits/gains) ---
            item {
                Text(
                    text = "Track Metrics & Deficits",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A) // Slate-900
                )
            }

            // Steps row
            item {
                val currentSteps = todayActivity?.steps ?: 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)), // Slate-200
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DirectionsWalk, null, tint = Color(0xFF2563EB)) // Primary Blue
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Steps Walked Today", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B)) // Slate-800
                            }
                            Text("$currentSteps / 10,000", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                        }

                        // Slider to adjust steps dynamically (Required for Deficits/Gains calculations)
                        Slider(
                            value = stepSliderValue,
                            onValueChange = {
                                stepSliderValue = it
                                viewModel.setSteps(it.toInt())
                            },
                            valueRange = 0f..15000f,
                            steps = 150,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF2563EB),
                                activeTrackColor = Color(0xFF2563EB),
                                inactiveTrackColor = Color(0xFFF1F5F9)
                            ),
                            modifier = Modifier.testTag("step_slider")
                        )

                        Text(
                            text = "Estimated Steps Deficit/Gain target: +/- ${(currentSteps * 0.04).toInt()} kcal burned",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B), // Slate-500
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }

            // Water tracker
            item {
                val waterMl = todayActivity?.waterIntakeMl ?: 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)), // Slate-200
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalDrink, null, tint = Color(0xFF0284C7)) // Sky-600
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Hydration Intake", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B))
                                Text("Daily Target: 2500 ml", fontSize = 12.sp, color = Color(0xFF64748B))
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("$waterMl ml", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF1F5F9)) // Slate-100 button strip
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable { viewModel.addWater(-250) }
                                        .testTag("sub_water_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Remove, "-", tint = Color(0xFF64748B))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable { viewModel.addWater(250) }
                                        .testTag("add_water_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, "+", tint = Color(0xFF2563EB))
                                }
                            }
                        }
                    }
                }
            }

            // Workout tracker
            item {
                val workoutMin = todayActivity?.workoutMinutes ?: 0
                val workoutCals = todayActivity?.workoutCalories ?: 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)), // Slate-200
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FitnessCenter, null, tint = Color(0xFFD946EF)) // Fuchsia-500
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Logged Exercise", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B))
                                Text("Burned: $workoutCals kcal", fontSize = 12.sp, color = Color(0xFF64748B))
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("$workoutMin mins", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD946EF))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF1F5F9)) // Slate-100 button strip
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable { viewModel.addWorkout(-15) }
                                        .testTag("sub_workout_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Remove, "-", tint = Color(0xFF64748B))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable { viewModel.addWorkout(15) }
                                        .testTag("add_workout_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, "+", tint = Color(0xFF2563EB))
                                }
                            }
                        }
                    }
                }
            }

            // --- LOGGED MEALS LIST ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Logged Meals",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0F172A) // Slate-900
                    )
                    if (logs.isNotEmpty()) {
                        Text(
                            text = "Clear All",
                            color = Color(0xFF64748B), // Slate-500
                            fontSize = 12.sp,
                            modifier = Modifier.clickable { scope.launch { viewModel.clearFoodAnalysis() } }
                        )
                    }
                }
            }

            if (logs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)), // Slate-200
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No food logged for today yet.\nType what you ate or scan a food photo to start!",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B), // Slate-500
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(logs) { food ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)), // Slate-200
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(food.name, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B), fontSize = 14.sp)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text("P: ${food.proteinG}g", fontSize = 11.sp, color = Color(0xFF10B981)) // Emerald
                                    Text("C: ${food.carbsG}g", fontSize = 11.sp, color = Color(0xFFEA580C)) // Orange
                                    Text("F: ${food.fatG}g", fontSize = 11.sp, color = Color(0xFFDB2777)) // Pink
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${food.calories} kcal", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB), fontSize = 14.sp) // Primary Blue
                                Spacer(modifier = Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color(0xFFEF4444).copy(alpha = 0.8f), // Red-500
                                    modifier = Modifier
                                        .clickable { viewModel.removeFoodLog(food.id) }
                                        .size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- CAMERA SCANNER OVERLAY ANIMATION (HIGH VISUAL POLISH) ---
        AnimatedVisibility(
            visible = isCameraActive,
            enter = fadeIn() + expandIn(),
            exit = fadeOut() + shrinkOut()
        ) {
            val preset = selectedPresetForScan
            if (preset != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        // Header simulated viewfinder
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SCANNING IN PROGRESS", color = Color(0xFF60A5FA), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            IconButton(onClick = { isCameraActive = false }) {
                                Icon(Icons.Default.Close, "Close Camera", tint = Color.White)
                            }
                        }

                        // Views camera scanner target frame
                        Box(
                            modifier = Modifier
                                .size(260.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(2.dp, Color(0xFF2563EB), RoundedCornerShape(24.dp)), // Primary Blue
                            contentAlignment = Alignment.Center
                        ) {
                            // Food item text representation (simulating visual recognition)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(preset.icon, fontSize = 90.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(preset.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }

                            // Dynamic translucent blue scanning bar animating up and down
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(Color(0xFF2563EB))
                                    .align(Alignment.Center)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "AI Image Recognition Analyzing Plate...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = preset.imageDescription,
                            fontSize = 12.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Progress Bar
                        LinearProgressIndicator(
                            progress = { scanProgress },
                            color = Color(0xFF2563EB),
                            trackColor = Color.White.copy(alpha = 0.1f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 40.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                        )

                        Text(
                            text = "${(scanProgress * 100).toInt()}% Read Completed",
                            fontSize = 11.sp,
                            color = Color(0xFF60A5FA),
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Trigger click scan trigger simulation
                        LaunchedEffect(isCameraActive) {
                            scanProgress = 0f
                            while (scanProgress < 1.0f) {
                                delay(20)
                                scanProgress += 0.015f
                            }
                            delay(300)
                            // Trigger analysis in viewmodel
                            viewModel.analyzeAndLogFood(preset.searchKey, filename = preset.name)
                            isCameraActive = false
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MacroBadge(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 10.sp, color = contentColor.copy(alpha = 0.8f))
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = contentColor)
        }
    }
}
