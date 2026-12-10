package com.example.eurojacpot.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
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
    val filterMonths by viewModel.historyFilterMonths.collectAsState()
    val filterSource by viewModel.historyFilterSource.collectAsState()
    val filteredDraws by viewModel.filteredDraws.collectAsState()
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val updateMessage by viewModel.updateMessage.collectAsState()
    val isUpdating by viewModel.isUpdating.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(updateMessage) {
        updateMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUpdateMessage()
        }
    }

    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Histórico Base de Datos", style = MaterialTheme.typography.titleMedium) },
                actions = {
                    Box {
                        if (isUpdating) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        } else {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Opciones",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("🔄 Sincronizar Todas las Fuentes") },
                                onClick = {
                                    showMenu = false
                                    viewModel.updateDraws(UpdateSource.AUTO)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🔄 Sincronizar desde ONCE") },
                                onClick = {
                                    showMenu = false
                                    viewModel.updateDraws(UpdateSource.ONCE)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🔄 Sincronizar desde Euro-Jackpot.net") },
                                onClick = {
                                    showMenu = false
                                    viewModel.updateDraws(UpdateSource.EURO_JACKPOT_NET)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🔄 Sincronizar desde Eurojackpot.com") },
                                onClick = {
                                    showMenu = false
                                    viewModel.updateDraws(UpdateSource.EUROJACKPOT_COM)
                                }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("🌐 Ver Euro-Jackpot.net (Resultados)") },
                                onClick = {
                                    showMenu = false
                                    openUrl("https://www.euro-jackpot.net/es/resultados")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🌐 Ver Eurojackpot.com (Oficial Europa)") },
                                onClick = {
                                    showMenu = false
                                    openUrl("https://www.eurojackpot.com/")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🌐 Ver Web Oficial ONCE") },
                                onClick = {
                                    showMenu = false
                                    openUrl("https://www.juegosonce.es/resultados-eurojackpot")
                                }
                            )
                        }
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
                    text = "🔄 Actualizar Base de Datos de Sorteos (Móvil y Proyecto)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Quick Trusted Web Sources Link Row
            Text(
                text = "Fuentes Oficiales y de Resultados:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    AssistChip(
                        onClick = { openUrl("https://www.euro-jackpot.net/es/resultados") },
                        label = { Text("🌐 Euro-Jackpot.net", style = MaterialTheme.typography.labelSmall) }
                    )
                }
                item {
                    AssistChip(
                        onClick = { openUrl("https://www.eurojackpot.com/") },
                        label = { Text("🌐 Eurojackpot.com", style = MaterialTheme.typography.labelSmall) }
                    )
                }
                item {
                    AssistChip(
                        onClick = { openUrl("https://www.juegosonce.es/resultados-eurojackpot") },
                        label = { Text("🌐 Oficial ONCE", style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Filter by Source
            Text(
                text = "Filtrar por Fuente:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "TODAS" to "Todas",
                    "ONCE" to "ONCE",
                    "Euro-Jackpot.net" to "Euro-Jackpot.net",
                    "Eurojackpot.com" to "Eurojackpot.com"
                ).forEach { (srcKey, label) ->
                    val isSelected = filterSource == srcKey
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setHistorySourceFilter(srcKey) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Filter by Time Period
            Text(
                text = "Periodo de Tiempo:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterMonths == 3,
                    onClick = { viewModel.setHistoryFilterMonths(3) },
                    label = { Text("Últimos 3 Meses") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = filterMonths == 6,
                    onClick = { viewModel.setHistoryFilterMonths(6) },
                    label = { Text("Últimos 6 Meses") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = filterMonths == 0,
                    onClick = { viewModel.setHistoryFilterMonths(0) },
                    label = { Text("Todo el Histórico") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            if (filteredDraws.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay sorteos registrados para este filtro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredDraws) { draw ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Sorteo: ${dateFormatter.format(Date(draw.drawDate))}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    val (badgeBg, badgeFg) = when (draw.source) {
                                        "ONCE" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                                        "Euro-Jackpot.net" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                                        "Eurojackpot.com" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
                                    }

                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = badgeBg
                                    ) {
                                        Text(
                                            text = draw.source,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            color = badgeFg
                                        )
                                    }
                                }

                                val mains = draw.mainNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }
                                val euros = draw.euroNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }

                                Text(
                                    text = "Números Principales (1-50):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    mains.forEach { num ->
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
                                    euros.forEach { num ->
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
        }
    }
}
