package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import com.example.R
import com.example.data.DuetInvite
import com.example.data.KaraokeSong
import com.example.data.LiveRoom
import com.example.data.RoomMessage
import com.example.data.SampleCatalog
import com.example.data.UiState
import com.example.ui.components.AvatarCircle
import com.example.ui.components.EmptyStageState
import com.example.ui.components.EqualizerBars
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
fun RoomsScreen(
    uiLanguage: String,
    currentUserId: String,
    liveRoomsState: UiState<List<LiveRoom>>,
    duetInvitesState: UiState<List<DuetInvite>>,
    selectedRoomId: String?,
    selectedRoomMessages: List<RoomMessage>,
    onOpenRoom: (String?) -> Unit,
    onCreateRoom: (String, String, String, String, String) -> Unit,
    onJoinSeat: (LiveRoom) -> Unit,
    onEndRoom: (String) -> Unit,
    onSendRoomChat: (LiveRoom, String) -> Unit,
    onSendRoomGift: (LiveRoom, String, Long) -> Unit,
    onCreateDuetInvite: (KaraokeSong, String, String) -> Unit,
    onAcceptDuet: (DuetInvite) -> Unit,
    onReportRoom: (String, String) -> Unit
) {
    val rooms = (liveRoomsState as? UiState.Success)?.data.orEmpty()
    val duets = (duetInvitesState as? UiState.Success)?.data.orEmpty()
    val activeRoom = rooms.firstOrNull { it.id == selectedRoomId }

    if (activeRoom != null) {
        BackHandler { onOpenRoom(null) }
        ActiveLiveRoomView(
            room = activeRoom,
            currentUserId = currentUserId,
            messages = selectedRoomMessages,
            onBack = { onOpenRoom(null) },
            onJoinSeat = { onJoinSeat(activeRoom) },
            onEndRoom = { onEndRoom(activeRoom.id) },
            onSendChat = { text -> onSendRoomChat(activeRoom, text) },
            onSendGift = { name, coins -> onSendRoomGift(activeRoom, name, coins) },
            onReport = { onReportRoom(activeRoom.id, "Inappropriate live room content") }
        )
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateRoomDialog by remember { mutableStateOf(false) }
    var showCreateDuetDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(
                    text = localizedText(uiLanguage, "Live Rooms & Duets", "लाइव रूम और युगल"),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Real-time Firestore stages • WebRTC audio ready for production",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Live Mehfil (${rooms.count { it.status == "live" }})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Duet Invites (${duets.size})") })
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (rooms.isEmpty()) {
                        item {
                            EmptyStageState(
                                icon = Icons.Rounded.Radio,
                                title = "No live rooms yet",
                                description = "Host a public mehfil, singing battle, or open mic stage.",
                                actionLabel = "Host Live Room",
                                onAction = { showCreateRoomDialog = true }
                            )
                        }
                    } else {
                        items(rooms, key = { it.id }) { room ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { onOpenRoom(room.id) },
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                tonalElevation = 2.dp
                            ) {
                                Box(modifier = Modifier.height(142.dp)) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_live_room),
                                        contentDescription = room.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(MidnightVoid.copy(alpha = 0.25f), MidnightVoid.copy(alpha = 0.90f))
                                                )
                                            )
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.align(Alignment.TopStart),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            GradientBadge(
                                                if (room.status == "live") "LIVE • ${room.roomType.uppercase()}" else "ENDED",
                                                if (room.status == "live") RoyalMagenta else Color.Gray,
                                                SaffronDeep
                                            )
                                            Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.55f)) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(Icons.Rounded.People, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                                    Text("${room.listenersCount}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                                }
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.align(Alignment.BottomStart),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(room.title, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                "Host: ${room.hostName} • ${room.language} • ${room.giftsTotalCoins} gift coins",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFE0D6F5)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (duets.isEmpty()) {
                        item {
                            EmptyStageState(
                                icon = Icons.Rounded.Groups,
                                title = "No open duet invites",
                                description = "Post an open, friend, male/female, or group collaboration invite.",
                                actionLabel = "Create Duet Invite",
                                onAction = { showCreateDuetDialog = true }
                            )
                        }
                    } else {
                        items(duets, key = { it.id }) { invite ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                tonalElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AvatarCircle(invite.hostName, size = 46.dp, accent = RoyalMagenta)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(invite.songTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${invite.hostName} • ${invite.language} • ${invite.duetType.replace("_", "/")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (invite.note.isNotBlank()) {
                                            Text(invite.note, style = MaterialTheme.typography.bodySmall, color = PeacockTeal, maxLines = 2)
                                        }
                                    }
                                    if (invite.hostId != currentUserId) {
                                        Button(
                                            onClick = { onAcceptDuet(invite) },
                                            shape = RoundedCornerShape(50),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                        ) { Text("Join") }
                                    } else {
                                        GradientBadge("YOURS", SaffronGold, SaffronDeep, MidnightVoid)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { if (selectedTab == 0) showCreateRoomDialog = true else showCreateDuetDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 96.dp)
                .testTag("rooms_create_fab"),
            containerColor = SaffronGold,
            contentColor = MidnightVoid
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Create room or duet invite")
        }
    }

    if (showCreateRoomDialog) {
        var title by remember { mutableStateOf("") }
        var language by remember { mutableStateOf("Hindi") }
        var roomType by remember { mutableStateOf("mehfil") }
        var isPrivate by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreateRoomDialog = false },
            title = { Text("Host Live Singing Room") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Room Title") },
                        placeholder = { Text("Friday Sufi Mehfil") },
                        singleLine = true
                    )
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("mehfil", "battle", "duet", "open_mic").forEach { t ->
                            FilterChip(selected = roomType == t, onClick = { roomType = t }, label = { Text(t.replace("_", " ")) })
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Hindi", "Punjabi", "Marathi", "Tamil", "Telugu", "Bengali", "Gujarati").forEach { l ->
                            FilterChip(selected = language == l, onClick = { language = l }, label = { Text(l) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Private Room (Invite only)")
                        Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.trim().length >= 2) {
                            onCreateRoom(title, language, roomType, "Royal Mehfil", if (isPrivate) "private" else "public")
                            showCreateRoomDialog = false
                        }
                    }
                ) { Text("Go Live") }
            },
            dismissButton = { TextButton(onClick = { showCreateRoomDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCreateDuetDialog) {
        var selectedSong by remember { mutableStateOf(SampleCatalog.songs.first()) }
        var duetType by remember { mutableStateOf("open") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDuetDialog = false },
            title = { Text("Post Duet Invitation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SampleCatalog.songs.take(6).forEach { s ->
                            FilterChip(selected = selectedSong.id == s.id, onClick = { selectedSong = s }, label = { Text(s.title) })
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("open", "male_female", "friend", "group").forEach { t ->
                            FilterChip(selected = duetType == t, onClick = { duetType = t }, label = { Text(t.replace("_", "/")) })
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note for partner") },
                        placeholder = { Text("Looking for a soulful chorus!") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateDuetInvite(selectedSong, duetType, note)
                        showCreateDuetDialog = false
                    }
                ) { Text("Post Invite") }
            },
            dismissButton = { TextButton(onClick = { showCreateDuetDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ActiveLiveRoomView(
    room: LiveRoom,
    currentUserId: String,
    messages: List<RoomMessage>,
    onBack: () -> Unit,
    onJoinSeat: () -> Unit,
    onEndRoom: () -> Unit,
    onSendChat: (String) -> Unit,
    onSendGift: (String, Long) -> Unit,
    onReport: () -> Unit
) {
    var chatInput by remember { mutableStateOf("") }
    var showGifts by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 86.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Leave room")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(room.title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${room.hostName} • ${room.listenersCount} listening • ${room.giftsTotalCoins} gift coins",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onReport) {
                Icon(Icons.Rounded.Flag, contentDescription = "Report room", tint = CoralAlert)
            }
            if (room.hostId == currentUserId && room.status == "live") {
                IconButton(onClick = onEndRoom) {
                    Icon(Icons.Rounded.Stop, contentDescription = "End live room", tint = CoralAlert)
                }
            }
        }

        // Singing Stage Seat Grid (8 seats)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GradientBadge(if (room.status == "live") "LIVE STAGE" else "ENDED", RoyalMagenta, SaffronDeep)
                    EqualizerBars(modifier = Modifier.width(90.dp).height(20.dp), level = 0.7f, isPlaying = room.status == "live", barCount = 12)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (idx in 0 until 4) {
                        val occupant = room.seatsSummary.getOrNull(idx)
                        SeatBadge(seatNo = idx + 1, name = occupant, isHost = idx == 0)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (idx in 4 until 8) {
                        val occupant = room.seatsSummary.getOrNull(idx)
                        SeatBadge(seatNo = idx + 1, name = occupant, isHost = false)
                    }
                }
                if (room.status == "live") {
                    OutlinedButton(
                        onClick = onJoinSeat,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Take a Singing Seat")
                    }
                }
                Text(
                    "Note: Live voice streaming requires a WebRTC/LiveKit media server in production.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live Chat Feed
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Text(
                        "Say hello or send a virtual gift to kick off the mehfil!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isGift = msg.messageType == "gift"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isGift) SaffronGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isGift) {
                                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "${msg.senderName}: ",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isGift) WarmGold else PeacockTeal,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isGift) "Sent ${msg.text} (${msg.giftCoins} coins)" else msg.text,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        // Gift Drawer
        if (showGifts) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SampleCatalog.gifts.forEach { gift ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSendGift(gift.name, gift.coins)
                                showGifts = false
                            },
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(gift.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text("${gift.coins} coins", style = MaterialTheme.typography.labelSmall, color = SaffronGold)
                        }
                    }
                }
            }
        }

        // Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = { showGifts = !showGifts }) {
                Icon(Icons.Rounded.CardGiftcard, contentDescription = "Send virtual gift", tint = SaffronGold)
            }
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Cheer the singer...") },
                singleLine = true,
                shape = RoundedCornerShape(50)
            )
            IconButton(
                onClick = {
                    if (chatInput.isNotBlank()) {
                        onSendChat(chatInput)
                        chatInput = ""
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun SeatBadge(seatNo: Int, name: String?, isHost: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (name != null) {
            AvatarCircle(name, size = 44.dp, accent = if (isHost) SaffronGold else PeacockTeal)
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = "Open seat $seatNo", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
        Text(
            text = name?.split(" ")?.firstOrNull() ?: "Seat $seatNo",
            style = MaterialTheme.typography.labelSmall,
            color = if (isHost) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
