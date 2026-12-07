package com.example.eurojacpot.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eurojacpot.ui.components.NumberBall
import com.example.eurojacpot.ui.viewmodel.EurojackpotViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: EurojackpotViewModel) {
    val mainFrequencies by viewModel.mainFrequencies.collectAsState()
    val euroFrequencies by viewModel.euroFrequencies.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var viewMode by remember { mutableIntStateOf(0) } // 0: Top Calientes/Fríos, 1: Todos

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Estadísticas y Frecuencia", style = MaterialTheme.typography.titleMedium) },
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
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.height(40.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Principales (1-50)", style = MaterialTheme.typography.labelMedium) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Soles (1-12)", style = MaterialTheme.typography.labelMedium) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = viewMode == 0,
                    onClick = { viewMode = 0 },
                    label = { Text(if (selectedTab == 0) "Top 20 Calientes/Fríos" else "Top 5 Calientes/Fríos", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f).height(32.dp)
                )
                FilterChip(
                    selected = viewMode == 1,
                    onClick = { viewMode = 1 },
                    label = { Text("Todos", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f).height(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val currentList = if (selectedTab == 0) mainFrequencies else euroFrequencies

            if (viewMode == 0) {
                // Top Ranking Mode: Top 20 for main, Top 5 for soles - compact grid to avoid scrolling
                val sortedByCount = remember(currentList) { currentList.sortedByDescending { it.count } }
                val topLimit = if (selectedTab == 0) 20 else 5

                val hotTop = sortedByCount.take(topLimit)
                val coldTop = sortedByCount.takeLast(topLimit).reversed()

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        Text(
                            text = "🔥 Top $topLimit Calientes:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    item {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(5),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 190.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(hotTop) { freq ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(4.dp).fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        NumberBall(
                                            number = freq.number,
                                            isEuro = selectedTab == 1,
                                            size = 30.dp,
                                            isHot = true,
                                            frequency = freq.count
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "❄️ Top $topLimit Fríos (Mayor ausencia):",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    item {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(5),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 190.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(coldTop) { freq ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(4.dp).fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        NumberBall(
                                            number = freq.number,
                                            isEuro = selectedTab == 1,
                                            size = 30.dp,
                                            isCold = true,
                                            frequency = freq.count
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // All numbers mode - compact items
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(currentList) { freq ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    NumberBall(
                                        number = freq.number,
                                        isEuro = selectedTab == 1,
                                        size = 32.dp,
                                        isHot = freq.isHot,
                                        isCold = freq.isCold,
                                        frequency = freq.count
                                    )
                                    Column {
                                        Text(
                                            text = if (selectedTab == 0) "Número ${freq.number}" else "Sol ${freq.number}",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        val statusText = if (freq.isHot) "🔥 Caliente" else if (freq.isCold) "❄️ Frío" else "Neutral"
                                        Text(
                                            text = "$statusText • Sin salir: ${freq.timesNotDrawn}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (freq.isHot) MaterialTheme.colorScheme.error else if (freq.isCold) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${freq.count} salidas",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "#${freq.rank}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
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
