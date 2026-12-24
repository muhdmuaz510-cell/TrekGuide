package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.MapCheckpoint
import com.example.data.MapTerrainStyle
import com.example.data.StaticCatalogs
import com.example.data.TrailEntity
import com.example.data.TrailMapCatalog
import com.example.data.TrailMapSpec
import com.example.ui.components.*
import com.example.ui.theme.*
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp

private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

@SuppressLint("MissingPermission")
@Composable
fun NavigationScreen(
    trails: List<TrailEntity>,
    selectedTrailId: String,
    onSelectTrail: (String) -> Unit,
    onToggleOffline: (TrailEntity) -> Unit,
    onSaveSession: (TrailEntity, Double, Long, Int, String, String, (List<String>) -> Unit) -> Unit,
    onOpenPrayerQibla: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedCountry by remember { mutableStateOf("All Countries") }
    val countryTrails = remember(trails, selectedCountry) {
        if (selectedCountry == "All Countries") trails
        else trails.filter { StaticCatalogs.countryForState(it.state) == selectedCountry }
    }
    val activeTrail = trails.firstOrNull { it.id == selectedTrailId } ?: countryTrails.firstOrNull() ?: trails.firstOrNull()
    val mapSpec = remember(activeTrail?.id) { TrailMapCatalog.forTrail(activeTrail?.id.orEmpty()) }
    val checkpoints = mapSpec.checkpoints

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Live Map, 1 = Offline Maps, 2 = Terrain Guide
    var useGoogleMaps by remember { mutableStateOf(isMapsApiKeyConfigured()) }
    var isTracking by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var distanceKm by remember { mutableDoubleStateOf(0.0) }
    var elevationM by remember { mutableIntStateOf(activeTrail?.elevationM?.div(4) ?: 180) }
    var progressFraction by remember { mutableFloatStateOf(0.0f) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    var liveLat by remember { mutableStateOf<Double?>(null) }
    var liveLng by remember { mutableStateOf<Double?>(null) }
    var hasRealGpsFix by remember { mutableStateOf(false) }
    val recordedTrack = remember { mutableStateListOf<LatLng>() }
    var gpsStatus by remember { mutableStateOf("Ready • Tap location icon for live GPS") }
    var summaryDialog by remember { mutableStateOf<Triple<Double, Long, List<String>>?>(null) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        hasLocationPermission = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        gpsStatus = if (hasLocationPermission) "Device GPS Connected • Waiting for fix" else "Permission denied • Preview mode"
    }

    // Attach Android LocationManager listener for real Haversine distance & GPS breadcrumb trail
    DisposableEffect(hasLocationPermission, isTracking, isPaused) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(loc: Location) {
                val prevLat = liveLat
                val prevLng = liveLng
                liveLat = loc.latitude
                liveLng = loc.longitude
                hasRealGpsFix = true
                if (loc.hasAltitude()) elevationM = loc.altitude.roundToInt()

                if (isTracking && !isPaused) {
                    val newPt = LatLng(loc.latitude, loc.longitude)
                    if (prevLat != null && prevLng != null) {
                        val deltaKm = haversineKm(prevLat, prevLng, loc.latitude, loc.longitude)
                        if (deltaKm >= 0.003 && deltaKm <= 0.5) {
                            distanceKm += deltaKm
                            recordedTrack.add(newPt)
                        }
                    } else {
                        recordedTrack.add(newPt)
                    }
                    val targetDist = (activeTrail?.distanceKm ?: 4.0).coerceAtLeast(0.5)
                    progressFraction = (distanceKm / targetDist).toFloat().coerceIn(0f, 1f)
                }
                gpsStatus = "Live GPS (±${loc.accuracy.roundToInt()}m • ${recordedTrack.size} pts)"
            }
        }
        if (hasLocationPermission && lm != null && isTracking) {
            try {
                if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 2f, listener)
                } else if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000L, 2f, listener)
                }
            } catch (_: SecurityException) {
                gpsStatus = "GPS permission unavailable • Preview mode"
            }
        }
        onDispose {
            try {
                lm?.removeUpdates(listener)
            } catch (_: Exception) {}
        }
    }

    // Timer ticks continuously; simulated progression only runs if no real GPS fix is arriving
    LaunchedEffect(isTracking, isPaused, activeTrail?.id) {
        while (isTracking && !isPaused) {
            delay(1000L)
            elapsedSeconds += 1L
            if (!hasRealGpsFix) {
                val targetDist = activeTrail?.distanceKm ?: 4.0
                val inc = 0.008
                distanceKm = (distanceKm + inc).coerceAtMost(targetDist)
                progressFraction = (distanceKm / targetDist.coerceAtLeast(0.5)).toFloat().coerceIn(0f, 1f)
                val baseElev = ((activeTrail?.elevationM ?: 400) * 0.25).toInt()
                val peakElev = activeTrail?.elevationM ?: 400
                elevationM = (baseElev + (peakElev - baseElev) * progressFraction).roundToInt()
                gpsStatus = "Preview Mode (Waiting for outdoor GPS fix)"
            }
        }
    }

    val currentLat = liveLat ?: ((activeTrail?.startLat ?: 2.9395) + progressFraction * 0.012)
    val currentLng = liveLng ?: ((activeTrail?.startLng ?: 101.9012) + progressFraction * 0.009)
    val avgSpeedKmh = if (elapsedSeconds > 0) (distanceKm / (elapsedSeconds / 3600.0)).coerceIn(0.0, 12.0) else 0.0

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
                        Text("Smart Navigation", style = MaterialTheme.typography.headlineMedium)
                        Text(gpsStatus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalIconButton(
                            onClick = onOpenPrayerQibla,
                            modifier = Modifier.testTag("nav_prayer_qibla_button")
                        ) {
                            Icon(Icons.Default.Mosque, contentDescription = "Open Prayer Times and Qibla compass")
                        }
                        FilledTonalIconButton(
                            onClick = {
                                activeTrail?.let {
                                    openInGoogleMaps(context, it.startLat, it.startLng, it.name)
                                }
                            },
                            modifier = Modifier.testTag("nav_open_directions_button")
                        ) {
                            Icon(Icons.Default.Directions, contentDescription = "Open directions in Google Maps")
                        }
                        FilledTonalIconButton(
                            onClick = {
                                permLauncher.launch(
                                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                )
                            },
                            modifier = Modifier.testTag("nav_request_gps_button")
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = "Request GPS permission")
                        }
                    }
                }

                // Country Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StaticCatalogs.countries) { country ->
                        val chipLabel = if (country == "All Countries") "All" else "${StaticCatalogs.flagForCountry(country)} $country"
                        FilterChip(
                            selected = selectedCountry == country,
                            onClick = {
                                selectedCountry = country
                                val nextList = if (country == "All Countries") trails else trails.filter { StaticCatalogs.countryForState(it.state) == country }
                                if (!isTracking && nextList.isNotEmpty() && nextList.none { it.id == activeTrail?.id }) {
                                    val first = nextList.first()
                                    onSelectTrail(first.id)
                                    distanceKm = 0.0
                                    elapsedSeconds = 0L
                                    progressFraction = 0f
                                    elevationM = (first.elevationM * 0.25).toInt()
                                }
                            },
                            label = { Text(chipLabel) }
                        )
                    }
                }

                // Trail Switcher Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(countryTrails, key = { it.id }) { t ->
                        val flag = StaticCatalogs.flagForCountry(StaticCatalogs.countryForState(t.state))
                        FilterChip(
                            selected = t.id == activeTrail?.id,
                            onClick = {
                                if (!isTracking) {
                                    onSelectTrail(t.id)
                                    distanceKm = 0.0
                                    elapsedSeconds = 0L
                                    progressFraction = 0f
                                    elevationM = (t.elevationM * 0.25).toInt()
                                }
                            },
                            label = { Text("$flag ${t.name.substringBefore(" (")}") }
                        )
                    }
                }

                // Mode Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp)
                ) {
                    listOf("Live Map", "Offline Maps", "Terrain").forEachIndexed { idx, label ->
                        val active = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { activeTab = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (activeTab == 0 && activeTrail != null) {
            // Map Engine Switcher (Google Maps vs Offline Topo Route)
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !useGoogleMaps,
                        onClick = { useGoogleMaps = false },
                        leadingIcon = { Icon(Icons.Default.Terrain, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Topo Route") },
                        modifier = Modifier.testTag("map_mode_topo")
                    )
                    FilterChip(
                        selected = useGoogleMaps,
                        onClick = { useGoogleMaps = true },
                        leadingIcon = { Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Google Maps") },
                        modifier = Modifier.testTag("map_mode_google")
                    )
                }
                Spacer(Modifier.height(6.dp))
            }

            // Turn-by-turn banner + Interactive Map (Google Maps or Topographic Trail Map)
            item {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .height(332.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                ) {
                    if (useGoogleMaps) {
                        GoogleMapsTrailView(
                            trail = activeTrail,
                            mapSpec = mapSpec,
                            progressFraction = progressFraction,
                            hasLocationPermission = hasLocationPermission,
                            recordedTrack = recordedTrack.toList(),
                            onSwitchToTopo = { useGoogleMaps = false },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        InteractiveTrailMapCanvas(
                            spec = mapSpec,
                            progress = progressFraction,
                            isTracking = isTracking,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (!useGoogleMaps) {
                        // Top floating turn-by-turn pill
                        Surface(
                            color = ForestGreenDeep.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(12.dp)
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(LimeAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.TurnRight, contentDescription = null, tint = ForestGreenDeep, modifier = Modifier.size(20.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    val nextIdx = ((progressFraction * (checkpoints.size - 1)).toInt() + 1).coerceAtMost(checkpoints.lastIndex)
                                    val nextCp = checkpoints[nextIdx]
                                    Text(
                                        text = "Next: ${nextCp.label}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val trailCountry = StaticCatalogs.countryForState(activeTrail.state)
                                    Text(
                                        text = "${StaticCatalogs.flagForCountry(trailCountry)} ${activeTrail.name} • ${StaticCatalogs.formatCoordinates(currentLat, currentLng)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = LimeAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Legend pill at bottom left
                        Surface(
                            color = Color.White.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LegendDot(ForestGreen, "Start")
                                LegendDot(InfoTeal, "Water")
                                LegendDot(WarningAmber, "Rest")
                                LegendDot(SafetyRed, "Peak")
                            }
                        }

                        // Scale bar pill at bottom right
                        Surface(
                            color = Color.Black.copy(alpha = 0.62f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
                        ) {
                            Text(
                                text = "${mapSpec.scaleLabel} • ${mapSpec.contourIntervalM}m",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Telemetry Dashboard
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricPillTile("Distance", String.format(Locale.US, "%.2f km", distanceKm), Icons.Default.Route, ForestGreen, Modifier.weight(1f))
                        MetricPillTile("Duration", formatDurationSeconds(elapsedSeconds), Icons.Default.Timer, NatureGreen, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricPillTile("Elevation", "${elevationM}m", Icons.Default.Landscape, InfoTeal, Modifier.weight(1f))
                        MetricPillTile("Avg Speed", String.format(Locale.US, "%.1f km/h", avgSpeedKmh), Icons.Default.Speed, WarningAmber, Modifier.weight(1f))
                    }
                    ElevationProfileCard(
                        trail = activeTrail,
                        mapSpec = mapSpec,
                        progressFraction = progressFraction,
                        title = "Live Elevation Profile"
                    )
                }
                Spacer(Modifier.height(16.dp))
            }

            // Start / Pause / Stop Controls
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isTracking) {
                        Button(
                            onClick = {
                                recordedTrack.clear()
                                hasRealGpsFix = false
                                distanceKm = 0.0
                                elapsedSeconds = 0L
                                progressFraction = 0f
                                isTracking = true
                                isPaused = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("nav_start_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Start Hiking Session", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    } else {
                        OutlinedButton(
                            onClick = { isPaused = !isPaused },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(54.dp).testTag("nav_pause_button")
                        ) {
                            Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPaused) "Resume" else "Pause")
                        }
                        Button(
                            onClick = {
                                isTracking = false
                                isPaused = false
                                val finalDist = distanceKm.coerceAtLeast(0.4)
                                val finalDur = elapsedSeconds.coerceAtLeast(60L)
                                val finalGain = (elevationM - (activeTrail.elevationM * 0.25).toInt()).coerceAtLeast(65)
                                onSaveSession(
                                    activeTrail,
                                    finalDist,
                                    finalDur,
                                    finalGain,
                                    checkpoints.joinToString(" → ") { it.label },
                                    "Logged via Smart Navigation GPS tracker."
                                ) { unlocked ->
                                    summaryDialog = Triple(finalDist, finalDur, unlocked)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SafetyRed, contentColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(54.dp).testTag("nav_stop_button")
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Finish & Save")
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                SimulationNoticeBanner(
                    text = "If device GPS signal is unavailable indoors/emulator, route progression runs in simulated demo mode while saving real session records locally.",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        } else if (activeTab == 1) {
            // Offline Maps Management
            item {
                val savedCount = trails.count { it.isOfflineSaved }
                val totalMb = trails.filter { it.isOfflineSaved }.sumOf { it.offlineSizeMb }
                Surface(
                    modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Local Offline Storage", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(
                                String.format(Locale.US, "%d maps saved • %.1f MB local route bundles", savedCount, totalMb),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(Icons.Default.OfflinePin, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(30.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            items(countryTrails, key = { "off_${it.id}" }) { trail ->
                val trailCountry = StaticCatalogs.countryForState(trail.state)
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 5.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (trail.isOfflineSaved) NatureGreenContainer else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (trail.isOfflineSaved) Icons.Default.CloudDone else Icons.Default.Map,
                                contentDescription = null,
                                tint = if (trail.isOfflineSaved) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${StaticCatalogs.flagForCountry(trailCountry)} ${trail.name}", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${trail.state} • ${trail.offlineSizeMb} MB • ${if (trail.isOfflineSaved) "Available offline" else "Tap to save locally"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onToggleOffline(trail) }) {
                            Text(if (trail.isOfflineSaved) "Remove" else "Save")
                        }
                    }
                }
            }
        } else {
            // Terrain Difficulty Classification & Prep Recommendations
            val guides = listOf(
                Triple("Easy", "Well-marked paths, gentle gradients under 400m. Suitable for beginners and families.", "Pack 1.0–1.5L water, comfortable running/trail shoes, and light snacks."),
                Triple("Moderate", "Steady climbs with tree roots and uneven steps (400–900m). Basic stamina advised.", "Carry 2.0L water, grippy trail shoes, gloves for roots/ladders, and first-aid kit."),
                Triple("Difficult", "Steep exposed ridges, rock scrambling, or long duration (6+ hrs). Regular hikers only.", "Use high-traction footwear, trekking poles, headlamp, whistle, and certified buddy/guide."),
                Triple("Extreme", "High-altitude alpine conditions above 2,000m or multi-day remote expeditions.", "Thermal clothing, waterproof shell, emergency beacon, permit, and mandatory mountain guide.")
            )
            items(guides) { (level, desc, prep) ->
                Surface(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DifficultyBadge(level)
                        Text(desc, style = MaterialTheme.typography.bodyMedium)
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Backpack, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                Text(prep, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }

    // Completed Session Summary Dialog
    summaryDialog?.let { (dist, dur, unlocked) ->
        AlertDialog(
            onDismissRequest = {
                summaryDialog = null
                distanceKm = 0.0
                elapsedSeconds = 0L
                progressFraction = 0f
            },
            icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SummitGold, modifier = Modifier.size(36.dp)) },
            title = { Text("Hike Complete!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${activeTrail?.name ?: "Trail"} saved to your hiking history.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        String.format(Locale.US, "Distance: %.2f km\nDuration: %s\nElevation Gain: %dm", dist, formatDurationSeconds(dur), elevationM),
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    AnimatedVisibility(visible = unlocked.isNotEmpty()) {
                        Surface(color = LimeContainer, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                "Unlocked: ${unlocked.joinToString(", ")}",
                                color = ForestGreenDeep,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    summaryDialog = null
                    distanceKm = 0.0
                    elapsedSeconds = 0L
                    progressFraction = 0f
                }) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun InteractiveTrailMapCanvas(
    spec: TrailMapSpec,
    progress: Float,
    isTracking: Boolean,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val bgColors = when (spec.terrain) {
        MapTerrainStyle.FOREST -> listOf(Color(0xFFD7E6BC), Color(0xFFBACF98), Color(0xFFA2BF84))
        MapTerrainStyle.HIGHLAND -> listOf(Color(0xFFCDE1DA), Color(0xFFADCAC0), Color(0xFF93B7AE))
        MapTerrainStyle.VOLCANIC -> listOf(Color(0xFFE7D8C3), Color(0xFFD4BE9E), Color(0xFFC1A682))
        MapTerrainStyle.COASTAL -> listOf(Color(0xFFD6E6C6), Color(0xFFBBD6AD), Color(0xFFA4C59B))
        MapTerrainStyle.RESERVOIR -> listOf(Color(0xFFD4E6C5), Color(0xFFB7D3A8), Color(0xFF9FC093))
        MapTerrainStyle.GRASSLAND -> listOf(Color(0xFFE5E6B8), Color(0xFFCED494), Color(0xFFB8C27C))
        MapTerrainStyle.QUARTZ -> listOf(Color(0xFFDFE2D5), Color(0xFFC6CBB7), Color(0xFFAEB59F))
    }
    val contourColor = when (spec.terrain) {
        MapTerrainStyle.VOLCANIC -> Color(0xFF755233)
        MapTerrainStyle.QUARTZ -> Color(0xFF565D4D)
        MapTerrainStyle.HIGHLAND -> Color(0xFF3E655D)
        else -> Color(0xFF4F7040)
    }
    val waterFill = when (spec.terrain) {
        MapTerrainStyle.VOLCANIC -> Color(0xFF3FAEB0)
        MapTerrainStyle.COASTAL -> Color(0xFF4B9EB5)
        else -> Color(0xFF5FA3BD)
    }
    val cps = spec.checkpoints

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Biome terrain base
        drawRect(brush = Brush.linearGradient(colors = bgColors))

        // Subtle cartographic grid lines
        val gridColor = Color.White.copy(alpha = 0.24f)
        for (i in 1..4) {
            drawLine(gridColor, Offset(w * i / 5f, 0f), Offset(w * i / 5f, h), strokeWidth = 1f)
            drawLine(gridColor, Offset(0f, h * i / 5f), Offset(w, h * i / 5f), strokeWidth = 1f)
        }

        // Topographic elevation contours unique per trail
        spec.peaks.forEach { peak ->
            val center = Offset(w * peak.fx, h * peak.fy)
            val baseR = minOf(w, h) * peak.scale
            for (i in 1..peak.rings) {
                val r = baseR * i
                drawOval(
                    color = contourColor.copy(alpha = if (i == 1 && peak.isCrater) 0.55f else 0.26f),
                    topLeft = Offset(center.x - r * 1.18f, center.y - r * 0.86f),
                    size = androidx.compose.ui.geometry.Size(r * 2.36f, r * 1.72f),
                    style = Stroke(width = if (i % 2 == 0) 2.2f else 1.4f)
                )
            }
            // Faint summit peak triangle
            drawCircle(color = contourColor.copy(alpha = 0.35f), radius = 3.5f, center = center)
        }

        // Water body (lake / crater lake / sea / reservoir / dam)
        if (spec.waterPolygon.size >= 3) {
            val waterPath = Path().apply {
                moveTo(w * spec.waterPolygon[0].first, h * spec.waterPolygon[0].second)
                for (i in 1 until spec.waterPolygon.size) {
                    lineTo(w * spec.waterPolygon[i].first, h * spec.waterPolygon[i].second)
                }
                close()
            }
            drawPath(waterPath, color = waterFill.copy(alpha = 0.72f))
            drawPath(waterPath, color = Color.White.copy(alpha = 0.55f), style = Stroke(width = 2.5f))
        }

        // Winding river or stream
        if (spec.riverPath.size >= 2) {
            val river = Path().apply {
                moveTo(w * spec.riverPath[0].first, h * spec.riverPath[0].second)
                for (i in 1 until spec.riverPath.size) {
                    val prev = spec.riverPath[i - 1]
                    val curr = spec.riverPath[i]
                    val cx = w * (prev.first + curr.first) / 2f
                    val cy = h * prev.second
                    quadraticTo(cx, cy, w * curr.first, h * curr.second)
                }
            }
            drawPath(river, color = Color(0xFF4F9CB8).copy(alpha = 0.72f), style = Stroke(width = 4.5f, cap = StrokeCap.Round))
        }

        // Unique smooth route path
        val routePath = Path().apply {
            moveTo(w * cps[0].fx, h * cps[0].fy)
            for (i in 1 until cps.size) {
                val p0 = cps[i - 1]
                val p1 = cps[i]
                val mx = w * (p0.fx + p1.fx) / 2f
                val my = h * (p0.fy + p1.fy) / 2f
                quadraticTo(w * p0.fx, h * p0.fy, mx, my)
            }
            lineTo(w * cps.last().fx, h * cps.last().fy)
        }
        drawPath(
            path = routePath,
            color = Color.White.copy(alpha = 0.9f),
            style = Stroke(width = 11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = routePath,
            color = ForestGreen,
            style = Stroke(
                width = 5.5f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))
            )
        )

        // Highlighted completed segment
        val segCount = (cps.size - 1).coerceAtLeast(1)
        val scaled = (progress * segCount).coerceIn(0f, segCount.toFloat())
        val idx = scaled.toInt().coerceAtMost(segCount - 1)
        val localT = scaled - idx
        val hikerPos = Offset(
            x = w * (cps[idx].fx + (cps[idx + 1].fx - cps[idx].fx) * localT),
            y = h * (cps[idx].fy + (cps[idx + 1].fy - cps[idx].fy) * localT)
        )
        if (progress > 0f) {
            val donePath = Path().apply {
                moveTo(w * cps[0].fx, h * cps[0].fy)
                for (i in 1..idx) {
                    lineTo(w * cps[i].fx, h * cps[i].fy)
                }
                lineTo(hikerPos.x, hikerPos.y)
            }
            drawPath(donePath, color = Color(0xFF1F66FF), style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        // Draw checkpoints & real trail names
        cps.forEachIndexed { i, cp ->
            val pt = Offset(w * cp.fx, h * cp.fy)
            val color = when (cp.kind) {
                "start" -> ForestGreen
                "water" -> InfoTeal
                "rest" -> WarningAmber
                "summit" -> SafetyRed
                "exit" -> CharcoalText
                else -> NatureGreen
            }
            drawCircle(color = Color.White, radius = 11f, center = pt)
            drawCircle(color = color, radius = 7.5f, center = pt)

            // Label every checkpoint cleanly
            val measured = textMeasurer.measure(
                text = cp.label,
                style = TextStyle(color = ForestGreenDeep, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
            )
            val lx = (pt.x - measured.size.width / 2f).coerceIn(8f, w - measured.size.width - 8f)
            val ly = if (i % 2 == 0) (pt.y + 13f).coerceAtMost(h - 46f) else (pt.y - measured.size.height - 13f).coerceAtLeast(126f)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.82f),
                topLeft = Offset(lx - 4f, ly - 1f),
                size = androidx.compose.ui.geometry.Size(measured.size.width + 8f, measured.size.height + 2f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
            )
            drawText(measured, topLeft = Offset(lx, ly))
        }

        // Live North Compass Rose (top right below banner)
        val nCenter = Offset(w - 30f, 108f)
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 16f, center = nCenter)
        val northTri = Path().apply {
            moveTo(nCenter.x, nCenter.y - 11f)
            lineTo(nCenter.x - 4.5f, nCenter.y + 2f)
            lineTo(nCenter.x + 4.5f, nCenter.y + 2f)
            close()
        }
        drawPath(northTri, color = SafetyRed)
        val nText = textMeasurer.measure("N", style = TextStyle(color = ForestGreenDeep, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold))
        drawText(nText, topLeft = Offset(nCenter.x - nText.size.width / 2f, nCenter.y + 2f))

        // Live hiker marker
        if (isTracking) {
            drawCircle(color = Color(0xFF2979FF).copy(alpha = 0.25f), radius = 30f, center = hikerPos)
        }
        drawCircle(color = Color.White, radius = 14f, center = hikerPos)
        drawCircle(color = Color(0xFF1F66FF), radius = 9f, center = hikerPos)
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = CharcoalText)
    }
}
