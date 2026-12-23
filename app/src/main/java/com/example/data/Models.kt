package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

// --- FIRESTORE MODELS ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val handle: String = "",
    val photoUrl: String? = null,
    val bio: String? = null,
    val preferredLanguage: String = "Hindi",
    val darkTheme: Boolean = true,
    val coins: Long = 200L,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val recordingsCount: Long = 0L,
    val streakDays: Long = 1L,
    val dailyRewardClaimedDate: String? = null,
    val privacyLevel: String = "public",
    val accountStatus: String = "active",
    val parentalSafety: Boolean = false,
    val vipMember: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val handle: String = "",
    val photoUrl: String? = null,
    val bio: String? = null,
    val preferredLanguage: String = "Hindi",
    val totalScore: Long = 0L,
    val recordingsCount: Long = 0L,
    val badges: List<String> = emptyList(),
    val onlineStatus: String = "online",
    val verifiedArtist: Boolean = false,
    val discoverable: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Recording(
    @DocumentId val id: String = "",
    val userId: String = "",
    val artistDisplayName: String = "",
    val artistHandle: String = "",
    val artistPhotoUrl: String? = null,
    val songId: String = "",
    val songTitle: String = "",
    val originalArtist: String = "",
    val language: String = "Hindi",
    val caption: String = "",
    val vocalStyle: String = "Studio Hall",
    val mode: String = "solo",
    val partnerName: String? = null,
    val durationSec: Long = 0L,
    val pitchScore: Long = 0L,
    val rhythmScore: Long = 0L,
    val overallScore: Long = 0L,
    val aiFeedbackSummary: String = "",
    val audioEffectsSummary: String = "",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val sharesCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Comment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val recordingOwnerId: String = "",
    val visibility: String = "public",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val title: String = "",
    val language: String = "Hindi",
    val theme: String = "Mehfil Stage",
    val roomVisibility: String = "public",
    val roomType: String = "mehfil",
    val status: String = "live",
    val listenersCount: Long = 1L,
    val giftsTotalCoins: Long = 0L,
    val seatsSummary: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val roomVisibility: String = "public",
    val roomHostId: String = "",
    val messageType: String = "chat",
    val text: String = "",
    val giftCoins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DuetInvite(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val partnerId: String? = null,
    val songId: String = "",
    val songTitle: String = "",
    val language: String = "Hindi",
    val duetType: String = "open",
    val note: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val txType: String = "daily_reward",
    val amount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Report(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "recording",
    val targetId: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogSong(
    @DocumentId val id: String = "",
    val title: String = "",
    val artist: String = "",
    val language: String = "Hindi",
    val category: String = "Bollywood",
    val durationSec: Long = 120L,
    val licenseStatus: String = "original_demo",
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val participantIds: List<String> = emptyList(),
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val notifType: String = "reward",
    val seen: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

// --- LOCAL STUDIO & CATALOG MODELS ---

data class LyricLine(
    val timeSec: Float,
    val primaryText: String,
    val romanizedText: String,
    val part: String = "Both" // Male, Female, Both
)

data class KaraokeSong(
    val id: String,
    val title: String,
    val artist: String,
    val language: String,
    val category: String,
    val ragaName: String,
    val baseFreqHz: Float,
    val scaleSemitones: List<Int>,
    val bpm: Int,
    val durationSec: Int,
    val trending: Boolean = false,
    val newRelease: Boolean = false,
    val hasVocalGuide: Boolean = true,
    val licenseBadge: String = "Original Synth",
    val accentHex: Long = 0xFFFF9F2E,
    val lyrics: List<LyricLine>
)

data class VocalEffectsConfig(
    val presetName: String = "Studio Hall",
    val echoAmount: Float = 0.28f,
    val reverbAmount: Float = 0.42f,
    val autoTuneStrength: Float = 0.55f,
    val pitchCorrection: Boolean = true,
    val noiseReduction: Float = 0.60f,
    val bassGain: Float = 0.52f,
    val trebleGain: Float = 0.58f,
    val voiceEnhancement: Float = 0.65f,
    val micMixLevel: Float = 0.78f,
    val backingVolume: Float = 0.68f,
    val keyShiftSemitones: Int = 0, // Male default 0, Female +4
    val vocalKeyMode: String = "Original", // Male, Female, Original
    val vocalGuideEnabled: Boolean = true
) {
    fun summary(): String {
        val echoPct = (echoAmount * 100).toInt()
        val revPct = (reverbAmount * 100).toInt()
        val autoPct = (autoTuneStrength * 100).toInt()
        return "$presetName · Echo $echoPct% · Reverb $revPct% · AutoTune $autoPct%"
    }
}

data class RecordingSessionMetrics(
    val durationSec: Int,
    val pitchSamplesCount: Int,
    val averagePitchHz: Float,
    val pitchStabilityPercent: Int,
    val swaraHits: Map<String, Int>,
    val averageVolumeDb: Float,
    val clippedRatio: Float,
    val activeSingingRatio: Float
)

data class AiCoachResult(
    val overallScore: Int,
    val pitchAccuracy: Int,
    val rhythmAccuracy: Int,
    val timingScore: Int,
    val vocalClarity: Int,
    val consistencyScore: Int,
    val badgeTitle: String,
    val summary: String,
    val strengths: List<String>,
    val improvements: List<String>,
    val practiceDrill: String,
    val encouragementLine: String
)

data class GiftItem(
    val id: String,
    val name: String,
    val coins: Long,
    val symbol: String
)

data class CompetitionItem(
    val id: String,
    val title: String,
    val cadence: String, // Daily, Weekly, Monthly, Battle
    val language: String,
    val prizePool: String,
    val participantsLabel: String,
    val endsIn: String,
    val songId: String
)

data class ReelBackdrop(
    val id: String,
    val name: String,
    val filterLabel: String,
    val startHex: Long,
    val endHex: Long
)
