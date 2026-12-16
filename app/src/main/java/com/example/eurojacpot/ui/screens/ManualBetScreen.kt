package com.example.eurojacpot.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eurojacpot.ui.viewmodel.EurojackpotViewModel
import com.example.eurojacpot.ui.viewmodel.GeneratedBet
import com.example.eurojacpot.ui.viewmodel.GenerationMode
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualBetScreen(viewModel: EurojackpotViewModel) {
    var selectedMains by remember { mutableStateOf(setOf<Int>()) }
    var selectedEuros by remember { mutableStateOf(setOf<Int>()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val mainsComplete = selectedMains.size == 5
    val eurosComplete = selectedEuros.size == 2
    val canSave = mainsComplete && eurosComplete

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Boleto Manual", style = MaterialTheme.typography.titleMedium) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { viewModel.lockApp() }) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Bloquear App"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Summary Card: progress bars + selected chips + actions
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProgressRow(
                        label = "Principales",
                        count = selectedMains.size,
                        total = 5,
                        activeColor = MaterialTheme.colorScheme.primary
                    )
                    ProgressRow(
                        label = "Soles",
                        count = selectedEuros.size,
                        total = 2,
                        activeColor = MaterialTheme.colorScheme.tertiary
                    )

                    // Selected numbers as tappable chips (tap to remove)
                    Column(modifier = Modifier.animateContentSize()) {
                        AnimatedVisibility(
                            visible = selectedMains.isNotEmpty() || selectedEuros.isNotEmpty(),
                            enter = fadeIn() + scaleIn(initialScale = 0.9f),
                            exit = fadeOut() + scaleOut(targetScale = 0.9f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                selectedMains.sorted().forEach { number ->
                                    SelectedChip(
                                        number = number,
                                        isEuro = false,
                                        onRemove = { selectedMains = selectedMains - number }
                                    )
                                }
                                if (selectedMains.isNotEmpty() && selectedEuros.isNotEmpty()) {
                                    Text(
                                        text = "+",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                selectedEuros.sorted().forEach { number ->
                                    SelectedChip(
                                        number = number,
                                        isEuro = true,
                                        onRemove = { selectedEuros = selectedEuros - number }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                selectedMains = emptySet()
                                selectedEuros = emptySet()
                            },
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            enabled = selectedMains.isNotEmpty() || selectedEuros.isNotEmpty(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Limpiar", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                selectedMains = (1..50).shuffled().take(5).toSet()
                                selectedEuros = (1..12).shuffled().take(2).toSet()
                            },
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Text("Aleatorio", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Main Numbers Grid (1-50)
            Text(
                text = "Números Principales (1 - 50):",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.fillMaxWidth().weight(1.2f),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items((1..50).toList()) { number ->
                    val isSelected = selectedMains.contains(number)
                    val freqInfo = viewModel.getMainFrequencyInfo(number)

                    SelectableBall(
                        number = number,
                        isSelected = isSelected,
                        selectable = selectedMains.size < 5,
                        isHot = freqInfo?.isHot == true,
                        isCold = freqInfo?.isCold == true,
                        baseTop = Color(0xFF2196F3),
                        baseBottom = Color(0xFF0D47A1),
                        selectedTop = Color(0xFFFFD700),
                        selectedBottom = Color(0xFFFFA000),
                        selectedBorder = Color(0xFFFF3D00),
                        fontSize = 14.sp,
                        onTapped = { tappedIsSelected ->
                            selectedMains = when {
                                tappedIsSelected -> selectedMains - number
                                selectedMains.size < 5 -> selectedMains + number
                                else -> selectedMains.also {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Máximo 5 números principales: quita uno o usa Limpiar")
                                    }
                                }
                            }
                        }
                    )
                }
            }

            // Euro / Soles Numbers Grid (1-12)
            Text(
                text = "Soles / Estrellas (1 - 12):",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                modifier = Modifier.fillMaxWidth().weight(0.6f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items((1..12).toList()) { number ->
                    val isSelected = selectedEuros.contains(number)

                    SelectableBall(
                        number = number,
                        isSelected = isSelected,
                        selectable = selectedEuros.size < 2,
                        isHot = false,
                        isCold = false,
                        baseTop = Color(0xFF9C27B0),
                        baseBottom = Color(0xFF4A148C),
                        selectedTop = Color(0xFFFFD700),
                        selectedBottom = Color(0xFFFF8F00),
                        selectedBorder = Color(0xFFFF3D00),
                        fontSize = 15.sp,
                        onTapped = { tappedIsSelected ->
                            selectedEuros = when {
                                tappedIsSelected -> selectedEuros - number
                                selectedEuros.size < 2 -> selectedEuros + number
                                else -> selectedEuros.also {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Máximo 2 soles: toca un chip para quitar uno")
                                    }
                                }
                            }
                        }
                    )
                }
            }

            // Save Button
            Button(
                onClick = {
                    val bet = GeneratedBet(
                        mainNumbers = selectedMains.sorted(),
                        euroNumbers = selectedEuros.sorted(),
                        mode = GenerationMode.MIXED
                    )
                    viewModel.saveBet(bet)
                    scope.launch {
                        snackbarHostState.showSnackbar("¡Apuesta manual guardada con éxito en Mis Apuestas!")
                    }
                    selectedMains = emptySet()
                    selectedEuros = emptySet()
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = if (canSave) "💾 Guardar Apuesta Manual" else "Selecciona 5 principales y 2 soles",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun ProgressRow(
    label: String,
    count: Int,
    total: Int,
    activeColor: Color
) {
    val complete = count == total
    val progress by animateFloatAsState(
        targetValue = count / total.toFloat(),
        animationSpec = androidx.compose.animation.core.spring(stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow),
        label = "progress"
    )
    val labelColor by animateColorAsState(
        targetValue = if (complete) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "labelColor"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "$label ($count/$total)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = labelColor,
            modifier = Modifier.width(110.dp)
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = activeColor,
            trackColor = MaterialTheme.colorScheme.surface
        )
        if (complete) {
            Text(
                text = "COMPLETO",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = activeColor
            )
        }
    }
}

@Composable
private fun SelectedChip(
    number: Int,
    isEuro: Boolean,
    onRemove: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val chipColor = if (isEuro) Color(0xFF9C27B0) else Color(0xFF1565C0)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        border = BorderStroke(1.dp, chipColor.copy(alpha = 0.5f)),
        modifier = Modifier.clickable {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onRemove()
        }
    ) {
        Row(
            modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(chipColor.copy(alpha = 0.9f), chipColor)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString().padStart(2, '0'),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
            Text(
                text = if (isEuro) "Sol" else "Main",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SelectableBall(
    number: Int,
    isSelected: Boolean,
    selectable: Boolean,
    isHot: Boolean,
    isCold: Boolean,
    baseTop: Color,
    baseBottom: Color,
    selectedTop: Color,
    selectedBottom: Color,
    selectedBorder: Color,
    fontSize: TextUnit,
    onTapped: (wasSelected: Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy),
        label = "ballScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (!selectable && !isSelected) 0.35f else 1f,
        label = "ballAlpha"
    )
    val topColor by animateColorAsState(
        targetValue = if (isSelected) selectedTop else baseTop,
        label = "ballTop"
    )
    val bottomColor by animateColorAsState(
        targetValue = if (isSelected) selectedBottom else baseBottom,
        label = "ballBottom"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 3.dp else 1.dp,
        label = "ballBorder"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) selectedBorder else Color.White.copy(alpha = 0.45f),
        label = "ballBorderColor"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF111111) else Color.White,
        label = "ballText"
    )
    val elevation by animateDpAsState(
        targetValue = if (isSelected) 6.dp else 2.dp,
        label = "ballElevation"
    )

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .shadow(elevation = elevation, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(topColor, bottomColor)))
            .border(width = borderWidth, color = borderColor, shape = CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onTapped(isSelected)
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toString().padStart(2, '0'),
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            textAlign = TextAlign.Center
        )
        if (isHot || isCold) {
            Text(
                text = if (isHot) "🔥" else "❄️",
                fontSize = 10.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-2).dp, y = 0.dp)
            )
        }
    }
}
