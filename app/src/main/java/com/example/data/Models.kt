package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String) {
    AR("ar"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AR
    }
}

enum class RiskLevel(val code: String) {
    SAFE("SAFE"),
    LOW("LOW"),
    MEDIUM("MEDIUM"),
    HIGH("HIGH"),
    CRITICAL("CRITICAL");

    companion object {
        fun fromCode(code: String?): RiskLevel =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MEDIUM
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val preferredLanguage: String = "ar",
    val notificationsEnabled: Boolean = true,
    val xpPoints: Long = 0L,
    val completedLessonsCount: Long = 0L,
    val solvedChallengesCount: Long = 0L,
    val securityScansCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sender: String = "user",
    val content: String = "",
    val topicTag: String = "general",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LearningProgressRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "lesson",
    val itemId: String = "",
    val completed: Boolean = false,
    val scoreEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SecurityReportRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reportType: String = "device",
    val targetSummary: String = "",
    val riskLevel: String = "SAFE",
    val score: Long = 100L,
    val findingsSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class DeviceCheckItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val detailAr: String,
    val detailEn: String,
    val passed: Boolean,
    val severityWeight: Int
)

data class DeviceAuditResult(
    val score: Int,
    val riskLevel: RiskLevel,
    val checks: List<DeviceCheckItem>,
    val appPermissions: List<String>
)

data class UrlFinding(
    val titleAr: String,
    val titleEn: String,
    val isRisk: Boolean
)

data class UrlAnalysisResult(
    val normalizedUrl: String,
    val host: String,
    val score: Int,
    val riskLevel: RiskLevel,
    val findings: List<UrlFinding>
)

data class PasswordAnalysisResult(
    val length: Int,
    val entropyBits: Int,
    val score: Int,
    val riskLevel: RiskLevel,
    val crackTimeAr: String,
    val crackTimeEn: String,
    val warningsAr: List<String>,
    val warningsEn: List<String>,
    val hasUpper: Boolean,
    val hasLower: Boolean,
    val hasDigit: Boolean,
    val hasSymbol: Boolean
)

data class NetworkStatusInfo(
    val connected: Boolean,
    val transportTypeAr: String,
    val transportTypeEn: String,
    val vpnActive: Boolean,
    val privateDnsActive: Boolean,
    val privateDnsHost: String?,
    val dnsServers: List<String>,
    val localAddresses: List<String>,
    val downBandwidthMbps: Int,
    val upBandwidthMbps: Int,
    val validated: Boolean,
    val securityScore: Int,
    val riskLevel: RiskLevel
)

data class PhishingDrillItem(
    val id: String,
    val senderOrHeader: String,
    val previewAr: String,
    val previewEn: String,
    val isThreat: Boolean,
    val explanationAr: String,
    val explanationEn: String
)

data class AcademyLesson(
    val id: String,
    val categoryAr: String,
    val categoryEn: String,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val summaryEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val safeExample: String,
    val quizQuestionAr: String,
    val quizQuestionEn: String,
    val quizOptionsAr: List<String>,
    val quizOptionsEn: List<String>,
    val correctOptionIndex: Int,
    val xpReward: Long
)

data class CtfChallenge(
    val id: String,
    val category: String,
    val difficultyAr: String,
    val difficultyEn: String,
    val titleAr: String,
    val titleEn: String,
    val promptAr: String,
    val promptEn: String,
    val hintAr: String,
    val hintEn: String,
    val expectedFlag: String,
    val xpReward: Long
)

data class TerminalLine(
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false,
    val isHighlight: Boolean = false
)
