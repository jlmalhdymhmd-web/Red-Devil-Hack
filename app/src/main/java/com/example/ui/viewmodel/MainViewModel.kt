package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyContent
import com.example.data.AiStreamState
import com.example.data.AppLanguage
import com.example.data.ChatMessageRecord
import com.example.data.CtfChallenge
import com.example.data.DeviceAuditResult
import com.example.data.DeviceSecurityInspector
import com.example.data.FirebaseRepository
import com.example.data.LearningProgressRecord
import com.example.data.LocalNetworkInspector
import com.example.data.NetworkStatusInfo
import com.example.data.PasswordAnalysisResult
import com.example.data.PasswordStrengthAuditor
import com.example.data.RedDevilAiRepository
import com.example.data.RiskLevel
import com.example.data.SandboxedTerminalEngine
import com.example.data.SecurityReportRecord
import com.example.data.TerminalLine
import com.example.data.UiState
import com.example.data.UrlAnalysisResult
import com.example.data.UrlPhishingAnalyzer
import com.example.data.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class MainViewModel(
    private val repository: FirebaseRepository,
    private val aiRepository: RedDevilAiRepository,
    private val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val chatMessagesState: StateFlow<UiState<List<ChatMessageRecord>>> = repository.observeChatMessages(currentUserId)
        .map<List<ChatMessageRecord>, UiState<List<ChatMessageRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing chat messages", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load messages"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val progressState: StateFlow<UiState<List<LearningProgressRecord>>> = repository.observeLearningProgress(currentUserId)
        .map<List<LearningProgressRecord>, UiState<List<LearningProgressRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing learning progress", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load progress"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val reportsState: StateFlow<UiState<List<SecurityReportRecord>>> = repository.observeSecurityReports(currentUserId)
        .map<List<SecurityReportRecord>, UiState<List<SecurityReportRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing security reports", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load security reports"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private val _aiStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiStreamState: StateFlow<AiStreamState> = _aiStreamState.asStateFlow()

    private val _deviceAudit = MutableStateFlow<DeviceAuditResult?>(null)
    val deviceAudit: StateFlow<DeviceAuditResult?> = _deviceAudit.asStateFlow()

    private val _urlAnalysis = MutableStateFlow<UrlAnalysisResult?>(null)
    val urlAnalysis: StateFlow<UrlAnalysisResult?> = _urlAnalysis.asStateFlow()

    private val _passwordAnalysis = MutableStateFlow<PasswordAnalysisResult?>(null)
    val passwordAnalysis: StateFlow<PasswordAnalysisResult?> = _passwordAnalysis.asStateFlow()

    private val _networkInfo = MutableStateFlow<NetworkStatusInfo?>(null)
    val networkInfo: StateFlow<NetworkStatusInfo?> = _networkInfo.asStateFlow()

    private val terminalEngine = SandboxedTerminalEngine()
    private val _terminalLines = MutableStateFlow<List<TerminalLine>>(
        listOf(
            TerminalLine("RED DEVIL SANDBOX TERMINAL v2.4 [ISOLATED LAB]", isHighlight = true),
            TerminalLine("Type 'help' to view available ethical lab commands.")
        )
    )
    val terminalLines: StateFlow<List<TerminalLine>> = _terminalLines.asStateFlow()

    private val _bannerFeedback = MutableStateFlow<String?>(null)
    val bannerFeedback: StateFlow<String?> = _bannerFeedback.asStateFlow()

    init {
        Firebase.auth.currentUser?.let { user ->
            viewModelScope.launch {
                repository.ensureUserProfile(user)
            }
        }
    }

    fun clearBannerFeedback() {
        _bannerFeedback.value = null
    }

    fun updatePreferences(language: AppLanguage, notificationsEnabled: Boolean) {
        viewModelScope.launch {
            val result = repository.updatePreferences(language, notificationsEnabled)
            if (result.isFailure) {
                _bannerFeedback.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to update settings"
            }
        }
    }

    fun sendAiMessage(prompt: String, topicTag: String, language: AppLanguage) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty()) return
        if (_aiStreamState.value is AiStreamState.Loading || _aiStreamState.value is AiStreamState.Streaming) return

        val existingHistory = (chatMessagesState.value as? UiState.Success)?.data.orEmpty()

        viewModelScope.launch {
            _aiStreamState.value = AiStreamState.Loading
            val saveUserResult = repository.saveChatMessage("user", cleanPrompt, topicTag)
            if (saveUserResult.isFailure) {
                Log.w(TAG, "Could not persist user prompt", saveUserResult.exceptionOrNull())
            }

            val accumulated = StringBuilder()
            try {
                withTimeout(60_000L) {
                    aiRepository.streamReply(cleanPrompt, existingHistory, language).collect { chunk ->
                        accumulated.append(chunk)
                        _aiStreamState.value = AiStreamState.Streaming(accumulated.toString())
                    }
                }
                val finalReply = accumulated.toString().trim()
                if (finalReply.isNotEmpty()) {
                    repository.saveChatMessage("assistant", finalReply, topicTag)
                    _aiStreamState.value = AiStreamState.Idle
                } else {
                    _aiStreamState.value = AiStreamState.Error(
                        if (language == AppLanguage.AR) "أعاد النموذج استجابة فارغة. حاول مجدداً."
                        else "Model returned an empty response. Please try again."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI streaming timed out", e)
                _aiStreamState.value = AiStreamState.Error(
                    if (language == AppLanguage.AR) "انتهت مهلة الاستجابة بعد 60 ثانية."
                    else "AI request timed out after 60 seconds."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI streaming failed", e)
                _aiStreamState.value = AiStreamState.Error(
                    e.localizedMessage ?: "AI inference failed."
                )
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            val result = repository.clearChatHistory()
            if (result.isFailure) {
                _bannerFeedback.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to clear chat"
            }
        }
    }

    fun runDeviceAudit(context: Context, saveToCloud: Boolean, language: AppLanguage) {
        val result = DeviceSecurityInspector.runAudit(context)
        _deviceAudit.value = result
        if (saveToCloud) {
            val summary = result.checks.joinToString(" | ") { check ->
                val title = if (language == AppLanguage.AR) check.titleAr else check.titleEn
                val status = if (check.passed) "OK" else "WARN"
                "$title: $status"
            }
            saveReport("device", "Android Device Audit", result.riskLevel, result.score, summary, language)
        }
    }

    fun analyzeUrl(urlInput: String, saveToCloud: Boolean, language: AppLanguage) {
        if (urlInput.isBlank()) return
        val result = UrlPhishingAnalyzer.analyze(urlInput)
        _urlAnalysis.value = result
        if (saveToCloud) {
            val summary = result.findings.joinToString(" | ") {
                if (language == AppLanguage.AR) it.titleAr else it.titleEn
            }
            saveReport("url", result.host, result.riskLevel, result.score, summary, language)
        }
    }

    fun analyzePassword(password: String) {
        if (password.isEmpty()) {
            _passwordAnalysis.value = null
            return
        }
        _passwordAnalysis.value = PasswordStrengthAuditor.analyze(password)
    }

    fun savePasswordAuditSummary(result: PasswordAnalysisResult, language: AppLanguage) {
        val summary = if (language == AppLanguage.AR) {
            "الطول: ${result.length} | الإنتروبيا: ${result.entropyBits} بت | التقدير: ${result.crackTimeAr}"
        } else {
            "Length: ${result.length} | Entropy: ${result.entropyBits} bits | Est: ${result.crackTimeEn}"
        }
        saveReport("password", "Password Entropy Check (Redacted)", result.riskLevel, result.score, summary, language)
    }

    fun inspectLocalNetwork(context: Context, saveToCloud: Boolean, language: AppLanguage) {
        val info = LocalNetworkInspector.inspect(context)
        _networkInfo.value = info
        if (saveToCloud) {
            val transport = if (language == AppLanguage.AR) info.transportTypeAr else info.transportTypeEn
            val summary = "Transport: $transport | VPN: ${info.vpnActive} | PrivateDNS: ${info.privateDnsActive} | DNS: ${info.dnsServers.joinToString()}"
            saveReport("network", transport, info.riskLevel, info.securityScore, summary, language)
        }
    }

    fun savePhishingDrillReport(correctCount: Int, totalCount: Int, language: AppLanguage) {
        val score = if (totalCount > 0) (correctCount * 100) / totalCount else 0
        val risk = if (score >= 75) RiskLevel.SAFE else RiskLevel.MEDIUM
        val summary = if (language == AppLanguage.AR) {
            "اجتياز تدريب كشف التصيد والروبوتات بنتيجة $correctCount من $totalCount"
        } else {
            "Completed Phishing & Bot detection drill: $correctCount / $totalCount correct"
        }
        saveReport("phishing", "Phishing & Bot Awareness Drill", risk, score, summary, language)
    }

    private fun saveReport(
        type: String,
        target: String,
        risk: RiskLevel,
        score: Int,
        findings: String,
        language: AppLanguage
    ) {
        viewModelScope.launch {
            val res = repository.saveSecurityReport(type, target, risk, score, findings)
            _bannerFeedback.value = if (res.isSuccess) {
                if (language == AppLanguage.AR) "تم حفظ التقرير الأمني في السحابة (+25 XP)"
                else "Security report saved to cloud (+25 XP)"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save report"
            }
        }
    }

    fun deleteSecurityReport(reportId: String) {
        viewModelScope.launch {
            val res = repository.deleteSecurityReport(reportId)
            if (res.isFailure) {
                _bannerFeedback.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete report"
            }
        }
    }

    fun completeLesson(lessonId: String, language: AppLanguage) {
        val lesson = AcademyContent.lessons.firstOrNull { it.id == lessonId } ?: return
        viewModelScope.launch {
            val res = repository.markProgressCompleted("lesson", lesson.id, lesson.xpReward)
            if (res.isSuccess && res.getOrDefault(false)) {
                _bannerFeedback.value = if (language == AppLanguage.AR) {
                    "أحسنت! تم إكمال الدرس (+${lesson.xpReward} XP)"
                } else {
                    "Lesson completed! (+${lesson.xpReward} XP)"
                }
            } else if (res.isFailure) {
                _bannerFeedback.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save progress"
            }
        }
    }

    fun submitCtfFlag(challenge: CtfChallenge, flagInput: String, language: AppLanguage): Boolean {
        val match = flagInput.trim() == challenge.expectedFlag
        if (match) {
            viewModelScope.launch {
                val res = repository.markProgressCompleted("ctf", challenge.id, challenge.xpReward)
                if (res.isSuccess && res.getOrDefault(false)) {
                    _bannerFeedback.value = if (language == AppLanguage.AR) {
                        "تم التقاط العلم بنجاح! (+${challenge.xpReward} XP)"
                    } else {
                        "Flag captured! (+${challenge.xpReward} XP)"
                    }
                } else if (res.isFailure) {
                    _bannerFeedback.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to record flag"
                }
            }
        }
        return match
    }

    fun runTerminalCommand(command: String) {
        val trimmed = command.trim()
        if (trimmed.equals("clear", ignoreCase = true)) {
            _terminalLines.value = listOf(
                TerminalLine("RED DEVIL SANDBOX TERMINAL v2.4 [CLEARED]", isHighlight = true)
            )
            return
        }
        val result = terminalEngine.execute(trimmed)
        _terminalLines.value = (_terminalLines.value + result).takeLast(120)
    }
}
