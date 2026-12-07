package com.example.eurojacpot.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eurojacpot.R
import com.example.eurojacpot.ui.components.NumberBall
import com.example.eurojacpot.ui.viewmodel.EurojackpotViewModel
import com.example.eurojacpot.ui.viewmodel.GenerationMode
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratorScreen(viewModel: EurojackpotViewModel) {
    val generatedBets by viewModel.generatedBets.collectAsState()
    var betCount by remember { mutableStateOf(1) }
    var selectedMode by remember { mutableStateOf(GenerationMode.RANDOM) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_eurojackpot_logo),
                            contentDescription = "Logo",
                            modifier = Modifier.size(36.dp).padding(end = 8.dp)
                        )
                        Text("Generador Eurojackpot")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Estrategia de Generación:",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Generation Modes: Aleatorio, Calientes, Fríos, Mixto
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    GenerationMode.RANDOM to "🎲 Aleatorio",
                    GenerationMode.HOT to "🔥 Calientes",
                    GenerationMode.COLD to "❄️ Fríos",
                    GenerationMode.MIXED to "🔀 Mixto"
                ).forEach { (mode, title) ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        label = { Text(title, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Número de apuestas a generar:",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..5).forEach { count ->
                    FilterChip(
                        selected = betCount == count,
                        onClick = { betCount = count },
                        label = { Text("$count") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.generateBets(betCount, selectedMode) },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Generar Combinación", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (generatedBets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Selecciona tu estrategia y pulsa 'Generar Combinación'.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = "Combinaciones Generadas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(generatedBets) { bet ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            viewModel.saveBet(bet)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("¡Apuesta guardada con éxito!")
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = "Guardar Apuesta",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Text(
                                    text = "Números Principales (1-50):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    bet.mainNumbers.forEach { num ->
                                        val info = viewModel.getMainFrequencyInfo(num)
                                        NumberBall(
                                            number = num,
                                            isEuro = false,
                                            size = 40.dp,
                                            isHot = info?.isHot == true,
                                            isCold = info?.isCold == true,
                                            frequency = info?.count
                                        )
                                    }
                                }

                                Text(
                                    text = "Soles / Estrellas Euro (1-12):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    bet.euroNumbers.forEach { num ->
                                        val info = viewModel.getEuroFrequencyInfo(num)
                                        NumberBall(
                                            number = num,
                                            isEuro = true,
                                            size = 40.dp,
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
        }
    }
}
