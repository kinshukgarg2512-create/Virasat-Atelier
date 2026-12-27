package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.GoldLight
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.RoyalBurgundy

fun parseHexColor(hex: String, fallback: Color = AntiqueGold): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val parsed = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000L or parsed)
            8 -> Color(parsed)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun RoyalCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = GoldHairline,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun GoldOrnamentDivider(
    modifier: Modifier = Modifier,
    color: Color = AntiqueGold
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val lineAlpha = color.copy(alpha = 0.45f)
        drawLine(lineAlpha, Offset(0f, midY), Offset(midX - 18f, midY), strokeWidth = 1.5f)
        drawLine(lineAlpha, Offset(midX + 18f, midY), Offset(size.width, midY), strokeWidth = 1.5f)
        val diamond = Path().apply {
            moveTo(midX, midY - 6f)
            lineTo(midX + 8f, midY)
            lineTo(midX, midY + 6f)
            lineTo(midX - 8f, midY)
            close()
        }
        drawPath(diamond, color = color)
        drawCircle(color = lineAlpha, radius = 3f, center = Offset(midX - 14f, midY))
        drawCircle(color = lineAlpha, radius = 3f, center = Offset(midX + 14f, midY))
    }
}

@Composable
fun SwatchRow(
    hexes: List<String>,
    dotSize: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        hexes.take(6).forEach { hex ->
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(0.8.dp, AntiqueGold.copy(alpha = 0.7f), CircleShape)
            )
        }
    }
}

@Composable
fun CoutureCoachBanner(
    eyebrow: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = EmeraldAccent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(EmeraldAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Couture Director insight",
                    tint = GoldLight,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldAccent,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun AtelierCalibrationPill(
    role: String,
    occasion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("role_calibration_pill"),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.65f)),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = "Edit wedding role and occasion",
                tint = RoyalBurgundy,
                modifier = Modifier.size(16.dp)
            )
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = role,
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalBurgundy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = occasion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ArchSwatchPlate(
    hexes: List<String>,
    craftTag: String,
    modifier: Modifier = Modifier
) {
    val c1 = parseHexColor(hexes.getOrNull(0) ?: "#4A0E22", RoyalBurgundy)
    val c2 = parseHexColor(hexes.getOrNull(1) ?: "#C5A059", AntiqueGold)
    val c3 = parseHexColor(hexes.getOrNull(2) ?: "#F8F4EC", IvoryParchment)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(c1.copy(alpha = 0.92f), c1.copy(alpha = 0.72f), c2.copy(alpha = 0.65f))
                )
            )
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val arch = Path().apply {
                moveTo(w * 0.12f, h * 0.94f)
                lineTo(w * 0.12f, h * 0.42f)
                cubicTo(w * 0.12f, h * 0.22f, w * 0.36f, h * 0.16f, w * 0.5f, h * 0.06f)
                cubicTo(w * 0.64f, h * 0.16f, w * 0.88f, h * 0.22f, w * 0.88f, h * 0.42f)
                lineTo(w * 0.88f, h * 0.94f)
                close()
            }
            drawPath(
                path = arch,
                color = c3.copy(alpha = 0.55f),
                style = Stroke(width = 2.2f)
            )
            drawCircle(
                color = c2.copy(alpha = 0.35f),
                radius = minOf(w, h) * 0.16f,
                center = Offset(w * 0.5f, h * 0.46f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = craftTag.uppercase(),
                fontFamily = CormorantGaramondFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 13.sp,
                letterSpacing = 1.6.sp,
                color = IvoryParchment
            )
            Spacer(modifier = Modifier.height(6.dp))
            SwatchRow(hexes = hexes, dotSize = 12.dp)
        }
    }
}

@Composable
fun SectionEyebrow(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = AntiqueGold,
        letterSpacing = 1.6.sp,
        modifier = modifier
    )
}
