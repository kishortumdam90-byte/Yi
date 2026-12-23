package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ADMIN_EMAIL
import com.example.core.KaraokeBackingSynth
import com.example.core.LiveAudioTelemetry
import com.example.core.ThemePreferences
import com.example.core.VocalRecorderEngine
import com.example.data.AiCoachRepository
import com.example.data.AiCoachResult
import com.example.data.CatalogSong
import com.example.data.Comment
import com.example.data.DirectMessage
import com.example.data.DuetInvite
import com.example.data.KaraokeRepository
import com.example.data.KaraokeSong
import com.example.data.LiveRoom
import com.example.data.NotificationItem
import com.example.data.PublicProfile
import com.example.data.Recording
import com.example.data.RecordingSessionMetrics
import com.example.data.Report
import com.example.data.RoomMessage
import com.example.data.SampleCatalog
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VocalEffectsConfig
import com.example.data.WalletTransaction
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "KaraokeVM"
private const val STOP_TIMEOUT_MS = 5000L

@OptIn(ExperimentalCoroutinesApi::class)
class KaraokeViewModel(
    private val repository: KaraokeRepository,
    private val aiCoach: AiCoachRepository,
    private val recorder: VocalRecorderEngine,
    private val themePrefs: ThemePreferences,
    val currentUserId: String
) : ViewModel() {

    private val backingSynth = KaraokeBackingSynth()
    private var backingJob: Job? = null
    private var recordingJob: Job? = null
    private var previewJob: Job? = null

    val isAdmin: Boolean
        get() {
            val u = Firebase.auth.currentUser
            return u != null && u.isEmailVerified && u.email == ADMIN_EMAIL
        }

    // --- THEME & LANGUAGE ---
    val darkTheme: StateFlow<Boolean> = themePrefs.darkThemeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val uiLanguage: StateFlow<String> = themePrefs.uiLanguageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "English")

    // --- SNACKBAR / BANNER STATUS ---
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // --- AUTH-GATED FIRESTORE STREAMS (Two-tier CancellationException unwrapping) ---
    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Stream error on $label", root)
                emit(UiState.Error(root.message ?: "Unable to load $label"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).asUiState("profile")

    val publicProfiles: StateFlow<UiState<List<PublicProfile>>> =
        repository.observePublicProfiles(currentUserId).asUiState("singers")

    val publicRecordings: StateFlow<UiState<List<Recording>>> =
        repository.observePublicRecordings(currentUserId).asUiState("feed")

    val myRecordings: StateFlow<UiState<List<Recording>>> =
        repository.observeMyRecordings(currentUserId).asUiState("my recordings")

    val liveRooms: StateFlow<UiState<List<LiveRoom>>> =
        repository.observePublicLiveRooms(currentUserId).asUiState("live rooms")

    val duetInvites: StateFlow<UiState<List<DuetInvite>>> =
        repository.observeOpenDuetInvites(currentUserId).asUiState("duet invites")

    val walletLedger: StateFlow<UiState<List<WalletTransaction>>> =
        repository.observeWalletTransactions(currentUserId).asUiState("wallet history")

    val notifications: StateFlow<UiState<List<NotificationItem>>> =
        repository.observeNotifications(currentUserId).asUiState("notifications")

    val followingIds: StateFlow<Set<String>> =
        repository.observeFollowingIds(currentUserId)
            .catch { if (it is CancellationException) throw it; emit(emptySet()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val blockedIds: StateFlow<Set<String>> =
        repository.observeBlockedIds(currentUserId)
            .catch { if (it is CancellationException) throw it; emit(emptySet()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val directMessages: StateFlow<UiState<List<DirectMessage>>> =
        repository.observeDirectMessages(currentUserId).asUiState("messages")

    val catalogSongs: StateFlow<UiState<List<CatalogSong>>> =
        repository.observeCatalogSongs(currentUserId).asUiState("catalog")

    val reports: StateFlow<UiState<List<Report>>> =
        repository.observeReports(currentUserId).asUiState("reports")

    // Active room & recording comment listeners
    private val _selectedRoomId = MutableStateFlow<String?>(null)
    val selectedRoomId: StateFlow<String?> = _selectedRoomId.asStateFlow()

    val selectedRoomMessages: StateFlow<List<RoomMessage>> =
        _selectedRoomId.flatMapLatest { roomId ->
            if (roomId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeRoomMessages(currentUserId, roomId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _selectedCommentRecordingId = MutableStateFlow<String?>(null)
    val selectedCommentRecordingId: StateFlow<String?> = _selectedCommentRecordingId.asStateFlow()

    val selectedRecordingComments: StateFlow<List<Comment>> =
        _selectedCommentRecordingId.flatMapLatest { recId ->
            if (recId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeComments(currentUserId, recId)
                .catch { if (it is CancellationException) throw it; emit(emptyList()) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    // --- STUDIO STATE ---
    private val _selectedSong = MutableStateFlow(SampleCatalog.songs.first())
    val selectedSong: StateFlow<KaraokeSong> = _selectedSong.asStateFlow()

    private val _studioMode = MutableStateFlow("solo") // solo, duet, reel, contest
    val studioMode: StateFlow<String> = _studioMode.asStateFlow()

    private val _duetPartnerName = MutableStateFlow("")
    val duetPartnerName: StateFlow<String> = _duetPartnerName.asStateFlow()

    private val _effects = MutableStateFlow(VocalEffectsConfig())
    val effects: StateFlow<VocalEffectsConfig> = _effects.asStateFlow()

    private val _isPlayingBacking = MutableStateFlow(false)
    val isPlayingBacking: StateFlow<Boolean> = _isPlayingBacking.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isPreviewPlaying = MutableStateFlow(false)
    val isPreviewPlaying: StateFlow<Boolean> = _isPreviewPlaying.asStateFlow()

    private val _playbackSec = MutableStateFlow(0f)
    val playbackSec: StateFlow<Float> = _playbackSec.asStateFlow()

    private val _telemetry = MutableStateFlow(LiveAudioTelemetry())
    val telemetry: StateFlow<LiveAudioTelemetry> = _telemetry.asStateFlow()

    private val _lastMetrics = MutableStateFlow<RecordingSessionMetrics?>(null)
    val lastMetrics: StateFlow<RecordingSessionMetrics?> = _lastMetrics.asStateFlow()

    private val _hasRecordedAudio = MutableStateFlow(false)
    val hasRecordedAudio: StateFlow<Boolean> = _hasRecordedAudio.asStateFlow()

    private val _selectedBackdropId = MutableStateFlow(SampleCatalog.reelBackdrops.first().id)
    val selectedBackdropId: StateFlow<String> = _selectedBackdropId.asStateFlow()

    // --- AI SINGING COACH STATE ---
    private val _aiCoachState = MutableStateFlow<UiState<AiCoachResult>?>(null)
    val aiCoachState: StateFlow<UiState<AiCoachResult>?> = _aiCoachState.asStateFlow()

    init {
        Firebase.auth.currentUser?.let { user ->
            viewModelScope.launch {
                repository.ensureUserProfile(user).onFailure {
                    showToast(it.localizedMessage ?: "Profile sync failed")
                }
            }
        }
    }

    // --- THEME / LANGUAGE ACTIONS ---
    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { themePrefs.setDarkTheme(enabled) }
    }

    fun setUiLanguage(lang: String) {
        viewModelScope.launch { themePrefs.setUiLanguage(lang) }
    }

    // --- STUDIO CONTROLS ---
    fun selectSong(song: KaraokeSong, mode: String = "solo", partnerName: String = "") {
        stopAllStudioAudio()
        _selectedSong.value = song
        _studioMode.value = mode
        _duetPartnerName.value = partnerName
        _playbackSec.value = 0f
        _aiCoachState.value = null
        _lastMetrics.value = null
        _hasRecordedAudio.value = false
    }

    fun setStudioMode(mode: String) {
        _studioMode.value = mode
    }

    fun setDuetPartner(name: String) {
        _duetPartnerName.value = name
    }

    fun setSelectedBackdrop(id: String) {
        _selectedBackdropId.value = id
    }

    fun updateEffects(transform: (VocalEffectsConfig) -> VocalEffectsConfig) {
        _effects.value = transform(_effects.value)
    }

    fun applyPreset(preset: VocalEffectsConfig) {
        val current = _effects.value
        _effects.value = preset.copy(
            keyShiftSemitones = current.keyShiftSemitones,
            vocalKeyMode = current.vocalKeyMode,
            vocalGuideEnabled = current.vocalGuideEnabled,
            backingVolume = current.backingVolume,
            micMixLevel = current.micMixLevel
        )
    }

    fun setVocalKeyMode(mode: String) {
        val shift = when (mode) {
            "Male" -> -2
            "Female" -> 4
            else -> 0
        }
        _effects.value = _effects.value.copy(vocalKeyMode = mode, keyShiftSemitones = shift)
    }

    fun toggleBackingPlayback() {
        if (_isPlayingBacking.value) {
            stopBacking()
        } else {
            startBacking()
        }
    }

    private fun startBacking() {
        backingJob?.cancel()
        _isPlayingBacking.value = true
        val song = _selectedSong.value
        backingJob = viewModelScope.launch {
            backingSynth.playLoop(
                song = song,
                effects = { _effects.value },
                onProgressSec = { sec -> _playbackSec.value = sec }
            )
            _isPlayingBacking.value = false
        }
    }

    private fun stopBacking() {
        backingSynth.stop()
        backingJob?.cancel()
        backingJob = null
        _isPlayingBacking.value = false
    }

    fun startRecordingSession() {
        if (_isRecording.value) return
        stopPreview()
        if (!_isPlayingBacking.value) startBacking()
        _isRecording.value = true
        _aiCoachState.value = null
        val song = _selectedSong.value
        recordingJob = viewModelScope.launch {
            val metrics = recorder.recordSession(
                song = song,
                effects = { _effects.value },
                onTelemetry = { t -> _telemetry.value = t }
            )
            _lastMetrics.value = metrics
            _hasRecordedAudio.value = recorder.hasRecording()
            _isRecording.value = false
            _telemetry.value = LiveAudioTelemetry()
        }
    }

    fun stopRecordingSession() {
        recorder.stopRecording()
        stopBacking()
        _isRecording.value = false
    }

    fun togglePreviewPlayback() {
        if (_isPreviewPlaying.value) {
            stopPreview()
            return
        }
        if (!recorder.hasRecording()) {
            showToast("Record a singing take first to preview it.")
            return
        }
        stopBacking()
        _isPreviewPlaying.value = true
        previewJob = viewModelScope.launch {
            recorder.playProcessedPreview(_effects.value) {
                _isPreviewPlaying.value = false
            }
        }
    }

    private fun stopPreview() {
        recorder.stopPreview()
        previewJob?.cancel()
        previewJob = null
        _isPreviewPlaying.value = false
    }

    fun stopAllStudioAudio() {
        recorder.stopRecording()
        recorder.stopPreview()
        backingSynth.stop()
        recordingJob?.cancel()
        previewJob?.cancel()
        backingJob?.cancel()
        _isRecording.value = false
        _isPreviewPlaying.value = false
        _isPlayingBacking.value = false
    }

    fun exportWav() {
        viewModelScope.launch {
            val res = recorder.exportProcessedWav(_effects.value, _selectedSong.value.title)
            res.onSuccess { file ->
                showToast("Exported WAV (${file.length() / 1024} KB): ${file.name}")
            }.onFailure {
                showToast(it.localizedMessage ?: "Export failed")
            }
        }
    }

    fun analyzeWithAiCoach() {
        val metrics = _lastMetrics.value
        if (metrics == null || metrics.durationSec <= 0) {
            showToast("Record your voice in Studio first to get AI Singing Coach feedback.")
            return
        }
        _aiCoachState.value = UiState.Loading
        viewModelScope.launch {
            val res = aiCoach.analyzePerformance(
                song = _selectedSong.value,
                metrics = metrics,
                effects = _effects.value,
                feedbackLanguage = uiLanguage.value
            )
            res.onSuccess { coachResult ->
                _aiCoachState.value = UiState.Success(coachResult)
            }.onFailure { err ->
                _aiCoachState.value = UiState.Error(err.localizedMessage ?: "AI Coach failed to analyze.")
            }
        }
    }

    fun publishCurrentRecording(caption: String, visibility: String) {
        val profile = (userProfile.value as? UiState.Success)?.data
        if (profile == null) {
            showToast("Profile still loading, please try again.")
            return
        }
        val metrics = _lastMetrics.value
        val coach = (_aiCoachState.value as? UiState.Success)?.data
        viewModelScope.launch {
            val res = repository.publishRecording(
                profile = profile,
                song = _selectedSong.value,
                caption = caption.ifBlank { "My ${_selectedSong.value.ragaName} take on Indian Karaoke!" },
                mode = _studioMode.value,
                partnerName = _duetPartnerName.value.ifBlank { null },
                durationSec = metrics?.durationSec ?: 15,
                coachResult = coach,
                effects = _effects.value,
                visibility = visibility
            )
            res.onSuccess {
                showToast("Published! +25 singing reward coins earned.")
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to publish recording.")
            }
        }
    }

    // --- SOCIAL / ROOMS / DUETS / SAFETY ---
    fun likeRecording(recording: Recording) {
        viewModelScope.launch {
            repository.toggleLike(recording).onFailure { showToast(it.localizedMessage ?: "Like failed") }
        }
    }

    fun openComments(recordingId: String?) {
        _selectedCommentRecordingId.value = recordingId
    }

    fun postComment(recording: Recording, text: String) {
        val name = (userProfile.value as? UiState.Success)?.data?.displayName ?: "Singer"
        viewModelScope.launch {
            repository.addComment(recording, name, text)
                .onFailure { showToast(it.localizedMessage ?: "Comment failed") }
        }
    }

    fun openRoom(roomId: String?) {
        _selectedRoomId.value = roomId
    }

    fun createLiveRoom(title: String, language: String, roomType: String, theme: String, visibility: String) {
        val name = (userProfile.value as? UiState.Success)?.data?.displayName ?: "Host"
        viewModelScope.launch {
            repository.createLiveRoom(name, title, language, roomType, theme, visibility)
                .onSuccess { id ->
                    _selectedRoomId.value = id
                    showToast("Live room is now on air!")
                }
                .onFailure { showToast(it.localizedMessage ?: "Could not create room") }
        }
    }

    fun joinSeat(room: LiveRoom) {
        val name = (userProfile.value as? UiState.Success)?.data?.displayName ?: "Singer"
        viewModelScope.launch {
            repository.joinRoomSeat(room, name)
                .onSuccess { showToast("You joined the singing stage!") }
                .onFailure { showToast(it.localizedMessage ?: "Could not join seat") }
        }
    }

    fun endRoom(roomId: String) {
        viewModelScope.launch {
            repository.endLiveRoom(roomId)
                .onSuccess {
                    _selectedRoomId.value = null
                    showToast("Live room ended.")
                }
                .onFailure { showToast(it.localizedMessage ?: "Could not end room") }
        }
    }

    fun sendRoomChat(room: LiveRoom, text: String) {
        val name = (userProfile.value as? UiState.Success)?.data?.displayName ?: "Singer"
        viewModelScope.launch {
            repository.sendRoomMessage(room, name, text, "chat", 0L)
                .onFailure { showToast(it.localizedMessage ?: "Message failed") }
        }
    }

    fun sendRoomGift(room: LiveRoom, giftName: String, coins: Long) {
        val name = (userProfile.value as? UiState.Success)?.data?.displayName ?: "Singer"
        viewModelScope.launch {
            repository.sendRoomMessage(room, name, giftName, "gift", coins)
                .onSuccess { showToast("Sent $giftName (-$coins coins)!") }
                .onFailure { showToast(it.localizedMessage ?: "Gift failed") }
        }
    }

    fun createDuetInvite(song: KaraokeSong, duetType: String, note: String) {
        val name = (userProfile.value as? UiState.Success)?.data?.displayName ?: "Singer"
        viewModelScope.launch {
            repository.createDuetInvite(name, song, duetType, note)
                .onSuccess { showToast("Duet invite posted!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to post invite") }
        }
    }

    fun acceptDuetInvite(invite: DuetInvite) {
        viewModelScope.launch {
            repository.acceptDuetInvite(invite.id)
                .onSuccess {
                    selectSong(SampleCatalog.byId(invite.songId), mode = "duet", partnerName = invite.hostName)
                    showToast("Joined duet with ${invite.hostName}! Ready in Studio.")
                }
                .onFailure { showToast(it.localizedMessage ?: "Could not accept invite") }
        }
    }

    fun claimDailyReward() {
        val profile = (userProfile.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimDailyReward(profile)
                .onSuccess { bonus -> showToast("Claimed +$bonus daily streak coins!") }
                .onFailure { showToast(it.localizedMessage ?: "Reward already claimed") }
        }
    }

    fun toggleFollow(target: PublicProfile) {
        val isFollowing = followingIds.value.contains(target.userId)
        viewModelScope.launch {
            repository.toggleFollow(target, isFollowing)
                .onFailure { showToast(it.localizedMessage ?: "Action failed") }
        }
    }

    fun blockUser(targetUid: String, displayName: String) {
        viewModelScope.launch {
            repository.blockUser(targetUid, displayName)
                .onSuccess { showToast("$displayName blocked.") }
                .onFailure { showToast(it.localizedMessage ?: "Block failed") }
        }
    }

    fun unblockUser(targetUid: String) {
        viewModelScope.launch {
            repository.unblockUser(targetUid)
                .onSuccess { showToast("User unblocked.") }
                .onFailure { showToast(it.localizedMessage ?: "Unblock failed") }
        }
    }

    fun submitReport(targetType: String, targetId: String, reason: String, details: String) {
        viewModelScope.launch {
            repository.submitReport(targetType, targetId, reason, details)
                .onSuccess { showToast("Report submitted for moderation.") }
                .onFailure { showToast(it.localizedMessage ?: "Report failed") }
        }
    }

    fun sendDirectMessage(recipientUid: String, text: String) {
        val name = (userProfile.value as? UiState.Success)?.data?.displayName ?: "Singer"
        viewModelScope.launch {
            repository.sendDirectMessage(recipientUid, name, text)
                .onFailure { showToast(it.localizedMessage ?: "Message failed") }
        }
    }

    fun updateSafetyAndPrefs(privacyLevel: String, parentalSafety: Boolean, lang: String, bio: String) {
        viewModelScope.launch {
            repository.updateSafetyAndPrefs(privacyLevel, parentalSafety, lang, bio)
                .onSuccess { showToast("Safety & profile preferences saved.") }
                .onFailure { showToast(it.localizedMessage ?: "Save failed") }
        }
    }

    fun markNotificationSeen(notifId: String) {
        viewModelScope.launch { repository.markNotificationSeen(notifId) }
    }

    // --- ADMIN ---
    fun adminAddSong(title: String, artist: String, language: String, category: String, durationSec: Int, licenseStatus: String) {
        viewModelScope.launch {
            repository.adminAddCatalogSong(title, artist, language, category, durationSec, licenseStatus)
                .onSuccess { showToast("Catalog track added.") }
                .onFailure { showToast(it.localizedMessage ?: "Add failed") }
        }
    }

    fun adminToggleSong(song: CatalogSong) {
        viewModelScope.launch {
            repository.adminToggleCatalogStatus(song.id, song.status)
                .onSuccess { showToast("Track status updated.") }
                .onFailure { showToast(it.localizedMessage ?: "Update failed") }
        }
    }

    fun adminResolveReport(reportId: String, status: String) {
        viewModelScope.launch {
            repository.adminResolveReport(reportId, status)
                .onSuccess { showToast("Report marked $status.") }
                .onFailure { showToast(it.localizedMessage ?: "Update failed") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopAllStudioAudio()
    }
}
