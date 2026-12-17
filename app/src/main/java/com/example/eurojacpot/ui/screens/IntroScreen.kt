package com.example.eurojacpot.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eurojacpot.R
import com.example.eurojacpot.ui.theme.GoldBright
import com.example.eurojacpot.ui.theme.GoldPrimary
import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * Short cinematic welcome shown right after the PIN is unlocked.
 * Presents the game (5 mains + 2 soles) with a staged animation.
 * Tapping anywhere, or waiting, continues into the app.
 */
@Composable
fun IntroScreen(onFinish: () -> Unit) {
    var showLogo by remember { mutableStateOf(false) }
    var showTitle by remember { mutableStateOf(false) }
    var showBalls by remember { mutableStateOf(false) }
    var showCta by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showLogo = true
        delay(400)
        showTitle = true
        delay(500)
        showBalls = true
        delay(600)
        showCta = true
        delay(5200)
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF1B2456), Color(0xFF070B1E)),
                    radius = 1400f
                )
            )
            .clickable(
                interactionSource = null,
                indication = null
            ) { onFinish() },
        contentAlignment = Alignment.Center
    ) {
        TwinklingStars()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
        ) {
            FloatingLogo(visible = showLogo)

            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn(tween(500)) + slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                )
            ) {
                Text(
                    text = "EUROJACKPOT",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp,
                        brush = Brush.linearGradient(listOf(GoldBright, GoldPrimary, Color(0xFFFF8F00)))
                    ),
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn(tween(600, delayMillis = 150))
            ) {
                Text(
                    text = "La combinación de tu suerte",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF9AA5D1),
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(
                visible = showBalls,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.6f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )
            ) {
                GameBallsRow()
            }

            AnimatedVisibility(
                visible = showBalls,
                enter = fadeIn(tween(600, delayMillis = 250))
            ) {
                Text(
                    text = "Elige 5 números del 1 al 50\ny 2 soles del 1 al 12",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9AA5D1),
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }

        AnimatedVisibility(
            visible = showCta,
            enter = fadeIn(tween(700)),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp)
        ) {
            PulsingCta()
        }
    }
}

@Composable
private fun FloatingLogo(visible: Boolean) {
    val infinite = rememberInfiniteTransition(label = "logoFloat")
    val floatY by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "floatY"
    )
    val scaleIn by animateFloatAsState(
        targetValue = if (visible) 1f else 0.3f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "logoScale"
    )
    val alphaIn by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500),
        label = "logoAlpha"
    )

    Image(
        painter = painterResource(id = R.drawable.ic_eurojackpot_logo),
        contentDescription = "Eurojackpot",
        modifier = Modifier
            .size(160.dp)
            .graphicsLayer {
                scaleX = scaleIn
                scaleY = scaleIn
                alpha = alphaIn
                translationY = floatY
            }
    )
}

@Composable
private fun GameBallsRow() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(5) { index ->
            IntroBall(
                colors = listOf(Color(0xFF42A5F5), Color(0xFF0D47A1)),
                size = 30.dp,
                delayMillis = index * 110L
            )
        }
        Text(
            text = "+",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = GoldPrimary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        repeat(2) { index ->
            IntroBall(
                colors = listOf(Color(0xFFFFE082), Color(0xFFFF8F00)),
                size = 38.dp,
                delayMillis = 5 * 110L + index * 130L
            )
        }
    }
}

@Composable
private fun IntroBall(
    colors: List<Color>,
    size: androidx.compose.ui.unit.Dp,
    delayMillis: Long
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMillis)
        visible = true
    }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ballScale"
    )

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(Brush.radialGradient(colors))
    )
}

@Composable
private fun PulsingCta() {
    val infinite = rememberInfiniteTransition(label = "ctaPulse")
    val alpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "ctaAlpha"
    )

    Text(
        text = "TOCA PARA COMENZAR",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 3.sp,
        color = GoldBright,
        modifier = Modifier.graphicsLayer { this.alpha = alpha }
    )
}

@Composable
private fun TwinklingStars() {
    val infinite = rememberInfiniteTransition(label = "stars")
    val twinkle by infinite.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "twinkle"
    )

    val stars = remember {
        List(46) { i ->
            val x = abs(((i * 137) % 100)) / 100f
            val y = abs(((i * 251) % 100)) / 100f
            val r = 1.2f + (i % 3) * 0.9f
            Triple(x, y, r)
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        stars.forEach { (fx, fy, radius) ->
            drawCircle(
                color = Color(0xFFB3ECFF).copy(alpha = twinkle * (0.4f + fx * 0.6f)),
                radius = radius * 2.2f,
                center = Offset(fx * size.width, fy * size.height)
            )
        }
    }
}
