package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.HikeStats
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun ProfileScreen(
    user: UserEntity,
    stats: HikeStats,
    earnedBadgesCount: Int,
    unreadNotifications: Int,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val initials = user.fullName.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
    val level = StaticCatalogs.levelForPoints(user.ecoPoints)

    val menuItems = listOf(
        Triple("Prayer Times & Qibla", "Always free • Offline compass & schedule", "prayer_qibla" to Icons.Default.Mosque),
        Triple("AI Trek Planner", "Rule-based personalized trails", "planner" to Icons.Default.AutoAwesome),
        Triple("AR Explorer", "Simulated flora & landmark scan", "ar_explorer" to Icons.Default.CameraAlt),
        Triple("Safety Beacon & SOS", "Alerts, checklist & wearable link", "safety" to Icons.Default.Sos),
        Triple("Local Guides Marketplace", "Browse & book certified guides", "guides" to Icons.Default.Groups),
        Triple("My Performance", "Charts & hiking analytics", "performance" to Icons.Default.BarChart),
        Triple("Eco Rewards & Badges", "$earnedBadgesCount unlocked • ${user.ecoPoints} pts", "achievements" to Icons.Default.EmojiEvents),
        Triple("Hiking History", "${stats.totalHikes} completed sessions", "history" to Icons.Default.History),
        Triple("Subscription Plans", "Free • Premium RM14.99 • Expedition RM59.99", "subscription" to Icons.Default.WorkspacePremium),
        Triple("Notifications", if (unreadNotifications > 0) "$unreadNotifications unread alerts" else "All caught up", "notifications" to Icons.Default.Notifications),
        Triple("Settings & Privacy", "Dark mode, password, profile & language", "settings" to Icons.Default.Settings)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(ForestGreen, ForestGreenDeep)))
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (user.avatarUri != null) {
                            AsyncImage(
                                model = Uri.parse(user.avatarUri),
                                contentDescription = "User profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(66.dp).clip(CircleShape)
                            )
                        } else {
                            AvatarCircle(initials, LimeAccentMuted, 66)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(user.fullName, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            Text(user.email, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                PlanBadge(user.membershipPlan)
                                Surface(color = Color.White.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                                    Text(level.name, color = LimeAccent, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ProfileHeroStat("Hikes", "${stats.totalHikes}")
                        ProfileHeroStat("Distance", String.format(Locale.US, "%.1f km", stats.totalDistanceKm))
                        ProfileHeroStat("Elevation", "${stats.totalElevationM}m")
                        ProfileHeroStat("Points", "${user.ecoPoints}")
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        items(menuItems) { (title, subtitle, pair) ->
            val (route, icon) = pair
            Surface(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 5.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onNavigate(route) }
                    .testTag("profile_link_$route"),
                shape = RoundedCornerShape(18.dp),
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
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SafetyRed),
                border = androidx.compose.foundation.BorderStroke(1.dp, SafetyRed.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("profile_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Log Out")
            }
        }
    }
}

@Composable
private fun ProfileHeroStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold), color = LimeAccent)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
    }
}

@Composable
fun SubscriptionScreen(
    user: UserEntity,
    history: List<SubscriptionHistoryEntity>,
    onBack: () -> Unit,
    onSwitchPlan: (SubscriptionPlanSpec) -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Subscription Plans",
            subtitle = "TrekGuide pricing strategy",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SimulationNoticeBanner(
                    text = "SIMULATED SUBSCRIPTION: No real payments or cards are charged when upgrading or cancelling."
                )
            }

            items(StaticCatalogs.subscriptionPlans, key = { it.key }) { plan ->
                val isCurrent = user.membershipPlan == plan.key
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (isCurrent) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        if (isCurrent) 2.dp else 1.dp,
                        if (isCurrent) ForestGreen else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plan.name, style = MaterialTheme.typography.titleLarge)
                                Text(plan.tagline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isCurrent) {
                                PlanBadge(plan.key)
                            }
                        }
                        Text(
                            if (plan.priceMonthlyRm == 0.0) "RM0 / month" else String.format(Locale.US, "RM%.2f / month", plan.priceMonthlyRm),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        plan.features.forEach { feat ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                Text(feat, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (!isCurrent) {
                            Button(
                                onClick = { onSwitchPlan(plan) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (plan.key == "FREE") "Switch to Free Plan" else "Activate ${plan.name} (Simulated)")
                            }
                        } else if (plan.key != "FREE") {
                            OutlinedButton(
                                onClick = { onSwitchPlan(StaticCatalogs.subscriptionPlans.first()) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SafetyRed),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancel Subscription (Simulated)")
                            }
                        }
                    }
                }
            }

            if (history.isNotEmpty()) {
                item {
                    Text("Subscription History", style = MaterialTheme.typography.titleMedium)
                }
                items(history, key = { it.id }) { h ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${h.planName} • ${h.status}", style = MaterialTheme.typography.titleSmall)
                            Text(h.actionLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatDate(h.timestampMillis), style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(36.dp).navigationBarsPadding()) }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    onBack: () -> Unit,
    onMarkRead: (Int) -> Unit,
    onMarkAllRead: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Notifications",
            subtitle = "${notifications.count { !it.isRead }} unread",
            onBack = onBack,
            actions = {
                TextButton(onClick = onMarkAllRead) {
                    Text("Mark All Read")
                }
            }
        )

        if (notifications.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No notifications yet.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { n ->
                    val icon = when (n.category) {
                        "Weather" -> Icons.Default.Thunderstorm
                        "Booking" -> Icons.Default.Groups
                        "Safety" -> Icons.Default.Sos
                        "Achievement" -> Icons.Default.MilitaryTech
                        "Subscription" -> Icons.Default.WorkspacePremium
                        else -> Icons.Default.Notifications
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (!n.isRead) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().clickable { onMarkRead(n.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(icon, contentDescription = null, tint = if (!n.isRead) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall)
                                Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${n.category} • ${formatDate(n.timestampMillis)}", style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                            }
                            if (!n.isRead) {
                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(ForestGreen))
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(36.dp).navigationBarsPadding()) }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    user: UserEntity,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onUpdateProfile: (fullName: String, fitness: String, emergencyName: String, emergencyPhone: String, avatarUri: String?) -> Unit,
    onChangePassword: (current: String, next: String, confirm: String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleNotification: (String, Boolean) -> Unit,
    onToggleShareLocation: (Boolean) -> Unit,
    onTogglePublicProfile: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    BackHandler(onBack = onBack)

    var fullName by remember(user.id) { mutableStateOf(user.fullName) }
    var fitness by remember(user.id) { mutableStateOf(user.fitnessLevel) }
    var emergencyName by remember(user.id) { mutableStateOf(user.emergencyContactName) }
    var emergencyPhone by remember(user.id) { mutableStateOf(user.emergencyContactPhone) }
    var pickedAvatar by remember { mutableStateOf<Uri?>(null) }

    var curPwd by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var cfmPwd by remember { mutableStateOf("") }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) pickedAvatar = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = "Settings & Profile", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Edit Profile
            item {
                SettingsGroup("Edit Profile") {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Beginner", "Intermediate", "Advanced").forEach { lvl ->
                            FilterChip(selected = fitness == lvl, onClick = { fitness = lvl }, label = { Text(lvl) })
                        }
                    }
                    OutlinedTextField(
                        value = emergencyName,
                        onValueChange = { emergencyName = it },
                        label = { Text("Emergency Contact Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emergencyPhone,
                        onValueChange = { emergencyPhone = it },
                        label = { Text("Emergency Contact Phone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (pickedAvatar != null) "New Photo Selected ✓" else "Update Profile Photo")
                    }
                    Button(
                        onClick = {
                            onUpdateProfile(fullName, fitness, emergencyName, emergencyPhone, pickedAvatar?.toString())
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Profile Changes")
                    }
                }
            }

            // Appearance & Language
            item {
                SettingsGroup("Appearance & Language") {
                    SwitchRow("Dark Mode (Outdoor Night)", prefs.darkMode, Icons.Default.DarkMode, onToggleDarkMode)
                    HorizontalDivider()
                    Text("Language Preference", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("English", "Bahasa Malaysia").forEach { lang ->
                            FilterChip(
                                selected = prefs.language == lang,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang) }
                            )
                        }
                    }
                }
            }

            // Notifications & Privacy
            item {
                SettingsGroup("Notifications & Privacy") {
                    SwitchRow("Weather Warnings", prefs.notifyWeather, Icons.Default.Thunderstorm) { onToggleNotification("weather", it) }
                    SwitchRow("Trek Reminders", prefs.notifyReminders, Icons.Default.Alarm) { onToggleNotification("reminders", it) }
                    SwitchRow("Guide Booking Updates", prefs.notifyBookings, Icons.Default.Groups) { onToggleNotification("bookings", it) }
                    SwitchRow("Achievement Alerts", prefs.notifyAchievements, Icons.Default.MilitaryTech) { onToggleNotification("achievements", it) }
                    HorizontalDivider()
                    SwitchRow("Allow GPS Location Sharing", prefs.shareLocationEnabled, Icons.Default.LocationOn, onToggleShareLocation)
                    SwitchRow("Public Leaderboard Profile", prefs.publicProfileEnabled, Icons.Default.Public, onTogglePublicProfile)
                }
            }

            // Change Password
            item {
                SettingsGroup("Change Password") {
                    OutlinedTextField(
                        value = curPwd,
                        onValueChange = { curPwd = it },
                        label = { Text("Current Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it },
                        label = { Text("New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cfmPwd,
                        onValueChange = { cfmPwd = it },
                        label = { Text("Confirm New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            onChangePassword(curPwd, newPwd, cfmPwd)
                            curPwd = ""; newPwd = ""; cfmPwd = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Update Password")
                    }
                }
            }

            item {
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyRed, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Log Out")
                }
                Spacer(Modifier.height(36.dp).navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun SwitchRow(title: String, checked: Boolean, icon: ImageVector, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
