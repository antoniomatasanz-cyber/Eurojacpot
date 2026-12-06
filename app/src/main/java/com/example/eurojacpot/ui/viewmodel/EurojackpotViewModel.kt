package com.example.eurojacpot.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eurojacpot.data.DrawEntity
import com.example.eurojacpot.data.EurojackpotDatabase
import com.example.eurojacpot.data.EurojackpotRepository
import com.example.eurojacpot.data.SavedBetEntity
import com.example.eurojacpot.data.SecurityPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Random

data class GeneratedBet(
    val mainNumbers: List<Int>,
    val euroNumbers: List<Int>
)

data class NumberFrequency(
    val number: Int,
    val count: Int,
    val isHot: Boolean = false,
    val isCold: Boolean = false
)

class EurojackpotViewModel(application: Application) : AndroidViewModel(application) {
    private val database = EurojackpotDatabase.getDatabase(application)
    private val repository = EurojackpotRepository(database.savedBetDao(), database.drawDao())
    private val securityPrefs = SecurityPrefs(application)

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _pinError = MutableStateFlow(false)
    val pinError: StateFlow<Boolean> = _pinError.asStateFlow()

    private val _generatedBets = MutableStateFlow<List<GeneratedBet>>(emptyList())
    val generatedBets: StateFlow<List<GeneratedBet>> = _generatedBets.asStateFlow()

    val savedBets: StateFlow<List<SavedBetEntity>> = repository.savedBets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDraws: StateFlow<List<DrawEntity>> = repository.allDraws
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _historyFilterMonths = MutableStateFlow(3)
    val historyFilterMonths: StateFlow<Int> = _historyFilterMonths.asStateFlow()

    private val _mainFrequencies = MutableStateFlow<List<NumberFrequency>>(emptyList())
    val mainFrequencies: StateFlow<List<NumberFrequency>> = _mainFrequencies.asStateFlow()

    private val _euroFrequencies = MutableStateFlow<List<NumberFrequency>>(emptyList())
    val euroFrequencies: StateFlow<List<NumberFrequency>> = _euroFrequencies.asStateFlow()

    init {
        viewModelScope.launch {
            val draws = repository.getAllDrawsList()
            calculateFrequencies(draws)
        }
    }

    fun verifyPin(inputPin: String): Boolean {
        val correctPin = securityPrefs.getPin()
        if (inputPin == correctPin) {
            _isUnlocked.value = true
            _pinError.value = false
            return true
        } else {
            _pinError.value = true
            return false
        }
    }

    fun setCustomPin(newPin: String) {
        securityPrefs.setPin(newPin)
    }

    fun lockApp() {
        _isUnlocked.value = false
    }

    fun generateBets(count: Int) {
        val bets = mutableListOf<GeneratedBet>()
        val random = Random()
        for (i in 0 until count) {
            val mainSet = mutableSetOf<Int>()
            while (mainSet.size < 5) {
                mainSet.add(random.nextInt(50) + 1)
            }
            val euroSet = mutableSetOf<Int>()
            while (euroSet.size < 2) {
                euroSet.add(random.nextInt(12) + 1)
            }
            bets.add(GeneratedBet(mainSet.sorted(), euroSet.sorted()))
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

    fun setHistoryFilter(months: Int) {
        _historyFilterMonths.value = months
    }

    private fun calculateFrequencies(draws: List<DrawEntity>) {
        val mainCounts = MutableMap(50) { it + 1 to 0 }
        val euroCounts = MutableMap(12) { it + 1 to 0 }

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
            NumberFrequency(
                number = entry.key,
                count = entry.value,
                isHot = index < 10,
                isCold = index >= sortedMain.size - 10
            )
        }.sortedBy { it.number }

        val sortedEuro = euroCounts.entries.sortedByDescending { it.value }
        val euroFreqList = sortedEuro.mapIndexed { index, entry ->
            NumberFrequency(
                number = entry.key,
                count = entry.value,
                isHot = index < 3,
                isCold = index >= sortedEuro.size - 3
            )
        }.sortedBy { it.number }

        _mainFrequencies.value = mainFreqList
        _euroFrequencies.value = euroFreqList
    }

    fun getFilteredDraws(): Flow<List<DrawEntity>> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, -_historyFilterMonths.value)
        return repository.getDrawsSince(calendar.timeInMillis)
    }
}
