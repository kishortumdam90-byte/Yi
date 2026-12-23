package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.NotificationItem
import com.example.data.Recording
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.example.ui.components.AvatarCircle
import com.example.ui.components.GlassStatCard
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
fun ProfileScreen(
    uiLanguage: String,
    darkTheme: Boolean,
    isAdmin: Boolean,
    profileState: UiState<UserProfile?>,
    myRecordingsState: UiState<List<Recording>>,
    walletState: UiState<List<WalletTransaction>>,
    notificationsState: UiState<List<NotificationItem>>,
    blockedIds: Set<String>,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSetUiLanguage: (String) -> Unit,
    onClaimDailyReward: () -> Unit,
    onSaveSafetyPrefs: (String, Boolean, String, String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onMarkNotificationSeen: (String) -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val myRecordings = (myRecordingsState as? UiState.Success)?.data.orEmpty()
    val wallet = (walletState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()

    var showSafetyDialog by remember { mutableStateOf(false) }
    var showInfraDialog by remember { mutableStateOf(false) }
    var showCertificateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header Card
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(SaffronDeep.copy(alpha = 0.22f), Color.Transparent)
                            )
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!profile?.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profile?.photoUrl,
                            contentDescription = "Profile photo",
                            modifier = Modifier
                                .size(78.dp)
                                .clip(CircleShape)
                                .border(2.dp, SaffronGold, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        AvatarCircle(profile?.displayName ?: "Singer", size = 78.dp, accent = SaffronGold)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            profile?.displayName ?: "Swar Singer",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (isAdmin) {
                            Icon(Icons.Rounded.Verified, contentDescription = "Admin", tint = PeacockTeal, modifier = Modifier.size(20.dp))
                        }
                    }
                    Text(
                        "@${profile?.handle ?: "singer"} • ${profile?.bio ?: "Indian Karaoke vocalist"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradientBadge(if (profile?.vipMember == true) "VIP ARTIST" else "FREE STAGE", SaffronGold, RoyalMagenta)
                        GradientBadge("STREAK ${profile?.streakDays ?: 1}D", PeacockTeal, Color(0xFF0E7490))
                    }
                }
            }
        }

        // Stats Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassStatCard("Coins", "${profile?.coins ?: 0}", Icons.Rounded.MonetizationOn, SaffronGold, Modifier.weight(1f), onClaimDailyReward)
                GlassStatCard("Songs", "${profile?.recordingsCount ?: myRecordings.size}", Icons.Rounded.MusicNote, RoyalMagenta, Modifier.weight(1f))
                GlassStatCard("Following", "${profile?.followingCount ?: 0}", Icons.Rounded.EmojiEvents, PeacockTeal, Modifier.weight(1f))
            }
        }

        // Rewards & Daily Claim
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(localizedText(uiLanguage, "Coins & Rewards Wallet", "कॉइन्स और रिवॉर्ड वॉलेट"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Daily streaks, singing bonuses & transparent ledger", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(onClick = onClaimDailyReward, shape = RoundedCornerShape(50)) {
                            Text("Claim")
                        }
                    }

                    if (wallet.isEmpty()) {
                        Text("No wallet activity yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        wallet.take(5).forEach { tx ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(tx.title, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (tx.amount >= 0) "+${tx.amount}" else "${tx.amount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (tx.amount >= 0) EmeraldLive else CoralAlert,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(
                        "Subscriptions & real-money coin packs require Google Play Billing integration in production.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Settings: Theme, Language, Safety, Certificate, Infra
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = SaffronGold)
                            Text(localizedText(uiLanguage, "Dark Stage Theme", "डार्क स्टेज थीम"), style = MaterialTheme.typography.bodyLarge)
                        }
                        Switch(checked = darkTheme, onCheckedChange = onToggleDarkTheme, modifier = Modifier.testTag("theme_toggle_switch"))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = PeacockTeal)
                            Text("App Language", style = MaterialTheme.typography.bodyLarge)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("English", "Hindi").forEach { lang ->
                                FilterChip(selected = uiLanguage == lang, onClick = { onSetUiLanguage(lang) }, label = { Text(if (lang == "Hindi") "हिन्दी" else "EN") })
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showSafetyDialog = true }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = EmeraldLive)
                            Column {
                                Text("Privacy & User Safety", style = MaterialTheme.typography.bodyLarge)
                                Text("Privacy: ${profile?.privacyLevel ?: "public"} • Blocked: ${blockedIds.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("Edit", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showCertificateDialog = true }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = WarmGold)
                            Column {
                                Text("Digital Singing Certificate", style = MaterialTheme.typography.bodyLarge)
                                Text("Achievement badge showcase", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("View", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showInfraDialog = true }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = SaffronGold)
                            Column {
                                Text("Platform & External Services", style = MaterialTheme.typography.bodyLarge)
                                Text("Licensed catalogs, WebRTC, Play Billing, FCM", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("Info", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Admin Dashboard Entry (only shown for verified admin)
        if (isAdmin) {
            item {
                Button(
                    onClick = onOpenAdmin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_admin_dashboard_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PeacockTeal, contentColor = MidnightVoid)
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Admin Dashboard", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Notifications
        if (notifications.isNotEmpty()) {
            item {
                Text("Notifications", style = MaterialTheme.typography.titleLarge)
            }
            items(notifications.take(4), key = { it.id }) { notif ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onMarkNotificationSeen(notif.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = if (notif.seen) MaterialTheme.colorScheme.onSurfaceVariant else SaffronGold
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(notif.title, style = MaterialTheme.typography.titleSmall)
                            Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // My Recordings
        if (myRecordings.isNotEmpty()) {
            item {
                Text("My Recordings (${myRecordings.size})", style = MaterialTheme.typography.titleLarge)
            }
            items(myRecordings.take(6), key = { it.id }) { rec ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.songTitle, style = MaterialTheme.typography.titleMedium)
                            Text("${rec.language} • ${rec.mode.uppercase()} • ${rec.visibility}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        GradientBadge("${rec.overallScore} PTS", SaffronGold, RoyalMagenta)
                    }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CoralAlert)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", color = CoralAlert)
            }
        }
    }

    if (showSafetyDialog) {
        var privacy by remember { mutableStateOf(profile?.privacyLevel ?: "public") }
        var parental by remember { mutableStateOf(profile?.parentalSafety ?: false) }
        var prefLang by remember { mutableStateOf(profile?.preferredLanguage ?: "Hindi") }
        var bio by remember { mutableStateOf(profile?.bio ?: "") }

        AlertDialog(
            onDismissRequest = { showSafetyDialog = false },
            title = { Text("Privacy & User Safety") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("public", "friends", "private").forEach { p ->
                            FilterChip(selected = privacy == p, onClick = { privacy = p }, label = { Text(p) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Parental Safety Filter")
                        Switch(checked = parental, onCheckedChange = { parental = it })
                    }
                    if (blockedIds.isNotEmpty()) {
                        Text("Blocked Users (${blockedIds.size})", style = MaterialTheme.typography.labelMedium)
                        blockedIds.take(5).forEach { bid ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(bid.take(12), style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = { onUnblockUser(bid) }) { Text("Unblock") }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveSafetyPrefs(privacy, parental, prefLang, bio)
                    showSafetyDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showSafetyDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCertificateDialog) {
        AlertDialog(
            onDismissRequest = { showCertificateDialog = false },
            title = { Text("Indian Karaoke Certificate") },
            text = {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(44.dp))
                        Text("CERTIFICATE OF VOCAL ARTISTRY", style = MaterialTheme.typography.labelSmall, color = SaffronGold)
                        Text(profile?.displayName ?: "Swar Singer", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Recordings: ${profile?.recordingsCount ?: 0} • Streak: ${profile?.streakDays ?: 1} Days", style = MaterialTheme.typography.bodySmall)
                        Text("Awarded by Indian Karaoke Stage", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCertificateDialog = false }) { Text("Close") } }
        )
    }

    if (showInfraDialog) {
        AlertDialog(
            onDismissRequest = { showInfraDialog = false },
            title = { Text("External Services & Production Roadmap") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Live & Working Right Now:", style = MaterialTheme.typography.titleSmall, color = EmeraldLive)
                    Text("• Google Sign-In, Firestore cloud sync & zero-trust rules\n• Real mic recording (AudioRecord), Swara pitch detector & DSP effects (Echo/Reverb/EQ/Noise Gate)\n• Synthesized Indian raga backing tracks (10 languages)\n• Gemini AI Singing Coach via Firebase AI Logic\n• Live room chat, gifts, duets, feed, reports & Admin Dashboard", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Requires External Infrastructure/Licenses:", style = MaterialTheme.typography.titleSmall, color = SaffronGold)
                    Text("• Commercial Bollywood/regional song stems (Saregama/T-Series/label licensing + CDN)\n• Live multi-user voice audio (WebRTC / LiveKit / Agora server)\n• Cloud media object storage (Firebase Storage / S3) for audio/video uploads\n• Push notifications (Firebase Cloud Messaging)\n• Paid VIP subscriptions & coin packs (Google Play Billing)\n• OTP phone login (Firebase Phone Auth / console config)", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { showInfraDialog = false }) { Text("Got It") } }
        )
    }
}
