package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.ThemePreferences
import com.example.core.VocalRecorderEngine
import com.example.core.authStateFlow
import com.example.core.signOut
import com.example.data.AiCoachRepository
import com.example.data.KaraokeRepository
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.IndianKaraokeTheme
import com.example.ui.viewmodel.KaraokeViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class NavDest(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainDestinations = listOf(
    NavDest("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDest("library", "Songs", Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic),
    NavDest("studio", "Studio", Icons.Rounded.Mic, Icons.Outlined.Mic),
    NavDest("rooms", "Live", Icons.Rounded.Radio, Icons.Outlined.Radio),
    NavDest("social", "Social", Icons.Rounded.People, Icons.Outlined.People),
    NavDest("profile", "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
)

@Composable
fun IndianKaraokeApp(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val themePrefs = remember(context) { ThemePreferences(context.applicationContext) }
    val darkTheme by themePrefs.darkThemeFlow.collectAsStateWithLifecycle(initialValue = true)
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    IndianKaraokeTheme(darkTheme = darkTheme) {
        val user = currentUser
        if (user == null) {
            AuthScreen(onAuthSuccess = {})
        } else {
            key(user.uid) {
                AuthenticatedAppShell(currentUserId = user.uid, themePrefs = themePrefs)
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    themePrefs: ThemePreferences
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: KaraokeViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                KaraokeViewModel(
                    repository = KaraokeRepository(db),
                    aiCoach = AiCoachRepository(),
                    recorder = VocalRecorderEngine(app.applicationContext),
                    themePrefs = themePrefs,
                    currentUserId = currentUserId
                )
            }
        }
    )

    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val uiLanguage by viewModel.uiLanguage.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val singersState by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val feedState by viewModel.publicRecordings.collectAsStateWithLifecycle()
    val myRecordingsState by viewModel.myRecordings.collectAsStateWithLifecycle()
    val liveRoomsState by viewModel.liveRooms.collectAsStateWithLifecycle()
    val duetInvitesState by viewModel.duetInvites.collectAsStateWithLifecycle()
    val walletState by viewModel.walletLedger.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()
    val followingIds by viewModel.followingIds.collectAsStateWithLifecycle()
    val blockedIds by viewModel.blockedIds.collectAsStateWithLifecycle()
    val directMessagesState by viewModel.directMessages.collectAsStateWithLifecycle()
    val catalogSongsState by viewModel.catalogSongs.collectAsStateWithLifecycle()
    val reportsState by viewModel.reports.collectAsStateWithLifecycle()

    val selectedRoomId by viewModel.selectedRoomId.collectAsStateWithLifecycle()
    val selectedRoomMessages by viewModel.selectedRoomMessages.collectAsStateWithLifecycle()
    val selectedRecordingComments by viewModel.selectedRecordingComments.collectAsStateWithLifecycle()

    val selectedSong by viewModel.selectedSong.collectAsStateWithLifecycle()
    val studioMode by viewModel.studioMode.collectAsStateWithLifecycle()
    val duetPartnerName by viewModel.duetPartnerName.collectAsStateWithLifecycle()
    val effects by viewModel.effects.collectAsStateWithLifecycle()
    val isPlayingBacking by viewModel.isPlayingBacking.collectAsStateWithLifecycle()
    val isRecording by viewModel.isRecording.collectAsStateWithLifecycle()
    val isPreviewPlaying by viewModel.isPreviewPlaying.collectAsStateWithLifecycle()
    val playbackSec by viewModel.playbackSec.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val lastMetrics by viewModel.lastMetrics.collectAsStateWithLifecycle()
    val hasRecordedAudio by viewModel.hasRecordedAudio.collectAsStateWithLifecycle()
    val selectedBackdropId by viewModel.selectedBackdropId.collectAsStateWithLifecycle()
    val aiCoachState by viewModel.aiCoachState.collectAsStateWithLifecycle()

    var currentRoute by remember { mutableStateOf("home") }
    var socialInitialTab by remember { mutableIntStateOf(0) }
    var showAdminScreen by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    if (showAdminScreen && viewModel.isAdmin) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                AdminDashboardScreen(
                    singersState = singersState,
                    liveRoomsState = liveRoomsState,
                    catalogSongsState = catalogSongsState,
                    reportsState = reportsState,
                    onBack = { showAdminScreen = false },
                    onAddCatalogSong = { t, a, l, c, d, lic -> viewModel.adminAddSong(t, a, l, c, d, lic) },
                    onToggleCatalogSong = { viewModel.adminToggleSong(it) },
                    onResolveReport = { id, status -> viewModel.adminResolveReport(id, status) },
                    onForceEndRoom = { viewModel.endRoom(it) }
                )
            }
        }
        return
    }

    if (currentRoute != "home") {
        BackHandler {
            if (currentRoute == "studio") viewModel.stopAllStudioAudio()
            currentRoute = "home"
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(tonalElevation = 4.dp) {
                        mainDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute == "studio" && dest.route != "studio") {
                                        viewModel.stopAllStudioAudio()
                                    }
                                    currentRoute = dest.route
                                },
                                icon = {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        mainDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute == "studio" && dest.route != "studio") {
                                        viewModel.stopAllStudioAudio()
                                    }
                                    currentRoute = dest.route
                                },
                                icon = {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentRoute) {
                        "home" -> HomeScreen(
                            uiLanguage = uiLanguage,
                            profileState = profileState,
                            liveRoomsState = liveRoomsState,
                            duetInvitesState = duetInvitesState,
                            singersState = singersState,
                            onSingSong = { song, mode ->
                                viewModel.selectSong(song, mode = mode)
                                currentRoute = "studio"
                            },
                            onOpenLibrary = { currentRoute = "library" },
                            onOpenRooms = { currentRoute = "rooms" },
                            onOpenRoom = { roomId ->
                                viewModel.openRoom(roomId)
                                currentRoute = "rooms"
                            },
                            onOpenContests = {
                                socialInitialTab = 1
                                currentRoute = "social"
                            },
                            onClaimDailyReward = { viewModel.claimDailyReward() },
                            onAcceptDuet = { invite ->
                                viewModel.acceptDuetInvite(invite)
                                currentRoute = "studio"
                            }
                        )

                        "library" -> LibraryScreen(
                            uiLanguage = uiLanguage,
                            catalogSongsState = catalogSongsState,
                            onSingSong = { song, mode, keyMode ->
                                viewModel.selectSong(song, mode = mode)
                                viewModel.setVocalKeyMode(keyMode)
                                currentRoute = "studio"
                            }
                        )

                        "studio" -> StudioScreen(
                            uiLanguage = uiLanguage,
                            song = selectedSong,
                            studioMode = studioMode,
                            duetPartnerName = duetPartnerName,
                            effects = effects,
                            isPlayingBacking = isPlayingBacking,
                            isRecording = isRecording,
                            isPreviewPlaying = isPreviewPlaying,
                            playbackSec = playbackSec,
                            telemetry = telemetry,
                            lastMetrics = lastMetrics,
                            hasRecordedAudio = hasRecordedAudio,
                            selectedBackdropId = selectedBackdropId,
                            aiCoachState = aiCoachState,
                            onSetStudioMode = { viewModel.setStudioMode(it) },
                            onSetDuetPartner = { viewModel.setDuetPartner(it) },
                            onSetBackdrop = { viewModel.setSelectedBackdrop(it) },
                            onApplyPreset = { viewModel.applyPreset(it) },
                            onUpdateEffects = { viewModel.updateEffects(it) },
                            onSetVocalKeyMode = { viewModel.setVocalKeyMode(it) },
                            onToggleBacking = { viewModel.toggleBackingPlayback() },
                            onStartRecording = { viewModel.startRecordingSession() },
                            onStopRecording = { viewModel.stopRecordingSession() },
                            onTogglePreview = { viewModel.togglePreviewPlayback() },
                            onExportWav = { viewModel.exportWav() },
                            onAnalyzeAi = { viewModel.analyzeWithAiCoach() },
                            onPublish = { caption, vis -> viewModel.publishCurrentRecording(caption, vis) }
                        )

                        "rooms" -> RoomsScreen(
                            uiLanguage = uiLanguage,
                            currentUserId = currentUserId,
                            liveRoomsState = liveRoomsState,
                            duetInvitesState = duetInvitesState,
                            selectedRoomId = selectedRoomId,
                            selectedRoomMessages = selectedRoomMessages,
                            onOpenRoom = { viewModel.openRoom(it) },
                            onCreateRoom = { title, lang, type, theme, vis ->
                                viewModel.createLiveRoom(title, lang, type, theme, vis)
                            },
                            onJoinSeat = { viewModel.joinSeat(it) },
                            onEndRoom = { viewModel.endRoom(it) },
                            onSendRoomChat = { room, msg -> viewModel.sendRoomChat(room, msg) },
                            onSendRoomGift = { room, name, coins -> viewModel.sendRoomGift(room, name, coins) },
                            onCreateDuetInvite = { song, type, note -> viewModel.createDuetInvite(song, type, note) },
                            onAcceptDuet = { invite ->
                                viewModel.acceptDuetInvite(invite)
                                currentRoute = "studio"
                            },
                            onReportRoom = { roomId, reason -> viewModel.submitReport("room", roomId, reason, "") }
                        )

                        "social" -> SocialScreen(
                            uiLanguage = uiLanguage,
                            currentUserId = currentUserId,
                            initialTab = socialInitialTab,
                            feedState = feedState,
                            singersState = singersState,
                            followingIds = followingIds,
                            blockedIds = blockedIds,
                            selectedComments = selectedRecordingComments,
                            directMessagesState = directMessagesState,
                            onLikeRecording = { viewModel.likeRecording(it) },
                            onOpenComments = { viewModel.openComments(it) },
                            onPostComment = { rec, text -> viewModel.postComment(rec, text) },
                            onToggleFollow = { viewModel.toggleFollow(it) },
                            onBlockUser = { uid, name -> viewModel.blockUser(uid, name) },
                            onSubmitReport = { t, id, r, d -> viewModel.submitReport(t, id, r, d) },
                            onSendDirectMessage = { uid, text -> viewModel.sendDirectMessage(uid, text) },
                            onSingContestSong = { song, mode ->
                                viewModel.selectSong(song, mode = mode)
                                currentRoute = "studio"
                            }
                        )

                        "profile" -> ProfileScreen(
                            uiLanguage = uiLanguage,
                            darkTheme = darkTheme,
                            isAdmin = viewModel.isAdmin,
                            profileState = profileState,
                            myRecordingsState = myRecordingsState,
                            walletState = walletState,
                            notificationsState = notificationsState,
                            blockedIds = blockedIds,
                            onToggleDarkTheme = { viewModel.toggleDarkTheme(it) },
                            onSetUiLanguage = { viewModel.setUiLanguage(it) },
                            onClaimDailyReward = { viewModel.claimDailyReward() },
                            onSaveSafetyPrefs = { p, par, l, b -> viewModel.updateSafetyAndPrefs(p, par, l, b) },
                            onUnblockUser = { viewModel.unblockUser(it) },
                            onMarkNotificationSeen = { viewModel.markNotificationSeen(it) },
                            onOpenAdmin = { showAdminScreen = true },
                            onSignOut = {
                                viewModel.stopAllStudioAudio()
                                signOut(credentialManager, scope)
                            }
                        )
                    }
                }
            }
        }
    }
}
