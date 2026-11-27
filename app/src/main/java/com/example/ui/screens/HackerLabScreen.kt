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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppStrings
import com.example.data.AcademyContent
import com.example.data.AppLanguage
import com.example.data.CtfChallenge
import com.example.data.LearningProgressRecord
import com.example.data.TerminalLine
import com.example.data.UiState
import com.example.ui.components.CyberCard
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HackerLabScreen(
    language: AppLanguage,
    terminalLines: List<TerminalLine>,
    progressState: UiState<List<LearningProgressRecord>>,
    onRunCommand: (String) -> Unit,
    onSubmitFlag: (CtfChallenge, String) -> Boolean
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val completedIds = ((progressState as? UiState.Success)?.data.orEmpty())
        .filter { it.completed }
        .map { it.itemId }
        .toSet()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Lab Banner Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hacker_lab_bg),
                    contentDescription = AppStrings.modLabTitle(language),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ObsidianVoid.copy(alpha = 0.90f), ObsidianVoid.copy(alpha = 0.55f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Terminal, contentDescription = null, tint = FieryCrimson, modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = AppStrings.modLabTitle(language),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (language == AppLanguage.AR) "بيئة معزولة بالكامل للتدريب الأخلاقي و CTF" else "100% Isolated Sandbox • Linux, Network & CTF",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    AppStrings.labTerminalTab(language),
                    AppStrings.labCtfTab(language),
                    AppStrings.labGuideTab(language)
                ).forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FieryCrimson,
                            selectedLabelColor = TextPrimary,
                            containerColor = ObsidianCardElevated,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("lab_tab_$idx")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (selectedTab) {
                0 -> VirtualTerminalPane(language, terminalLines, onRunCommand)
                1 -> CtfChallengesPane(language, completedIds, onSubmitFlag)
                else -> SafeMethodologyPane(language)
            }
        }
    }
}

@Composable
private fun VirtualTerminalPane(
    language: AppLanguage,
    lines: List<TerminalLine>,
    onRunCommand: (String) -> Unit
) {
    var cmdInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.size - 1)
        }
    }

    val presets = listOf("help", "ls", "nmap 10.10.0.5", "base64 -d ~/secret.b64", "grep RD /var/log/auth.log", "cat /opt/vault/robots.txt")

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { preset ->
                Surface(
                    onClick = { onRunCommand(preset) },
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianCardElevated,
                    border = BorderStroke(1.dp, FieryCrimson.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = preset,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF050508),
            border = BorderStroke(1.dp, ObsidianBorder)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(lines) { line ->
                    Text(
                        text = line.text,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when {
                            line.isError -> FieryCrimson
                            line.isCommand -> CyberEmerald
                            line.isHighlight -> CyberCyan
                            else -> TextPrimary
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = cmdInput,
                onValueChange = { cmdInput = it },
                placeholder = {
                    Text(
                        text = if (language == AppLanguage.AR) "اكتب أمر Linux (مثلاً help أو nmap 10.10.0.5)..." else "Enter sandbox command (e.g., help, ls, nmap 10.10.0.5)...",
                        fontFamily = JetBrainsMonoFontFamily,
                        color = TextMuted
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_command_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FieryCrimson,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedTextColor = CyberEmerald,
                    unfocusedTextColor = CyberEmerald
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(14.dp),
                color = FieryCrimson
            ) {
                IconButton(
                    onClick = {
                        if (cmdInput.isNotBlank()) {
                            onRunCommand(cmdInput)
                            cmdInput = ""
                        }
                    },
                    modifier = Modifier.testTag("terminal_run_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Run command", tint = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun CtfChallengesPane(
    language: AppLanguage,
    completedIds: Set<String>,
    onSubmitFlag: (CtfChallenge, String) -> Boolean
) {
    val flagInputs = remember { mutableStateMapOf<String, String>() }
    val errorIds = remember { mutableStateMapOf<String, Boolean>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(AcademyContent.ctfChallenges, key = { it.id }) { challenge ->
            val solved = challenge.id in completedIds
            CyberCard(modifier = Modifier.fillMaxWidth(), highlighted = !solved) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (solved) Icons.Filled.CheckCircle else Icons.Filled.Flag,
                            contentDescription = null,
                            tint = if (solved) CyberEmerald else FieryCrimson
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == AppLanguage.AR) challenge.titleAr else challenge.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "+${challenge.xpReward} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberAmber
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${challenge.category} • " + (if (language == AppLanguage.AR) challenge.difficultyAr else challenge.difficultyEn),
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (language == AppLanguage.AR) challenge.promptAr else challenge.promptEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (language == AppLanguage.AR) "تلميح: ${challenge.hintAr}" else "Hint: ${challenge.hintEn}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )

                if (!solved) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = flagInputs[challenge.id].orEmpty(),
                            onValueChange = {
                                flagInputs[challenge.id] = it
                                errorIds[challenge.id] = false
                            },
                            placeholder = { Text("RD{...}", fontFamily = JetBrainsMonoFontFamily) },
                            singleLine = true,
                            isError = errorIds[challenge.id] == true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val ok = onSubmitFlag(challenge, flagInputs[challenge.id].orEmpty())
                                errorIds[challenge.id] = !ok
                            },
                            modifier = Modifier.height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FieryCrimson)
                        ) {
                            Text(if (language == AppLanguage.AR) "تحقق" else "Submit")
                        }
                    }
                    if (errorIds[challenge.id] == true) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (language == AppLanguage.AR) "العلم غير صحيح، افحص الطرفية بدقة." else "Incorrect flag. Inspect the sandbox terminal carefully.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = FieryCrimson
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (language == AppLanguage.AR) "✓ تم الحل بنجاح" else "✓ Solved",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberEmerald
                    )
                }
            }
        }
    }
}

@Composable
private fun SafeMethodologyPane(language: AppLanguage) {
    val steps = if (language == AppLanguage.AR) {
        listOf(
            "1. التفويض والنطاق (Authorization & Scope)" to "لا تبدأ أي فحص بدون إذن مكتوب يحدد عناوين IP والنطاقات المصرح بها.",
            "2. الاستطلاع السلمي (Passive Recon)" to "فحص السجلات العامة والشهادات وإعدادات DNS دون إغراق الخوادم.",
            "3. تحليل الثغرات (Vulnerability Analysis)" to "مقارنة إصدارات الخدمات والتهيئات مع معايير OWASP وCIS.",
            "4. التحقق الآمن غير التخريبي (Safe Validation)" to "إثبات وجود الثغرة بأقل أثر ممكن في بيئة تجريبية دون الوصول لبيانات المستخدمين.",
            "5. التقرير والإصلاح (Remediation Report)" to "توثيق الخطورة وتقديم كود الإصلاح والتحقق بعد التحديث."
        )
    } else {
        listOf(
            "1. Written Authorization & Scope" to "Never test any host or app without explicit written permission and defined Rules of Engagement.",
            "2. Passive & Controlled Recon" to "Verify TLS certificates, headers, and DNS hygiene responsibly without flooding targets.",
            "3. Vulnerability Assessment" to "Cross-check configurations and dependencies against OWASP ASVS and CIS benchmarks.",
            "4. Safe Non-Destructive Validation" to "Demonstrate risk inside isolated staging labs without accessing real user PII.",
            "5. Actionable Remediation Report" to "Deliver clear severity ratings, secure code patches, and re-verification steps."
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(steps) { (title, desc) ->
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = CyberEmerald)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}
