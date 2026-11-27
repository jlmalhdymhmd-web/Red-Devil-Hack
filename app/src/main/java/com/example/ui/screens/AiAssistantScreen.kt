package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppStrings
import com.example.data.AiStreamState
import com.example.data.AppLanguage
import com.example.data.ChatMessageRecord
import com.example.data.UiState
import com.example.ui.components.CyberCard
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AiAssistantScreen(
    language: AppLanguage,
    messagesState: UiState<List<ChatMessageRecord>>,
    aiStreamState: AiStreamState,
    prefillPrompt: String?,
    onClearPrefill: () -> Unit,
    onSendMessage: (prompt: String, topicTag: String) -> Unit,
    onClearChat: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()

    LaunchedEffect(prefillPrompt) {
        if (!prefillPrompt.isNullOrBlank()) {
            inputText = prefillPrompt
            onClearPrefill()
        }
    }

    LaunchedEffect(messages.size, aiStreamState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val quickPrompts = if (language == AppLanguage.AR) {
        listOf(
            "كيف أحمي هاتفي الأندرويد من التطبيقات المشبوهة؟" to "phone_defense",
            "اشرح لي أداة Nmap في مختبر مصرح به" to "tools",
            "حلّل هذا الكود من الثغرات:\nquery = f'SELECT * FROM users WHERE id={user_id}'" to "code_audit",
            "كيف أميز روابط التصيد الإلكتروني؟" to "phishing",
            "علمني أساسيات بايثون للأمن السيبراني" to "python"
        )
    } else {
        listOf(
            "How do I harden my Android phone against spyware?" to "phone_defense",
            "Explain Nmap port scanning in an authorized lab" to "tools",
            "Audit this Python snippet for flaws:\nquery = f'SELECT * FROM users WHERE id={user_id}'" to "code_audit",
            "How do I spot phishing links and scam bots?" to "phishing",
            "Teach me Python basics for cybersecurity automation" to "python"
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_red_devil_icon),
                        contentDescription = "Red Devil AI",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = AppStrings.appTitle(language),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = AppStrings.aiHeaderSub(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = FieryCrimson
                        )
                    }
                }
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("clear_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = AppStrings.clearChat(language),
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Prompt Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { (promptText, tag) ->
                    FilterChip(
                        selected = false,
                        onClick = { onSendMessage(promptText, tag) },
                        label = {
                            Text(
                                text = promptText.substringBefore("\n").take(34) + if (promptText.length > 34) "…" else "",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianCardElevated,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = false,
                            borderColor = FieryCrimson.copy(alpha = 0.4f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty() && aiStreamState is AiStreamState.Idle) {
                    item {
                        CyberCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Psychology,
                                    contentDescription = null,
                                    tint = FieryCrimson,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (language == AppLanguage.AR) {
                                        "مرحباً بك في الشيطان الأحمر AI. اسألني بالعربية أو الإنجليزية عن أدوات الأمن السيبراني، تحليل الأكواد الآمن، حماية الهاتف، أو تحديات Linux و CTF."
                                    } else {
                                        "Welcome to RED DEVIL AI. Ask me in Arabic or English about cybersecurity tools, defensive code review, mobile hardening, or Linux & CTF concepts."
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    ChatBubble(message = msg)
                }

                when (aiStreamState) {
                    is AiStreamState.Loading -> {
                        item {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = FieryCrimson,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.AR) "جارٍ التحليل..." else "Analyzing...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    is AiStreamState.Streaming -> {
                        item {
                            ChatBubble(
                                message = ChatMessageRecord(
                                    id = "streaming",
                                    sender = "assistant",
                                    content = aiStreamState.text
                                )
                            )
                        }
                    }
                    is AiStreamState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DeepCrimson.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, FieryCrimson)
                            ) {
                                Text(
                                    text = aiStreamState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    is AiStreamState.Idle -> Unit
                }
            }

            // Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = AppStrings.aiInputHint(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input"),
                    maxLines = 4,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FieryCrimson,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                val isBusy = aiStreamState is AiStreamState.Loading || aiStreamState is AiStreamState.Streaming
                Surface(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .testTag("ai_send_button"),
                    color = if (inputText.isNotBlank() && !isBusy) FieryCrimson else ObsidianCardElevated,
                    shape = CircleShape
                ) {
                    IconButton(
                        onClick = {
                            val text = inputText
                            inputText = ""
                            onSendMessage(text, "general")
                        },
                        enabled = inputText.isNotBlank() && !isBusy
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = AppStrings.send(language),
                            tint = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessageRecord) {
    val isUser = message.sender == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 620.dp),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) CrimsonContainer else ObsidianCardElevated,
            border = BorderStroke(
                1.dp,
                if (isUser) FieryCrimson.copy(alpha = 0.65f) else ObsidianBorder
            )
        ) {
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}
