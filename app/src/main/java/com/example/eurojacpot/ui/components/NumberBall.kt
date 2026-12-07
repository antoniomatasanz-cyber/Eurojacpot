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

@Composable
fun NumberBall(
    number: Int,
    isEuro: Boolean = false,
    size: Dp = 42.dp,
    isHot: Boolean = false,
    isCold: Boolean = false,
    frequency: Int? = null
) {
    // Dynamic background brush with hot/cold accents
    val backgroundBrush = when {
        isHot -> Brush.radialGradient(
            colors = listOf(Color(0xFFFF5722), Color(0xFFD32F2F))
        )
        isCold -> Brush.radialGradient(
            colors = listOf(Color(0xFF00E5FF), Color(0xFF0091EA))
        )
        isEuro -> Brush.radialGradient(
            colors = listOf(Color(0xFFFFEA3B), Color(0xFFFFC107))
        )
        else -> Brush.radialGradient(
            colors = listOf(Color(0xFF2196F3), Color(0xFF0D47A1))
        )
    }

    val borderColor = when {
        isHot -> Color(0xFFFFD700) // Golden bright ring for hot
        isCold -> Color(0xFFFFFFFF) // White crystal ring for cold
        else -> Color.White.copy(alpha = 0.4f)
    }

    val textColor = if (isEuro && !isHot && !isCold) Color(0xFF111111) else Color.White

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.wrapContentSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(backgroundBrush)
                    .border(
                        width = if (isHot || isCold) 3.dp else 1.5.dp,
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

            // More visible and clear Hot / Cold Badge
            if (isHot) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-4).dp),
                    shape = CircleShape,
                    color = Color(0xFFFF1744),
                    shadowElevation = 4.dp
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🔥",
                            fontSize = 11.sp
                        )
                    }
                }
            } else if (isCold) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-4).dp),
                    shape = CircleShape,
                    color = Color(0xFF00B0FF),
                    shadowElevation = 4.dp
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "❄️",
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        if (frequency != null) {
            Spacer(modifier = Modifier.height(3.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 2.dp
            ) {
                Text(
                    text = "${frequency}x",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}
