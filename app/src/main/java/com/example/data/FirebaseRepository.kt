package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeChatMessages(userId: String): Flow<List<ChatMessageRecord>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/chat_messages"
        emitAll(
            db.collection("users").document(userId).collection("chat_messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessageRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLearningProgress(userId: String): Flow<List<LearningProgressRecord>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/learning_progress"
        emitAll(
            db.collection("users").document(userId).collection("learning_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LearningProgressRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSecurityReports(userId: String): Flow<List<SecurityReportRecord>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/security_reports"
        emitAll(
            db.collection("users").document(userId).collection("security_reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SecurityReportRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val docPath = "users/$uid"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid) { "Signed-in user changed." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Cyber Guardian")
                    .take(80)
                val safeEmail = user.email.orEmpty().take(160)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "preferredLanguage" to "ar",
                    "notificationsEnabled" to true,
                    "xpPoints" to 0L,
                    "completedLessonsCount" to 0L,
                    "solvedChallengesCount" to 0L,
                    "securityScansCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(language: AppLanguage, notificationsEnabled: Boolean): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "preferredLanguage" to language.code,
                    "notificationsEnabled" to notificationsEnabled,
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

    suspend fun saveChatMessage(sender: String, content: String, topicTag: String): Result<Unit> {
        var docPath = "users/unauthenticated/chat_messages"
        return try {
            val uid = requireUserId()
            val safeSender = if (sender == "assistant") "assistant" else "user"
            val safeContent = content.trim().take(16000)
            require(safeContent.isNotEmpty()) { "Message content must not be blank" }
            val safeTag = topicTag.trim().take(64)
            val msgId = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"
            val docRef = db.collection("users").document(uid)
                .collection("chat_messages").document(msgId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "sender" to safeSender,
                    "content" to safeContent,
                    "topicTag" to safeTag,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(): Result<Unit> {
        var path = "users/unauthenticated/chat_messages"
        return try {
            val uid = requireUserId()
            path = "users/$uid/chat_messages"
            val col = db.collection("users").document(uid).collection("chat_messages")
            val docs = col.get().await().documents
            if (docs.isNotEmpty()) {
                val batch = db.batch()
                docs.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun markProgressCompleted(
        itemType: String,
        itemId: String,
        xpReward: Long
    ): Result<Boolean> {
        var docPath = "users/unauthenticated/learning_progress/$itemId"
        return try {
            val uid = requireUserId()
            require(itemType == "lesson" || itemType == "ctf") { "Invalid itemType" }
            require(itemId.matches(Regex("^[a-zA-Z0-9_\\-]{1,64}$"))) { "Invalid itemId" }
            val safeReward = xpReward.coerceIn(0L, 10000L)

            val progressRef = db.collection("users").document(uid)
                .collection("learning_progress").document(itemId)
            docPath = progressRef.path

            val existing = progressRef.get().await()
            val alreadyCompleted = existing.exists() && (existing.getBoolean("completed") == true)
            if (alreadyCompleted) {
                return Result.success(false)
            }

            if (!existing.exists()) {
                progressRef.set(
                    mapOf(
                        "userId" to uid,
                        "itemType" to itemType,
                        "itemId" to itemId,
                        "completed" to true,
                        "scoreEarned" to safeReward,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                progressRef.update(
                    mapOf(
                        "completed" to true,
                        "scoreEarned" to safeReward,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val profileUpdates = mutableMapOf<String, Any>(
                "xpPoints" to FieldValue.increment(safeReward),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (itemType == "lesson") {
                profileUpdates["completedLessonsCount"] = FieldValue.increment(1L)
            } else {
                profileUpdates["solvedChallengesCount"] = FieldValue.increment(1L)
            }
            db.collection("users").document(uid).update(profileUpdates).await()

            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveSecurityReport(
        reportType: String,
        targetSummary: String,
        riskLevel: RiskLevel,
        score: Int,
        findingsSummary: String
    ): Result<Unit> {
        var docPath = "users/unauthenticated/security_reports"
        return try {
            val uid = requireUserId()
            require(reportType in listOf("device", "url", "password", "network", "phishing"))
            val safeTarget = targetSummary.trim().ifBlank { "Audit" }.take(200)
            val safeFindings = findingsSummary.trim().ifBlank { "Completed." }.take(2000)
            val safeScore = score.coerceIn(0, 100).toLong()
            val repId = "rep_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"

            val docRef = db.collection("users").document(uid)
                .collection("security_reports").document(repId)
            docPath = docRef.path

            docRef.set(
                mapOf(
                    "userId" to uid,
                    "reportType" to reportType,
                    "targetSummary" to safeTarget,
                    "riskLevel" to riskLevel.code,
                    "score" to safeScore,
                    "findingsSummary" to safeFindings,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("users").document(uid).update(
                mapOf(
                    "securityScansCount" to FieldValue.increment(1L),
                    "xpPoints" to FieldValue.increment(25L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSecurityReport(reportId: String): Result<Unit> {
        var docPath = "users/unauthenticated/security_reports/$reportId"
        return try {
            val uid = requireUserId()
            require(reportId.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$")))
            val docRef = db.collection("users").document(uid)
                .collection("security_reports").document(reportId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
