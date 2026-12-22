package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HikingSessionEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun HistoryScreen(
    sessions: List<HikingSessionEntity>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedSession by remember { mutableStateOf<HikingSessionEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Hiking History",
            subtitle = "${sessions.size} recorded sessions",
            onBack = onBack
        )

        if (sessions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("No completed hikes recorded yet.", style = MaterialTheme.typography.titleMedium)
                    Text("Start a hike from the Navigate tab to save your first log.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sessions, key = { it.id }) { session ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { selectedSession = session },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(session.trailName, style = MaterialTheme.typography.titleMedium)
                                    Text(formatDate(session.dateMillis), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                DifficultyBadge(session.difficulty)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(String.format(Locale.US, "%.1f km", session.distanceKm), style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                                Text(formatDurationSeconds(session.durationSeconds), style = MaterialTheme.typography.labelLarge)
                                Text("+${session.elevationGainM}m", style = MaterialTheme.typography.labelLarge, color = InfoTeal)
                                Text(String.format(Locale.US, "%.1f km/h", session.avgSpeedKmh), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(session.checkpointsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
                item { Spacer(Modifier.height(36.dp).navigationBarsPadding()) }
            }
        }
    }

    selectedSession?.let { s ->
        AlertDialog(
            onDismissRequest = { selectedSession = null },
            title = { Text(s.trailName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(formatDate(s.dateMillis), style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                    Text(
                        String.format(
                            Locale.US,
                            "Distance: %.2f km\nDuration: %s\nElevation Gain: %dm\nAvg Speed: %.1f km/h\nDifficulty: %s",
                            s.distanceKm, formatDurationSeconds(s.durationSeconds), s.elevationGainM, s.avgSpeedKmh, s.difficulty
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    HorizontalDivider()
                    Text("Route Checkpoints", style = MaterialTheme.typography.labelLarge)
                    Text(s.checkpointsSummary, style = MaterialTheme.typography.bodySmall)
                    if (s.notes.isNotBlank()) {
                        Text("Notes", style = MaterialTheme.typography.labelLarge)
                        Text(s.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedSession = null }) { Text("Close") }
            }
        )
    }
}
