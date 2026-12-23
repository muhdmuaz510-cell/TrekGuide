package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.location.LocationManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.HikingLocationPreset
import com.example.data.PrayerQiblaCalculator
import com.example.ui.components.SimulationNoticeBanner
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.TopographicBackgroundOverlay
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@SuppressLint("MissingPermission")
@Composable
fun PrayerQiblaScreen(
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var selectedPreset by remember { mutableStateOf(PrayerQiblaCalculator.trailPresets.first()) }
    var activeLat by remember { mutableDoubleStateOf(selectedPreset.latitude) }
    var activeLng by remember { mutableDoubleStateOf(selectedPreset.longitude) }
    var activeLabel by remember { mutableStateOf(selectedPreset.label) }
    var activeTzOffset by remember { mutableDoubleStateOf(selectedPreset.tzOffsetHours) }
    var activeTzLabel by remember { mutableStateOf(selectedPreset.tzLabel) }
    var usingLiveGps by remember { mutableStateOf(false) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val schedule = remember(activeLabel, activeLat, activeLng, activeTzOffset, activeTzLabel, nowMillis) {
        PrayerQiblaCalculator.calculateSchedule(activeLabel, activeLat, activeLng, nowMillis, activeTzOffset, activeTzLabel)
    }

    // Live hardware compass (TYPE_ROTATION_VECTOR with fallback to Accel + Mag)
    var hasCompassSensor by remember { mutableStateOf(false) }
    var deviceHeadingDeg by remember { mutableFloatStateOf(0f) }
    var manualHeadingDeg by remember { mutableFloatStateOf(292f) }
    var useManualDial by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        hasCompassSensor = rotSensor != null || (accelSensor != null && magSensor != null)
        if (!hasCompassSensor) useManualDial = true

        val accelVals = FloatArray(3)
        val magVals = FloatArray(3)
        var hasAccel = false
        var hasMag = false
        val rotMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        fun updateFromRotationMatrix(raw: FloatArray) {
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            when (rotation) {
                Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(raw, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remappedMatrix)
                Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(raw, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remappedMatrix)
                Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(raw, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remappedMatrix)
                else -> System.arraycopy(raw, 0, remappedMatrix, 0, 9)
            }
            SensorManager.getOrientation(remappedMatrix, orientation)
            val az = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
            deviceHeadingDeg = deviceHeadingDeg + shortestDelta(deviceHeadingDeg, az) * 0.2f
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        updateFromRotationMatrix(rotMatrix)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, accelVals, 0, 3)
                        hasAccel = true
                        if (hasMag && SensorManager.getRotationMatrix(rotMatrix, null, accelVals, magVals)) {
                            updateFromRotationMatrix(rotMatrix)
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, magVals, 0, 3)
                        hasMag = true
                        if (hasAccel && SensorManager.getRotationMatrix(rotMatrix, null, accelVals, magVals)) {
                            updateFromRotationMatrix(rotMatrix)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (sensorManager != null) {
            if (rotSensor != null) {
                sensorManager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            }
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val effectiveHeading = if (useManualDial) manualHeadingDeg else ((deviceHeadingDeg % 360f) + 360f) % 360f
    val qiblaBearing = schedule.qiblaBearingDeg.toFloat()
    val angleToQibla = shortestDelta(effectiveHeading, qiblaBearing)
    val isAligned = abs(angleToQibla) <= 5f

    LaunchedEffect(isAligned) {
        if (isAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val gpsPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val loc = try {
                lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            } catch (_: SecurityException) { null }
            if (loc != null) {
                activeLat = loc.latitude
                activeLng = loc.longitude
                activeLabel = "Current Trail GPS"
                usingLiveGps = true
                onNotify("Updated Prayer Times & Qibla for your live GPS!")
            } else {
                onNotify("Waiting for GPS signal; keeping selected trail preset.")
            }
        } else {
            onNotify("Location permission denied; select a Malaysian trail below.")
        }
    }

    val hrsLeft = schedule.minutesUntilNext / 60
    val minsLeft = schedule.minutesUntilNext % 60
    val countdownLabel = if (hrsLeft > 0) "${hrsLeft}h ${minsLeft}m" else "${minsLeft}m"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Prayer & Qibla",
            subtitle = "Always free • Works offline on trails",
            onBack = onBack,
            actions = {
                Surface(
                    color = LimeContainer,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "FREE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ForestGreenDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Next Prayer Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(ForestGreen, ForestGreenDeep)))
                ) {
                    TopographicBackgroundOverlay(modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Mosque, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "NEXT PRAYER • ${schedule.dateLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LimeAccent
                                )
                            }
                            FilledTonalIconButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    if (!granted) {
                                        gpsPermLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                    } else {
                                        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                                        val loc = try {
                                            lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                                                ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                                        } catch (_: SecurityException) { null }
                                        if (loc != null) {
                                            activeLat = loc.latitude
                                            activeLng = loc.longitude
                                            activeLabel = "Current Trail GPS"
                                            usingLiveGps = true
                                            onNotify("GPS updated!")
                                        } else {
                                            onNotify("No GPS fix yet—using preset coordinates.")
                                        }
                                    }
                                },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    contentColor = LimeAccent
                                ),
                                modifier = Modifier.testTag("prayer_gps_button")
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = "Use device GPS")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = schedule.nextPrayer?.nameMalay ?: "Subuh",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "${schedule.nextPrayer?.formattedTime ?: "--"} • in $countdownLabel",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = LimeAccent
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = String.format(Locale.US, "%.0f° %s", schedule.qiblaBearingDeg, PrayerQiblaCalculator.cardinalDirection(schedule.qiblaBearingDeg)),
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "${schedule.distanceToKaabaKm} km to Makkah",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }

                        val ns = if (activeLat >= 0) "N" else "S"
                        val ew = if (activeLng >= 0) "E" else "W"
                        Text(
                            text = "${activeLabel}${if (usingLiveGps) " (Live GPS)" else ""} • ${String.format(Locale.US, "%.3f°%s, %.3f°%s", kotlin.math.abs(activeLat), ns, kotlin.math.abs(activeLng), ew)} • ${activeTzLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            // Location Presets for Malaysia & ASEAN Hiking Trails
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PrayerQiblaCalculator.trailPresets, key = { it.id }) { preset: HikingLocationPreset ->
                        FilterChip(
                            selected = !usingLiveGps && selectedPreset.id == preset.id,
                            onClick = {
                                selectedPreset = preset
                                activeLat = preset.latitude
                                activeLng = preset.longitude
                                activeLabel = preset.label
                                activeTzOffset = preset.tzOffsetHours
                                activeTzLabel = preset.tzLabel
                                usingLiveGps = false
                            },
                            label = { Text(preset.label.replace(Regex("/ "), "• ").let {
                                val flag = preset.label.substringBefore(" ")
                                val place = preset.label.substringAfter("/ ").trim()
                                if (flag.length <= 4) "$flag $place" else place
                            }) }
                        )
                    }
                }
            }

            // Interactive Qibla Compass Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        if (isAligned) 2.dp else 1.dp,
                        if (isAligned) ForestGreen else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Qibla Compass", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    text = if (isAligned) "Facing Qibla — Ready to pray"
                                    else if (angleToQibla > 0) "Turn right ${angleToQibla.roundToInt()}°"
                                    else "Turn left ${abs(angleToQibla).roundToInt()}°",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isAligned) ForestGreen else WarningAmber
                                )
                            }
                            if (hasCompassSensor) {
                                FilterChip(
                                    selected = useManualDial,
                                    onClick = { useManualDial = !useManualDial },
                                    label = { Text(if (useManualDial) "Manual" else "Live Sensor") }
                                )
                            }
                        }

                        QiblaCompassCanvas(
                            headingDeg = effectiveHeading,
                            qiblaBearingDeg = qiblaBearing,
                            isAligned = isAligned,
                            modifier = Modifier.size(238.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Heading", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "${effectiveHeading.roundToInt()}° ${PrayerQiblaCalculator.cardinalDirection(effectiveHeading.toDouble())}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Qibla", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "${qiblaBearing.roundToInt()}° ${PrayerQiblaCalculator.cardinalDirection(qiblaBearing.toDouble())}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = ForestGreen
                                )
                            }
                        }

                        if (useManualDial || !hasCompassSensor) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    if (!hasCompassSensor) "No magnetometer detected — drag to rotate phone heading:"
                                    else "Manual compass dial preview:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Slider(
                                    value = manualHeadingDeg,
                                    onValueChange = { manualHeadingDeg = it },
                                    valueRange = 0f..360f
                                )
                            }
                        } else {
                            Text(
                                "Hold phone flat & move in a figure-8 away from metal poles to calibrate compass.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Daily Prayer Schedule
            item {
                Text("Today's Prayer Times", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }

            items(schedule.entries, key = { it.key }) { entry ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (entry.isNext) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        if (entry.isNext) 1.5.dp else 1.dp,
                        if (entry.isNext) ForestGreen else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (entry.isNext) ForestGreen else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (entry.key) {
                                        "subuh" -> Icons.Default.WbTwilight
                                        "syuruk" -> Icons.Default.WbSunny
                                        "zohor" -> Icons.Default.LightMode
                                        "asar" -> Icons.Default.FilterDrama
                                        "maghrib" -> Icons.Default.NightsStay
                                        else -> Icons.Default.Bedtime
                                    },
                                    contentDescription = null,
                                    tint = if (entry.isNext) LimeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "${entry.nameMalay} (${entry.nameEnglish})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.SemiBold),
                                    color = if (entry.isNext) ForestGreenDeep else MaterialTheme.colorScheme.onSurface
                                )
                                if (entry.isNext) {
                                    Text("Next prayer in $countdownLabel", style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                                } else if (entry.isSolarOnly) {
                                    Text("Sunrise marker (not a fard prayer)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Text(
                            text = entry.formattedTime,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (entry.isNext) ForestGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Practical Muslim Hiker Tips
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Eco, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                            Text("Outdoor Prayer Tips for Hikers", style = MaterialTheme.typography.titleSmall)
                        }
                        Text("• Carry a lightweight foldable sejadah and a dedicated small water bottle for wuduk (or spray bottle to save water).", style = MaterialTheme.typography.bodySmall)
                        Text("• Use natural clean streams safely downstream and avoid soap or litter near trail water sources.", style = MaterialTheme.typography.bodySmall)
                        Text("• For eligible long-distance trips (musafir), consult qualified guidance on Jamak & Qasar concessions.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                SimulationNoticeBanner(
                    text = "Offline astronomical estimate (Malaysia UTC+8, Fajr 20°, Isha 18°, Shafi'i Asr). Always verify official local times with JAKIM / e-Solat when signal is available."
                )
                Spacer(Modifier.height(36.dp).navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun QiblaCompassCanvas(
    headingDeg: Float,
    qiblaBearingDeg: Float,
    isAligned: Boolean,
    modifier: Modifier = Modifier
) {
    val ringColor = if (isAligned) ForestGreen else MaterialTheme.colorScheme.outline
    val accent = LimeAccent
    val northRed = SafetyRed
    val onSurface = MaterialTheme.colorScheme.onSurface

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val radius = minOf(w, h) / 2f - 14f

            // Outer glowing halo when aligned
            if (isAligned) {
                drawCircle(
                    color = accent.copy(alpha = 0.28f),
                    radius = radius + 12f,
                    center = Offset(cx, cy)
                )
            }

            // Dial face
            drawCircle(
                color = if (isAligned) Color(0xFFECF5D3) else Color(0xFF174B35).copy(alpha = 0.06f),
                radius = radius,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = ringColor,
                radius = radius,
                center = Offset(cx, cy),
                style = Stroke(width = if (isAligned) 7f else 4f)
            )

            // Fixed top phone alignment notch
            val notch = Path().apply {
                moveTo(cx, cy - radius - 12f)
                lineTo(cx - 10f, cy - radius + 6f)
                lineTo(cx + 10f, cy - radius + 6f)
                close()
            }
            drawPath(notch, color = if (isAligned) ForestGreen else SafetyRed)

            // Rotating dial ticks + North + Qibla arrow
            rotate(degrees = -headingDeg, pivot = Offset(cx, cy)) {
                for (deg in 0 until 360 step 15) {
                    val rad = Math.toRadians((deg - 90).toDouble())
                    val isMajor = deg % 90 == 0
                    val inner = radius - if (isMajor) 20f else 10f
                    val start = Offset(cx + (cos(rad) * inner).toFloat(), cy + (sin(rad) * inner).toFloat())
                    val end = Offset(cx + (cos(rad) * (radius - 2f)).toFloat(), cy + (sin(rad) * (radius - 2f)).toFloat())
                    drawLine(
                        color = if (deg == 0) northRed else onSurface.copy(alpha = if (isMajor) 0.7f else 0.3f),
                        start = start,
                        end = end,
                        strokeWidth = if (isMajor) 4f else 2f,
                        cap = StrokeCap.Round
                    )
                }

                // Qibla needle pointing toward Kaaba bearing
                rotate(degrees = qiblaBearingDeg, pivot = Offset(cx, cy)) {
                    val needle = Path().apply {
                        moveTo(cx, cy - radius + 24f)
                        lineTo(cx - 16f, cy + 16f)
                        lineTo(cx, cy + 2f)
                        lineTo(cx + 16f, cy + 16f)
                        close()
                    }
                    drawPath(needle, color = if (isAligned) ForestGreen else Color(0xFF174B35))

                    // Lime Kaaba diamond marker on tip
                    val tipY = cy - radius + 24f
                    val kaaba = Path().apply {
                        moveTo(cx, tipY - 11f)
                        lineTo(cx + 10f, tipY)
                        lineTo(cx, tipY + 11f)
                        lineTo(cx - 10f, tipY)
                        close()
                    }
                    drawPath(kaaba, color = accent)
                }
            }

            // Center pivot
            drawCircle(color = Color.White, radius = 12f, center = Offset(cx, cy))
            drawCircle(color = ForestGreen, radius = 7f, center = Offset(cx, cy))
        }

        // Fixed directional indicator label
        Surface(
            color = if (isAligned) ForestGreen else ForestGreenDeep.copy(alpha = 0.88f),
            shape = RoundedCornerShape(50),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp)
        ) {
            Text(
                text = if (isAligned) "QIBLA ALIGNED" else "KAABA",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = LimeAccent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
    }
}

private fun shortestDelta(fromDeg: Float, toDeg: Float): Float {
    var diff = (toDeg - fromDeg) % 360f
    if (diff > 180f) diff -= 360f
    if (diff < -180f) diff += 360f
    return diff
}
