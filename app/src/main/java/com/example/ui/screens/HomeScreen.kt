package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.R
import com.example.data.DuetInvite
import com.example.data.KaraokeSong
import com.example.data.LiveRoom
import com.example.data.PublicProfile
import com.example.data.SampleCatalog
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.AnimatedSoundwave
import com.example.ui.components.AvatarCircle
import com.example.ui.components.GradientBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatDuration
import com.example.ui.components.localizedText
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.RoyalMagenta
import com.example.ui.theme.SaffronDeep
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.WarmGold

@Composable
fun HomeScreen(
    uiLanguage: String,
    profileState: UiState<UserProfile?>,
    liveRoomsState: UiState<List<LiveRoom>>,
    duetInvitesState: UiState<List<DuetInvite>>,
    singersState: UiState<List<PublicProfile>>,
    onSingSong: (KaraokeSong, String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenRooms: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onOpenContests: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onAcceptDuet: (DuetInvite) -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val liveRooms = (liveRoomsState as? UiState.Success)?.data.orEmpty().filter { it.status == "live" }
    val duets = (duetInvitesState as? UiState.Success)?.data.orEmpty()
    val singers = (singersState as? UiState.Success)?.data.orEmpty()

    var selectedLanguage by remember { mutableStateOf("All") }
    val filteredTrending = remember(selectedLanguage) {
        SampleCatalog.songs.filter {
            (selectedLanguage == "All" || it.language == selectedLanguage) && it.trending
        }.ifEmpty {
            SampleCatalog.songs.filter { selectedLanguage == "All" || it.language == selectedLanguage }
        }
    }
    val newReleases = remember { SampleCatalog.songs.filter { it.newRelease } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Brand Header + Coins & Streak
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = localizedText(uiLanguage, "Indian Karaoke", "इंडियन कराओके"),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = localizedText(
                            uiLanguage,
                            "Namaste, ${profile?.displayName?.split(" ")?.firstOrNull() ?: "Singer"}",
                            "नमस्ते, ${profile?.displayName?.split(" ")?.firstOrNull() ?: "गायक"}"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onClaimDailyReward)
                            .testTag("home_coins_chip"),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Rounded.MonetizationOn,
                                contentDescription = "Coins balance",
                                tint = SaffronGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${profile?.coins ?: 0}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = RoyalMagenta.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Daily streak",
                                tint = RoyalMagenta,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${profile?.streakDays ?: 1}d",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // Featured Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(210.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(SaffronGold.copy(alpha = 0.6f), RoyalMagenta.copy(alpha = 0.5f))),
                        RoundedCornerShape(26.dp)
                    )
                    .clickable { onSingSong(SampleCatalog.songs.first(), "solo") }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_stage),
                    contentDescription = "Featured Indian Karaoke stage",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MidnightVoid.copy(alpha = 0.92f),
                                    MidnightVoid.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradientBadge("LIVE STAGE • NEW")
                        GradientBadge("AI COACH", PeacockTeal, Color(0xFF0E7490))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = localizedText(uiLanguage, "Kesar Saanjh", "केसर साँझ"),
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Raag Yaman • Hindi • Male & Female Keys",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE6DCF5)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { onSingSong(SampleCatalog.songs.first(), "solo") },
                            modifier = Modifier.testTag("hero_sing_now_button"),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SaffronGold,
                                contentColor = MidnightVoid
                            )
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Sing now", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(localizedText(uiLanguage, "Sing Now", "अभी गाएं"), fontWeight = FontWeight.Bold)
                        }
                        AnimatedSoundwave(
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp),
                            amplitude = 0.65f,
                            isActive = true
                        )
                    }
                }
            }
        }

        // Karaoke Language Categories Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = localizedText(uiLanguage, "Regional Categories", "भारतीय भाषाएँ"),
                    actionLabel = localizedText(uiLanguage, "Library", "लाइब्रेरी"),
                    onAction = onOpenLibrary
                )
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SampleCatalog.supportedLanguages.forEach { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = lang },
                            label = { Text(lang) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        }

        // Trending Songs Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = localizedText(uiLanguage, "Trending Songs", "ट्रेंडिंग गीत"),
                    subtitle = localizedText(uiLanguage, "Synced lyrics with Raga backing synth", "सिंक्ड लिरिक्स और राग बैकग्राउंड")
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTrending, key = { it.id }) { song ->
                        SongCarouselCard(song = song, onSing = { onSingSong(song, "solo") })
                    }
                }
            }
        }

        // Daily Challenge & Reward Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onClaimDailyReward),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    SaffronDeep.copy(alpha = 0.2f),
                                    RoyalMagenta.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(WarmGold, SaffronDeep))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = "Daily Challenge", tint = MidnightVoid, modifier = Modifier.size(28.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = localizedText(uiLanguage, "Daily Sur Challenge", "डेली सुर चैलेंज"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap to claim daily coins • Streak ${profile?.streakDays ?: 1} days",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SaffronGold
                    ) {
                        Text(
                            text = localizedText(uiLanguage, "Claim", "लें"),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MidnightVoid,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Live Singing Rooms
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = localizedText(uiLanguage, "Live Singing Rooms", "लाइव सिंगिंग रूम"),
                    subtitle = "${liveRooms.size} active mehfil stages right now",
                    actionLabel = localizedText(uiLanguage, "Explore", "देखें"),
                    onAction = onOpenRooms
                )
                if (liveRooms.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(140.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenRooms)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_live_room),
                            contentDescription = "Live mehfil rooms",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MidnightVoid.copy(alpha = 0.62f))
                                .padding(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.align(Alignment.CenterStart),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GradientBadge("HOST A MEHFIL", EmeraldLive, PeacockTeal, MidnightVoid)
                                Text(
                                    text = "Start the first live singing room today",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Invite singers, take seats, chat & send virtual gifts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0D6F5)
                                )
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(liveRooms.take(8), key = { it.id }) { room ->
                            LiveRoomPreviewCard(room = room, onClick = { onOpenRoom(room.id) })
                        }
                    }
                }
            }
        }

        // Music Contests Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(152.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenContests)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_contest_banner),
                    contentDescription = "Music Contests arena",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(MidnightVoid.copy(alpha = 0.90f), MidnightVoid.copy(alpha = 0.35f))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.CenterStart),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GradientBadge("COMPETITIONS & BATTLES")
                        Text(
                            text = localizedText(uiLanguage, "Grand Indian Karaoke Cup", "ग्रैंड इंडियन कराओके कप"),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Daily • Weekly • Monthly • AI + Public Voting",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE8DEF8)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                            Text("50,000 Coins + Verified Badge", style = MaterialTheme.typography.labelMedium, color = WarmGold)
                        }
                    }
                }
            }
        }

        // Open Duets
        if (duets.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = localizedText(uiLanguage, "Popular Duets", "लोकप्रिय युगल गीत"),
                        subtitle = "Join an open collaboration"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(duets.take(6), key = { it.id }) { invite ->
                            Surface(
                                modifier = Modifier
                                    .width(230.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onAcceptDuet(invite) },
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                tonalElevation = 2.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AvatarCircle(invite.hostName, size = 34.dp, accent = RoyalMagenta)
                                        Column {
                                            Text(invite.hostName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(invite.duetType.replace("_", " / ").uppercase(), style = MaterialTheme.typography.labelSmall, color = PeacockTeal)
                                        }
                                    }
                                    Text(invite.songTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${invite.language} • Join Duet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // New Releases
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = localizedText(uiLanguage, "New Releases", "नए रिलीज़"),
                    subtitle = "Fresh originals across Indian languages"
                )
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    newReleases.forEach { song ->
                        CompactSongRow(song = song, onSing = { onSingSong(song, "solo") }, onDuet = { onSingSong(song, "duet") })
                    }
                }
            }
        }

        // Popular Singers Leaderboard Strip
        if (singers.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = localizedText(uiLanguage, "Popular Singers", "लोकप्रिय गायक"),
                        subtitle = "Top community performers"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(singers.take(10), key = { it.userId }) { singer ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                tonalElevation = 1.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(122.dp)
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AvatarCircle(singer.displayName, size = 50.dp)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            singer.displayName.split(" ").firstOrNull() ?: singer.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (singer.verifiedArtist) {
                                            Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = PeacockTeal, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Text(
                                        "${singer.totalScore} pts",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SaffronGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SongCarouselCard(
    song: KaraokeSong,
    onSing: () -> Unit
) {
    val accent = Color(song.accentHex)
    Surface(
        modifier = Modifier
            .width(188.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onSing),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(accent.copy(alpha = 0.85f), Color(0xFF1F1240))
                        )
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = song.language.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Icon(
                    Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier
                        .size(46.dp)
                        .align(Alignment.BottomEnd)
                )
                Text(
                    text = song.ragaName,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    song.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${song.artist} • ${formatDuration(song.durationSec)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(song.category, style = MaterialTheme.typography.labelSmall, color = accent)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Sing ${song.title}", tint = MidnightVoid, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun LiveRoomPreviewCard(
    room: LiveRoom,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(236.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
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
                            listOf(MidnightVoid.copy(alpha = 0.28f), MidnightVoid.copy(alpha = 0.90f))
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GradientBadge("LIVE", RoyalMagenta, SaffronDeep)
                    Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.5f)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.People, contentDescription = "Listeners", tint = Color.White, modifier = Modifier.size(12.dp))
                            Text("${room.listenersCount}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
                Column(modifier = Modifier.align(Alignment.BottomStart), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(room.title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${room.hostName} • ${room.language}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE0D6F5))
                }
            }
        }
    }
}

@Composable
fun CompactSongRow(
    song: KaraokeSong,
    onSing: () -> Unit,
    onDuet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(song.accentHex)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSing),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(accent, Color(0xFF28194E)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(song.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${song.artist} • ${song.language} • ${song.ragaName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${formatDuration(song.durationSec)} • ${song.licenseBadge}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDuet),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Groups,
                            contentDescription = "Duet ${song.title}",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onSing),
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Mic,
                            contentDescription = "Sing ${song.title}",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
