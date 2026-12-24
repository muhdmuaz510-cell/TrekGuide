package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.StaticCatalogs
import com.example.data.TrailEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun TrailDetailScreen(
    trail: TrailEntity?,
    checkedItems: Set<String>,
    onToggleChecklistItem: (trailId: String, item: String) -> Unit,
    onBack: () -> Unit,
    onToggleFavorite: (TrailEntity) -> Unit,
    onToggleOffline: (TrailEntity) -> Unit,
    onStartNavigation: (String) -> Unit,
    onBookGuide: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    if (trail == null) {
        Column(Modifier.fillMaxSize()) {
            SubScreenTopBar(title = "Trail Details", onBack = onBack)
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Trail not found.")
            }
        }
        return
    }

    val mapSpec = remember(trail.id) { com.example.data.TrailMapCatalog.forTrail(trail.id) }
    val checklistItems = remember(trail.equipmentCsv) {
        val base = trail.equipmentCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val essentials = listOf("2L Water & electrolytes", "First-aid kit & whistle", "Offline map saved", "Trash bag (Leave No Trace)")
        (base + essentials).distinctBy { it.lowercase() }
    }
    val packedCount = checklistItems.count { it in checkedItems }
    val progress = if (checklistItems.isNotEmpty()) packedCount.toFloat() / checklistItems.size.toFloat() else 0f

    Scaffold(
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBookGuide,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Find Guide")
                    }
                    Button(
                        onClick = { onStartNavigation(trail.id) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.3f).height(50.dp).testTag("trail_detail_plan_button")
                    ) {
                        Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Plan & Navigate")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(bottom = padding.calculateBottomPadding() + 16.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(265.dp)) {
                ScenicTrailArtwork(theme = trail.artworkTheme, modifier = Modifier.fillMaxSize())
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FilledIconButton(
                        onClick = onBack,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Black.copy(alpha = 0.45f), contentColor = Color.White)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledIconButton(
                            onClick = { onToggleOffline(trail) },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Black.copy(alpha = 0.45f), contentColor = if (trail.isOfflineSaved) LimeAccent else Color.White)
                        ) {
                            Icon(
                                if (trail.isOfflineSaved) Icons.Default.CloudDone else Icons.Default.CloudDownload,
                                contentDescription = "Save offline map"
                            )
                        }
                        FilledIconButton(
                            onClick = { onToggleFavorite(trail) },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Black.copy(alpha = 0.45f), contentColor = if (trail.isFavorite) Color(0xFFFF6B6B) else Color.White)
                        ) {
                            Icon(
                                if (trail.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favourite trail"
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.BottomStart).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OnImageDifficultyBadge(trail.difficulty)
                        RatingChip(trail.rating)
                    }
                    Text(trail.name, style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(16.dp))
                        val country = StaticCatalogs.countryForState(trail.state)
                        val placeLabel = if (country == trail.state) "${StaticCatalogs.flagForCountry(country)} ${trail.location}, $country" else "${StaticCatalogs.flagForCountry(country)} ${trail.location}, ${trail.state}"
                        Text(placeLabel, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Quick Stats Grid
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricPillTile("Distance", "${trail.distanceKm} km", Icons.Default.Route, ForestGreen, Modifier.weight(1f))
                    MetricPillTile("Est. Time", formatMinutes(trail.durationMinutes), Icons.Default.Schedule, NatureGreen, Modifier.weight(1f))
                    MetricPillTile("Elevation", "${trail.elevationM}m", Icons.Default.Landscape, InfoTeal, Modifier.weight(1f))
                }

                // Elevation Profile Chart
                ElevationProfileCard(
                    trail = trail,
                    mapSpec = mapSpec
                )

                // GPS Coordinates + Offline Status
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Trailhead GPS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                StaticCatalogs.formatCoordinates(trail.startLat, trail.startLng),
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Medium)
                            )
                        }
                        TextButton(onClick = { onToggleOffline(trail) }) {
                            Icon(
                                if (trail.isOfflineSaved) Icons.Default.CheckCircle else Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (trail.isOfflineSaved) "Saved Offline" else "Save Map (${trail.offlineSizeMb} MB)")
                        }
                    }
                }

                OutlinedButton(
                    onClick = { openInGoogleMaps(context, trail.startLat, trail.startLng, trail.name) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("detail_open_google_maps")
                ) {
                    Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Directions in Google Maps")
                }

                InfoSectionCard("About This Trail", Icons.Default.MenuBook) {
                    Text(trail.description, style = MaterialTheme.typography.bodyMedium)
                }

                // Interactive Packing Checklist (persisted locally)
                InfoSectionCard("Packing Checklist ($packedCount / ${checklistItems.size})", Icons.Default.Backpack) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = ForestGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        checklistItems.forEach { item ->
                            val isChecked = item in checkedItems
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable { onToggleChecklistItem(trail.id, item) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { onToggleChecklistItem(trail.id, item) }
                                )
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isChecked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    textDecoration = if (isChecked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                )
                            }
                        }
                    }
                }

                InfoSectionCard("Permit Requirements", Icons.Default.Badge) {
                    Text(trail.permitInfo, style = MaterialTheme.typography.bodyMedium)
                }

                InfoSectionCard("Safety Precautions", Icons.Default.HealthAndSafety) {
                    Text(trail.safetyNotes, style = MaterialTheme.typography.bodyMedium)
                }

                InfoSectionCard("Best Visiting Period", Icons.Default.WbSunny) {
                    Text(trail.bestPeriod, style = MaterialTheme.typography.bodyMedium)
                }

                SimulationNoticeBanner(
                    text = "Confirm permit fees, gate hours, and weather advisories with local forestry authorities prior to arrival."
                )
            }
        }
    }
}

@Composable
private fun InfoSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            content()
        }
    }
}
