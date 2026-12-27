package com.example.eurojacpot.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eurojacpot.ui.components.NumberBall
import com.example.eurojacpot.ui.viewmodel.EurojackpotViewModel
import com.example.eurojacpot.ui.viewmodel.UpdateSource
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: EurojackpotViewModel) {
    val filteredDraws by viewModel.filteredDraws.collectAsState()
    val filterMonths by viewModel.historyFilterMonths.collectAsState()
    val mainFrequencies by viewModel.mainFrequencies.collectAsState()
    val euroFrequencies by viewModel.euroFrequencies.collectAsState()
    val mainFrequencyByNumber = remember(mainFrequencies) { mainFrequencies.associateBy { it.number } }
    val euroFrequencyByNumber = remember(euroFrequencies) { euroFrequencies.associateBy { it.number } }
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val context = LocalContext.current

    val updateMessage by viewModel.updateMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(updateMessage) {
        updateMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUpdateMessage()
        }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var inputDate by remember { mutableStateOf("2026-12-08") }
    var inputMains by remember { mutableStateOf("") }
    var inputEuros by remember { mutableStateOf("") }

    val backupDraw = remember(inputDate) { viewModel.getBackupDrawForDate(inputDate.trim()) }

    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Registrar / Corregir Sorteo ONCE") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "💡 Introduce la fecha para comprobar y mostrar el resultado oficial ratificado (puedes verificarlo con el botón de la web de la ONCE).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )

                    OutlinedTextField(
                        value = inputDate,
                        onValueChange = { inputDate = it },
                        label = { Text("Fecha (AAAA-MM-DD)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (backupDraw != null) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "✅ Resultado oficial ratificado (ONCE):",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Principales: ${backupDraw.first} | Soles: ${backupDraw.second}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(
                                        onClick = {
                                            inputMains = backupDraw.first
                                            inputEuros = backupDraw.second
                                        },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("📥 Rellenar", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }

                                    TextButton(
                                        onClick = { openUrl("https://www.juegosonce.es/resultados-eurojackpot") },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("🌐 Comprobar Web ONCE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = inputMains,
                        onValueChange = { inputMains = it },
                        label = { Text("Números principales (ej: 1,4,17,24,47)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = inputEuros,
                        onValueChange = { inputEuros = it },
                        label = { Text("Soles / Estrellas (ej: 7,8)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    try {
                        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(inputDate)
                        if (parsed != null && inputMains.isNotBlank() && inputEuros.isNotBlank()) {
                            viewModel.insertOrUpdateOfficialDraw(parsed.time, inputMains, inputEuros, "ONCE")
                            showAddDialog = false
                        }
                    } catch (_: Exception) {}
                }) {
                    Text("Guardar Sorteo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Historial Oficial • ${filteredDraws.size} Sorteos", style = MaterialTheme.typography.titleMedium) },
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Main Update Database Action Button
            Button(
                onClick = { viewModel.updateDraws(UpdateSource.AUTO) },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = "🔄 Actualizar Base de Datos de Sorteos Oficiales",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Time Filter Row (3 Meses, 6 Meses)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filtro:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)

                FilterChip(
                    selected = filterMonths == 3,
                    onClick = { viewModel.setHistoryFilterMonths(3) },
                    label = { Text("3 Meses", style = MaterialTheme.typography.labelSmall) }
                )
                FilterChip(
                    selected = filterMonths == 6,
                    onClick = { viewModel.setHistoryFilterMonths(6) },
                    label = { Text("6 Meses", style = MaterialTheme.typography.labelSmall) }
                )
            }

            // Button link to ONCE results
            Button(
                onClick = { openUrl("https://www.juegosonce.es/resultados-eurojackpot") },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text(
                    text = "🌐 Ver Resultados Oficiales en Web ONCE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Legend for Hot/Cold balls
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(12.dp).background(MaterialTheme.colorScheme.error, CircleShape))
                        Text("🔥 Caliente", style = MaterialTheme.typography.labelSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(12.dp).background(MaterialTheme.colorScheme.tertiary, CircleShape))
                        Text("❄️ Frío", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (filteredDraws.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay sorteos registrados en el filtro seleccionado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(
                        items = filteredDraws,
                        key = { it.id },
                        contentType = { "official_draw" }
                    ) { draw ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Sorteo ONCE • ${dateFormatter.format(Date(draw.drawDate))}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )

                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "ONCE",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                val mains = remember(draw.mainNumbers) {
                                    draw.mainNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }
                                }
                                val euros = remember(draw.euroNumbers) {
                                    draw.euroNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Principales",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.width(68.dp),
                                        maxLines = 1
                                    )
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        mains.forEach { num ->
                                            val info = mainFrequencyByNumber[num]
                                            NumberBall(
                                                number = num,
                                                isEuro = false,
                                                size = 28.dp,
                                                isHot = info?.isHot == true,
                                                isCold = info?.isCold == true,
                                                frequency = info?.count,
                                                compactFrequency = info != null
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Estrellas",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.width(68.dp),
                                        maxLines = 1
                                    )
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        euros.forEach { num ->
                                            val info = euroFrequencyByNumber[num]
                                            NumberBall(
                                                number = num,
                                                isEuro = true,
                                                size = 28.dp,
                                                isHot = info?.isHot == true,
                                                isCold = info?.isCold == true,
                                                frequency = info?.count,
                                                compactFrequency = info != null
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
}
