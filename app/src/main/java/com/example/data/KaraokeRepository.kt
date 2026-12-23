package com.example.data

import com.example.core.ADMIN_EMAIL
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KaraokeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email == ADMIN_EMAIL
    }

    private fun <T> safeFlowError(path: String, operation: OperationType, uid: String): suspend kotlinx.coroutines.flow.FlowCollector<T>.(Throwable) -> Unit = { error ->
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(fsErr ?: error, operation, path)
        }
        throw error
    }

    // --- BOOTSTRAP PROFILE ---

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val userRef = db.collection("users").document(uid)
        val publicRef = db.collection("publicProfiles").document(uid)
        return try {
            val snap = userRef.get().await()
            val safeName = user.displayName?.trim()?.take(80).orEmpty().ifBlank { "Swar Singer" }
            val rawHandle = safeName.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_')
            val handle = (rawHandle.ifBlank { "singer" } + "_" + uid.take(4)).take(36)
            val photoUrl = user.photoUrl?.toString()?.take(500)

            if (!snap.exists()) {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    put("handle", handle)
                    if (!photoUrl.isNullOrBlank()) put("photoUrl", photoUrl)
                    put("bio", "Indian Karaoke vocalist")
                    put("preferredLanguage", "Hindi")
                    put("darkTheme", true)
                    put("coins", 200L)
                    put("followersCount", 0L)
                    put("followingCount", 0L)
                    put("recordingsCount", 0L)
                    put("streakDays", 1L)
                    put("privacyLevel", "public")
                    put("accountStatus", "active")
                    put("parentalSafety", false)
                    put("vipMember", false)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                userRef.set(payload).await()

                val txRef = userRef.collection("walletTransactions").document()
                txRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to "Welcome Bonus Coins",
                        "txType" to "vip_bonus",
                        "amount" to 200L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                val notifRef = userRef.collection("notifications").document()
                notifRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to "Welcome to Indian Karaoke!",
                        "body" to "You received 200 starter coins. Open the Singing Studio to record your first song.",
                        "notifType" to "reward",
                        "seen" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val pubSnap = publicRef.get().await()
            if (!pubSnap.exists()) {
                val pubPayload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    put("handle", handle)
                    if (!photoUrl.isNullOrBlank()) put("photoUrl", photoUrl)
                    put("bio", "Indian Karaoke vocalist")
                    put("preferredLanguage", "Hindi")
                    put("totalScore", 0L)
                    put("recordingsCount", 0L)
                    put("badges", listOf("Rising Star"))
                    put("onlineStatus", "online")
                    put("verifiedArtist", false)
                    put("discoverable", true)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                publicRef.set(pubPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    // --- OBSERVE STREAMS ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch(safeFlowError(path, OperationType.GET, userId))
        )
    }

    fun observePublicProfiles(userId: String): Flow<List<PublicProfile>> = flow {
        val path = "publicProfiles"
        emitAll(
            db.collection("publicProfiles")
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalScore }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observePublicRecordings(userId: String): Flow<List<Recording>> = flow {
        val path = "recordings"
        emitAll(
            db.collection("recordings")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Recording::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeMyRecordings(userId: String): Flow<List<Recording>> = flow {
        val path = "recordings"
        emitAll(
            db.collection("recordings")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Recording::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeComments(userId: String, recordingId: String): Flow<List<Comment>> = flow {
        val path = "recordings/$recordingId/comments"
        emitAll(
            db.collection("recordings").document(recordingId).collection("comments")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Comment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observePublicLiveRooms(userId: String): Flow<List<LiveRoom>> = flow {
        val path = "liveRooms"
        emitAll(
            db.collection("liveRooms")
                .whereEqualTo("roomVisibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LiveRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<LiveRoom> { it.status != "live" }.thenByDescending { it.listenersCount })
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeRoomMessages(userId: String, roomId: String): Flow<List<RoomMessage>> = flow {
        val path = "liveRooms/$roomId/messages"
        emitAll(
            db.collection("liveRooms").document(roomId).collection("messages")
                .whereEqualTo("roomVisibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeOpenDuetInvites(userId: String): Flow<List<DuetInvite>> = flow {
        val path = "duetInvites"
        emitAll(
            db.collection("duetInvites")
                .whereEqualTo("status", "open")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DuetInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeWalletTransactions(userId: String): Flow<List<WalletTransaction>> = flow {
        val path = "users/$userId/walletTransactions"
        emitAll(
            db.collection("users").document(userId).collection("walletTransactions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeFollowingIds(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/following"
        emitAll(
            db.collection("users").document(userId).collection("following")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeBlockedIds(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/blockedUsers"
        emitAll(
            db.collection("users").document(userId).collection("blockedUsers")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeDirectMessages(userId: String): Flow<List<DirectMessage>> = flow {
        val path = "directMessages"
        emitAll(
            db.collection("directMessages")
                .whereArrayContains("participantIds", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeCatalogSongs(userId: String): Flow<List<CatalogSong>> = flow {
        val path = "catalogSongs"
        val query = if (isCurrentUserAdmin()) {
            db.collection("catalogSongs")
        } else {
            db.collection("catalogSongs").whereEqualTo("status", "active")
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(CatalogSong::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    fun observeReports(userId: String): Flow<List<Report>> = flow {
        val path = "reports"
        val query = if (isCurrentUserAdmin()) {
            db.collection("reports")
        } else {
            db.collection("reports").whereEqualTo("reporterId", userId)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Report::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch(safeFlowError(path, OperationType.LIST, userId))
        )
    }

    // --- MUTATIONS ---

    suspend fun publishRecording(
        profile: UserProfile,
        song: KaraokeSong,
        caption: String,
        mode: String,
        partnerName: String?,
        durationSec: Int,
        coachResult: AiCoachResult?,
        effects: VocalEffectsConfig,
        visibility: String = "public"
    ): Result<String> {
        var docPath = "recordings"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("recordings").document()
            docPath = docRef.path

            val safeCaption = caption.trim().take(300)
            val pitch = coachResult?.pitchAccuracy ?: 0
            val rhythm = coachResult?.rhythmAccuracy ?: 0
            val overall = coachResult?.overallScore ?: 75
            val feedback = coachResult?.summary?.take(600) ?: "Studio recording saved without AI score."

            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("artistDisplayName", profile.displayName.ifBlank { "Swar Singer" }.take(80))
                put("artistHandle", profile.handle.take(40))
                if (!profile.photoUrl.isNullOrBlank()) put("artistPhotoUrl", profile.photoUrl.take(500))
                put("songId", song.id.take(80))
                put("songTitle", song.title.take(120))
                put("originalArtist", song.artist.take(120))
                put("language", song.language.take(40))
                put("caption", safeCaption)
                put("vocalStyle", effects.presetName.take(60))
                put("mode", if (mode in listOf("solo", "duet", "reel", "contest")) mode else "solo")
                if (!partnerName.isNullOrBlank()) put("partnerName", partnerName.take(80))
                put("durationSec", durationSec.coerceIn(0, 1800).toLong())
                put("pitchScore", pitch.coerceIn(0, 100).toLong())
                put("rhythmScore", rhythm.coerceIn(0, 100).toLong())
                put("overallScore", overall.coerceIn(0, 100).toLong())
                put("aiFeedbackSummary", feedback)
                put("audioEffectsSummary", effects.summary().take(200))
                put("likesCount", 0L)
                put("commentsCount", 0L)
                put("sharesCount", 0L)
                put("visibility", if (visibility == "private") "private" else "public")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()

            // Update user rewards & public score
            val earnedCoins = 25L
            db.collection("users").document(uid).update(
                mapOf(
                    "coins" to FieldValue.increment(earnedCoins),
                    "recordingsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("users").document(uid).collection("walletTransactions").document().set(
                mapOf(
                    "userId" to uid,
                    "title" to "Published ${song.title}",
                    "txType" to "singing_reward",
                    "amount" to earnedCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val badgeList = buildList {
                add("Rising Star")
                if (overall >= 85) add("Sur Maestro")
                if (mode == "duet") add("Duet Harmony")
                if (mode == "contest") add("Contest Contender")
            }
            db.collection("publicProfiles").document(uid).update(
                mapOf(
                    "totalScore" to FieldValue.increment(overall.toLong()),
                    "recordingsCount" to FieldValue.increment(1L),
                    "badges" to badgeList,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleLike(recording: Recording): Result<Unit> {
        val docPath = "recordings/${recording.id}"
        return try {
            requireUserId()
            db.collection("recordings").document(recording.id).update(
                mapOf(
                    "likesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addComment(
        recording: Recording,
        authorName: String,
        text: String
    ): Result<Unit> {
        val cleanText = text.trim().take(400)
        if (cleanText.isBlank()) return Result.failure(IllegalArgumentException("Comment cannot be empty."))
        val path = "recordings/${recording.id}/comments"
        return try {
            val uid = requireUserId()
            val commentRef = db.collection("recordings").document(recording.id).collection("comments").document()
            commentRef.set(
                mapOf(
                    "userId" to uid,
                    "authorName" to authorName.ifBlank { "Singer" }.take(80),
                    "recordingOwnerId" to recording.userId,
                    "visibility" to recording.visibility,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("recordings").document(recording.id).update(
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createLiveRoom(
        hostName: String,
        title: String,
        language: String,
        roomType: String,
        theme: String,
        visibility: String
    ): Result<String> {
        val cleanTitle = title.trim().take(100)
        if (cleanTitle.length < 2) return Result.failure(IllegalArgumentException("Room title is too short."))
        return try {
            val uid = requireUserId()
            val ref = db.collection("liveRooms").document()
            ref.set(
                mapOf(
                    "hostId" to uid,
                    "hostName" to hostName.ifBlank { "Host" }.take(80),
                    "title" to cleanTitle,
                    "language" to language.take(40),
                    "theme" to theme.take(60),
                    "roomVisibility" to if (visibility == "private") "private" else "public",
                    "roomType" to if (roomType in listOf("mehfil", "battle", "duet", "open_mic")) roomType else "mehfil",
                    "status" to "live",
                    "listenersCount" to 1L,
                    "giftsTotalCoins" to 0L,
                    "seatsSummary" to listOf(hostName.ifBlank { "Host" }.take(30)),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "liveRooms")
            Result.failure(e)
        }
    }

    suspend fun joinRoomSeat(room: LiveRoom, singerName: String): Result<Unit> {
        val path = "liveRooms/${room.id}"
        return try {
            requireUserId()
            val updatedSeats = (room.seatsSummary + singerName.take(30)).distinct().take(8)
            db.collection("liveRooms").document(room.id).update(
                mapOf(
                    "seatsSummary" to updatedSeats,
                    "listenersCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun endLiveRoom(roomId: String): Result<Unit> {
        val path = "liveRooms/$roomId"
        return try {
            requireUserId()
            db.collection("liveRooms").document(roomId).update(
                mapOf(
                    "status" to "ended",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendRoomMessage(
        room: LiveRoom,
        senderName: String,
        text: String,
        messageType: String = "chat",
        giftCoins: Long = 0L
    ): Result<Unit> {
        val cleanText = text.trim().take(300)
        if (cleanText.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty."))
        val path = "liveRooms/${room.id}/messages"
        return try {
            val uid = requireUserId()
            if (messageType == "gift" && giftCoins > 0L) {
                val userSnap = db.collection("users").document(uid).get().await()
                val currentCoins = userSnap.getLong("coins") ?: 0L
                if (currentCoins < giftCoins) {
                    return Result.failure(IllegalStateException("Not enough coins. Claim your daily reward or sing to earn more!"))
                }
                db.collection("users").document(uid).update(
                    mapOf(
                        "coins" to FieldValue.increment(-giftCoins),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("users").document(uid).collection("walletTransactions").document().set(
                    mapOf(
                        "userId" to uid,
                        "title" to "Sent $cleanText",
                        "txType" to "gift_sent",
                        "amount" to -giftCoins,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("liveRooms").document(room.id).update(
                    mapOf(
                        "giftsTotalCoins" to FieldValue.increment(giftCoins),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            db.collection("liveRooms").document(room.id).collection("messages").document().set(
                mapOf(
                    "userId" to uid,
                    "senderName" to senderName.ifBlank { "Singer" }.take(80),
                    "roomVisibility" to room.roomVisibility,
                    "roomHostId" to room.hostId,
                    "messageType" to messageType,
                    "text" to cleanText,
                    "giftCoins" to giftCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createDuetInvite(
        hostName: String,
        song: KaraokeSong,
        duetType: String,
        note: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("duetInvites").document().set(
                mapOf(
                    "hostId" to uid,
                    "hostName" to hostName.ifBlank { "Singer" }.take(80),
                    "songId" to song.id.take(80),
                    "songTitle" to song.title.take(120),
                    "language" to song.language.take(40),
                    "duetType" to if (duetType in listOf("male_female", "friend", "open", "group")) duetType else "open",
                    "note" to note.trim().take(240),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "duetInvites")
            Result.failure(e)
        }
    }

    suspend fun acceptDuetInvite(inviteId: String): Result<Unit> {
        val path = "duetInvites/$inviteId"
        return try {
            val uid = requireUserId()
            db.collection("duetInvites").document(inviteId).update(
                mapOf(
                    "partnerId" to uid,
                    "status" to "accepted",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyReward(profile: UserProfile): Result<Long> {
        val today = todayDateString()
        if (profile.dailyRewardClaimedDate == today) {
            return Result.failure(IllegalStateException("Daily reward already claimed today!"))
        }
        return try {
            val uid = requireUserId()
            val bonus = 50L + (profile.streakDays.coerceAtMost(7L) * 10L)
            db.collection("users").document(uid).update(
                mapOf(
                    "coins" to FieldValue.increment(bonus),
                    "streakDays" to FieldValue.increment(1L),
                    "dailyRewardClaimedDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).collection("walletTransactions").document().set(
                mapOf(
                    "userId" to uid,
                    "title" to "Daily Singing Streak Bonus",
                    "txType" to "daily_reward",
                    "amount" to bonus,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(bonus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    suspend fun toggleFollow(target: PublicProfile, currentlyFollowing: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (target.userId == uid) return Result.success(Unit)
            val ref = db.collection("users").document(uid).collection("following").document(target.userId)
            if (currentlyFollowing) {
                ref.delete().await()
                db.collection("users").document(uid).update(
                    mapOf("followingCount" to FieldValue.increment(-1L), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "targetUid" to target.userId,
                        "displayName" to target.displayName.take(80),
                        "handle" to target.handle.take(40),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("users").document(uid).update(
                    mapOf("followingCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/following")
            Result.failure(e)
        }
    }

    suspend fun blockUser(targetUid: String, displayName: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (targetUid == uid) return Result.failure(IllegalArgumentException("You cannot block yourself."))
            db.collection("users").document(uid).collection("blockedUsers").document(targetUid).set(
                mapOf(
                    "blockedUid" to targetUid,
                    "displayName" to displayName.take(80),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/blockedUsers")
            Result.failure(e)
        }
    }

    suspend fun unblockUser(targetUid: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("blockedUsers").document(targetUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/blockedUsers/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun submitReport(targetType: String, targetId: String, reason: String, details: String): Result<Unit> {
        val cleanReason = reason.trim().take(120)
        if (cleanReason.length < 2) return Result.failure(IllegalArgumentException("Please enter a report reason."))
        return try {
            val uid = requireUserId()
            db.collection("reports").document().set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to if (targetType in listOf("user", "recording", "room", "comment")) targetType else "recording",
                    "targetId" to targetId.take(128),
                    "reason" to cleanReason,
                    "details" to details.trim().take(500),
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reports")
            Result.failure(e)
        }
    }

    suspend fun sendDirectMessage(recipientUid: String, senderName: String, text: String): Result<Unit> {
        val cleanText = text.trim().take(500)
        if (cleanText.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty."))
        return try {
            val uid = requireUserId()
            val participants = listOf(uid, recipientUid).sorted()
            db.collection("directMessages").document().set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to senderName.ifBlank { "Singer" }.take(80),
                    "participantIds" to participants,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "directMessages")
            Result.failure(e)
        }
    }

    suspend fun updateSafetyAndPrefs(
        privacyLevel: String,
        parentalSafety: Boolean,
        preferredLanguage: String,
        bio: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "privacyLevel" to if (privacyLevel in listOf("public", "friends", "private")) privacyLevel else "public",
                    "parentalSafety" to parentalSafety,
                    "preferredLanguage" to preferredLanguage.take(40),
                    "bio" to bio.trim().take(240),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("publicProfiles").document(uid).update(
                mapOf(
                    "discoverable" to (privacyLevel == "public"),
                    "preferredLanguage" to preferredLanguage.take(40),
                    "bio" to bio.trim().take(240),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/prefs")
            Result.failure(e)
        }
    }

    suspend fun markNotificationSeen(notifId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("notifications").document(notifId).update(
                mapOf("seen" to true)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/notifications/$notifId")
            Result.failure(e)
        }
    }

    // --- ADMIN ACTIONS ---

    suspend fun adminAddCatalogSong(
        title: String,
        artist: String,
        language: String,
        category: String,
        durationSec: Int,
        licenseStatus: String
    ): Result<Unit> {
        return try {
            requireUserId()
            db.collection("catalogSongs").document().set(
                mapOf(
                    "title" to title.trim().take(120),
                    "artist" to artist.trim().take(120),
                    "language" to language.trim().take(40),
                    "category" to category.trim().take(60),
                    "durationSec" to durationSec.coerceIn(10, 1200).toLong(),
                    "licenseStatus" to if (licenseStatus in listOf("licensed", "original_demo", "pending_review")) licenseStatus else "pending_review",
                    "status" to "active",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "catalogSongs")
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(reportId: String, newStatus: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "reports/$reportId")
            Result.failure(e)
        }
    }

    suspend fun adminToggleCatalogStatus(songId: String, currentStatus: String): Result<Unit> {
        return try {
            requireUserId()
            val next = if (currentStatus == "active") "archived" else "active"
            db.collection("catalogSongs").document(songId).update(
                mapOf(
                    "status" to next,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "catalogSongs/$songId")
            Result.failure(e)
        }
    }
}
