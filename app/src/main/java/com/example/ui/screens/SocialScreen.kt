package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Comment
import com.example.data.DirectMessage
import com.example.data.KaraokeSong
import com.example.data.PublicProfile
import com.example.data.Recording
import com.example.data.SampleCatalog
import com.example.data.UiState
import com.example.ui.components.AvatarCircle
import com.example.ui.components.EmptyStageState
import com.example.ui.components.GradientBadge
import com.example.ui.components.localizedText
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.RoyalMagenta
import com.example.ui.theme.SaffronDeep
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.WarmGold

@Composable
fun SocialScreen(
    uiLanguage: String,
    currentUserId: String,
    initialTab: Int = 0,
    feedState: UiState<List<Recording>>,
    singersState: UiState<List<PublicProfile>>,
    followingIds: Set<String>,
    blockedIds: Set<String>,
    selectedComments: List<Comment>,
    directMessagesState: UiState<List<DirectMessage>>,
    onLikeRecording: (Recording) -> Unit,
    onOpenComments: (String?) -> Unit,
    onPostComment: (Recording, String) -> Unit,
    onToggleFollow: (PublicProfile) -> Unit,
    onBlockUser: (String, String) -> Unit,
    onSubmitReport: (String, String, String, String) -> Unit,
    onSendDirectMessage: (String, String) -> Unit,
    onSingContestSong: (KaraokeSong, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var commentTarget by remember { mutableStateOf<Recording?>(null) }
    var reportTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var chatTarget by remember { mutableStateOf<PublicProfile?>(null) }

    val recordings = (feedState as? UiState.Success)?.data.orEmpty().filter { it.userId !in blockedIds }
    val singers = (singersState as? UiState.Success)?.data.orEmpty().filter { it.userId !in blockedIds }
    val allMessages = (directMessagesState as? UiState.Success)?.data.orEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = localizedText(uiLanguage, "Community & Contests", "समुदाय और प्रतियोगिताएं"),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Singing feed, leaderboards, DMs & AI-scored battles",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Feed") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Contests") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Singers") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (recordings.isEmpty()) {
                        item {
                            EmptyStageState(
                                icon = Icons.Rounded.GraphicEq,
                                title = "The stage is ready",
                                description = "Publish your first recording from the Singing Studio to appear on the community feed!"
                            )
                        }
                    } else {
                        items(recordings, key = { it.id }) { rec ->
                            RecordingFeedCard(
                                recording = rec,
                                isSelf = rec.userId == currentUserId,
                                onLike = { onLikeRecording(rec) },
                                onComment = {
                                    commentTarget = rec
                                    onOpenComments(rec.id)
                                },
                                onShare = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Listen to ${rec.artistDisplayName} singing \"${rec.songTitle}\" (${rec.overallScore}/100 AI score) on Indian Karaoke!"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share performance"))
                                },
                                onReport = { reportTarget = "recording" to rec.id },
                                onBlock = { onBlockUser(rec.userId, rec.artistDisplayName) }
                            )
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .clip(RoundedCornerShape(22.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_contest_banner),
                                contentDescription = "Competitions banner",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MidnightVoid.copy(alpha = 0.58f))
                                    .padding(18.dp)
                            ) {
                                Column(modifier = Modifier.align(Alignment.CenterStart), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    GradientBadge("AI + PUBLIC VOTING")
                                    Text("Singing Championships", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Win coins, verified badges & digital certificates", style = MaterialTheme.typography.bodySmall, color = Color(0xFFEAE1FA))
                                }
                            }
                        }
                    }

                    items(SampleCatalog.competitions, key = { it.id }) { comp ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            tonalElevation = 2.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    GradientBadge(comp.cadence.uppercase(), RoyalMagenta, SaffronGold)
                                    Text(comp.endsIn, style = MaterialTheme.typography.labelSmall, color = PeacockTeal)
                                }
                                Text(comp.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("${comp.language} • ${comp.participantsLabel} • Prize: ${comp.prizePool}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Button(
                                    onClick = { onSingContestSong(SampleCatalog.byId(comp.songId), "contest") },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Enter Contest in Studio")
                                }
                            }
                        }
                    }

                    item {
                        Text("Top Singers Leaderboard", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp))
                    }

                    items(singers.take(10), key = { "lb_${it.userId}" }) { singer ->
                        val rank = singers.indexOf(singer) + 1
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    "#$rank",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (rank <= 3) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(34.dp)
                                )
                                AvatarCircle(singer.displayName, size = 40.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(singer.displayName, style = MaterialTheme.typography.titleMedium)
                                    Text("${singer.recordingsCount} songs • ${singer.badges.firstOrNull() ?: "Rising Star"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("${singer.totalScore} pts", style = MaterialTheme.typography.labelLarge, color = SaffronGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            2 -> {
                var search by remember { mutableStateOf("") }
                val filteredSingers = singers.filter {
                    search.isBlank() || it.displayName.lowercase().contains(search.lowercase()) || it.handle.lowercase().contains(search.lowercase())
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Search singers") },
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )
                    }
                    items(filteredSingers, key = { it.userId }) { singer ->
                        val isFollowing = followingIds.contains(singer.userId)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AvatarCircle(singer.displayName, size = 46.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(singer.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (singer.verifiedArtist) {
                                            Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = PeacockTeal, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text("@${singer.handle} • ${singer.onlineStatus}", style = MaterialTheme.typography.bodySmall, color = EmeraldLive)
                                }
                                if (singer.userId != currentUserId) {
                                    IconButton(onClick = { chatTarget = singer }) {
                                        Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "Message ${singer.displayName}", tint = PeacockTeal)
                                    }
                                    if (isFollowing) {
                                        OutlinedButton(onClick = { onToggleFollow(singer) }, shape = RoundedCornerShape(50)) { Text("Following") }
                                    } else {
                                        Button(onClick = { onToggleFollow(singer) }, shape = RoundedCornerShape(50)) { Text("Follow") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Comments Dialog
    commentTarget?.let { rec ->
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = {
                commentTarget = null
                onOpenComments(null)
            },
            title = { Text("Comments • ${rec.songTitle}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (selectedComments.isEmpty()) {
                        Text("Be the first to cheer for ${rec.artistDisplayName}!", style = MaterialTheme.typography.bodySmall)
                    } else {
                        selectedComments.takeLast(8).forEach { c ->
                            Text("${c.authorName}: ${c.text}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("Add a comment") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (text.isNotBlank()) {
                        onPostComment(rec, text)
                        text = ""
                    }
                }) { Text("Post") }
            },
            dismissButton = {
                TextButton(onClick = {
                    commentTarget = null
                    onOpenComments(null)
                }) { Text("Close") }
            }
        )
    }

    // Direct Message Dialog
    chatTarget?.let { singer ->
        var msgText by remember { mutableStateOf("") }
        val convo = allMessages.filter { singer.userId in it.participantIds && currentUserId in it.participantIds }
        AlertDialog(
            onDismissRequest = { chatTarget = null },
            title = { Text("Chat with ${singer.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (convo.isEmpty()) {
                        Text("Send a greeting or plan your next duet!", style = MaterialTheme.typography.bodySmall)
                    } else {
                        convo.takeLast(8).forEach { m ->
                            Text(
                                "${if (m.senderId == currentUserId) "You" else m.senderName}: ${m.text}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    OutlinedTextField(
                        value = msgText,
                        onValueChange = { msgText = it },
                        label = { Text("Message") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (msgText.isNotBlank()) {
                        onSendDirectMessage(singer.userId, msgText)
                        msgText = ""
                    }
                }) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Send")
                }
            },
            dismissButton = { TextButton(onClick = { chatTarget = null }) { Text("Close") } }
        )
    }

    // Report Dialog
    reportTarget?.let { (type, id) ->
        var reason by remember { mutableStateOf("Spam or harassment") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text("Report Content") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason") })
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Details (optional)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitReport(type, id, reason, details)
                    reportTarget = null
                }) { Text("Submit Report") }
            },
            dismissButton = { TextButton(onClick = { reportTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun RecordingFeedCard(
    recording: Recording,
    isSelf: Boolean,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onShare: () -> Unit,
    onReport: () -> Unit,
    onBlock: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AvatarCircle(recording.artistDisplayName, size = 42.dp, accent = RoyalMagenta)
                Column(modifier = Modifier.weight(1f)) {
                    Text(recording.artistDisplayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${recording.language} • ${recording.mode.uppercase()} • ${recording.vocalStyle}", style = MaterialTheme.typography.labelSmall, color = PeacockTeal)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(SaffronGold, RoyalMagenta)))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("${recording.overallScore}/100", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(recording.songTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (recording.caption.isNotBlank()) {
                    Text(recording.caption, style = MaterialTheme.typography.bodyMedium)
                }
                if (recording.aiFeedbackSummary.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Text(
                            "AI Coach: ${recording.aiFeedbackSummary}",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onLike) {
                        Icon(Icons.Rounded.Favorite, contentDescription = "Like recording", tint = RoyalMagenta)
                    }
                    Text("${recording.likesCount}", style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = onComment) {
                        Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "Comments")
                    }
                    Text("${recording.commentsCount}", style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share recording")
                    }
                }
                if (!isSelf) {
                    Row {
                        IconButton(onClick = onReport) {
                            Icon(Icons.Rounded.Flag, contentDescription = "Report", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = onBlock) {
                            Icon(Icons.Rounded.Block, contentDescription = "Block user", tint = CoralAlert)
                        }
                    }
                }
            }
        }
    }
}
