package com.example.eurojacpot.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Boleto Manual • Selecciona tus Números", style = MaterialTheme.typography.titleMedium) },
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
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Principales (Elige 5): ${selectedMains.size}/5",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedMains.size == 5) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Soles (Elige 2): ${selectedEuros.size}/2",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedEuros.size == 2) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                selectedMains = emptySet()
                                selectedEuros = emptySet()
                            },
                            modifier = Modifier.weight(1f).height(36.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)
                        ) {
                            Text("Limpiar", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val randMains = (1..50).shuffled().take(5).toSet()
                                val randEuros = (1..12).shuffled().take(2).toSet()
                                selectedMains = randMains
                                selectedEuros = randEuros
                            },
                            modifier = Modifier.weight(1f).height(36.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                        ) {
                            Text("Aleatorio", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items((1..50).toList()) { number ->
                    val isSelected = selectedMains.contains(number)
                    val freqInfo = viewModel.getMainFrequencyInfo(number)

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) Brush.radialGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA000)))
                                else Brush.radialGradient(listOf(Color(0xFF2196F3), Color(0xFF0D47A1)))
                            )
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color(0xFFFF3D00) else Color.White.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .clickable {
                                selectedMains = if (isSelected) {
                                    selectedMains - number
                                } else {
                                    if (selectedMains.size < 5) selectedMains + number else selectedMains
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = number.toString().padStart(2, '0'),
                                color = if (isSelected) Color(0xFF111111) else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            if (freqInfo?.isHot == true) {
                                Text("🔥", fontSize = 7.sp)
                            } else if (freqInfo?.isCold == true) {
                                Text("❄️", fontSize = 7.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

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

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) Brush.radialGradient(listOf(Color(0xFFFFD700), Color(0xFFFF8F00)))
                                else Brush.radialGradient(listOf(Color(0xFF9C27B0), Color(0xFF4A148C)))
                            )
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color(0xFFFF3D00) else Color.White.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .clickable {
                                selectedEuros = if (isSelected) {
                                    selectedEuros - number
                                } else {
                                    if (selectedEuros.size < 2) selectedEuros + number else selectedEuros
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = number.toString().padStart(2, '0'),
                            color = if (isSelected) Color(0xFF111111) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Save Button
            val canSave = selectedMains.size == 5 && selectedEuros.size == 2
            Button(
                onClick = {
                    if (canSave) {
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
                    }
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().height(48.dp),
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
