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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    // Distinct background colors so the number is 100% clean and unobstructed
    val backgroundBrush = when {
        isHot -> Brush.radialGradient(
            colors = listOf(Color(0xFFFF5722), Color(0xFFC62828)) // Fiery Red/Orange for Hot
        )
        isCold -> Brush.radialGradient(
            colors = listOf(Color(0xFF00E5FF), Color(0xFF0277BD)) // Icy Blue/Cyan for Cold
        )
        isEuro -> Brush.radialGradient(
            colors = listOf(Color(0xFFFFEE58), Color(0xFFFF8F00)) // Golden for Soles/Euros
        )
        else -> Brush.radialGradient(
            colors = listOf(Color(0xFF42A5F5), Color(0xFF1565C0)) // Blue for Main
        )
    }

    val borderColor = when {
        isHot -> Color(0xFFFFD700) // Golden border for hot
        isCold -> Color(0xFFE0F7FA) // Light ice border for cold
        else -> Color.White.copy(alpha = 0.5f)
    }

    val textColor = if (isEuro && !isHot && !isCold) Color(0xFF1A237E) else Color.White

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Clean ball with zero overlapping elements on top of the number
        Box(
            modifier = Modifier
                .size(size)
                .shadow(elevation = 2.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(backgroundBrush)
                .border(
                    width = if (isHot || isCold) 2.5.dp else 1.5.dp,
                    color = borderColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString().padStart(2, '0'),
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.38f).sp
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        // Clear status and frequency badge underneath the ball
        val badgeText = when {
            isHot -> "🔥 ${frequency ?: 0}x"
            isCold -> "❄️ ${frequency ?: 0}x"
            frequency != null -> "⚪ ${frequency}x"
            else -> ""
        }

        if (compactFrequency) {
            // Tiny frequency label that keeps uniform height across balls in a row
            Text(
                text = when {
                    frequency == null -> "–"
                    isHot -> "🔥$frequency"
                    isCold -> "❄️$frequency"
                    else -> "${frequency}x"
                },
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                    isHot -> Color(0xFFFF8A80)
                    isCold -> Color(0xFF80DEEA)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        } else if (badgeText.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = when {
                    isHot -> Color(0xFFFFEBEE)
                    isCold -> Color(0xFFE0F7FA)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                tonalElevation = 2.dp
            ) {
                Text(
                    text = badgeText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = when {
                        isHot -> Color(0xFFC62828)
                        isCold -> Color(0xFF01579B)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
