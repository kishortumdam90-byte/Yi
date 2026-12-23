package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogSong
import com.example.data.LiveRoom
import com.example.data.PublicProfile
import com.example.data.Report
import com.example.data.UiState
import com.example.ui.components.GlassStatCard
import com.example.ui.components.GradientBadge
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.RoyalMagenta
import com.example.ui.theme.SaffronGold

@Composable
fun AdminDashboardScreen(
    singersState: UiState<List<PublicProfile>>,
    liveRoomsState: UiState<List<LiveRoom>>,
    catalogSongsState: UiState<List<CatalogSong>>,
    reportsState: UiState<List<Report>>,
    onBack: () -> Unit,
    onAddCatalogSong: (String, String, String, String, Int, String) -> Unit,
    onToggleCatalogSong: (CatalogSong) -> Unit,
    onResolveReport: (String, String) -> Unit,
    onForceEndRoom: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val singers = (singersState as? UiState.Success)?.data.orEmpty()
    val rooms = (liveRoomsState as? UiState.Success)?.data.orEmpty()
    val catalog = (catalogSongsState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddSongDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Profile")
            }
            Column {
                Text("Admin Dashboard", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Verified administrator console", style = MaterialTheme.typography.bodySmall, color = PeacockTeal)
            }
        }

        // Analytics KPI Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassStatCard("Singers", "${singers.size}", Icons.Rounded.People, PeacockTeal, Modifier.weight(1f))
            GlassStatCard("Live", "${rooms.count { it.status == "live" }}", Icons.Rounded.Radio, RoyalMagenta, Modifier.weight(1f))
            GlassStatCard("Catalog", "${catalog.size}", Icons.Rounded.LibraryMusic, SaffronGold, Modifier.weight(1f))
            GlassStatCard("Reports", "${reports.count { it.status == "pending" }}", Icons.Rounded.Flag, CoralAlert, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(10.dp))

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Reports") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Catalog") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Rooms") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (reports.isEmpty()) {
                        item {
                            Text("No moderation reports submitted.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(reports, key = { it.id }) { report ->
                            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${report.targetType.uppercase()} • ${report.reason}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        GradientBadge(report.status.uppercase(), if (report.status == "pending") CoralAlert else EmeraldLive, PeacockTeal)
                                    }
                                    if (report.details.isNotBlank()) {
                                        Text(report.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (report.status == "pending") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(onClick = { onResolveReport(report.id, "resolved") }) { Text("Resolve") }
                                            OutlinedButton(onClick = { onResolveReport(report.id, "dismissed") }) { Text("Dismiss") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = { showAddSongDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Licensed Catalog Song")
                        }
                    }
                    items(catalog, key = { it.id }) { song ->
                        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(song.title, style = MaterialTheme.typography.titleMedium)
                                    Text("${song.artist} • ${song.language} • ${song.licenseStatus}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedButton(onClick = { onToggleCatalogSong(song) }) {
                                    Text(if (song.status == "active") "Archive" else "Restore")
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(rooms, key = { it.id }) { room ->
                        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(room.title, style = MaterialTheme.typography.titleMedium)
                                    Text("${room.hostName} • ${room.status.uppercase()} • ${room.listenersCount} listeners", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (room.status == "live") {
                                    IconButton(onClick = { onForceEndRoom(room.id) }) {
                                        Icon(Icons.Rounded.Stop, contentDescription = "Force end room", tint = CoralAlert)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSongDialog) {
        var title by remember { mutableStateOf("") }
        var artist by remember { mutableStateOf("") }
        var language by remember { mutableStateOf("Hindi") }
        var license by remember { mutableStateOf("licensed") }

        AlertDialog(
            onDismissRequest = { showAddSongDialog = false },
            title = { Text("Add Catalog Song") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Song Title") })
                    OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text("Artist / Label") })
                    OutlinedTextField(value = language, onValueChange = { language = it }, label = { Text("Language") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("licensed", "original_demo", "pending_review").forEach { l ->
                            FilterChip(selected = license == l, onClick = { license = l }, label = { Text(l.replace("_", " ")) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && artist.isNotBlank()) {
                        onAddCatalogSong(title, artist, language, "Bollywood", 180, license)
                        showAddSongDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddSongDialog = false }) { Text("Cancel") } }
        )
    }
}
