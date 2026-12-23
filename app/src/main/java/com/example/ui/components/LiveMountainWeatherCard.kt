package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LiveMountainWeatherCard(
    selectedPeak: MountainPeakPreset,
    weatherState: MountainWeatherUiState,
    onSelectPeak: (MountainPeakPreset) -> Unit,
    onRefresh: () -> Unit,
    onOpenSafety: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .testTag("live_weather_card"),
        shape = RoundedCornerShape(24.dp),
        color = ForestGreenDeep
    ) {
        Box(
            modifier = Modifier.background(
                Brush.linearGradient(listOf(ForestGreen, ForestGreenDeep))
            )
        ) {
            TopographicBackgroundOverlay(modifier = Modifier.matchParentSize())

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Live indicator + title + Refresh button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(LimeAccent)
                        )
                        Column {
                            Text(
                                text = "LIVE MOUNTAIN WEATHER",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = LimeAccent
                            )
                            Text(
                                text = "${selectedPeak.flag} ${selectedPeak.name} • ${selectedPeak.elevationM}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("weather_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh live mountain weather",
                            tint = LimeAccent
                        )
                    }
                }

                // Southeast Asian Peak Picker Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(MountainWeatherClient.seaMountainPresets, key = { it.id }) { peak ->
                        val active = peak.id == selectedPeak.id
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectPeak(peak) }
                                .testTag("weather_peak_${peak.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) LimeAccent else Color.White.copy(alpha = 0.14f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (active) LimeAccent else Color.White.copy(alpha = 0.22f)
                                )
                            ) {
                                Text(
                                    text = "${peak.flag} ${peak.shortName}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (active) ForestGreenDeep else Color.White,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // Main Forecast Body
                when (weatherState) {
                    MountainWeatherUiState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 22.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = LimeAccent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Fetching live conditions for ${selectedPeak.name}...",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }

                    is MountainWeatherUiState.Error -> {
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.CloudOff, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = weatherState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
                                TextButton(
                                    onClick = onRefresh,
                                    colors = ButtonDefaults.textButtonColors(contentColor = LimeAccent),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Retry", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    is MountainWeatherUiState.Success -> {
                        val d = weatherState.data
                        val weatherIcon = wmoIcon(d.weatherCode)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${d.tempC.roundToInt()}°C",
                                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = d.conditionLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White.copy(alpha = 0.92f),
                                        modifier = Modifier.padding(bottom = 6.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${d.peak.country} • Updated ${d.updatedTime} local • Open-Meteo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(LimeAccent.copy(alpha = 0.18f))
                                    .border(1.dp, LimeAccent.copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = weatherIcon,
                                    contentDescription = d.conditionLabel,
                                    tint = LimeAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        // Real-time Wind, Rain, Humidity metric tiles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WeatherGlassMetric(
                                label = "Wind",
                                value = String.format(Locale.US, "%.0f km/h", d.windKmh),
                                icon = Icons.Default.Air,
                                modifier = Modifier.weight(1f)
                            )
                            WeatherGlassMetric(
                                label = "Rain Prob",
                                value = "${d.rainProbPct}%",
                                icon = Icons.Default.WaterDrop,
                                modifier = Modifier.weight(1f)
                            )
                            WeatherGlassMetric(
                                label = "Humidity",
                                value = "${d.humidityPct}%",
                                icon = Icons.Default.Opacity,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // 6-hour rain probability strip
                        if (d.nextHours.isNotEmpty()) {
                            Surface(
                                color = Color.White.copy(alpha = 0.09f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "6-HOUR RAIN FORECAST",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                        Text(
                                            text = "Peak ${d.next6hPeakRainPct}%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = LimeAccent
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        d.nextHours.forEach { pt ->
                                            val barColor = when {
                                                pt.rainProbPct >= 70 -> Color(0xFFFF8A80)
                                                pt.rainProbPct >= 40 -> Color(0xFFFFD54F)
                                                else -> LimeAccent
                                            }
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = "${pt.rainProbPct}%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.9f)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .width(18.dp)
                                                        .height(34.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(Color.White.copy(alpha = 0.14f)),
                                                    contentAlignment = Alignment.BottomCenter
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(((pt.rainProbPct.coerceAtLeast(8) / 100f) * 34f).dp)
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(barColor)
                                                    )
                                                }
                                                Text(
                                                    text = pt.hourLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.72f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Hiking Safety Advisory
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenSafety() }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (d.weatherCode >= 95 || d.next6hPeakRainPct >= 70) Icons.Default.WarningAmber else Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = LimeAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = d.advisory,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.94f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherGlassMetric(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.11f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(icon, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(14.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

private fun wmoIcon(code: Int): ImageVector = when {
    code == 0 || code == 1 -> Icons.Default.WbSunny
    code == 2 -> Icons.Default.WbCloudy
    code == 3 || code == 45 || code == 48 -> Icons.Default.Cloud
    code in 51..67 || code in 80..82 -> Icons.Default.Grain
    code in 71..77 || code in 85..86 -> Icons.Default.AcUnit
    code >= 95 -> Icons.Default.Thunderstorm
    else -> Icons.Default.WbCloudy
}
