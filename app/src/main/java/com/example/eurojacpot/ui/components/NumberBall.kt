package com.example.eurojacpot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
    val backgroundBrush = if (isEuro) {
        Brush.radialGradient(
            colors = listOf(Color(0xFFFFDF00), Color(0xFFD4AF37))
        )
    } else {
        Brush.radialGradient(
            colors = listOf(Color(0xFF2196F3), Color(0xFF0D47A1))
        )
    }

    val borderColor = when {
        isHot -> Color(0xFFFF3D00)
        isCold -> Color(0xFF00E5FF)
        else -> Color.White.copy(alpha = 0.3f)
    }

    val textColor = if (isEuro) Color(0xFF111111) else Color.White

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
                        width = if (isHot || isCold) 2.5.dp else 1.dp,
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

            if (isHot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3D00))
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "🔥",
                        fontSize = 9.sp
                    )
                }
            } else if (isCold) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00B0FF))
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "❄️",
                        fontSize = 9.sp
                    )
                }
            }
        }

        if (frequency != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.08f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "${frequency}x",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
