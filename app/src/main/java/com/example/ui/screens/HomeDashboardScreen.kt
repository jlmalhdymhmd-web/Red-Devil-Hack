package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppStrings
import com.example.data.AppLanguage
import com.example.data.RiskLevel
import com.example.data.SecurityReportRecord
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberSectionHeader
import com.example.ui.components.CyberStatChip
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.RiskLevelBadge
import com.example.ui.components.rememberPulseAlpha
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class AppTab {
    HOME, AI, TOOLS, LAB, ACADEMY
}

@Composable
fun HomeDashboardScreen(
    language: AppLanguage,
    profileState: UiState<UserProfile?>,
    reportsState: UiState<List<SecurityReportRecord>>,
    onLanguageChange: (AppLanguage) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenToolsSubTab: (Int) -> Unit,
    onOpenProfile: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()
    val pulse = rememberPulseAlpha(0.45f, 0.95f, 2000)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                // Top Bar with Logo + Language + Profile
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_red_devil_icon),
                            contentDescription = AppStrings.appTitle(language),
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, FieryCrimson.copy(alpha = pulse), CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = AppStrings.appTitle(language),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = AppStrings.hackerDashboard(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = FieryCrimson
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LanguageTogglePill(
                            currentLanguage = language,
                            onToggle = onLanguageChange
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ObsidianCardElevated)
                                .testTag("open_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = AppStrings.profileTitle(language),
                                tint = TextPrimary
                            )
                        }
                    }
                }
            }

            item {
                // Hero Command Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.2.dp, FieryCrimson.copy(alpha = pulse), RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_cyber_hero_banner),
                        contentDescription = null,
                        modifier = Modifier
                            .matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.92f),
                                        ObsidianVoid.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )

                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = AppStrings.welcomeAgent(
                                language,
                                profile?.displayName?.ifBlank { "Guardian" } ?: "Guardian"
                            ),
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppStrings.appSubtitle(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CyberStatChip(
                                label = AppStrings.xpLabel(language),
                                value = "${profile?.xpPoints ?: 0}",
                                accent = FieryCrimson,
                                modifier = Modifier.weight(1f)
                            )
                            CyberStatChip(
                                label = AppStrings.lessonsLabel(language),
                                value = "${profile?.completedLessonsCount ?: 0}/9",
                                accent = CyberCyan,
                                modifier = Modifier.weight(1f)
                            )
                            CyberStatChip(
                                label = AppStrings.flagsLabel(language),
                                value = "${profile?.solvedChallengesCount ?: 0}/5",
                                accent = CyberEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            CyberStatChip(
                                label = AppStrings.scansLabel(language),
                                value = "${profile?.securityScansCount ?: 0}",
                                accent = EmberOrange,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                CyberSectionHeader(
                    title = AppStrings.quickModules(language),
                    icon = Icons.Filled.Security
                )
            }

            item {
                // Featured AI Assistant Card
                CyberCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_ai_assistant"),
                    highlighted = true,
                    onClick = { onNavigateTab(AppTab.AI) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = FieryCrimson.copy(alpha = 0.18f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Psychology,
                                    contentDescription = AppStrings.modAiTitle(language),
                                    tint = FieryCrimson,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.modAiTitle(language),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = AppStrings.modAiDesc(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                // 2x2 Cyber Tools Bento Grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardModuleTile(
                            title = AppStrings.modDeviceTitle(language),
                            desc = AppStrings.modDeviceDesc(language),
                            icon = Icons.Filled.Smartphone,
                            accent = CyberEmerald,
                            testTag = "tile_device_audit",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenToolsSubTab(0) }
                        )
                        DashboardModuleTile(
                            title = AppStrings.modUrlTitle(language),
                            desc = AppStrings.modUrlDesc(language),
                            icon = Icons.Filled.Link,
                            accent = FieryCrimson,
                            testTag = "tile_url_analyzer",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenToolsSubTab(1) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardModuleTile(
                            title = AppStrings.modPassTitle(language),
                            desc = AppStrings.modPassDesc(language),
                            icon = Icons.Filled.Password,
                            accent = EmberOrange,
                            testTag = "tile_password_lab",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenToolsSubTab(2) }
                        )
                        DashboardModuleTile(
                            title = AppStrings.modNetTitle(language),
                            desc = AppStrings.modNetDesc(language),
                            icon = Icons.Filled.Router,
                            accent = CyberCyan,
                            testTag = "tile_network_check",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenToolsSubTab(3) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardModuleTile(
                            title = AppStrings.modLabTitle(language),
                            desc = AppStrings.modLabDesc(language),
                            icon = Icons.Filled.Terminal,
                            accent = FieryCrimson,
                            testTag = "tile_hacker_lab",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateTab(AppTab.LAB) }
                        )
                        DashboardModuleTile(
                            title = AppStrings.modLibTitle(language),
                            desc = AppStrings.modLibDesc(language),
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            accent = CyberEmerald,
                            testTag = "tile_cyber_library",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateTab(AppTab.ACADEMY) }
                        )
                    }
                }
            }

            item {
                CyberSectionHeader(
                    title = AppStrings.recentReports(language),
                    icon = Icons.Filled.BugReport
                )
            }

            if (reports.isEmpty()) {
                item {
                    CyberCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = AppStrings.noReportsYet(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(reports.take(4), key = { it.id }) { report ->
                    CyberCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenToolsSubTab(5) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = report.targetSummary,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${report.reportType.uppercase()} • ${report.score}/100",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            RiskLevelBadge(
                                riskLevel = RiskLevel.fromCode(report.riskLevel),
                                language = language
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardModuleTile(
    title: String,
    desc: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    CyberCard(
        modifier = modifier
            .height(138.dp)
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(10.dp),
            color = accent.copy(alpha = 0.16f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = desc,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
