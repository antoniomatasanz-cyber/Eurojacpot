package com.example.eurojacpot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HotBrush = Brush.radialGradient(colors = listOf(Color(0xFFFF5722), Color(0xFFC62828)))
private val ColdBrush = Brush.radialGradient(colors = listOf(Color(0xFF00E5FF), Color(0xFF0277BD)))
private val EuroBrush = Brush.radialGradient(colors = listOf(Color(0xFFFFEE58), Color(0xFFFF8F00)))
private val MainBrush = Brush.radialGradient(colors = listOf(Color(0xFF42A5F5), Color(0xFF1565C0)))

private val HotBorderColor = Color(0xFFFFD700)
private val ColdBorderColor = Color(0xFFE0F7FA)
private val NormalBorderColor = Color.White.copy(alpha = 0.5f)
private val EuroTextColor = Color(0xFF1A237E)

private val HotBadgeBg = Color(0xFFFFEBEE)
private val ColdBadgeBg = Color(0xFFE0F7FA)
private val HotBadgeText = Color(0xFFC62828)
private val ColdBadgeText = Color(0xFF01579B)
private val HotCompactText = Color(0xFFFF8A80)
private val ColdCompactText = Color(0xFF80DEEA)
private val BadgeShape = RoundedCornerShape(6.dp)

@Composable
fun NumberBall(
    number: Int,
    isEuro: Boolean = false,
    size: Dp = 44.dp,
    isHot: Boolean = false,
    isCold: Boolean = false,
    frequency: Int? = null,
    compactFrequency: Boolean = false
) {
    val backgroundBrush = when {
        isHot -> HotBrush
        isCold -> ColdBrush
        isEuro -> EuroBrush
        else -> MainBrush
    }

    val borderColor = when {
        isHot -> HotBorderColor
        isCold -> ColdBorderColor
        else -> NormalBorderColor
    }

    val textColor = if (isEuro && !isHot && !isCold) EuroTextColor else Color.White
    val numberText = if (number < 10) "0$number" else number.toString()

    if (!compactFrequency && frequency == null) {
        BallCircle(
            numberText = numberText,
            size = size,
            backgroundBrush = backgroundBrush,
            borderWidth = if (isHot || isCold) 2.dp else 1.dp,
            borderColor = borderColor,
            textColor = textColor
        )
        return
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BallCircle(
            numberText = numberText,
            size = size,
            backgroundBrush = backgroundBrush,
            borderWidth = if (isHot || isCold) 2.dp else 1.dp,
            borderColor = borderColor,
            textColor = textColor
        )

        Spacer(modifier = Modifier.height(2.dp))

        if (compactFrequency) {
            Text(
                text = when {
                    frequency == null -> "–"
                    isHot -> "🔥$frequency"
                    isCold -> "❄️$frequency"
                    else -> "${frequency}x"
                },
                fontSize = 8.sp,
                lineHeight = 9.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                color = when {
                    isHot -> HotCompactText
                    isCold -> ColdCompactText
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        } else {
            val badgeText = when {
                isHot -> "🔥 ${frequency ?: 0}x"
                isCold -> "❄️ ${frequency ?: 0}x"
                else -> "⚪ ${frequency}x"
            }
            Surface(
                shape = BadgeShape,
                color = when {
                    isHot -> HotBadgeBg
                    isCold -> ColdBadgeBg
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                tonalElevation = 1.dp
            ) {
                Text(
                    text = badgeText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = when {
                        isHot -> HotBadgeText
                        isCold -> ColdBadgeText
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun BallCircle(
    numberText: String,
    size: Dp,
    backgroundBrush: Brush,
    borderWidth: Dp,
    borderColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundBrush)
            .border(width = borderWidth, color = borderColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = numberText,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.39f).sp,
            maxLines = 1,
            softWrap = false
        )
    }
}
