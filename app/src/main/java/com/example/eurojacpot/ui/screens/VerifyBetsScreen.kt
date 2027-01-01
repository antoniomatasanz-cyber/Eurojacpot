package com.example.eurojacpot.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.eurojacpot.data.PrizeChecker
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

    val prizeKeys = remember(savedBets, parsedDraws) {
        savedBets.flatMap { bet ->
            val mains = bet.mainNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
            val euros = bet.euroNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
            parsedDraws.filter { it.first >= bet.timestamp }.mapNotNull { draw ->
                val mainMatches = mains.intersect(draw.second).size
                val euroMatches = euros.intersect(draw.third).size
                if (PrizeChecker.isPrizeCombination(mainMatches, euroMatches)) {
                    "${bet.id}:${bet.timestamp}:${draw.first}"
                } else {
                    null
                }
            }
        }
    }

    val context = LocalContext.current
    val pendingPrizeKeys = remember { mutableStateOf<List<String>>(emptyList()) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val keys = pendingPrizeKeys.value
        if (granted && keys.isNotEmpty()) {
            showPrizeNotification(context, keys.size)
            markPrizeNotificationsShown(context, keys)
        }
        pendingPrizeKeys.value = emptyList()
    }

    LaunchedEffect(prizeKeys) {
        if (prizeKeys.isEmpty()) return@LaunchedEffect

        val newKeys = prizeKeys.filterNot { isPrizeNotificationShown(context, it) }
        if (newKeys.isEmpty()) return@LaunchedEffect

        pendingPrizeKeys.value = newKeys
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            showPrizeNotification(context, newKeys.size)
            markPrizeNotificationsShown(context, newKeys)
            pendingPrizeKeys.value = emptyList()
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
                    text = "Solo comparamos cada apuesta con los sorteos celebrados desde que la " +
                        "guardaste. 5 principales + 2 soles es el premio mayor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp)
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

    // Only draws held since the bet was saved count towards verification
    val futureDraws = remember(bet, parsedDraws) {
        parsedDraws.filter { it.first >= bet.timestamp }
    }

    val hasPrize = remember(bet, futureDraws) {
        futureDraws.any { draw ->
            PrizeChecker.isPrizeCombination(
                mains.intersect(draw.second).size,
                euros.intersect(draw.third).size
            )
        }
    }

    val best = remember(bet, futureDraws) {
        var bestScore = -1
        var m = 0
        var e = 0
        var date: Long? = null
        futureDraws.forEach { (drawDate, drawMains, drawEuros) ->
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
        contentSpacing = Arrangement.spacedBy(4.dp),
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
                    color = if (hasPrize) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = if (jackpot) "JACKPOT" else if (hasPrize) "PREMIO" else if (bestDate == null) "Pendiente" else "$bestMain/5 + $bestEuro/2",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        color = if (hasPrize) MaterialTheme.colorScheme.onPrimary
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
                NumberBall(number = num, isEuro = false, size = 26.dp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            euros.forEach { num ->
                NumberBall(number = num, isEuro = true, size = 26.dp)
            }
        }

        if (hasPrize) {
            Text(
                text = if (jackpot) "¡TU APUESTA COINCIDE CON EL PREMIO MAYOR!" else "TU APUESTA TIENE PREMIO",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Text(
            text = if (bestDate != null) {
                "Mejor: $bestMain principales + $bestEuro soles · ${dateFormat.format(Date(bestDate))}"
            } else {
                "Aún no hay sorteos desde que guardaste esta apuesta"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
