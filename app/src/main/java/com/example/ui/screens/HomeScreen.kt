package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import com.example.ui.HikeStats
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale

private data class QuickActionItem(
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val route: String
)

@Composable
fun HomeScreen(
    user: UserEntity,
    stats: HikeStats,
    trails: List<TrailEntity>,
    bookings: List<BookingEntity>,
    unreadNotifications: Int,
    onNavigate: (String) -> Unit,
    onOpenTrail: (String) -> Unit,
    onToggleFavorite: (TrailEntity) -> Unit
) {
    val firstName = user.fullName.substringBefore(" ")
    val upcomingBooking = bookings.firstOrNull { it.status == "Confirmed" || it.status == "Pending" }
    val recommendedTrails = trails.filter {
        when (user.fitnessLevel) {
            "Beginner" -> it.difficulty == "Easy"
            "Advanced" -> it.difficulty in listOf("Difficult", "Extreme", "Moderate")
            else -> it.difficulty in listOf("Easy", "Moderate")
        }
    }.ifEmpty { trails }.take(5)

    val quickActions = listOf(
        QuickActionItem("Explore\nTrails", Icons.Default.Terrain, ForestGreen, "explore"),
        QuickActionItem("Start\nNavigation", Icons.Default.Navigation, NatureGreen, "navigation"),
        QuickActionItem("AR\nExplorer", Icons.Default.CameraAlt, InfoTeal, "ar_explorer"),
        QuickActionItem("Safety\nBeacon", Icons.Default.Sos, SafetyRed, "safety"),
        QuickActionItem("Local\nGuides", Icons.Default.Groups, WarningAmber, "guides"),
        QuickActionItem("Hiking\nHistory", Icons.Default.History, ForestGreenDeep, "history")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Greeting Header + Notification Bell
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrekGuideEmblem(modifier = Modifier.size(28.dp))
                        Text(
                            text = "TrekGuide",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        PlanBadge(planKey = user.membershipPlan)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Welcome back, $firstName!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Know Your Route, Own the Climb.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box {
                    IconButton(
                        onClick = { onNavigate("notifications") },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .testTag("home_notifications_button")
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Open notifications",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (unreadNotifications > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(SafetyRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = unreadNotifications.coerceAtMost(9).toString(),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // Hero Banner: "Your Next Adventure Awaits!"
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(214.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .clickable { onNavigate("planner") }
                    .testTag("home_hero_card")
            ) {
                ScenicTrailArtwork(theme = "broga", modifier = Modifier.fillMaxSize())
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = LimeAccent,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Eco, contentDescription = null, tint = ForestGreenDeep, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${user.ecoPoints} Eco Points • ${StaticCatalogs.levelForPoints(user.ecoPoints).name}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ForestGreenDeep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Your Next Adventure\nAwaits!",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onNavigate("planner") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LimeAccent,
                                    contentColor = ForestGreenDeep
                                ),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("home_plan_trek_button")
                            ) {
                                Text("PLAN YOUR TREK", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            OutlinedButton(
                                onClick = { onNavigate("safety") },
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("SOS", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        // Quick Actions (3x2 grid)
        item {
            SectionHeader(
                title = "Quick Actions",
                actionLabel = "AI Planner",
                onActionClick = { onNavigate("planner") },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                quickActions.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onNavigate(item.route) }
                                    .testTag("quick_action_${item.route}"),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(item.tint.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(item.icon, contentDescription = item.label, tint = item.tint, modifier = Modifier.size(22.dp))
                                    }
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        lineHeight = MaterialTheme.typography.labelMedium.lineHeight,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            // Always-Free Muslim Prayer Times & Qibla shortcut
            val quickPrayer = PrayerQiblaCalculator.calculateSchedule("Kuala Lumpur", 3.0956, 101.6562)
            Surface(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onNavigate("prayer_qibla") }
                    .testTag("home_prayer_qibla_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                border = androidx.compose.foundation.BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Mosque, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(22.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Prayer & Qibla",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Surface(color = ForestGreen, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "FREE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = LimeAccent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Next: ${quickPrayer.nextPrayer?.nameMalay} ${quickPrayer.nextPrayer?.formattedTime} • Qibla ${quickPrayer.qiblaBearingDeg.toInt()}° WNW",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open Prayer & Qibla", tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.height(22.dp))
        }

        // Upcoming Trek Card
        item {
            SectionHeader(
                title = "Upcoming Trek",
                actionLabel = "Guides",
                onActionClick = { onNavigate("guides") },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
            if (upcomingBooking != null) {
                val matchedTrail = trails.firstOrNull { it.name.equals(upcomingBooking.trailName, true) }
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            if (matchedTrail != null) onOpenTrail(matchedTrail.id) else onNavigate("guides")
                        },
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            ScenicTrailArtwork(
                                theme = matchedTrail?.artworkTheme ?: "mossy",
                                modifier = Modifier.fillMaxSize(),
                                showBottomScrim = false
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = upcomingBooking.trailName,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    color = if (upcomingBooking.status == "Confirmed") NatureGreenContainer else WarningAmberContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = upcomingBooking.status,
                                        color = if (upcomingBooking.status == "Confirmed") ForestGreen else WarningAmber,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${formatDate(upcomingBooking.trekDateMillis)} • Guide: ${upcomingBooking.guideName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (matchedTrail != null) {
                                    DifficultyBadge(difficulty = matchedTrail.difficulty)
                                    Text(
                                        text = "${matchedTrail.distanceKm} km • ${formatMinutes(matchedTrail.durationMinutes)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigate("guides") },
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("No upcoming treks booked yet. Tap to browse local guides.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
        }

        // Hiking Statistics Strip
        item {
            SectionHeader(
                title = "Hiking Statistics",
                actionLabel = "Analytics",
                onActionClick = { onNavigate("performance") },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPillTile("Total Hikes", "${stats.totalHikes}", Icons.Default.DirectionsWalk, ForestGreen, Modifier.weight(1f))
                MetricPillTile("Distance", String.format(Locale.US, "%.1f km", stats.totalDistanceKm), Icons.Default.Route, NatureGreen, Modifier.weight(1f))
                MetricPillTile("Elevation", "${stats.totalElevationM}m", Icons.Default.Landscape, InfoTeal, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPillTile("Hiking Time", formatDurationSeconds(stats.totalDurationSeconds), Icons.Default.Timer, WarningAmber, Modifier.weight(1f))
                MetricPillTile("Highest Peak", "${stats.highestElevationM}m", Icons.Default.Flag, SummitGold, Modifier.weight(1f))
            }
            Spacer(Modifier.height(22.dp))
        }

        // Recommended Trails Carousel
        item {
            SectionHeader(
                title = "Recommended For You",
                actionLabel = "See All",
                onActionClick = { onNavigate("explore") },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(recommendedTrails, key = { it.id }) { trail ->
                    Surface(
                        modifier = Modifier
                            .width(238.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onOpenTrail(trail.id) }
                            .testTag("home_trail_card_${trail.id}"),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                                ScenicTrailArtwork(theme = trail.artworkTheme, modifier = Modifier.fillMaxSize())
                                OnImageDifficultyBadge(
                                    difficulty = trail.difficulty,
                                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                                )
                                IconButton(
                                    onClick = { onToggleFavorite(trail) },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Icon(
                                        if (trail.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Toggle favourite trail",
                                        tint = if (trail.isFavorite) Color(0xFFFF6B6B) else Color.White
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Place, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = trail.state,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = trail.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    RatingChip(trail.rating)
                                }
                                Text(
                                    text = "${trail.distanceKm} km • ${formatMinutes(trail.durationMinutes)} • ${trail.elevationM}m",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
        }

        // Weather Preview Card
        item {
            val alert = StaticCatalogs.weatherAlerts.first()
            Surface(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onNavigate("safety") },
                shape = RoundedCornerShape(22.dp),
                color = ForestGreenDeep
            ) {
                Box(modifier = Modifier.background(Brush.linearGradient(listOf(ForestGreen, ForestGreenDeep)))) {
                    TopographicBackgroundOverlay(modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "WEATHER PREVIEW (SAMPLE)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LimeAccent
                                )
                                Text(
                                    text = "27°C • Partly Cloudy",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "Klang Valley & Highland Ridges",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(LimeAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Thunderstorm, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(30.dp))
                            }
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${alert.title}: ${alert.recommendation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            SimulationNoticeBanner(
                text = "MVP demo data active: Weather forecasts, guide listings, and AR/AI matching run locally.",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}
