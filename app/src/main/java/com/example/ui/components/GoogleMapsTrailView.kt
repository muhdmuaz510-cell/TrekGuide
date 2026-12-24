package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.MapCheckpoint
import com.example.data.StaticCatalogs
import com.example.data.TrailEntity
import com.example.data.TrailMapSpec
import com.example.ui.theme.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.*
import kotlin.math.cos

/** Returns true when a real Google Maps API key has been provided via AI Studio Secrets. */
fun isMapsApiKeyConfigured(): Boolean {
    val key = BuildConfig.MAPS_API_KEY
    return key.isNotBlank() && !key.startsWith("YOUR_") && !key.startsWith("MY_")
}

/** Launches turn-by-turn directions to the trailhead in Google Maps (app or browser). */
fun openInGoogleMaps(context: Context, lat: Double, lng: Double, label: String) {
    val navUri = Uri.parse(
        "https://www.google.com/maps/dir/?api=1&destination=$lat,$lng&destination_place_id=&travelmode=driving"
    )
    val webIntent = Intent(Intent.ACTION_VIEW, navUri)
    val launched = runCatching { context.startActivity(webIntent) }.isSuccess
    if (!launched) {
        val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geoUri)) }
    }
}

/**
 * Projects a trail's unique normalized checkpoint coordinates onto real-world LatLng positions
 * anchored at the trailhead GPS coordinates and scaled proportionally to the trail distance.
 */
fun projectCheckpointLatLng(trail: TrailEntity, cp: MapCheckpoint, spec: TrailMapSpec): LatLng {
    val start = spec.checkpoints.firstOrNull() ?: return LatLng(trail.startLat, trail.startLng)
    // Scale roughly to trail span in degrees (1 deg lat ~ 111 km)
    val spanKm = (trail.distanceKm * 0.42).coerceIn(0.8, 7.5)
    val dLat = ((start.fy - cp.fy) * spanKm) / 111.0
    val cosLat = cos(Math.toRadians(trail.startLat)).coerceAtLeast(0.25)
    val dLng = ((cp.fx - start.fx) * spanKm) / (111.0 * cosLat)
    return LatLng(trail.startLat + dLat, trail.startLng + dLng)
}

@Composable
fun GoogleMapsTrailView(
    trail: TrailEntity,
    mapSpec: TrailMapSpec,
    progressFraction: Float,
    hasLocationPermission: Boolean,
    recordedTrack: List<LatLng> = emptyList(),
    onSwitchToTopo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasKey = remember { isMapsApiKeyConfigured() }

    if (!hasKey) {
        // Clean, honest fallback when MAPS_API_KEY has not yet been configured in AI Studio Secrets
        val flag = StaticCatalogs.flagForCountry(StaticCatalogs.countryForState(trail.state))
        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ForestGreen.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Map,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    "$flag ${trail.name}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Text(
                    StaticCatalogs.formatCoordinates(trail.startLat, trail.startLng),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Add MAPS_API_KEY in AI Studio Secrets to enable the embedded Google Maps layer, or launch Google Maps directions directly below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { openInGoogleMaps(context, trail.startLat, trail.startLng, trail.name) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("open_google_maps_button")
                    ) {
                        Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open in Maps")
                    }
                    OutlinedButton(
                        onClick = onSwitchToTopo,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Terrain, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Topo Route")
                    }
                }
            }
        }
        return
    }

    val routePoints = remember(trail.id, mapSpec) {
        mapSpec.checkpoints.map { cp -> projectCheckpointLatLng(trail, cp, mapSpec) }
    }
    val completedCount = remember(progressFraction, routePoints.size) {
        ((routePoints.size - 1) * progressFraction).toInt().coerceIn(0, (routePoints.size - 1).coerceAtLeast(0))
    }
    var mapType by remember { mutableStateOf(MapType.TERRAIN) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(trail.startLat, trail.startLng), 13.5f)
    }

    LaunchedEffect(trail.id, routePoints) {
        if (routePoints.size >= 2) {
            val builder = LatLngBounds.Builder()
            routePoints.forEach { builder.include(it) }
            runCatching {
                cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(builder.build(), 96))
            }
        } else if (routePoints.isNotEmpty()) {
            cameraPositionState.position = CameraPosition.fromLatLngZoom(routePoints.first(), 13.5f)
        }
    }

    Box(modifier = modifier) {
        GoogleMap(
            modifier = Modifier.fillMaxSize().testTag("google_map_canvas"),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                mapType = mapType,
                isMyLocationEnabled = hasLocationPermission
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = true,
                compassEnabled = true,
                mapToolbarEnabled = true,
                myLocationButtonEnabled = hasLocationPermission
            )
        ) {
            if (routePoints.size >= 2) {
                Polyline(
                    points = routePoints,
                    color = ForestGreen,
                    width = 11f
                )
                if (completedCount >= 1) {
                    Polyline(
                        points = routePoints.take(completedCount + 1),
                        color = LimeAccent,
                        width = 13f
                    )
                }
            }
            if (recordedTrack.size >= 2) {
                Polyline(
                    points = recordedTrack,
                    color = Color(0xFF1F66FF),
                    width = 12f
                )
            }
            mapSpec.checkpoints.forEachIndexed { idx, cp ->
                val pos = routePoints.getOrElse(idx) { LatLng(trail.startLat, trail.startLng) }
                val hue = when (cp.kind) {
                    "start" -> BitmapDescriptorFactory.HUE_GREEN
                    "water" -> BitmapDescriptorFactory.HUE_CYAN
                    "rest" -> BitmapDescriptorFactory.HUE_ORANGE
                    "summit" -> BitmapDescriptorFactory.HUE_RED
                    else -> BitmapDescriptorFactory.HUE_AZURE
                }
                val markerState = rememberUpdatedMarkerState(position = pos)
                Marker(
                    state = markerState,
                    title = cp.label,
                    snippet = "${trail.name} • ${cp.kind.replaceFirstChar { it.uppercase() }}",
                    icon = BitmapDescriptorFactory.defaultMarker(hue)
                )
            }
        }

        // Layer switcher chips (top-left)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                MapType.TERRAIN to "Terrain",
                MapType.SATELLITE to "Satellite",
                MapType.NORMAL to "Map"
            ).forEach { (type, label) ->
                val selected = mapType == type
                Surface(
                    onClick = { mapType = type },
                    shape = RoundedCornerShape(50),
                    color = if (selected) ForestGreenDeep else Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.border(
                        1.dp,
                        if (selected) LimeAccent else Color.Black.copy(alpha = 0.12f),
                        RoundedCornerShape(50)
                    )
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) LimeAccent else ForestGreenDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Direct launch into Google Maps app for driving/transit directions
        SmallFloatingActionButton(
            onClick = { openInGoogleMaps(context, trail.startLat, trail.startLng, trail.name) },
            containerColor = ForestGreenDeep,
            contentColor = LimeAccent,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .testTag("launch_external_maps_fab")
        ) {
            Icon(Icons.Default.OpenInNew, contentDescription = "Open directions in Google Maps")
        }
    }
}
