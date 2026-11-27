package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.RiskLevel
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.NeonRedGlow
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun rememberPulseAlpha(min: Float = 0.25f, max: Float = 0.78f, durationMs: Int = 2200): Float {
    val transition = rememberInfiniteTransition(label = "crimson_pulse")
    val alpha by transition.animateFloat(
        initialValue = min,
        targetValue = max,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    return alpha
}

@Composable
fun CyberGlowBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val glowAlpha = rememberPulseAlpha(min = 0.14f, max = 0.34f, durationMs = 3000)
    Box(
        modifier = modifier
            .background(ObsidianVoid)
            .drawBehind {
                if (size.width <= 1f || size.height <= 1f) return@drawBehind
                val topRadius = (size.maxDimension * 0.55f).coerceAtLeast(1f)
                val bottomRadius = (size.maxDimension * 0.50f).coerceAtLeast(1f)
                val topCenter = Offset(size.width * 0.85f, size.height * 0.08f)
                val bottomCenter = Offset(size.width * 0.12f, size.height * 0.88f)
                runCatching {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(FieryCrimson.copy(alpha = glowAlpha), Color.Transparent),
                            center = topCenter,
                            radius = topRadius
                        ),
                        radius = topRadius,
                        center = topCenter
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(DeepCrimson.copy(alpha = glowAlpha * 0.7f), Color.Transparent),
                            center = bottomCenter,
                            radius = bottomRadius
                        ),
                        radius = bottomRadius,
                        center = bottomCenter
                    )
                }
            }
    ) {
        content()
    }
}

@Composable
fun CyberCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val pulse = if (highlighted) rememberPulseAlpha(0.45f, 0.95f, 2000) else 0.35f
    val borderColor = if (highlighted) FieryCrimson.copy(alpha = pulse) else ObsidianBorder
    val baseModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Card(
        modifier = baseModifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) ObsidianCardElevated else ObsidianCard
        ),
        border = BorderStroke(if (highlighted) 1.25.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (highlighted) 6.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun RiskLevelBadge(
    riskLevel: RiskLevel,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val (color, labelAr, labelEn) = when (riskLevel) {
        RiskLevel.SAFE -> Triple(CyberEmerald, "آمن", "SAFE")
        RiskLevel.LOW -> Triple(CyberCyan, "منخفض", "LOW")
        RiskLevel.MEDIUM -> Triple(CyberAmber, "متوسط", "MEDIUM")
        RiskLevel.HIGH -> Triple(NeonRedGlow, "مرتفع", "HIGH")
        RiskLevel.CRITICAL -> Triple(FieryCrimson, "حرج", "CRITICAL")
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (language == AppLanguage.AR) labelAr else labelEn,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CyberSectionHeader(
    title: String,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = FieryCrimson,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun LanguageTogglePill(
    currentLanguage: AppLanguage,
    onToggle: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag("language_toggle_pill")
            .clip(RoundedCornerShape(50))
            .clickable {
                onToggle(if (currentLanguage == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR)
            },
        shape = RoundedCornerShape(50),
        color = ObsidianCardElevated,
        border = BorderStroke(1.dp, FieryCrimson.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (currentLanguage == AppLanguage.AR) "AR | عربي" else "EN | English",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CyberStatChip(
    label: String,
    value: String,
    accent: Color = FieryCrimson,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ObsidianCardElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
