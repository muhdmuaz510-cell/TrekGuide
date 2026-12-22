package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.*
import com.example.ui.WearableState
import com.example.ui.components.SimulationNoticeBanner
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatDate
import com.example.ui.theme.*
import java.util.Locale

@SuppressLint("MissingPermission")
@Composable
fun SafetyScreen(
    user: UserEntity,
    alerts: List<EmergencyAlertEntity>,
    wearable: WearableState,
    checkedChecklistIds: Set<String>,
    onBack: () -> Unit,
    onTriggerSos: (Double, Double, String, String) -> Unit,
    onToggleWearable: () -> Unit,
    onToggleChecklist: (SafetyChecklistItem) -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var showSosConfirm by remember { mutableStateOf(false) }
    var lat by remember { mutableDoubleStateOf(3.1390) }
    var lng by remember { mutableDoubleStateOf(101.6869) }
    var locLabel by remember { mutableStateOf("Klang Valley Trail Area (Demo GPS)") }

    val permLauncher = rememberLauncherForActivityResult(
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
                lat = loc.latitude
                lng = loc.longitude
                locLabel = "Device GPS Location Acquired"
            } else {
                locLabel = "GPS enabled • Waiting for fix (using demo coords)"
            }
        }
    }

    val coordString = String.format(Locale.US, "%.5f, %.5f", lat, lng)
    val shareLink = "https://maps.google.com/?q=$coordString"

    fun copyCoords() {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText("GPS Coordinates", "$coordString\n$shareLink"))
        onNotify("GPS coordinates copied to clipboard.")
    }

    fun shareCoords() {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "TrekGuide Safety Location Share (DEMO)\nCoords: $coordString\nMap: $shareLink\nContact: ${user.emergencyContactName} (${user.emergencyContactPhone})"
            )
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Trek Location"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Safety Beacon",
            subtitle = "SOS, alerts & wearable link",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mandatory clear simulated alert notice
            item {
                SimulationNoticeBanner(
                    text = "SIMULATED SAFETY SYSTEM: Activating SOS logs a local alert record only. No real emergency responders are contacted.",
                    isWarning = true
                )
            }

            // High-Contrast Emergency SOS Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.verticalGradient(listOf(SafetyRed, SafetyRedDeep)))
                        .padding(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(2.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                                .clickable { showSosConfirm = true }
                                .testTag("safety_sos_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Sos, contentDescription = "Trigger simulated SOS", tint = Color.White, modifier = Modifier.size(38.dp))
                                Text("TAP SOS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                        }
                        Text(
                            "Emergency Safety Beacon (Simulated)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            "Emergency Contact: ${user.emergencyContactName} • ${user.emergencyContactPhone}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    if (!granted) {
                                        permLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                    } else {
                                        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                                        val loc = try {
                                            lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                                        } catch (_: SecurityException) { null }
                                        if (loc != null) {
                                            lat = loc.latitude; lng = loc.longitude; locLabel = "Live GPS Fix"
                                        }
                                        onNotify("Location refreshed: $coordString")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = SafetyRedDeep),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Refresh GPS")
                            }
                            OutlinedButton(
                                onClick = { shareCoords() },
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }

            // Location Sharing Bar
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(locLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(
                                coordString,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                            )
                        }
                        IconButton(onClick = { copyCoords() }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy GPS coordinates")
                        }
                    }
                }
            }

            // Wearable Safety Beacon Module (Simulated)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ForestGreenDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("WEARABLE SAFETY BEACON", style = MaterialTheme.typography.labelSmall, color = LimeAccent)
                                Text(wearable.deviceName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            }
                            Switch(
                                checked = wearable.connected,
                                onCheckedChange = { onToggleWearable() }
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            WearableStatTile("Battery", if (wearable.connected) "${wearable.batteryPercent}%" else "--", Icons.Default.BatteryChargingFull, Modifier.weight(1f))
                            WearableStatTile("Status", if (wearable.connected) "Linked" else "Offline", Icons.Default.BluetoothConnected, Modifier.weight(1f))
                            WearableStatTile("GPS", if (wearable.gpsLocked) "Locked" else "Idle", Icons.Default.GpsFixed, Modifier.weight(1f))
                            WearableStatTile("SOS", if (wearable.sosArmed) "Armed" else "Off", Icons.Default.Shield, Modifier.weight(1f))
                        }
                        Text(
                            "Simulated wearable Bluetooth telemetry for MVP demonstration.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Weather Alerts
            item {
                Text("Regional Weather Alerts (Sample)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            }
            items(StaticCatalogs.weatherAlerts, key = { it.id }) { alert ->
                val accent = when (alert.severity) {
                    "High" -> SafetyRed
                    "Moderate" -> WarningAmber
                    else -> InfoTeal
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = accent)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${alert.title} • ${alert.severity}", style = MaterialTheme.typography.titleSmall, color = accent)
                            Text(alert.region, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(alert.recommendation, style = MaterialTheme.typography.bodySmall)
                            Text(alert.updatedLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Interactive Safety Checklist (Rewards Eco Points!)
            item {
                Text("Pre-Hike Safety Checklist (+Eco Points)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            }
            items(StaticCatalogs.safetyChecklist, key = { it.id }) { item ->
                val checked = item.id in checkedChecklistIds
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (checked) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().clickable { onToggleChecklist(item) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(checked = checked, onCheckedChange = { onToggleChecklist(item) })
                        Text(item.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text("+${item.ecoPoints} pts", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ForestGreen)
                    }
                }
            }

            // Hazards & Emergency Contacts
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Malaysia Emergency Directory (Demo Info)", style = MaterialTheme.typography.titleSmall)
                        Text("• National Emergency Hotline: 999\n• Malaysia Civil Defence (APM): 999\n• Sabah Parks Kinabalu HQ: +60 88-523 500\n• Personal Contact: ${user.emergencyContactName} (${user.emergencyContactPhone})", style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider()
                        Text("Key Exit Points", style = MaterialTheme.typography.titleSmall)
                        StaticCatalogs.emergencyExitPoints.forEach { exit ->
                            Text("• $exit", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Past Simulated SOS Logs
            if (alerts.isNotEmpty()) {
                item {
                    Text("Saved Simulated Alert Log", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                }
                items(alerts, key = { it.id }) { record ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${record.status} (SIMULATED)", style = MaterialTheme.typography.labelLarge, color = SafetyRed)
                            Text(
                                String.format(Locale.US, "%.4f, %.4f • %s", record.latitude, record.longitude, formatDate(record.timestampMillis)),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily)
                            )
                            Text(record.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(36.dp).navigationBarsPadding()) }
        }
    }

    if (showSosConfirm) {
        AlertDialog(
            onDismissRequest = { showSosConfirm = false },
            icon = { Icon(Icons.Default.Sos, contentDescription = null, tint = SafetyRed, modifier = Modifier.size(36.dp)) },
            title = { Text("Send Simulated SOS Alert?") },
            text = {
                Text(
                    "This MVP demo will save an emergency record locally with GPS ($coordString) and open simulated rescue confirmation.\n\nNo real emergency responders will be contacted."
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyRed, contentColor = Color.White),
                    onClick = {
                        showSosConfirm = false
                        onTriggerSos(lat, lng, locLabel, "Simulated rescue beacon activated from Safety Dashboard.")
                    }
                ) {
                    Text("Log Simulated Alert")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSosConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun WearableStatTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = LimeAccent, modifier = Modifier.size(18.dp))
        Text(value, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
    }
}
