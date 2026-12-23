package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogSong
import com.example.data.KaraokeSong
import com.example.data.SampleCatalog
import com.example.data.UiState
import com.example.ui.components.EmptyStageState
import com.example.ui.components.GradientBadge
import com.example.ui.components.formatDuration
import com.example.ui.components.localizedText
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.SaffronGold

@Composable
fun LibraryScreen(
    uiLanguage: String,
    catalogSongsState: UiState<List<CatalogSong>>,
    onSingSong: (KaraokeSong, String, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("All") }
    var selectedKeyMode by remember { mutableStateOf("Original") } // Male, Female, Original

    val cloudSongs = (catalogSongsState as? UiState.Success)?.data.orEmpty()

    val filteredSongs = remember(searchQuery, selectedLang) {
        val q = searchQuery.trim().lowercase()
        SampleCatalog.songs.filter { song ->
            val langOk = selectedLang == "All" || song.language == selectedLang
            val queryOk = q.isEmpty() ||
                song.title.lowercase().contains(q) ||
                song.artist.lowercase().contains(q) ||
                song.ragaName.lowercase().contains(q) ||
                song.category.lowercase().contains(q) ||
                song.language.lowercase().contains(q)
            langOk && queryOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = localizedText(uiLanguage, "Karaoke Library", "कराओके लाइब्रेरी"),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = localizedText(
                        uiLanguage,
                        "10 Indian languages • Synced lyrics • Male & Female vocal keys",
                        "10 भारतीय भाषाएँ • सिंक्ड लिरिक्स • मेल और फीमेल स्केल"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input"),
                    placeholder = { Text("Search song, artist, raga or language...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    singleLine = true
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Vocal Key:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf("Original", "Male", "Female").forEach { keyMode ->
                        FilterChip(
                            selected = selectedKeyMode == keyMode,
                            onClick = { selectedKeyMode = keyMode },
                            label = { Text(keyMode) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SampleCatalog.supportedLanguages.forEach { lang ->
                    FilterChip(
                        selected = selectedLang == lang,
                        onClick = { selectedLang = lang },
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

        if (filteredSongs.isEmpty()) {
            item {
                EmptyStageState(
                    icon = Icons.Rounded.LibraryMusic,
                    title = "No matching tracks",
                    description = "Try clearing your search or choosing 'All' languages."
                )
            }
        } else {
            items(filteredSongs, key = { it.id }) { song ->
                CompactSongRow(
                    song = song,
                    onSing = { onSingSong(song, "solo", selectedKeyMode) },
                    onDuet = { onSingSong(song, "duet", selectedKeyMode) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        if (cloudSongs.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Admin-Managed Cloud Catalog (${cloudSongs.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(cloudSongs, key = { "cloud_${it.id}" }) { song ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(song.title, style = MaterialTheme.typography.titleMedium)
                            Text("${song.artist} • ${song.language} • ${formatDuration(song.durationSec.toInt())}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        GradientBadge(
                            text = song.licenseStatus.uppercase().replace("_", " "),
                            colorStart = PeacockTeal,
                            colorEnd = SaffronGold
                        )
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Built-in songs use original royalty-free synthesized raga tracks. Connect licensed Bollywood/regional stems (e.g., Saregama/T-Series/Tip/CDN HLS) in production.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
