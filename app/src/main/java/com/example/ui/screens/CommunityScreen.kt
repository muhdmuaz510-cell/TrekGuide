package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.flow.Flow

@Composable
fun CommunityScreen(
    posts: List<CommunityPostEntity>,
    events: List<CommunityEventEntity>,
    leaderboard: List<UserEntity>,
    trails: List<TrailEntity>,
    currentUserName: String,
    observeComments: (Int) -> Flow<List<CommunityCommentEntity>>,
    onCreatePost: (trailName: String, content: String, distKm: Double?, elevM: Int?, photoUri: String?, category: String) -> Unit,
    onToggleLike: (CommunityPostEntity) -> Unit,
    onAddComment: (Int, String) -> Unit,
    onToggleJoinEvent: (CommunityEventEntity) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Feed, 1 = Events, 2 = Leaderboard
    var showCreateDialog by remember { mutableStateOf(false) }
    var activeCommentsPost by remember { mutableStateOf<CommunityPostEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            if (activeTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateDialog = true },
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    text = { Text("Share Hike") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(bottom = 78.dp).testTag("community_new_post_fab")
                )
            }
        }
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Community", style = MaterialTheme.typography.headlineMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp)
                ) {
                    listOf("Feed", "Group Hikes", "Leaderboard").forEachIndexed { idx, label ->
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
                            Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    0 -> {
                        items(posts, key = { it.id }) { post ->
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        AvatarCircle(post.authorInitials, ForestGreen, 42)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                                            Text("${post.authorBadge} • ${post.trailName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Surface(color = LimeContainer, shape = RoundedCornerShape(50)) {
                                            Text(post.category, style = MaterialTheme.typography.labelSmall, color = ForestGreenDeep, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                        }
                                    }

                                    Text(post.content, style = MaterialTheme.typography.bodyMedium)

                                    if (post.photoUri != null) {
                                        AsyncImage(
                                            model = Uri.parse(post.photoUri),
                                            contentDescription = "Community hike photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(16.dp))
                                        )
                                    }

                                    if (post.distanceKm != null || post.elevationM != null) {
                                        Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(12.dp)) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                                            ) {
                                                post.distanceKm?.let { Text("Distance: $it km", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ForestGreen) }
                                                post.elevationM?.let { Text("Elevation: ${it}m", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = InfoTeal) }
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = { onToggleLike(post) }) {
                                            Icon(
                                                if (post.isLikedByMe) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Like post",
                                                tint = if (post.isLikedByMe) SafetyRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("${post.likesCount}")
                                        }
                                        TextButton(onClick = { activeCommentsPost = post }) {
                                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Comments", modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("${post.commentsCount} Comments")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            SimulationNoticeBanner(text = "Demonstration community group events stored locally.")
                        }
                        items(events, key = { it.id }) { event ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(event.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        DifficultyBadge(event.difficulty)
                                    }
                                    Text("${event.trailName} • ${event.dateLabel}", style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                                    Text("Hosted by ${event.organizer}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    LinearProgressIndicator(
                                        progress = { (event.slotsFilled.toFloat() / event.slotsTotal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${event.slotsFilled}/${event.slotsTotal} hikers joined", style = MaterialTheme.typography.labelSmall)
                                        Button(
                                            onClick = { onToggleJoinEvent(event) },
                                            colors = if (event.isJoined) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                                            else ButtonDefaults.buttonColors(),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(if (event.isJoined) "Leave" else "Join Event")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        itemsIndexed(leaderboard, key = { _, u -> u.id }) { idx, member ->
                            val isMe = member.fullName == currentUserName
                            val initials = member.fullName.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("")
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isMe) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isMe) ForestGreen else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        "#${idx + 1}",
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = OutfitFontFamily),
                                        color = if (idx == 0) SummitGold else ForestGreen,
                                        modifier = Modifier.width(34.dp)
                                    )
                                    AvatarCircle(initials, if (idx == 0) SummitGold else ForestGreen, 42)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            member.fullName + if (isMe) " (You)" else "",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            StaticCatalogs.levelForPoints(member.ecoPoints).name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        "${member.ecoPoints} pts",
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold),
                                        color = ForestGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var content by remember { mutableStateOf("") }
        var selectedTrail by remember { mutableStateOf(trails.firstOrNull()?.name ?: "Bukit Broga") }
        var photoUri by remember { mutableStateOf<Uri?>(null) }
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) photoUri = uri
        }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Share Your Hike") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = selectedTrail,
                        onValueChange = { selectedTrail = it },
                        label = { Text("Trail Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Trail report, tip, or eco moment") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (photoUri != null) "Photo Attached ✓" else "Attach Photo (Optional)")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val t = trails.firstOrNull { it.name.equals(selectedTrail, true) }
                    onCreatePost(selectedTrail, content, t?.distanceKm, t?.elevationM, photoUri?.toString(), "Trip Report")
                    showCreateDialog = false
                }) { Text("Post") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }

    activeCommentsPost?.let { post ->
        val comments by observeComments(post.id).collectAsStateWithLifecycle(initialValue = emptyList())
        var draft by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { activeCommentsPost = null },
            title = { Text("Comments • ${post.trailName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (comments.isEmpty()) {
                        Text("Be the first to cheer on ${post.authorName}!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        comments.forEach { c ->
                            Column {
                                Text(c.authorName, style = MaterialTheme.typography.labelLarge)
                                Text(c.content, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Write a comment...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (draft.isNotBlank()) {
                        onAddComment(post.id, draft)
                        draft = ""
                    }
                }) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { activeCommentsPost = null }) { Text("Close") }
            }
        )
    }
}
