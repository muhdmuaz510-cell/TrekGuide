package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HikingSessionEntity
import com.example.ui.HikeStats
import com.example.ui.components.MetricPillTile
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatDurationSeconds
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun PerformanceScreen(
    stats: HikeStats,
    sessions: List<HikingSessionEntity>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val orderedSessions = sessions.sortedBy { it.dateMillis }
    val distanceSeries = orderedSessions.takeLast(6).map { it.distanceKm.toFloat() }
    val elevSeries = orderedSessions.takeLast(6).map { it.elevationGainM.toFloat() }
    val labels = orderedSessions.takeLast(6).map { it.trailName.take(6) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "My Performance",
            subtitle = "Hiking analytics & graphical insights",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricPillTile("Sessions", "${stats.totalHikes}", Icons.Default.DirectionsWalk, ForestGreen, Modifier.weight(1f))
                    MetricPillTile("Distance", String.format(Locale.US, "%.1f km", stats.totalDistanceKm), Icons.Default.Route, NatureGreen, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricPillTile("Elevation Gain", "${stats.totalElevationM}m", Icons.Default.Landscape, InfoTeal, Modifier.weight(1f))
                    MetricPillTile("Hiking Time", formatDurationSeconds(stats.totalDurationSeconds), Icons.Default.Timer, WarningAmber, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricPillTile("Avg Speed", String.format(Locale.US, "%.1f km/h", stats.avgSpeedKmh), Icons.Default.Speed, ForestGreenDeep, Modifier.weight(1f))
                    MetricPillTile("Highest Gain", "${stats.highestElevationM}m", Icons.Default.Flag, SummitGold, Modifier.weight(1f))
                }
            }

            // Distance Bar Chart
            item {
                ChartCard("Session Distance (km)", "Recent recorded hikes") {
                    if (distanceSeries.isEmpty()) {
                        Text("Log a hike to unlock your distance chart!", style = MaterialTheme.typography.bodySmall)
                    } else {
                        DistanceBarChart(values = distanceSeries, modifier = Modifier.fillMaxWidth().height(160.dp))
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            labels.forEach { lbl ->
                                Text(lbl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Elevation Progress Area Chart
            item {
                ChartCard("Elevation Progress (m)", "Climb intensity over recent trails") {
                    if (elevSeries.isEmpty()) {
                        Text("Complete hikes to visualize your elevation trend.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        ElevationAreaChart(values = elevSeries, modifier = Modifier.fillMaxWidth().height(170.dp))
                    }
                }
            }

            // Monthly Frequency Overview (Dark Forest Card)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ForestGreenDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("MONTHLY HIKING FREQUENCY", style = MaterialTheme.typography.labelSmall, color = LimeAccent)
                        Text("${stats.totalHikes} Sessions Logged", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        val pace = when {
                            stats.totalHikes >= 6 -> "Consistent Explorer — You average over 1 hike every 10 days."
                            stats.totalHikes >= 3 -> "Building Momentum — Great steady trail consistency."
                            else -> "Just Getting Started — Complete another hike this weekend!"
                        }
                        Text(pace, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                        val progressValues = listOf(0.4f, 0.7f, 0.55f, 0.9f, 0.65f, 1.0f)
                        Row(
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            listOf("Jul", "Aug", "Sep", "Oct", "Nov", "Dec").zip(progressValues).forEach { (m, p) ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height((p * 30).dp)
                                            .background(LimeAccent, RoundedCornerShape(6.dp))
                                    )
                                    Text(m, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(36.dp).navigationBarsPadding()) }
        }
    }
}

@Composable
private fun ChartCard(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            content()
        }
    }
}

@Composable
private fun DistanceBarChart(values: List<Float>, modifier: Modifier = Modifier) {
    val barColor = MaterialTheme.colorScheme.primary
    val accent = LimeAccent
    Canvas(modifier = modifier) {
        val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
        val count = values.size
        val slot = size.width / count
        val barWidth = slot * 0.54f
        values.forEachIndexed { idx, v ->
            val ratio = (v / maxVal).coerceIn(0.08f, 1f)
            val bh = size.height * 0.85f * ratio
            val x = idx * slot + (slot - barWidth) / 2f
            val y = size.height - bh
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(accent, barColor), startY = y, endY = size.height),
                topLeft = Offset(x, y),
                size = Size(barWidth, bh),
                cornerRadius = CornerRadius(14f, 14f)
            )
        }
    }
}

@Composable
private fun ElevationAreaChart(values: List<Float>, modifier: Modifier = Modifier) {
    val strokeColor = ForestGreen
    val fillTop = LimeAccent.copy(alpha = 0.55f)
    val fillBottom = ForestGreen.copy(alpha = 0.05f)
    Canvas(modifier = modifier) {
        if (values.size == 1) {
            drawCircle(color = strokeColor, radius = 10f, center = Offset(size.width / 2f, size.height / 2f))
            return@Canvas
        }
        val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
        val stepX = size.width / (values.size - 1)
        val pts = values.mapIndexed { i, v ->
            val ratio = (v / maxVal).coerceIn(0.08f, 1f)
            Offset(i * stepX, size.height - (size.height * 0.82f * ratio))
        }
        val line = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            for (i in 1 until pts.size) {
                val prev = pts[i - 1]
                val curr = pts[i]
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }
        val area = Path().apply {
            addPath(line)
            lineTo(pts.last().x, size.height)
            lineTo(pts.first().x, size.height)
            close()
        }
        drawPath(area, brush = Brush.verticalGradient(listOf(fillTop, fillBottom)))
        drawPath(line, color = strokeColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
        pts.forEach { p ->
            drawCircle(color = Color.White, radius = 9f, center = p)
            drawCircle(color = strokeColor, radius = 5.5f, center = p)
        }
    }
}
