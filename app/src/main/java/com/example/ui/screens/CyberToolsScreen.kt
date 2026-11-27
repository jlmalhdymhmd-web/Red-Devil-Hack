package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.data.AcademyContent
import com.example.data.AppLanguage
import com.example.data.DeviceAuditResult
import com.example.data.NetworkStatusInfo
import com.example.data.PasswordAnalysisResult
import com.example.data.PasswordStrengthAuditor
import com.example.data.RiskLevel
import com.example.data.SecurityReportRecord
import com.example.data.UiState
import com.example.data.UrlAnalysisResult
import com.example.ui.components.CyberCard
import com.example.ui.components.RiskLevelBadge
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CyberToolsScreen(
    language: AppLanguage,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    deviceAudit: DeviceAuditResult?,
    urlAnalysis: UrlAnalysisResult?,
    passwordAnalysis: PasswordAnalysisResult?,
    networkInfo: NetworkStatusInfo?,
    reportsState: UiState<List<SecurityReportRecord>>,
    onRunDeviceAudit: (Boolean) -> Unit,
    onAnalyzeUrl: (String, Boolean) -> Unit,
    onAnalyzePassword: (String) -> Unit,
    onSavePasswordReport: (PasswordAnalysisResult) -> Unit,
    onInspectNetwork: (Boolean) -> Unit,
    onSavePhishingDrill: (Int, Int) -> Unit,
    onDeleteReport: (String) -> Unit,
    onAskAi: (String) -> Unit
) {
    val tabs = listOf(
        AppStrings.tabDevice(language),
        AppStrings.tabUrl(language),
        AppStrings.tabPassword(language),
        AppStrings.tabNetwork(language),
        AppStrings.tabDrills(language),
        AppStrings.tabReports(language)
    )

    LaunchedEffect(selectedSubTab) {
        if (selectedSubTab == 0 && deviceAudit == null) onRunDeviceAudit(false)
        if (selectedSubTab == 3 && networkInfo == null) onInspectNetwork(false)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedSubTab == idx,
                        onClick = { onSelectSubTab(idx) },
                        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FieryCrimson,
                            selectedLabelColor = TextPrimary,
                            containerColor = ObsidianCardElevated,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("security_subtab_$idx")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (selectedSubTab) {
                0 -> DeviceAuditSection(language, deviceAudit, onRunDeviceAudit, onAskAi)
                1 -> UrlAnalyzerSection(language, urlAnalysis, onAnalyzeUrl, onAskAi)
                2 -> PasswordAuditorSection(language, passwordAnalysis, onAnalyzePassword, onSavePasswordReport)
                3 -> NetworkInspectorSection(language, networkInfo, onInspectNetwork)
                4 -> PhishingDrillsSection(language, onSavePhishingDrill)
                else -> SavedReportsSection(language, reportsState, onDeleteReport)
            }
        }
    }
}

@Composable
private fun DeviceAuditSection(
    language: AppLanguage,
    audit: DeviceAuditResult?,
    onRunDeviceAudit: (Boolean) -> Unit,
    onAskAi: (String) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CyberCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Smartphone, contentDescription = null, tint = FieryCrimson)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.modDeviceTitle(language),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (audit != null) {
                        RiskLevelBadge(audit.riskLevel, language)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val score = audit?.score ?: 0
                Text(
                    text = if (language == AppLanguage.AR) "مؤشر أمان الهاتف: $score / 100" else "Device Security Posture: $score / 100",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { score / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = if (score >= 70) CyberEmerald else FieryCrimson,
                    trackColor = ObsidianCardElevated
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onRunDeviceAudit(true) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("run_device_audit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = FieryCrimson)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (language == AppLanguage.AR) "فحص وحفظ التقرير" else "Scan & Save")
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                            }
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = TextPrimary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (language == AppLanguage.AR) "إعدادات الأمان" else "OS Security", color = TextPrimary)
                    }
                }
            }
        }

        if (audit != null) {
            items(audit.checks, key = { it.id }) { check ->
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (check.passed) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (check.passed) CyberEmerald else CyberAmber,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == AppLanguage.AR) check.titleAr else check.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (language == AppLanguage.AR) check.detailAr else check.detailEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (language == AppLanguage.AR) "أذونات التطبيق الحالية (مبدأ أقل امتياز)" else "This App's Declared Permissions (Least Privilege)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = audit.appPermissions.joinToString(" • ").ifBlank { "INTERNET • ACCESS_NETWORK_STATE" },
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val prompt = if (language == AppLanguage.AR) {
                                "نتيجة فحص هاتفي هي ${audit.score}/100. كيف أرفع أمان هاتفي الأندرويد وأكتشف التطبيقات المشبوهة بأمان؟"
                            } else {
                                "My Android security score is ${audit.score}/100. How can I harden my device and spot suspicious apps safely?"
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
}

@Composable
private fun UrlAnalyzerSection(
    language: AppLanguage,
    urlAnalysis: UrlAnalysisResult?,
    onAnalyzeUrl: (String, Boolean) -> Unit,
    onAskAi: (String) -> Unit
) {
    var urlText by remember { mutableStateOf("http://paypa1-verify.xyz/login?otp=1") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CyberCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Link, contentDescription = null, tint = FieryCrimson)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.modUrlTitle(language),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text(if (language == AppLanguage.AR) "أدخل الرابط للفحص" else "Enter URL to inspect") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("url_input_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FieryCrimson,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onAnalyzeUrl(urlText, false) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("analyze_url_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = FieryCrimson)
                    ) {
                        Text(if (language == AppLanguage.AR) "تحليل فوري" else "Analyze Link")
                    }
                    OutlinedButton(
                        onClick = { onAnalyzeUrl(urlText, true) },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (language == AppLanguage.AR) "حفظ التقرير" else "Save Report", color = TextPrimary)
                    }
                }
            }
        }

        if (urlAnalysis != null) {
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(urlAnalysis.host, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Score: ${urlAnalysis.score}/100", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        RiskLevelBadge(urlAnalysis.riskLevel, language)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    urlAnalysis.findings.forEach { finding ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (finding.isRisk) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (finding.isRisk) FieryCrimson else CyberEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (language == AppLanguage.AR) finding.titleAr else finding.titleEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val prompt = if (language == AppLanguage.AR) {
                                "حلّل بنية هذا الرابط من ناحية التصيد الإلكتروني (بدون فتحه): ${urlAnalysis.normalizedUrl}"
                            } else {
                                "Explain the phishing indicators in this URL structure safely: ${urlAnalysis.normalizedUrl}"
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
}

@Composable
private fun PasswordAuditorSection(
    language: AppLanguage,
    analysis: PasswordAnalysisResult?,
    onAnalyzePassword: (String) -> Unit,
    onSaveReport: (PasswordAnalysisResult) -> Unit
) {
    var password by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CyberCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Key, contentDescription = null, tint = FieryCrimson)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.modPassTitle(language),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (language == AppLanguage.AR) {
                        "الفحص محلي بالكامل على جهازك ولا تُرسل كلمة المرور للإنترنت أبداً."
                    } else {
                        "Audited 100% locally on-device; plaintext passwords are never transmitted or stored."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberEmerald
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        onAnalyzePassword(it)
                    },
                    label = { Text(if (language == AppLanguage.AR) "اختبر أو ولّد كلمة مرور" else "Test or generate a password") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FieryCrimson,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val generated = PasswordStrengthAuditor.generateStrongPassword(16)
                        password = generated
                        onAnalyzePassword(generated)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("generate_password_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = FieryCrimson)
                ) {
                    Text(if (language == AppLanguage.AR) "توليد كلمة مرور عشوائية قوية (16 حرف)" else "Generate Cryptographic 16-Char Password")
                }
            }
        }

        if (analysis != null) {
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == AppLanguage.AR) "الإنتروبيا: ${analysis.entropyBits} بت" else "Entropy: ${analysis.entropyBits} bits",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        RiskLevelBadge(analysis.riskLevel, language)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (language == AppLanguage.AR) "زمن الكسر التقديري: ${analysis.crackTimeAr}" else "Estimated crack time: ${analysis.crackTimeEn}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberCyan
                    )
                    val warnings = if (language == AppLanguage.AR) analysis.warningsAr else analysis.warningsEn
                    warnings.forEach { warning ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• $warning", style = MaterialTheme.typography.bodyMedium, color = CyberAmber)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onSaveReport(analysis) },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(AppStrings.saveReport(language), color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun NetworkInspectorSection(
    language: AppLanguage,
    info: NetworkStatusInfo?,
    onInspect: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CyberCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Router, contentDescription = null, tint = CyberCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.modNetTitle(language),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (info != null) {
                        RiskLevelBadge(info.riskLevel, language)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (info != null) {
                    Text(
                        text = (if (language == AppLanguage.AR) "الواجهة النشطة: ${info.transportTypeAr}" else "Active Interface: ${info.transportTypeEn}"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("VPN: ${if (info.vpnActive) "ACTIVE" else "OFF"} • Private DNS: ${if (info.privateDnsActive) "ACTIVE (${info.privateDnsHost ?: "Auto"})" else "OFF"}", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("DNS Servers: ${info.dnsServers.joinToString(", ").ifBlank { "None" }}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("Local IPs: ${info.localAddresses.joinToString(", ").ifBlank { "None" }}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("Bandwidth: ↓ ${info.downBandwidthMbps} Mbps / ↑ ${info.upBandwidthMbps} Mbps", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onInspect(true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("inspect_network_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = FieryCrimson)
                ) {
                    Text(if (language == AppLanguage.AR) "فحص الشبكة المصرح بها وحفظ التقرير" else "Inspect Local Network & Save Report")
                }
            }
        }
    }
}

@Composable
private fun PhishingDrillsSection(
    language: AppLanguage,
    onSaveDrill: (Int, Int) -> Unit
) {
    val answers = remember { mutableStateMapOf<String, Boolean>() }
    val drills = AcademyContent.phishingDrills

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(drills, key = { it.id }) { drill ->
            val userChoice = answers[drill.id]
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Text(drill.senderOrHeader, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (language == AppLanguage.AR) drill.previewAr else drill.previewEn,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { answers[drill.id] = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        border = BorderStroke(1.dp, if (userChoice == true) FieryCrimson else ObsidianBorder)
                    ) {
                        Text(if (language == AppLanguage.AR) "تصيد / روبوت خطير" else "Phishing / Bot", color = FieryCrimson)
                    }
                    OutlinedButton(
                        onClick = { answers[drill.id] = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        border = BorderStroke(1.dp, if (userChoice == false) CyberEmerald else ObsidianBorder)
                    ) {
                        Text(if (language == AppLanguage.AR) "رسالة آمنة" else "Legitimate", color = CyberEmerald)
                    }
                }
                if (userChoice != null) {
                    val correct = userChoice == drill.isThreat
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = (if (correct) "✓ " else "✕ ") + (if (language == AppLanguage.AR) drill.explanationAr else drill.explanationEn),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (correct) CyberEmerald else CyberAmber
                    )
                }
            }
        }

        item {
            val correctCount = drills.count { answers[it.id] == it.isThreat }
            Button(
                onClick = { onSaveDrill(correctCount, drills.size) },
                enabled = answers.size == drills.size,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FieryCrimson)
            ) {
                Text(
                    if (language == AppLanguage.AR) "حفظ نتيجة تدريب التصيد ($correctCount/${drills.size})"
                    else "Save Phishing Drill Score ($correctCount/${drills.size})"
                )
            }
        }
    }
}

@Composable
private fun SavedReportsSection(
    language: AppLanguage,
    reportsState: UiState<List<SecurityReportRecord>>,
    onDeleteReport: (String) -> Unit
) {
    when (reportsState) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (language == AppLanguage.AR) "جارٍ التحميل..." else "Loading...", color = TextSecondary)
            }
        }
        is UiState.Error -> {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Text(reportsState.message, color = FieryCrimson)
            }
        }
        is UiState.Success -> {
            val reports = reportsState.data
            if (reports.isEmpty()) {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Text(AppStrings.noReportsYet(language), color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(reports, key = { it.id }) { report ->
                        CyberCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(report.targetSummary, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Text("${report.reportType.uppercase()} • ${report.score}/100", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                RiskLevelBadge(RiskLevel.fromCode(report.riskLevel), language)
                                IconButton(
                                    onClick = { onDeleteReport(report.id) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete report", tint = TextSecondary)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(report.findingsSummary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
