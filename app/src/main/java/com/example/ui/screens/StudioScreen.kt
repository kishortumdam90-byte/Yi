package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.core.LiveAudioTelemetry
import com.example.data.AiCoachResult
import com.example.data.KaraokeSong
import com.example.data.RecordingSessionMetrics
import com.example.data.SampleCatalog
import com.example.data.UiState
import com.example.data.VocalEffectsConfig
import com.example.ui.components.AnimatedSoundwave
import com.example.ui.components.EqualizerBars
import com.example.ui.components.GradientBadge
import com.example.ui.components.formatDuration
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
fun StudioScreen(
    uiLanguage: String,
    song: KaraokeSong,
    studioMode: String,
    duetPartnerName: String,
    effects: VocalEffectsConfig,
    isPlayingBacking: Boolean,
    isRecording: Boolean,
    isPreviewPlaying: Boolean,
    playbackSec: Float,
    telemetry: LiveAudioTelemetry,
    lastMetrics: RecordingSessionMetrics?,
    hasRecordedAudio: Boolean,
    selectedBackdropId: String,
    aiCoachState: UiState<AiCoachResult>?,
    onSetStudioMode: (String) -> Unit,
    onSetDuetPartner: (String) -> Unit,
    onSetBackdrop: (String) -> Unit,
    onApplyPreset: (VocalEffectsConfig) -> Unit,
    onUpdateEffects: ((VocalEffectsConfig) -> VocalEffectsConfig) -> Unit,
    onSetVocalKeyMode: (String) -> Unit,
    onToggleBacking: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePreview: () -> Unit,
    onExportWav: () -> Unit,
    onAnalyzeAi: () -> Unit,
    onPublish: (String, String) -> Unit
) {
    val context = LocalContext.current
    var showFxRack by remember { mutableStateOf(true) }
    var showPublishDialog by remember { mutableStateOf(false) }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            onStartRecording()
        } else {
            permissionDeniedNote = true
        }
    }

    val backdrop = remember(selectedBackdropId) {
        SampleCatalog.reelBackdrops.firstOrNull { it.id == selectedBackdropId }
            ?: SampleCatalog.reelBackdrops.first()
    }

    val currentLyricIndex = remember(playbackSec, song.id) {
        val idx = song.lyrics.indexOfLast { it.timeSec <= playbackSec }
        if (idx >= 0) idx else 0
    }

    val currentLyric = song.lyrics.getOrNull(currentLyricIndex)
    val nextLyric = song.lyrics.getOrNull(currentLyricIndex + 1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Studio Header & Mode Tabs
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = localizedText(uiLanguage, "Singing Studio", "सिंगिंग स्टूडियो"),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${song.title} • ${song.language} • ${song.ragaName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    GradientBadge(
                        text = if (isRecording) "REC LIVE" else effects.vocalKeyMode.uppercase(),
                        colorStart = if (isRecording) CoralAlert else PeacockTeal,
                        colorEnd = RoyalMagenta
                    )
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "solo" to "Solo",
                        "duet" to "Duet Split",
                        "reel" to "Video Reel",
                        "contest" to "Contest Entry"
                    ).forEach { (id, label) ->
                        FilterChip(
                            selected = studioMode == id,
                            onClick = { onSetStudioMode(id) },
                            label = { Text(label) },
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

        // Visual Stage / Lyrics Teleprompter Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(280.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(
                        1.5.dp,
                        if (isRecording) CoralAlert.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(26.dp)
                    )
            ) {
                if (studioMode == "reel") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(backdrop.startHex), Color(backdrop.endHex))
                                )
                            )
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_booth),
                        contentDescription = "Studio booth backdrop",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MidnightVoid.copy(alpha = 0.56f),
                                    MidnightVoid.copy(alpha = 0.72f),
                                    MidnightVoid.copy(alpha = 0.92f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    // Top telemetry HUD (Swara + Hz + In-tune pill)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.52f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isRecording) "SWARA ${telemetry.detectedSwara}" else "KEY ${effects.keyShiftSemitones}st",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (telemetry.inTune && isRecording) EmeraldLive else WarmGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isRecording && telemetry.detectedFreqHz > 0f) {
                                        "${telemetry.detectedFreqHz.toInt()} Hz"
                                    } else {
                                        "${song.bpm} BPM"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD6CBEF)
                                )
                            }
                        }

                        if (studioMode == "duet") {
                            GradientBadge(
                                text = if (duetPartnerName.isBlank()) "OPEN DUET" else "DUET: $duetPartnerName",
                                colorStart = RoyalMagenta,
                                colorEnd = PeacockTeal
                            )
                        } else if (studioMode == "reel") {
                            GradientBadge(text = backdrop.filterLabel, colorStart = SaffronGold, colorEnd = RoyalMagenta)
                        } else {
                            Text(
                                text = "${formatDuration(playbackSec.toInt())} / ${formatDuration(song.durationSec)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    // Center Lyrics Teleprompter
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (currentLyric != null) {
                            Text(
                                text = "[${currentLyric.part.uppercase()}]",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (currentLyric.part == "Female") RoyalMagenta else if (currentLyric.part == "Male") PeacockTeal else WarmGold
                            )
                            Text(
                                text = currentLyric.primaryText,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                            Text(
                                text = currentLyric.romanizedText,
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmGold,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                        if (nextLyric != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = nextLyric.romanizedText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.56f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Bottom waveform + progress
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isRecording) {
                            EqualizerBars(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp),
                                level = (telemetry.levelNormalized + 0.2f).coerceIn(0.2f, 1f),
                                isPlaying = true,
                                barCount = 24
                            )
                        } else {
                            AnimatedSoundwave(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp),
                                amplitude = if (isPlayingBacking || isPreviewPlaying) 0.72f else 0.22f,
                                isActive = isPlayingBacking || isPreviewPlaying
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (playbackSec / song.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (isRecording) CoralAlert else SaffronGold,
                            trackColor = Color.White.copy(alpha = 0.22f)
                        )
                    }
                }
            }
        }

        // Permission Denied Notice
        if (permissionDeniedNote) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = "Microphone permission is required to record your singing. Tap Record again and allow mic access.",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        // Reel Backdrops / Duet Partner Input
        if (studioMode == "reel") {
            item {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SampleCatalog.reelBackdrops.forEach { bg ->
                        val selected = bg.id == selectedBackdropId
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSetBackdrop(bg.id) }
                                .border(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) SaffronGold else MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(16.dp)
                                ),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(Color(bg.startHex), Color(bg.endHex))))
                                )
                                Column {
                                    Text(bg.name, style = MaterialTheme.typography.labelMedium)
                                    Text(bg.filterLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        } else if (studioMode == "duet") {
            item {
                OutlinedTextField(
                    value = duetPartnerName,
                    onValueChange = onSetDuetPartner,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    label = { Text("Duet Partner Name (optional)") },
                    leadingIcon = { Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null) },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
            }
        }

        // Main Transport Bar (Backing Play, Big Record Mic, Preview)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleBacking)
                            .testTag("studio_backing_toggle"),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = CircleShape
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (isPlayingBacking) Icons.Rounded.Pause else Icons.Rounded.MusicNote,
                                contentDescription = "Toggle karaoke backing track",
                                tint = if (isPlayingBacking) SaffronGold else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Text("Track", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (isRecording) listOf(CoralAlert, RoyalMagenta)
                                    else listOf(SaffronGold, SaffronDeep, RoyalMagenta)
                                )
                            )
                            .clickable {
                                if (isRecording) {
                                    onStopRecording()
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) onStartRecording()
                                    else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                            .testTag("studio_record_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isRecording) "Stop recording" else "Start recording",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Text(
                        if (isRecording) "Stop" else "Record",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isRecording) CoralAlert else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onTogglePreview)
                            .testTag("studio_preview_button"),
                        color = if (hasRecordedAudio) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = CircleShape
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (isPreviewPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Preview processed recording",
                                tint = if (hasRecordedAudio) PeacockTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Text("Preview", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Studio Action Strip: AI Coach, Export WAV, Publish
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAnalyzeAi,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("studio_ai_coach_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMagenta, contentColor = Color.White)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Coach", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onExportWav,
                    enabled = hasRecordedAudio,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("studio_export_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = "Export WAV", modifier = Modifier.size(18.dp))
                }
                Button(
                    onClick = { showPublishDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("studio_publish_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronGold, contentColor = MidnightVoid)
                ) {
                    Icon(Icons.Rounded.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publish", maxLines = 1, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Last Recorded Telemetry Snapshot
        if (lastMetrics != null && lastMetrics.durationSec > 0) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TelemetryPill("Duration", "${lastMetrics.durationSec}s", SaffronGold)
                        TelemetryPill("Stability", "${lastMetrics.pitchStabilityPercent}%", EmeraldLive)
                        TelemetryPill("Avg Pitch", "${lastMetrics.averagePitchHz.toInt()} Hz", PeacockTeal)
                        TelemetryPill("Level", "${lastMetrics.averageVolumeDb.toInt()} dB", RoyalMagenta)
                    }
                }
            }
        }

        // AI Singing Coach Result Card
        if (aiCoachState != null) {
            item {
                AiCoachFeedbackCard(
                    state = aiCoachState,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Vocal Effects Console Header
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showFxRack = !showFxRack },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = SaffronGold)
                            Column {
                                Text("Pro Vocal FX & Mixer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(effects.presetName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(if (showFxRack) "Hide" else "Show", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }

                    AnimatedVisibility(visible = showFxRack) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Presets
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SampleCatalog.studioPresets.forEach { preset ->
                                    FilterChip(
                                        selected = effects.presetName == preset.presetName,
                                        onClick = { onApplyPreset(preset) },
                                        label = { Text(preset.presetName) },
                                        modifier = Modifier.height(48.dp)
                                    )
                                }
                            }

                            // Male / Female / Original Key
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Key:", style = MaterialTheme.typography.labelMedium)
                                listOf("Original", "Male", "Female").forEach { mode ->
                                    FilterChip(
                                        selected = effects.vocalKeyMode == mode,
                                        onClick = { onSetVocalKeyMode(mode) },
                                        label = { Text(mode) },
                                        modifier = Modifier.height(48.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = PeacockTeal, modifier = Modifier.size(18.dp))
                                    Text("Pitch Correction", style = MaterialTheme.typography.bodyMedium)
                                }
                                Switch(
                                    checked = effects.pitchCorrection,
                                    onCheckedChange = { v -> onUpdateEffects { it.copy(pitchCorrection = v) } }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Headphones, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                                    Text("Vocal Guide Melody", style = MaterialTheme.typography.bodyMedium)
                                }
                                Switch(
                                    checked = effects.vocalGuideEnabled,
                                    onCheckedChange = { v -> onUpdateEffects { it.copy(vocalGuideEnabled = v) } }
                                )
                            }

                            FxSlider("Echo Delay", effects.echoAmount, SaffronGold) { v -> onUpdateEffects { it.copy(echoAmount = v) } }
                            FxSlider("Reverb Hall", effects.reverbAmount, RoyalMagenta) { v -> onUpdateEffects { it.copy(reverbAmount = v) } }
                            FxSlider("Auto-Tune Strength", effects.autoTuneStrength, PeacockTeal) { v -> onUpdateEffects { it.copy(autoTuneStrength = v) } }
                            FxSlider("Noise Reduction", effects.noiseReduction, EmeraldLive) { v -> onUpdateEffects { it.copy(noiseReduction = v) } }
                            FxSlider("Bass Warmth", effects.bassGain, SaffronDeep) { v -> onUpdateEffects { it.copy(bassGain = v) } }
                            FxSlider("Treble Air", effects.trebleGain, WarmGold) { v -> onUpdateEffects { it.copy(trebleGain = v) } }
                            FxSlider("Voice Enhancement", effects.voiceEnhancement, RoyalMagenta) { v -> onUpdateEffects { it.copy(voiceEnhancement = v) } }
                            FxSlider("Mic Mix Level", effects.micMixLevel, PeacockTeal) { v -> onUpdateEffects { it.copy(micMixLevel = v) } }
                            FxSlider("Backing Track Mix", effects.backingVolume, SaffronGold) { v -> onUpdateEffects { it.copy(backingVolume = v) } }
                        }
                    }
                }
            }
        }
    }

    if (showPublishDialog) {
        var caption by remember { mutableStateOf("") }
        var isPrivate by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showPublishDialog = false },
            title = { Text("Publish Your Performance") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "${song.title} • ${studioMode.uppercase()} • ${effects.presetName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text("Caption / Story") },
                        placeholder = { Text("Dedicated to all raga lovers!") },
                        maxLines = 3
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Save as Private Draft")
                        Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                    }
                    Text(
                        "Publishing awards +25 coins to your wallet ledger.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SaffronGold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPublish(caption, if (isPrivate) "private" else "public")
                        showPublishDialog = false
                    }
                ) { Text("Publish") }
            },
            dismissButton = {
                TextButton(onClick = { showPublishDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TelemetryPill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FxSlider(label: String, value: Float, color: Color, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = color)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color
            )
        )
    }
}

@Composable
private fun AiCoachFeedbackCard(state: UiState<AiCoachResult>, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, RoyalMagenta.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp
    ) {
        when (state) {
            is UiState.Loading -> {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(26.dp), color = RoyalMagenta, strokeWidth = 2.5.dp)
                    Column {
                        Text("AI Singing Coach is listening...", style = MaterialTheme.typography.titleMedium)
                        Text("Evaluating pitch, taal, timing & clarity via Gemini", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            is UiState.Error -> {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("AI Coach Error", style = MaterialTheme.typography.titleMedium, color = CoralAlert)
                    Text(state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            is UiState.Success -> {
                val res = state.data
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            GradientBadge(res.badgeTitle.uppercase(), RoyalMagenta, SaffronGold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("AI Vocal Report", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(SaffronGold, RoyalMagenta))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${res.overallScore}", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text(res.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TelemetryPill("Pitch", "${res.pitchAccuracy}%", SaffronGold)
                        TelemetryPill("Rhythm", "${res.rhythmAccuracy}%", PeacockTeal)
                        TelemetryPill("Timing", "${res.timingScore}%", WarmGold)
                        TelemetryPill("Clarity", "${res.vocalClarity}%", EmeraldLive)
                    }

                    if (res.strengths.isNotEmpty()) {
                        Text("Strengths", style = MaterialTheme.typography.titleSmall, color = EmeraldLive)
                        res.strengths.forEach { tip ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(16.dp))
                                Text(tip, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (res.improvements.isNotEmpty()) {
                        Text("Coach Suggestions", style = MaterialTheme.typography.titleSmall, color = SaffronGold)
                        res.improvements.forEach { tip ->
                            Text("• $tip", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Riyaaz Drill", style = MaterialTheme.typography.labelMedium, color = SaffronGold, fontWeight = FontWeight.Bold)
                            Text(res.practiceDrill, style = MaterialTheme.typography.bodySmall)
                            Text(res.encouragementLine, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }
        }
    }
}
