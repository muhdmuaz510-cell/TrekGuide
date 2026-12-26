package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiTrailRecommendation
import com.example.data.GuideEntity
import com.example.data.SavedPlanEntity
import com.example.data.StaticCatalogs
import com.example.data.TrailEntity
import com.example.ui.PlannerAiUiState
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun PlannerScreen(
    plannerUiState: PlannerAiUiState,
    recommendations: List<AiTrailRecommendation>,
    savedPlans: List<SavedPlanEntity>,
    guides: List<GuideEntity>,
    defaultHikerName: String,
    onBack: () -> Unit,
    onGenerate: (fitness: String, exp: String, diff: String, hours: Int, state: String, distKm: Int, objective: String) -> Unit,
    onSavePlan: (fitness: String, exp: String, diff: String, hours: Int, state: String, distKm: Int, objective: String) -> Unit,
    onDeletePlan: (Int) -> Unit,
    onOpenTrail: (String) -> Unit,
    onBookGuide: (GuideEntity, String, Long, Int, String) -> Unit,
    onViewBookings: () -> Unit
) {
    BackHandler(onBack = onBack)

    var fitness by remember { mutableStateOf("Beginner") }
    var experience by remember { mutableStateOf("Occasional hiker") }
    var difficulty by remember { mutableStateOf("All") }
    var availableHours by remember { mutableFloatStateOf(3f) }
    var preferredState by remember { mutableStateOf("All Regions") }
    var preferredDistance by remember { mutableFloatStateOf(5f) }
    var objective by remember { mutableStateOf("Sunrise Views") }
    var bookingTrail by remember { mutableStateOf<TrailEntity?>(null) }

    val isLoading = plannerUiState is PlannerAiUiState.Loading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "AI Trek Planner",
            subtitle = "Live Gemini route recommendations",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NatureGreenContainer.copy(alpha = 0.7f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        Text(
                            "Powered by live Gemini AI. Ranks all 22 Southeast Asian trails with personalized gear lists and safety notes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestGreenDeep
                        )
                    }
                }
            }

            // Preferences Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Your Hiking Preferences", style = MaterialTheme.typography.titleMedium)

                        ChipSelector("Fitness Level", listOf("Beginner", "Intermediate", "Advanced"), fitness) { fitness = it }
                        ChipSelector(
                            "Hiking Experience",
                            listOf("First-time hiker", "Occasional hiker", "Regular hiker", "Experienced climber"),
                            experience
                        ) { experience = it }
                        ChipSelector("Preferred Difficulty", StaticCatalogs.difficulties, difficulty) { difficulty = it }
                        ChipSelector("Preferred State / Country", StaticCatalogs.allRegions, preferredState) { preferredState = it }
                        ChipSelector(
                            "Hiking Objective",
                            listOf("Sunrise Views", "Nature & Eco", "Fitness Climb", "Summit Challenge"),
                            objective
                        ) { objective = it }

                        Column {
                            Text(
                                "Available Time: ${availableHours.roundToInt()} hours",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Slider(
                                value = availableHours,
                                onValueChange = { availableHours = it },
                                valueRange = 1f..14f,
                                steps = 12
                            )
                        }
                        Column {
                            Text(
                                "Preferred Distance: ${preferredDistance.roundToInt()} km",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Slider(
                                value = preferredDistance,
                                onValueChange = { preferredDistance = it },
                                valueRange = 2f..18f,
                                steps = 15
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    onGenerate(
                                        fitness, experience, difficulty, availableHours.roundToInt(),
                                        preferredState, preferredDistance.roundToInt(), objective
                                    )
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1.3f).height(50.dp).testTag("planner_generate_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Planning...")
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Plan with AI")
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    onSavePlan(
                                        fitness, experience, difficulty, availableHours.roundToInt(),
                                        preferredState, preferredDistance.roundToInt(), objective
                                    )
                                },
                                enabled = recommendations.isNotEmpty() && !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(50.dp).testTag("planner_save_button")
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save Plan")
                            }
                        }
                    }
                }
            }

            if (plannerUiState is PlannerAiUiState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SafetyRedContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SafetyRed.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = SafetyRed)
                                Text("AI Planner Unavailable", style = MaterialTheme.typography.titleSmall, color = SafetyRed)
                            }
                            Text(plannerUiState.message, style = MaterialTheme.typography.bodySmall, color = CharcoalText)
                            Button(
                                onClick = {
                                    onGenerate(
                                        fitness, experience, difficulty, availableHours.roundToInt(),
                                        preferredState, preferredDistance.roundToInt(), objective
                                    )
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }

            if (recommendations.isNotEmpty()) {
                item {
                    Text("Gemini Recommended Trails", style = MaterialTheme.typography.titleLarge)
                }
                items(recommendations, key = { it.trail.id }) { rec ->
                    val isMountain = remember(rec.trail.id, rec.trail.name) {
                        StaticCatalogs.isMountainTrail(rec.trail.id, rec.trail.name)
                    }
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ForestGreen.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(124.dp)) {
                                ScenicTrailArtwork(theme = rec.trail.artworkTheme, modifier = Modifier.fillMaxSize())
                                Surface(
                                    color = if (isMountain) ForestGreenDeep.copy(alpha = 0.9f) else Color.Black.copy(alpha = 0.58f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                                ) {
                                    Text(
                                        if (isMountain) "Guide Required" else "Hill • Self-guided",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isMountain) LimeAccent else Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = LimeAccent,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                                ) {
                                    Text(
                                        "${rec.matchScore}% AI Match",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ForestGreenDeep,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                                    val c = StaticCatalogs.countryForState(rec.trail.state)
                                    Text(rec.trail.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text(
                                        "${StaticCatalogs.flagForCountry(c)} ${rec.trail.difficulty} • ${rec.trail.distanceKm} km • ${formatMinutes(rec.trail.durationMinutes)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LimeAccent
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(rec.reason, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "Gear: ${rec.equipment.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Safety: ${rec.safetyAdvice}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarningAmber
                                )
                                if (isMountain) {
                                    Button(
                                        onClick = { bookingTrail = rec.trail },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("planner_book_mountain_${rec.trail.id}")
                                    ) {
                                        Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Book Mountain Guide")
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenTrail(rec.trail.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    ) {
                                        Text("View Trail Details")
                                    }
                                } else {
                                    Button(
                                        onClick = { onOpenTrail(rec.trail.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    ) {
                                        Text("View Trail Details")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (savedPlans.isNotEmpty()) {
                item {
                    Text("Saved Plans", style = MaterialTheme.typography.titleLarge)
                }
                items(savedPlans, key = { it.id }) { plan ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${plan.objective} • ${plan.fitnessLevel}", style = MaterialTheme.typography.titleSmall)
                                Text(plan.summaryNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatDate(plan.createdAtMillis), style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                            }
                            IconButton(onClick = { onDeletePlan(plan.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete plan")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(36.dp).navigationBarsPadding()) }
        }
    }

    bookingTrail?.let { trail ->
        MountainBookingDialog(
            trail = trail,
            guides = guides,
            defaultHikerName = defaultHikerName,
            onDismiss = { bookingTrail = null },
            onCompleteBooking = onBookGuide,
            onViewBookings = onViewBookings
        )
    }
}

@Composable
private fun ChipSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { opt ->
                FilterChip(
                    selected = selected == opt,
                    onClick = { onSelect(opt) },
                    label = { Text(opt) }
                )
            }
        }
    }
}
