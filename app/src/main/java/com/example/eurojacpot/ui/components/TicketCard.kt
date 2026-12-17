package com.example.eurojacpot.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A lottery-ticket styled card: gradient border, tinted header strip,
 * perforated divider with side notches and optional barcode footer.
 */
@Composable
fun TicketCard(
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    showBarcode: Boolean = false,
    barcodeSeed: Int = 0,
    contentSpacing: Arrangement.Vertical = Arrangement.spacedBy(8.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = listOf(
        MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
    )

    Column(
        modifier = modifier
            .clip(TicketShape)
            .border(1.dp, Brush.linearGradient(borderColor), TicketShape)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        if (header != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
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

        if (showBarcode) {
            TicketBarcode(
                seed = barcodeSeed,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
            )
        }
    }
}

private val TicketShape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)

@Composable
private fun PerforationDivider() {
    val notchColor = MaterialTheme.colorScheme.background
    val dashColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
    ) {
        drawPerforation(notchColor, dashColor)
    }
}

private fun DrawScope.drawPerforation(notchColor: Color, dashColor: Color) {
    val centerY = size.height / 2f
    val inset = 12.dp.toPx()

    drawLine(
        color = dashColor,
        start = Offset(inset, centerY),
        end = Offset(size.width - inset, centerY),
        strokeWidth = 1.2.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f))
    )

    val notchRadius = 6.dp.toPx()
    drawCircle(color = notchColor, radius = notchRadius, center = Offset(0f, centerY))
    drawCircle(color = notchColor, radius = notchRadius, center = Offset(size.width, centerY))
}

@Composable
fun TicketBarcode(
    seed: Int,
    modifier: Modifier = Modifier,
    height: Dp = 22.dp
) {
    val barColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        drawBarcode(seed, barColor)
    }
}

private fun DrawScope.drawBarcode(seed: Int, color: Color) {
    val gap = 2.4.dp.toPx()
    var x = 0f
    var i = 0
    val limit = size.width

    while (x < limit) {
        val widthFactor = ((seed * (i + 13) + i * i * 7 + 5) % 4) + 1
        val barWidth = widthFactor * 1.3.dp.toPx()
        val remaining = limit - x
        val clamped = if (barWidth > remaining) remaining else barWidth
        if (clamped <= 0f) break

        drawRect(
            color = color,
            topLeft = Offset(x, 0f),
            size = Size(clamped, size.height)
        )
        x += clamped + gap * (((seed + i * 29) % 2) + 1)
        i++
    }
}
