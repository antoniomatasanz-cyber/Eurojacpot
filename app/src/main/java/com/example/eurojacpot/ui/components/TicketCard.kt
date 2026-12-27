package com.example.eurojacpot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.dp

/**
 * A lottery-ticket styled card: gradient border, tinted header strip and
 * perforated divider with side notches.
 */
@Composable
fun TicketCard(
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    contentSpacing: Arrangement.Vertical = Arrangement.spacedBy(8.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant

    val borderBrush = remember(primaryColor, tertiaryColor) {
        Brush.linearGradient(
            listOf(
                primaryColor.copy(alpha = 0.75f),
                tertiaryColor.copy(alpha = 0.55f)
            )
        )
    }
    val headerBrush = remember(surfaceVariantColor, surfaceColor) {
        Brush.horizontalGradient(listOf(surfaceVariantColor, surfaceColor))
    }

    Column(
        modifier = modifier
            .clip(TicketShape)
            .border(1.dp, borderBrush, TicketShape)
            .background(surfaceColor)
    ) {
        if (header != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBrush)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    header()
                }
            }
        }

        PerforationDivider()

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = contentSpacing,
            content = content
        )
    }
}

private val TicketShape = RoundedCornerShape(18.dp)
private val DashPathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f))

@Composable
private fun PerforationDivider() {
    val notchColor = MaterialTheme.colorScheme.background
    val dashColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .drawWithCache {
                val centerY = size.height / 2f
                val inset = 12.dp.toPx()
                val strokeWidth = 1.2.dp.toPx()
                val notchRadius = 6.dp.toPx()
                val startOffset = Offset(inset, centerY)
                val endOffset = Offset(size.width - inset, centerY)
                val leftCenter = Offset(0f, centerY)
                val rightCenter = Offset(size.width, centerY)

                onDrawBehind {
                    drawLine(
                        color = dashColor,
                        start = startOffset,
                        end = endOffset,
                        strokeWidth = strokeWidth,
                        pathEffect = DashPathEffect
                    )
                    drawCircle(color = notchColor, radius = notchRadius, center = leftCenter)
                    drawCircle(color = notchColor, radius = notchRadius, center = rightCenter)
                }
            }
    )
}
