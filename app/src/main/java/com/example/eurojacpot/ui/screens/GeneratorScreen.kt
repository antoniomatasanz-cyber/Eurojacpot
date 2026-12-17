package com.example.eurojacpot.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eurojacpot.R
import com.example.eurojacpot.ui.components.NumberBall
import com.example.eurojacpot.ui.viewmodel.EurojackpotViewModel
import com.example.eurojacpot.ui.viewmodel.GeneratedBet
import com.example.eurojacpot.ui.viewmodel.GenerationMode
import kotlinx.coroutines.launch

private val IntSetSaver = Saver<Set<Int>, List<Int>>(
    save = { it.toList() },
    restore = { it.toSet() }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratorScreen(viewModel: EurojackpotViewModel) {
    val generatedBets by viewModel.generatedBets.collectAsState()
    var betCount by remember { mutableIntStateOf(1) }
    var selectedMode by remember { mutableStateOf(GenerationMode.RANDOM) }
    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0: Auto Generator, 1: Manual Ticket

    // Manual Ticket selection state (survives navigation to other tabs)
    var manualMains by rememberSaveable(stateSaver = IntSetSaver) { mutableStateOf(setOf<Int>()) }
    var manualEuros by rememberSaveable(stateSaver = IntSetSaver) { mutableStateOf(setOf<Int>()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_eurojackpot_logo),
                            contentDescription = "Logo",
                            modifier = Modifier.size(32.dp).padding(end = 8.dp)
                        )
                        Text(
                            "Generador Inteligente y Boleto",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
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
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Hot / Cold / Neutral Legend Card with Larger Clear Badges
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(12.dp).background(Color(0xFFFF3D00), CircleShape))
                        Text("🔥 Caliente", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(12.dp).background(Color(0xFF00E5FF), CircleShape))
                        Text("❄️ Frío", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(12.dp).background(MaterialTheme.colorScheme.outline, CircleShape))
                        Text("⚪ Neutro", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }

            // Mode Selector Tabs (Auto Generator vs Manual Ticket)
            TabRow(
                selectedTabIndex = activeTab,
                modifier = Modifier.fillMaxWidth().height(42.dp)
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = {
                        Text(
                            "⚡ Generador Automático",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (activeTab == 0) FontWeight.ExtraBold else FontWeight.Normal,
                            color = if (activeTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = {
                        Text(
                            "✏️ Rellenar Boleto Manual",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (activeTab == 1) FontWeight.ExtraBold else FontWeight.Normal,
                            color = if (activeTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }

            if (activeTab == 0) {
                // AUTO GENERATOR MODE
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "🎯 Estrategia de Selección",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Custom Strategy Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                GenerationMode.RANDOM to ("🎲" to "Aleatorio"),
                                GenerationMode.HOT to ("🔥" to "Calientes"),
                                GenerationMode.COLD to ("❄️" to "Fríos"),
                                GenerationMode.MIXED to ("🔀" to "Mixto")
                            ).forEach { (mode, pair) ->
                                val (emoji, title) = pair
                                val isSelected = selectedMode == mode

                                val activeGradient = when (mode) {
                                    GenerationMode.RANDOM -> Brush.horizontalGradient(listOf(Color(0xFFFFB300), Color(0xFFF57C00)))
                                    GenerationMode.HOT -> Brush.horizontalGradient(listOf(Color(0xFFFF5252), Color(0xFFFF1744)))
                                    GenerationMode.COLD -> Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF0091EA)))
                                    GenerationMode.MIXED -> Brush.horizontalGradient(listOf(Color(0xFFAB47BC), Color(0xFF7B1FA2)))
                                }

                                val scale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.03f else 1.0f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                    label = "scale"
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .scale(scale)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .then(
                                            if (isSelected) {
                                                Modifier.background(activeGradient)
                                            } else {
                                                Modifier
                                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                                    .border(
                                                        1.dp,
                                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                        RoundedCornerShape(12.dp)
                                                    )
                                            }
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            selectedMode = mode
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(text = emoji, fontSize = 14.sp)
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        // Bet Count Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🔢 Número de Apuestas:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (1..5).forEach { count ->
                                    val isSelected = betCount == count
                                    val bgBtnColor by animateColorAsState(
                                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        label = "bgColor"
                                    )
                                    val textColor by animateColorAsState(
                                        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        label = "textColor"
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(bgBtnColor)
                                            .clickable { betCount = count },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = count.toString(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                            color = textColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // High-Impact Generate Button
                val buttonGradient = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFFFB300), Color(0xFFFF6D00), Color(0xFFFF3D00))
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .shadow(6.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .background(buttonGradient)
                        .clickable { viewModel.generateBets(betCount, selectedMode) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Generar",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "GENERAR COMBINACIÓN DE SUERTE",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                if (generatedBets.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "✨ Elige tu estrategia y pulsa 'Generar'",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "El sistema calcula combinaciones optimizadas según estadísticas reales.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Combinaciones Generadas (${generatedBets.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        TextButton(onClick = { viewModel.clearGeneratedBets() }) {
                            Text(
                                text = "Limpiar",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(generatedBets) { bet ->
                            var isSaved by remember { mutableStateOf(false) }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(2.dp, RoundedCornerShape(14.dp)),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = bet.mode.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }

                                        FilledTonalButton(
                                            onClick = {
                                                viewModel.saveBet(bet)
                                                isSaved = true
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("¡Apuesta guardada con éxito!")
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Guardar",
                                                modifier = Modifier.size(14.dp),
                                                tint = if (isSaved) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isSaved) "Guardada" else "Guardar",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Principales (1-50):",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        bet.mainNumbers.forEach { num ->
                                            val info = viewModel.getMainFrequencyInfo(num)
                                            NumberBall(
                                                number = num,
                                                isEuro = false,
                                                size = 36.dp,
                                                isHot = info?.isHot == true,
                                                isCold = info?.isCold == true,
                                                frequency = info?.count
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Soles / Estrellas (1-12):",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        bet.euroNumbers.forEach { num ->
                                            val info = viewModel.getEuroFrequencyInfo(num)
                                            NumberBall(
                                                number = num,
                                                isEuro = true,
                                                size = 36.dp,
                                                isHot = info?.isHot == true,
                                                isCold = info?.isCold == true,
                                                frequency = info?.count
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // INTERACTIVE MANUAL TICKET MODE (COMPACT BOLETO MANUAL)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(10.dp)
                                .animateContentSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Principales (Elige 5): ${manualMains.size}/5",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (manualMains.size == 5) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Soles (Elige 2): ${manualEuros.size}/2",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (manualEuros.size == 2) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (manualMains.isNotEmpty() || manualEuros.isNotEmpty()) {
                                Text(
                                    text = "Bolas elegidas · frecuencia en sorteos",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (manualMains.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        manualMains.sorted().forEach { number ->
                                            val info = viewModel.getMainFrequencyInfo(number)
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                NumberBall(
                                                    number = number,
                                                    size = 32.dp,
                                                    isHot = info?.isHot == true,
                                                    isCold = info?.isCold == true,
                                                    frequency = info?.count
                                                )
                                                if (info != null) {
                                                    val percentage = if (info.totalDraws > 0) {
                                                        info.count * 100 / info.totalDraws
                                                    } else 0
                                                    Text(
                                                        text = "$percentage% · ${info.count}/${info.totalDraws}",
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (manualEuros.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        manualEuros.sorted().forEach { number ->
                                            val info = viewModel.getEuroFrequencyInfo(number)
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                NumberBall(
                                                    number = number,
                                                    isEuro = true,
                                                    size = 32.dp,
                                                    isHot = info?.isHot == true,
                                                    isCold = info?.isCold == true,
                                                    frequency = info?.count
                                                )
                                                if (info != null) {
                                                    val percentage = if (info.totalDraws > 0) {
                                                        info.count * 100 / info.totalDraws
                                                    } else 0
                                                    Text(
                                                        text = "$percentage% · ${info.count}/${info.totalDraws}",
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        manualMains = emptySet()
                                        manualEuros = emptySet()
                                    },
                                    modifier = Modifier.weight(1f).height(34.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)
                                ) {
                                    Text("Limpiar", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        manualMains = (1..50).shuffled().take(5).toSet()
                                        manualEuros = (1..12).shuffled().take(2).toSet()
                                    },
                                    modifier = Modifier.weight(1f).height(34.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                                ) {
                                    Text("Aleatorio", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Main Numbers Grid (1-50): 10 columns x 5 compact rows
                    Text(
                        text = "Números Principales (1 - 50):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(10),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(235.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        items((1..50).toList()) { number ->
                            val isSelected = manualMains.contains(number)
                            val freqInfo = viewModel.getMainFrequencyInfo(number)

                            ManualBall(
                                number = number,
                                isSelected = isSelected,
                                isHot = freqInfo?.isHot == true,
                                isCold = freqInfo?.isCold == true,
                                locked = manualMains.size >= 5 && !isSelected,
                                baseColors = Color(0xFF42A5F5) to Color(0xFF1565C0),
                                selectedColors = Color(0xFFFFD700) to Color(0xFFFFA000),
                                normalTextColor = Color.White,
                                fontSize = 11.5.sp,
                                badgeFontSize = 9.5.sp,
                                modifier = Modifier.aspectRatio(1f),
                                onTap = { wasSelected ->
                                    manualMains = if (wasSelected) {
                                        manualMains - number
                                    } else if (manualMains.size < 5) {
                                        manualMains + number
                                    } else {
                                        manualMains.also {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Máximo 5 números principales: desmarca uno primero")
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }

                    // Euro / Soles Numbers Grid (1-12): 6 columns x 2 compact rows matching combination balls size
                    Text(
                        text = "Soles / Estrellas (1 - 12):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.tertiary
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(6),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(86.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items((1..12).toList()) { number ->
                            val isSelected = manualEuros.contains(number)
                            val freqInfo = viewModel.getEuroFrequencyInfo(number)

                            ManualBall(
                                number = number,
                                isSelected = isSelected,
                                isHot = freqInfo?.isHot == true,
                                isCold = freqInfo?.isCold == true,
                                locked = manualEuros.size >= 2 && !isSelected,
                                baseColors = Color(0xFFFFEE58) to Color(0xFFFF8F00),
                                selectedColors = Color(0xFFFFD700) to Color(0xFFFF8F00),
                                normalTextColor = Color(0xFF1A237E),
                                fontSize = 11.5.sp,
                                badgeFontSize = 8.5.sp,
                                modifier = Modifier.size(36.dp),
                                onTap = { wasSelected ->
                                    manualEuros = if (wasSelected) {
                                        manualEuros - number
                                    } else if (manualEuros.size < 2) {
                                        manualEuros + number
                                    } else {
                                        manualEuros.also {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Máximo 2 soles: desmarca uno primero")
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }

                    // Save Manual Bet Button
                    val canSave = manualMains.size == 5 && manualEuros.size == 2
                    Button(
                        onClick = {
                            if (canSave) {
                                val bet = GeneratedBet(
                                    mainNumbers = manualMains.sorted(),
                                    euroNumbers = manualEuros.sorted(),
                                    mode = GenerationMode.MIXED
                                )
                                viewModel.saveBet(bet)
                                scope.launch {
                                    snackbarHostState.showSnackbar("¡Apuesta manual guardada con éxito en Mis Apuestas!")
                                }
                                manualMains = emptySet()
                                manualEuros = emptySet()
                            }
                        },
                        enabled = canSave,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(
                            text = if (canSave) "💾 Guardar Boleto Manual" else "Selecciona 5 principales y 2 soles",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualBall(
    number: Int,
    isSelected: Boolean,
    isHot: Boolean,
    isCold: Boolean,
    locked: Boolean,
    baseColors: Pair<Color, Color>,
    selectedColors: Pair<Color, Color>,
    normalTextColor: Color,
    fontSize: TextUnit,
    badgeFontSize: TextUnit,
    modifier: Modifier = Modifier,
    onTap: (wasSelected: Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "manualBallScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (locked) 0.4f else 1f,
        label = "manualBallAlpha"
    )
    val topColor by animateColorAsState(
        targetValue = when {
            isSelected -> selectedColors.first
            isHot -> Color(0xFFFF5722)
            isCold -> Color(0xFF00E5FF)
            else -> baseColors.first
        },
        label = "manualBallTop"
    )
    val bottomColor by animateColorAsState(
        targetValue = when {
            isSelected -> selectedColors.second
            isHot -> Color(0xFFC62828)
            isCold -> Color(0xFF0277BD)
            else -> baseColors.second
        },
        label = "manualBallBottom"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.5.dp else 1.dp,
        label = "manualBallBorder"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFFFF3D00) else Color.White.copy(alpha = 0.5f),
        label = "manualBallBorderColor"
    )
    val textColor by animateColorAsState(
        targetValue = when {
            isSelected -> Color(0xFF111111)
            isHot || isCold -> Color.White
            else -> normalTextColor
        },
        label = "manualBallText"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(topColor, bottomColor)))
            .border(width = borderWidth, color = borderColor, shape = CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onTap(isSelected)
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = number.toString().padStart(2, '0'),
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize
            )
            Text(
                text = if (isHot) "🔥" else if (isCold) "❄️" else "⚪",
                fontSize = badgeFontSize
            )
        }
    }
}
