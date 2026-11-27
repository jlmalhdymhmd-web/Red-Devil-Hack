package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.data.AcademyContent
import com.example.data.AcademyLesson
import com.example.data.AppLanguage
import com.example.data.LearningProgressRecord
import com.example.data.UiState
import com.example.ui.components.CyberCard
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AcademyLibraryScreen(
    language: AppLanguage,
    progressState: UiState<List<LearningProgressRecord>>,
    onCompleteLesson: (String) -> Unit,
    onAskAi: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeLesson by remember { mutableStateOf<AcademyLesson?>(null) }

    val completedIds = ((progressState as? UiState.Success)?.data.orEmpty())
        .filter { it.completed }
        .map { it.itemId }
        .toSet()

    val openLesson = activeLesson
    if (openLesson != null) {
        BackHandler { activeLesson = null }
        LessonDetailScreen(
            lesson = openLesson,
            language = language,
            isCompleted = openLesson.id in completedIds,
            onBack = { activeLesson = null },
            onComplete = { onCompleteLesson(openLesson.id) },
            onAskAi = onAskAi
        )
        return
    }

    val filtered = AcademyContent.lessons.filter { lesson ->
        val q = searchQuery.trim()
        q.isEmpty() ||
            lesson.titleAr.contains(q, ignoreCase = true) ||
            lesson.titleEn.contains(q, ignoreCase = true) ||
            lesson.categoryAr.contains(q, ignoreCase = true) ||
            lesson.categoryEn.contains(q, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = FieryCrimson)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AppStrings.modLibTitle(language),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                placeholder = {
                    Text(
                        text = if (language == AppLanguage.AR) "ابحث في الدروس (Linux, Python, Web...)" else "Search tracks (Linux, Python, Web...)",
                        color = TextMuted
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_search_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FieryCrimson,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { lesson ->
                    val completed = lesson.id in completedIds
                    CyberCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_card_${lesson.id}"),
                        highlighted = !completed,
                        onClick = { activeLesson = lesson }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (language == AppLanguage.AR) lesson.categoryAr else lesson.categoryEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                            if (completed) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (language == AppLanguage.AR) "مكتمل" else "Done", style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                                }
                            } else {
                                Text("+${lesson.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = CyberAmber)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (language == AppLanguage.AR) lesson.titleAr else lesson.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (language == AppLanguage.AR) lesson.summaryAr else lesson.summaryEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonDetailScreen(
    lesson: AcademyLesson,
    language: AppLanguage,
    isCompleted: Boolean,
    onBack: () -> Unit,
    onComplete: () -> Unit,
    onAskAi: (String) -> Unit
) {
    var selectedOption by remember { mutableIntStateOf(-1) }
    var quizFeedback by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == AppLanguage.AR) lesson.titleAr else lesson.titleEn,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (language == AppLanguage.AR) lesson.bodyAr else lesson.bodyEn,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF060609),
                    border = BorderStroke(1.dp, ObsidianBorder)
                ) {
                    Text(
                        text = lesson.safeExample,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberEmerald,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            CyberCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
                Text(
                    text = if (language == AppLanguage.AR) "اختبار سريع: ${lesson.quizQuestionAr}" else "Quick Check: ${lesson.quizQuestionEn}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                val options = if (language == AppLanguage.AR) lesson.quizOptionsAr else lesson.quizOptionsEn
                options.forEachIndexed { idx, opt ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedOption == idx,
                            onClick = {
                                selectedOption = idx
                                quizFeedback = if (idx == lesson.correctOptionIndex) {
                                    onComplete()
                                    if (language == AppLanguage.AR) "إجابة صحيحة! تم تسجيل التقدم." else "Correct! Progress recorded."
                                } else {
                                    if (language == AppLanguage.AR) "حاول مرة أخرى." else "Not quite — try another answer."
                                }
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = FieryCrimson)
                        )
                        Text(opt, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                }
                if (quizFeedback != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = quizFeedback.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (selectedOption == lesson.correctOptionIndex) CyberEmerald else FieryCrimson
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onComplete,
                    enabled = !isCompleted,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("complete_lesson_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = FieryCrimson)
                ) {
                    Text(
                        if (isCompleted) (if (language == AppLanguage.AR) "✓ مكتمل" else "✓ Completed")
                        else (if (language == AppLanguage.AR) "إكمال الدرس (+${lesson.xpReward} XP)" else "Complete (+${lesson.xpReward} XP)")
                    )
                }
                OutlinedButton(
                    onClick = {
                        val prompt = if (language == AppLanguage.AR) {
                            "اشرح لي بمثال عملي آمن موضوع: ${lesson.titleAr}"
                        } else {
                            "Teach me more with safe practical examples about: ${lesson.titleEn}"
                        }
                        onAskAi(prompt)
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.Psychology, contentDescription = null, tint = FieryCrimson)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppStrings.askAiButton(language), color = TextPrimary)
                }
            }
        }
    }
}
