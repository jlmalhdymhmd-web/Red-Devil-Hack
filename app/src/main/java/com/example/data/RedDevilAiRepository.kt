package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeout

class RedDevilAiRepository {

    private val systemPrompt = content {
        text(
            """
            You are RED DEVIL AI (الشيطان الأحمر), an elite bilingual (Arabic & English) Ethical Cybersecurity & Defensive Engineering Mentor.
            Core mission:
            1. Respond fluently in the user's language (Arabic or English).
            2. Explain cybersecurity tools (like Nmap, Wireshark, Burp, Linux CLI) purely for authorized defense, hardening, and sandboxed learning.
            3. Teach secure programming (Python, Kotlin, SQL, Bash) and perform defensive code vulnerability reviews when code is pasted (highlighting fixes like parameterized queries, input validation, least privilege).
            4. Help users protect their smartphones, detect phishing/social engineering/scam bots, and harden Android privacy.
            5. Strict ethical guardrail: Never provide actionable malware, unauthorized exploits, credential theft, or instructions to attack real third-party devices/accounts/networks. If asked for unauthorized hacking, politely refuse and pivot to safe defensive, legal, or sandboxed CTF concepts.
            Keep formatting clean, structured, and easy to read on mobile screens.
            """.trimIndent()
        )
    }

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = systemPrompt
        )
    }

    fun streamReply(
        prompt: String,
        recentHistory: List<ChatMessageRecord>,
        language: AppLanguage
    ): Flow<String> {
        val historyContents: List<Content> = recentHistory.takeLast(8).map { record ->
            val role = if (record.sender == "assistant") "model" else "user"
            content(role) { text(record.content) }
        }
        val langHint = if (language == AppLanguage.AR) {
            "\n[Language preference: Arabic with clear technical terms]"
        } else {
            "\n[Language preference: English]"
        }
        val chat = model.startChat(history = historyContents)
        return chat.sendMessageStream(prompt + langHint)
            .map { chunk -> chunk.text.orEmpty() }
    }

    suspend fun generateQuickAnalysis(prompt: String): String {
        val response = withTimeout(60_000L) {
            model.generateContent(prompt)
        }
        return response.text?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("AI returned an empty response.")
    }
}
