package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppStrings
import com.example.data.AppLanguage
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberStatChip
import com.example.ui.components.LanguageTogglePill
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun ProfileScreen(
    language: AppLanguage,
    profileState: UiState<UserProfile?>,
    onLanguageChange: (AppLanguage) -> Unit,
    onNotificationsToggle: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val profile = (profileState as? UiState.Success)?.data
    val user = Firebase.auth.currentUser
    val xp = profile?.xpPoints ?: 0L
    val rankLabel = when {
        xp >= 1000 -> if (language == AppLanguage.AR) "حارس الشيطان الأحمر" else "Red Devil Sentinel"
        xp >= 400 -> if (language == AppLanguage.AR) "محلل أمني متقدم" else "Ethical Cyber Analyst"
        else -> if (language == AppLanguage.AR) "متدرب دفاع سيبراني" else "Apprentice Defender"
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AppStrings.profileTitle(language),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (user?.photoUrl != null) {
                AsyncImage(
                    model = user.photoUrl,
                    contentDescription = "Profile Avatar",
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(2.dp, FieryCrimson, CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_cyber_avatar_emblem),
                    contentDescription = "Cyber Avatar",
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(2.dp, FieryCrimson, CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = profile?.displayName?.ifBlank { user?.displayName ?: "Cyber Guardian" } ?: "Cyber Guardian",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = profile?.email?.ifBlank { user?.email.orEmpty() }.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = rankLabel,
                style = MaterialTheme.typography.labelLarge,
                color = FieryCrimson
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CyberStatChip(AppStrings.xpLabel(language), "$xp", FieryCrimson, Modifier.weight(1f))
                CyberStatChip(AppStrings.lessonsLabel(language), "${profile?.completedLessonsCount ?: 0}/9", CyberCyan, Modifier.weight(1f))
                CyberStatChip(AppStrings.flagsLabel(language), "${profile?.solvedChallengesCount ?: 0}/5", CyberEmerald, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(18.dp))

            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = FieryCrimson)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(AppStrings.languageSetting(language), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    LanguageTogglePill(currentLanguage = language, onToggle = onLanguageChange)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, tint = CyberCyan)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(AppStrings.notificationsSetting(language), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Switch(
                        checked = profile?.notificationsEnabled ?: true,
                        onCheckedChange = onNotificationsToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = TextPrimary, checkedTrackColor = FieryCrimson)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepCrimson)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = TextPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(AppStrings.signOut(language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
