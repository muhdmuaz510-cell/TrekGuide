package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.TopographicBackgroundOverlay
import com.example.ui.components.formatDate
import com.example.ui.theme.*

@Composable
fun AchievementsScreen(
    user: UserEntity,
    badgeProgress: List<BadgeProgressEntity>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val progressMap = badgeProgress.associateBy { it.badgeKey }
    val level = StaticCatalogs.levelForPoints(user.ecoPoints)
    val span = (level.maxPoints - level.minPoints).coerceAtLeast(1)
    val ratio = ((user.ecoPoints - level.minPoints).toFloat() / span).coerceIn(0f, 1f)
    val earnedCount = badgeProgress.count { it.isEarned }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Eco Rewards",
            subtitle = "$earnedCount of ${StaticCatalogs.badges.size} badges unlocked",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Level Progress Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(ForestGreen, ForestGreenDeep)))
                ) {
                    TopographicBackgroundOverlay(modifier = Modifier.matchParentSize())
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("CURRENT RANK", style = MaterialTheme.typography.labelSmall, color = LimeAccent)
                                Text(level.name, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            }
                            Surface(color = LimeAccent, shape = RoundedCornerShape(50)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Eco, contentDescription = null, tint = ForestGreenDeep, modifier = Modifier.size(16.dp))
                                    Text("${user.ecoPoints} pts", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = ForestGreenDeep)
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = LimeAccent,
                            trackColor = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50))
                        )
                        Text(
                            "${level.maxPoints - user.ecoPoints} Eco Points to reach the next explorer tier!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Tier Roadmap
            item {
                Text("Explorer Levels", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StaticCatalogs.explorerLevels.forEach { tier ->
                        val reached = user.ecoPoints >= tier.minPoints
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (tier.name == level.name) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (reached) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (reached) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(tier.name, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text("${tier.minPoints}+ pts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                Text("Digital Badges", style = MaterialTheme.typography.titleMedium)
            }

            items(StaticCatalogs.badges, key = { it.key }) { def ->
                val state = progressMap[def.key]
                val earned = state?.isEarned == true
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (earned) ForestGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(if (earned) LimeContainer else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (earned) Icons.Default.MilitaryTech else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (earned) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(def.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "+${def.pointsReward} pts",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (earned) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(def.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                if (earned && state?.earnedAtMillis != null) "Earned on ${formatDate(state.earnedAtMillis)}" else def.requirementLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (earned) ForestGreen else WarningAmber
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(36.dp).navigationBarsPadding()) }
        }
    }
}
