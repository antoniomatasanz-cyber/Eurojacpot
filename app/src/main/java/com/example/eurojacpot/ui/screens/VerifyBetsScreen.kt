package com.example.eurojacpot.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.eurojacpot.data.SavedBetEntity
import com.example.eurojacpot.ui.components.NumberBall
import com.example.eurojacpot.ui.components.TicketCard
import com.example.eurojacpot.ui.viewmodel.EurojackpotViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class BestResult(val main: Int, val euro: Int, val date: Long?)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerifyBetsScreen(viewModel: EurojackpotViewModel) {
    val savedBets by viewModel.savedBets.collectAsState()
    val draws by viewModel.allDraws.collectAsState()

    val parsedDraws = remember(draws) {
        draws.map { draw ->
            Triple(
                draw.drawDate,
                draw.mainNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet(),
                draw.euroNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verificar Apuestas", style = MaterialTheme.typography.titleMedium) },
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = "Comparamos cada apuesta guardada con todos los sorteos y te mostramos " +
                        "sus mejores coincidencias: 5 principales + 2 soles es el premio mayor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }

            if (savedBets.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aún no tienes apuestas guardadas.\nGuárdalas desde el Generador o el Boleto Manual.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (parsedDraws.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay sorteos cargados para verificar.\nActualiza el histórico desde Historial.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(savedBets, key = { it.id }) { bet ->
                        BetVerificationCard(bet, parsedDraws)
                    }
                }
            }
        }
    }
}

@Composable
private fun BetVerificationCard(
    bet: SavedBetEntity,
    parsedDraws: List<Triple<Long, Set<Int>, Set<Int>>>
) {
    val mains = remember(bet) {
        bet.mainNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }
    }
    val euros = remember(bet) {
        bet.euroNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    val best = remember(bet, parsedDraws) {
        var bestScore = -1
        var m = 0
        var e = 0
        var date: Long? = null
        parsedDraws.forEach { (drawDate, drawMains, drawEuros) ->
            val mainMatches = mains.intersect(drawMains).size
            val euroMatches = euros.intersect(drawEuros).size
            val score = mainMatches * 100 + euroMatches
            if (score > bestScore) {
                bestScore = score
                m = mainMatches
                e = euroMatches
                date = drawDate
            }
        }
        BestResult(m, e, date)
    }
    val bestMain = best.main
    val bestEuro = best.euro
    val bestDate = best.date

    val jackpot = bestMain == 5 && bestEuro == 2
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val betDate = remember(bet) { dateFormat.format(Date(bet.timestamp)) }

    TicketCard(
        modifier = Modifier.fillMaxWidth(),
        header = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Apuesta del $betDate",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (jackpot) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = if (jackpot) "JACKPOT" else "$bestMain/5 + $bestEuro/2",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        color = if (jackpot) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            mains.forEach { num ->
                NumberBall(number = num, isEuro = false, size = 30.dp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            euros.forEach { num ->
                NumberBall(number = num, isEuro = true, size = 30.dp)
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (jackpot) {
            Text(
                text = "¡TU APUESTA COINCIDE CON EL PREMIO MAYOR!",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Text(
            text = if (bestDate != null) {
                "Mejor coincidencia: $bestMain principales + $bestEuro soles\n" +
                    "Sorteo del ${dateFormat.format(Date(bestDate))}"
            } else {
                "Sin sorteos disponibles para comparar"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
