package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StaticCatalogs
import com.example.data.TrailEntity
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun ExploreScreen(
    trails: List<TrailEntity>,
    onOpenTrail: (String) -> Unit,
    onToggleFavorite: (TrailEntity) -> Unit,
    onStartNavForTrail: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("All Countries") }
    var selectedDifficulty by remember { mutableStateOf("All") }
    var selectedDistance by remember { mutableStateOf("Any") } // Any, < 5 km, 5–10 km, > 10 km
    var onlyFavorites by remember { mutableStateOf(false) }

    val filtered = remember(trails, query, selectedCountry, selectedDifficulty, selectedDistance, onlyFavorites) {
        trails.filter { t ->
            val country = StaticCatalogs.countryForState(t.state)
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() || t.name.lowercase().contains(q) ||
                t.location.lowercase().contains(q) || t.state.lowercase().contains(q) ||
                country.lowercase().contains(q)
            val matchesCountry = selectedCountry == "All Countries" || country == selectedCountry
            val matchesDiff = selectedDifficulty == "All" || t.difficulty == selectedDifficulty
            val matchesDist = when (selectedDistance) {
                "< 5 km" -> t.distanceKm < 5.0
                "5–10 km" -> t.distanceKm in 5.0..10.0
                "> 10 km" -> t.distanceKm > 10.0
                else -> true
            }
            val matchesFav = !onlyFavorites || t.isFavorite
            matchesQuery && matchesCountry && matchesDiff && matchesDist && matchesFav
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Explore Trails", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "${filtered.size} maps across Malaysia & ASEAN",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = { onlyFavorites = !onlyFavorites },
                        label = { Text("Saved") },
                        leadingIcon = {
                            Icon(
                                if (onlyFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search Kinabalu, Rinjani, Fansipan, Pulag...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("explore_search_input")
                )
            }
        }

        // Country Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StaticCatalogs.countries) { country ->
                    val label = if (country == "All Countries") country else "${StaticCatalogs.flagForCountry(country)} $country"
                    FilterChip(
                        selected = selectedCountry == country,
                        onClick = { selectedCountry = country },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // Difficulty & Distance Filters
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StaticCatalogs.difficulties) { diff ->
                    FilterChip(
                        selected = selectedDifficulty == diff,
                        onClick = { selectedDifficulty = diff },
                        label = { Text(diff) }
                    )
                }
                items(listOf("Any", "< 5 km", "5–10 km", "> 10 km")) { dist ->
                    AssistChip(
                        onClick = { selectedDistance = dist },
                        label = { Text(dist) },
                        colors = if (selectedDistance == dist) {
                            AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else AssistChipDefaults.assistChipColors()
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (filtered.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.SearchOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("No trails match those filters", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = {
                        query = ""
                        selectedCountry = "All Countries"
                        selectedDifficulty = "All"
                        selectedDistance = "Any"
                        onlyFavorites = false
                    }) {
                        Text("Reset Filters")
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { trail ->
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 7.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenTrail(trail.id) }
                        .testTag("explore_trail_${trail.id}"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth().height(152.dp)) {
                            ScenicTrailArtwork(theme = trail.artworkTheme, modifier = Modifier.fillMaxSize())
                            Row(
                                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OnImageDifficultyBadge(trail.difficulty)
                                if (trail.isOfflineSaved) {
                                    Surface(color = Color.Black.copy(alpha = 0.55f), shape = RoundedCornerShape(50)) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.CloudDone, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(12.dp))
                                            Text("Offline", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                            IconButton(
                                onClick = { onToggleFavorite(trail) },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Icon(
                                    if (trail.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Toggle favourite",
                                    tint = if (trail.isFavorite) Color(0xFFFF6B6B) else Color.White
                                )
                            }
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
                            ) {
                                Text(
                                    text = trail.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Place, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(14.dp))
                                    val country = StaticCatalogs.countryForState(trail.state)
                                    val locLabel = if (country == trail.state) {
                                        "${StaticCatalogs.flagForCountry(country)} ${trail.location}, $country"
                                    } else {
                                        "${StaticCatalogs.flagForCountry(country)} ${trail.location}, ${trail.state}"
                                    }
                                    Text(
                                        text = locLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = trail.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    LabelStat(Icons.Default.Route, "${trail.distanceKm} km")
                                    LabelStat(Icons.Default.Schedule, formatMinutes(trail.durationMinutes))
                                    LabelStat(Icons.Default.Landscape, "${trail.elevationM}m")
                                }
                                RatingChip(trail.rating)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onOpenTrail(trail.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("View Details")
                                }
                                Button(
                                    onClick = { onStartNavForTrail(trail.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Navigate")
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SimulationNoticeBanner(
                text = "Trail distances, permits, and ratings are demonstration values—always verify current forestry department rules before hiking.",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun LabelStat(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
        Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold))
    }
}
