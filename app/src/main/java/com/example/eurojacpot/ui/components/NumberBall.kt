package com.example.eurojacpot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
    size: Dp = 40.dp,
    isHot: Boolean = false,
    isCold: Boolean = false
) {
    val backgroundBrush = if (isEuro) {
        Brush.radialGradient(
            colors = listOf(Color(0xFFFFD700), Color(0xFFDAA520))
        )
    } else {
        Brush.radialGradient(
            colors = listOf(Color(0xFF4A90E2), Color(0xFF1B365D))
        )
    }

    val textColor = if (isEuro) Color(0xFF333333) else Color.White

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundBrush)
            .border(
                width = if (isHot || isCold) 2.dp else 0.dp,
                color = if (isHot) Color.Red else if (isCold) Color.Cyan else Color.Transparent,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toString().padStart(2, '0'),
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.4f).sp
        )
    }
}
