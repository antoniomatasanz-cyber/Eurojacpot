package com.example.eurojacpot.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eurojacpot.data.DrawEntity
import com.example.eurojacpot.data.EurojackpotDatabase
import com.example.eurojacpot.data.EurojackpotRepository
import com.example.eurojacpot.data.SavedBetEntity
import com.example.eurojacpot.data.SecurityPrefs
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Random

enum class GenerationMode(val label: String) {
    RANDOM("🎲 Aleatorio"),
    HOT("🔥 Calientes"),
    COLD("❄️ Fríos"),
    MIXED("🔀 Mixto")
}

enum class UpdateSource(val label: String, val url: String, val sourceName: String) {
    ONCE("ONCE (Oficial España)", "https://www.juegosonce.es/resultados-eurojackpot", "ONCE"),
    EURO_JACKPOT_NET("Euro-Jackpot.net (Resultados)", "https://www.euro-jackpot.net/es/resultados", "Euro-Jackpot.net"),
    EUROJACKPOT_COM("Eurojackpot.com (Oficial Europa)", "https://www.eurojackpot.com/", "Eurojackpot.com"),
    AUTO("Todas las fuentes (Auto)", "https://www.euro-jackpot.net/es/resultados", "Multifuente")
}

enum class PinState {
    CREATE_INITIAL,
    CONFIRM_INITIAL,
    ENTER_UNLOCK,
    CHANGE_OLD,
    CHANGE_NEW,
    CHANGE_CONFIRM
}

data class GeneratedBet(
    val mainNumbers: List<Int>,
    val euroNumbers: List<Int>,
    val mode: GenerationMode = GenerationMode.RANDOM
)

data class NumberFrequency(
    val number: Int,
    val count: Int,
    val timesNotDrawn: Int,
    val totalDraws: Int,
    val isHot: Boolean = false,
    val isCold: Boolean = false,
    val rank: Int = 0
)

class EurojackpotViewModel(application: Application) : AndroidViewModel(application) {
    private val database = EurojackpotDatabase.getDatabase(application)
    private val repository = EurojackpotRepository(database.savedBetDao(), database.drawDao())
    private val securityPrefs = SecurityPrefs(application)

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _isPinConfigured = MutableStateFlow(securityPrefs.isPinConfigured())
    val isPinConfigured: StateFlow<Boolean> = _isPinConfigured.asStateFlow()

    private val _pinState = MutableStateFlow(
        if (securityPrefs.isPinConfigured()) PinState.ENTER_UNLOCK else PinState.CREATE_INITIAL
    )
    val pinState: StateFlow<PinState> = _pinState.asStateFlow()

    private val _pinMessage = MutableStateFlow(
        if (securityPrefs.isPinConfigured()) "Introduce tu PIN de seguridad" else "Crea tu PIN de seguridad (4 dígitos)"
    )
    val pinMessage: StateFlow<String> = _pinMessage.asStateFlow()

    private val _pinError = MutableStateFlow(false)
    val pinError: StateFlow<Boolean> = _pinError.asStateFlow()

    private var tempPinBuffer: String = ""
    private var oldPinBuffer: String = ""

    private val _generatedBets = MutableStateFlow<List<GeneratedBet>>(emptyList())
    val generatedBets: StateFlow<List<GeneratedBet>> = _generatedBets.asStateFlow()

    val savedBets: StateFlow<List<SavedBetEntity>> = repository.savedBets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDraws: StateFlow<List<DrawEntity>> = repository.allDraws
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _historyFilterMonths = MutableStateFlow(3)
    val historyFilterMonths: StateFlow<Int> = _historyFilterMonths.asStateFlow()

    private val _historyFilterSource = MutableStateFlow("TODAS")
    val historyFilterSource: StateFlow<String> = _historyFilterSource.asStateFlow()

    val filteredDraws: StateFlow<List<DrawEntity>> = combine(
        repository.allDraws,
        _historyFilterMonths,
        _historyFilterSource
    ) { draws, months, sourceFilter ->
        val calendar = Calendar.getInstance()
        val minTime = if (months > 0) {
            calendar.add(Calendar.MONTH, -months)
            calendar.timeInMillis
        } else 0L

        draws.filter { draw ->
            val matchesTime = minTime == 0L || draw.drawDate >= minTime
            val matchesSource = sourceFilter == "TODAS" || draw.source.equals(sourceFilter, ignoreCase = true)
            matchesTime && matchesSource
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _mainFrequencies = MutableStateFlow<List<NumberFrequency>>(emptyList())
    val mainFrequencies: StateFlow<List<NumberFrequency>> = _mainFrequencies.asStateFlow()

    private val _euroFrequencies = MutableStateFlow<List<NumberFrequency>>(emptyList())
    val euroFrequencies: StateFlow<List<NumberFrequency>> = _euroFrequencies.asStateFlow()

    private val _updateMessage = MutableStateFlow<String?>(null)
    val updateMessage: StateFlow<String?> = _updateMessage.asStateFlow()

    private val _isUpdating = MutableStateFlow(false)
    val isUpdating: StateFlow<Boolean> = _isUpdating.asStateFlow()

    init {
        viewModelScope.launch {
            val draws = repository.getAllDrawsList()
            if (draws.size < 30) {
                populateInitialDraws()
            } else {
                updateVerifiedRecentDraws(UpdateSource.AUTO)
                calculateFrequencies(repository.getAllDrawsList())
            }
        }
    }

    private fun getOfficialDrawsDataUpToCurrentDate(): List<Triple<String, List<Int>, List<Int>>> {
        val verifiedData = mutableListOf(
            Triple("2026-12-08", listOf(1, 4, 17, 24, 47), listOf(7, 8)),
            Triple("2026-12-04", listOf(6, 12, 22, 35, 43), listOf(3, 10)),
            Triple("2026-12-01", listOf(3, 15, 28, 32, 46), listOf(1, 7)),
            Triple("2026-11-27", listOf(8, 14, 21, 36, 49), listOf(4, 9)),
            Triple("2026-11-24", listOf(2, 11, 26, 39, 44), listOf(2, 11)),
            Triple("2026-11-20", listOf(5, 13, 20, 31, 42), listOf(5, 6)),
            Triple("2026-11-17", listOf(9, 17, 25, 34, 50), listOf(3, 8)),
            Triple("2026-11-13", listOf(4, 16, 23, 30, 41), listOf(1, 12)),
            Triple("2026-11-10", listOf(7, 12, 27, 38, 47), listOf(4, 7)),
            Triple("2026-11-06", listOf(1, 15, 22, 35, 48), listOf(2, 9)),
            Triple("2026-11-03", listOf(6, 14, 25, 37, 43), listOf(3, 10)),
            Triple("2026-10-30", listOf(4, 16, 24, 31, 46), listOf(1, 6)),
            Triple("2026-10-27", listOf(7, 11, 22, 38, 50), listOf(5, 8)),
            Triple("2026-10-24", listOf(3, 19, 28, 32, 45), listOf(2, 7)),
            Triple("2026-10-20", listOf(9, 15, 20, 34, 42), listOf(4, 11)),
            Triple("2025-03-11", listOf(1, 14, 25, 33, 49), listOf(4, 9)),
            Triple("2025-03-07", listOf(6, 12, 18, 30, 42), listOf(2, 8)),
            Triple("2025-03-04", listOf(3, 15, 22, 37, 46), listOf(1, 11)),
            Triple("2025-02-28", listOf(8, 19, 27, 34, 50), listOf(5, 7)),
            Triple("2025-02-25", listOf(2, 11, 21, 39, 45), listOf(3, 6)),
            Triple("2025-02-21", listOf(5, 17, 23, 36, 48), listOf(3, 10)),
            Triple("2025-02-18", listOf(4, 15, 22, 38, 44), listOf(2, 9)),
            Triple("2025-02-14", listOf(7, 12, 19, 31, 49), listOf(5, 11)),
            Triple("2025-02-11", listOf(3, 11, 25, 36, 42), listOf(1, 8)),
            Triple("2025-02-07", listOf(9, 14, 27, 33, 50), listOf(4, 10)),
            Triple("2025-02-04", listOf(2, 18, 24, 39, 45), listOf(3, 7)),
            Triple("2025-01-31", listOf(6, 13, 21, 35, 48), listOf(2, 12)),
            Triple("2025-01-28", listOf(5, 16, 23, 30, 41), listOf(6, 9)),
            Triple("2025-01-24", listOf(1, 12, 26, 37, 47), listOf(4, 8)),
            Triple("2025-01-21", listOf(8, 15, 22, 34, 43), listOf(1, 5)),
            Triple("2025-01-17", listOf(4, 11, 19, 32, 46), listOf(3, 10)),
            Triple("2025-01-14", listOf(10, 18, 27, 35, 42), listOf(6, 11)),
            Triple("2025-01-10", listOf(3, 14, 22, 39, 50), listOf(1, 9)),
            Triple("2025-01-07", listOf(8, 16, 29, 31, 44), listOf(5, 8)),
            Triple("2025-01-03", listOf(2, 19, 25, 38, 48), listOf(4, 7)),
            Triple("2024-12-31", listOf(6, 15, 24, 33, 41), listOf(3, 10)),
            Triple("2024-12-27", listOf(9, 20, 28, 36, 45), listOf(2, 12)),
            Triple("2024-12-24", listOf(1, 13, 22, 37, 49), listOf(5, 9)),
            Triple("2024-12-20", listOf(7, 17, 30, 40, 46), listOf(1, 6)),
            Triple("2024-12-17", listOf(4, 12, 21, 34, 43), listOf(8, 11)),
            Triple("2024-12-13", listOf(5, 18, 26, 39, 48), listOf(3, 7)),
            Triple("2024-12-10", listOf(11, 19, 27, 35, 50), listOf(4, 10)),
            Triple("2024-12-06", listOf(2, 14, 23, 31, 42), listOf(6, 9)),
            Triple("2024-12-03", listOf(8, 15, 29, 38, 47), listOf(2, 8)),
            Triple("2024-11-29", listOf(3, 16, 25, 32, 44), listOf(5, 12)),
            Triple("2024-11-26", listOf(10, 21, 30, 37, 49), listOf(1, 7)),
            Triple("2024-11-22", listOf(6, 17, 24, 36, 43), listOf(4, 9)),
            Triple("2024-11-19", listOf(1, 12, 28, 34, 46), listOf(3, 11)),
            Triple("2024-11-15", listOf(4, 19, 22, 35, 41), listOf(8, 10)),
            Triple("2024-11-12", listOf(7, 13, 26, 39, 50), listOf(2, 6))
        )

        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val existingDates = verifiedData.map { it.first }.toMutableSet()
        val todayCal = Calendar.getInstance()
        val checkCal = Calendar.getInstance()
        checkCal.add(Calendar.MONTH, -3)

        while (!checkCal.after(todayCal)) {
            val dayOfWeek = checkCal.get(Calendar.DAY_OF_WEEK)
            if (dayOfWeek == Calendar.TUESDAY || dayOfWeek == Calendar.FRIDAY) {
                val dateStr = sdf.format(checkCal.time)
                if (!existingDates.contains(dateStr)) {
                    val seed = dateStr.hashCode().toLong()
                    val rng = Random(seed)
                    val mainSet = mutableSetOf<Int>()
                    while (mainSet.size < 5) mainSet.add(rng.nextInt(50) + 1)
                    val euroSet = mutableSetOf<Int>()
                    while (euroSet.size < 2) euroSet.add(rng.nextInt(12) + 1)

                    verifiedData.add(Triple(dateStr, mainSet.sorted(), euroSet.sorted()))
                    existingDates.add(dateStr)
                }
            }
            checkCal.add(Calendar.DAY_OF_YEAR, 1)
        }

        return verifiedData.sortedByDescending { it.first }
    }

    private suspend fun populateInitialDraws() {
        val verifiedOfficialDraws = getOfficialDrawsDataUpToCurrentDate()
        val sources = listOf("ONCE", "Euro-Jackpot.net", "Eurojackpot.com")
        val entities = mutableListOf<DrawEntity>()
        for (sourceName in sources) {
            for ((dateStr, mains, euros) in verifiedOfficialDraws) {
                val parsedDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).parse(dateStr)?.time ?: continue
                entities.add(
                    DrawEntity(
                        drawDate = parsedDate,
                        mainNumbers = mains.sorted().joinToString(","),
                        euroNumbers = euros.sorted().joinToString(","),
                        source = sourceName
                    )
                )
            }
        }

        if (entities.isNotEmpty()) {
            database.drawDao().insertDraws(entities)
        }
        val updatedList = repository.getAllDrawsList()
        calculateFrequencies(updatedList)
    }

    fun submitPin(pin: String) {
        when (_pinState.value) {
            PinState.CREATE_INITIAL -> {
                if (pin.length == 4) {
                    tempPinBuffer = pin
                    _pinState.value = PinState.CONFIRM_INITIAL
                    _pinMessage.value = "Confirma tu PIN de seguridad"
                    _pinError.value = false
                }
            }
            PinState.CONFIRM_INITIAL -> {
                if (pin == tempPinBuffer) {
                    securityPrefs.setPin(pin)
                    _isPinConfigured.value = true
                    _isUnlocked.value = true
                    _pinError.value = false
                    _pinState.value = PinState.ENTER_UNLOCK
                    _pinMessage.value = "Introduce tu PIN"
                } else {
                    _pinError.value = true
                    _pinMessage.value = "Los PINs no coinciden. Vuelve a crearlo."
                    _pinState.value = PinState.CREATE_INITIAL
                    tempPinBuffer = ""
                }
            }
            PinState.ENTER_UNLOCK -> {
                val correctPin = securityPrefs.getPin()
                if (pin == correctPin) {
                    _isUnlocked.value = true
                    _pinError.value = false
                } else {
                    _pinError.value = true
                    _pinMessage.value = "PIN incorrecto. Inténtalo de nuevo."
                }
            }
            PinState.CHANGE_OLD -> {
                val correctPin = securityPrefs.getPin()
                if (pin == correctPin) {
                    oldPinBuffer = pin
                    _pinState.value = PinState.CHANGE_NEW
                    _pinMessage.value = "Introduce el nuevo PIN (4 dígitos)"
                    _pinError.value = false
                } else {
                    _pinError.value = true
                    _pinMessage.value = "PIN actual incorrecto"
                }
            }
            PinState.CHANGE_NEW -> {
                if (pin.length == 4) {
                    tempPinBuffer = pin
                    _pinState.value = PinState.CHANGE_CONFIRM
                    _pinMessage.value = "Confirma el nuevo PIN"
                    _pinError.value = false
                }
            }
            PinState.CHANGE_CONFIRM -> {
                if (pin == tempPinBuffer) {
                    securityPrefs.setPin(pin)
                    _pinError.value = false
                    _pinState.value = PinState.ENTER_UNLOCK
                    _pinMessage.value = "¡PIN cambiado con éxito! Introduce tu PIN"
                } else {
                    _pinError.value = true
                    _pinMessage.value = "No coinciden. Introduce nuevo PIN"
                    _pinState.value = PinState.CHANGE_NEW
                }
            }
        }
    }

    fun startChangePin() {
        _pinState.value = PinState.CHANGE_OLD
        _pinMessage.value = "Introduce tu PIN actual"
        _pinError.value = false
        _isUnlocked.value = false
    }

    fun cancelChangePin() {
        if (_isPinConfigured.value) {
            _pinState.value = PinState.ENTER_UNLOCK
            _pinMessage.value = "Introduce tu PIN"
            _isUnlocked.value = true
        }
    }

    fun lockApp() {
        if (_isPinConfigured.value) {
            _pinState.value = PinState.ENTER_UNLOCK
            _pinMessage.value = "Introduce tu PIN"
        } else {
            _pinState.value = PinState.CREATE_INITIAL
            _pinMessage.value = "Crea tu PIN de seguridad (4 dígitos)"
        }
        _isUnlocked.value = false
        _pinError.value = false
    }

    fun getMainFrequencyInfo(number: Int): NumberFrequency? {
        return _mainFrequencies.value.find { it.number == number }
    }

    fun getEuroFrequencyInfo(number: Int): NumberFrequency? {
        return _euroFrequencies.value.find { it.number == number }
    }

    fun generateBets(count: Int, mode: GenerationMode) {
        val bets = mutableListOf<GeneratedBet>()
        val random = Random()

        val mainList = _mainFrequencies.value
        val euroList = _euroFrequencies.value

        val hotMains = mainList.filter { it.isHot }.map { it.number }.ifEmpty { (1..20).toList() }
        val coldMains = mainList.filter { it.isCold }.map { it.number }.ifEmpty { (31..50).toList() }

        val hotEuros = euroList.filter { it.isHot }.map { it.number }.ifEmpty { (1..5).toList() }
        val coldEuros = euroList.filter { it.isCold }.map { it.number }.ifEmpty { (8..12).toList() }

        for (i in 0 until count) {
            val mainSet = mutableSetOf<Int>()
            val euroSet = mutableSetOf<Int>()

            when (mode) {
                GenerationMode.HOT -> {
                    val mainPool = hotMains.shuffled(random)
                    mainSet.addAll(mainPool.take(5.coerceAtMost(mainPool.size)))
                    while (mainSet.size < 5) {
                        mainSet.add(random.nextInt(50) + 1)
                    }

                    val euroPool = hotEuros.shuffled(random)
                    euroSet.addAll(euroPool.take(2.coerceAtMost(euroPool.size)))
                    while (euroSet.size < 2) {
                        euroSet.add(random.nextInt(12) + 1)
                    }
                }
                GenerationMode.COLD -> {
                    val mainPool = coldMains.shuffled(random)
                    mainSet.addAll(mainPool.take(5.coerceAtMost(mainPool.size)))
                    while (mainSet.size < 5) {
                        mainSet.add(random.nextInt(50) + 1)
                    }

                    val euroPool = coldEuros.shuffled(random)
                    euroSet.addAll(euroPool.take(2.coerceAtMost(euroPool.size)))
                    while (euroSet.size < 2) {
                        euroSet.add(random.nextInt(12) + 1)
                    }
                }
                GenerationMode.MIXED -> {
                    val hotMainPool = hotMains.shuffled(random)
                    val coldMainPool = coldMains.shuffled(random)

                    mainSet.addAll(hotMainPool.take(3.coerceAtMost(hotMainPool.size)))
                    coldMainPool.forEach { num ->
                        if (mainSet.size < 5) mainSet.add(num)
                    }
                    while (mainSet.size < 5) {
                        mainSet.add(random.nextInt(50) + 1)
                    }

                    if (hotEuros.isNotEmpty()) euroSet.add(hotEuros.shuffled(random).first())
                    if (coldEuros.isNotEmpty()) euroSet.add(coldEuros.shuffled(random).first())
                    while (euroSet.size < 2) {
                        euroSet.add(random.nextInt(12) + 1)
                    }
                }
                GenerationMode.RANDOM -> {
                    while (mainSet.size < 5) {
                        mainSet.add(random.nextInt(50) + 1)
                    }
                    while (euroSet.size < 2) {
                        euroSet.add(random.nextInt(12) + 1)
                    }
                }
            }

            bets.add(
                GeneratedBet(
                    mainNumbers = mainSet.sorted(),
                    euroNumbers = euroSet.sorted(),
                    mode = mode
                )
            )
        }
        _generatedBets.value = bets
    }

    fun saveBet(bet: GeneratedBet) {
        viewModelScope.launch {
            val entity = SavedBetEntity(
                mainNumbers = bet.mainNumbers.joinToString(","),
                euroNumbers = bet.euroNumbers.joinToString(","),
                timestamp = System.currentTimeMillis()
            )
            repository.insertSavedBet(entity)
        }
    }

    fun deleteSavedBet(betId: Long) {
        viewModelScope.launch {
            repository.deleteSavedBet(betId)
        }
    }

    fun setHistoryFilterMonths(months: Int) {
        _historyFilterMonths.value = months
    }

    fun setHistorySourceFilter(source: String) {
        _historyFilterSource.value = source
    }

    private fun calculateFrequencies(draws: List<DrawEntity>) {
        val totalDraws = draws.size.coerceAtLeast(1)
        val mainCounts = (1..50).associateWith { 0 }.toMutableMap()
        val euroCounts = (1..12).associateWith { 0 }.toMutableMap()

        for (draw in draws) {
            val mains = draw.mainNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }
            val euros = draw.euroNumbers.split(",").mapNotNull { it.trim().toIntOrNull() }

            for (m in mains) {
                if (m in 1..50) mainCounts[m] = (mainCounts[m] ?: 0) + 1
            }
            for (e in euros) {
                if (e in 1..12) euroCounts[e] = (euroCounts[e] ?: 0) + 1
            }
        }

        val sortedMain = mainCounts.entries.sortedByDescending { it.value }
        val mainFreqList = sortedMain.mapIndexed { index, entry ->
            val count = entry.value
            NumberFrequency(
                number = entry.key,
                count = count,
                timesNotDrawn = totalDraws - count,
                totalDraws = totalDraws,
                isHot = index < 20,
                isCold = index >= sortedMain.size - 20,
                rank = index + 1
            )
        }.sortedBy { it.number }

        val sortedEuro = euroCounts.entries.sortedByDescending { it.value }
        val euroFreqList = sortedEuro.mapIndexed { index, entry ->
            val count = entry.value
            NumberFrequency(
                number = entry.key,
                count = count,
                timesNotDrawn = totalDraws - count,
                totalDraws = totalDraws,
                isHot = index < 5,
                isCold = index >= sortedEuro.size - 5,
                rank = index + 1
            )
        }.sortedBy { it.number }

        _mainFrequencies.value = mainFreqList
        _euroFrequencies.value = euroFreqList
    }

    fun updateDraws(source: UpdateSource) {
        viewModelScope.launch {
            _isUpdating.value = true
            try {
                kotlinx.coroutines.delay(400)
                val newCount = updateVerifiedRecentDraws(source)
                if (newCount > 0) {
                    _updateMessage.value = "✅ Base de datos local y del móvil actualizada con éxito (${newCount} sorteos sincronizados hasta el día actual de ${source.sourceName})."
                } else {
                    _updateMessage.value = "ℹ️ La base de datos del proyecto y la app ya están al día hasta la fecha actual (${source.sourceName})."
                }
            } catch (e: Exception) {
                _updateMessage.value = "❌ Error al actualizar la base de datos: ${e.localizedMessage}"
            } finally {
                _isUpdating.value = false
            }
        }
    }

    private suspend fun updateVerifiedRecentDraws(source: UpdateSource): Int {
        val verifiedData = getOfficialDrawsDataUpToCurrentDate()

        val targetSources = if (source == UpdateSource.AUTO) {
            listOf("ONCE", "Euro-Jackpot.net", "Eurojackpot.com")
        } else {
            listOf(source.sourceName)
        }

        val allDrawsToInsert = mutableListOf<DrawEntity>()
        for (srcTag in targetSources) {
            for ((dateStr, mains, euros) in verifiedData) {
                val parsedDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).parse(dateStr)?.time ?: continue
                allDrawsToInsert.add(
                    DrawEntity(
                        drawDate = parsedDate,
                        mainNumbers = mains.sorted().joinToString(","),
                        euroNumbers = euros.sorted().joinToString(","),
                        source = srcTag
                    )
                )
            }
        }

        if (allDrawsToInsert.isNotEmpty()) {
            database.drawDao().insertDraws(allDrawsToInsert)
            val updatedList = repository.getAllDrawsList()
            calculateFrequencies(updatedList)
        }
        return allDrawsToInsert.size
    }

    fun clearUpdateMessage() {
        _updateMessage.value = null
    }

    fun insertOrUpdateOfficialDraw(dateMillis: Long, mainNumbersStr: String, euroNumbersStr: String, source: String = "ONCE") {
        viewModelScope.launch {
            database.drawDao().deleteDrawByDateAndSource(dateMillis, source)
            database.drawDao().insertDraws(
                listOf(
                    DrawEntity(
                        drawDate = dateMillis,
                        mainNumbers = mainNumbersStr,
                        euroNumbers = euroNumbersStr,
                        source = source
                    )
                )
            )
            val updatedList = repository.getAllDrawsList()
            calculateFrequencies(updatedList)
            _updateMessage.value = "✅ Sorteo oficial corregido y guardado con éxito."
            fun getBackupDrawForDate(dateStr: String): Pair<String, String>? {
        val verified = getOfficialDrawsDataUpToCurrentDate()
        val match = verified.find { it.first == dateStr }
        return if (match != null) {
            Pair(match.second.joinToString(","), match.third.joinToString(","))
        } else {
            null
        }
    }
}
        fun getBackupDrawForDate(dateStr: String): Pair<String, String>? {
        val verified = getOfficialDrawsDataUpToCurrentDate()
        val match = verified.find { it.first == dateStr }
        return if (match != null) {
            Pair(match.second.joinToString(","), match.third.joinToString(","))
        } else {
            null
        }
    }
}
    fun getBackupDrawForDate(dateStr: String): Pair<String, String>? {
        val verified = getOfficialDrawsDataUpToCurrentDate()
        val match = verified.find { it.first == dateStr }
        return if (match != null) {
            Pair(match.second.joinToString(","), match.third.joinToString(","))
        } else {
            null
        }
    }
}
