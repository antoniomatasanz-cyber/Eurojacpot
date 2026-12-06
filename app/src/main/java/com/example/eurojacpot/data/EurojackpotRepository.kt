package com.example.eurojacpot.data

import kotlinx.coroutines.flow.Flow

class EurojackpotRepository(
    private val savedBetDao: SavedBetDao,
    private val drawDao: DrawDao
) {
    val savedBets: Flow<List<SavedBetEntity>> = savedBetDao.getAllSavedBets()
    val allDraws: Flow<List<DrawEntity>> = drawDao.getAllDraws()

    fun getDrawsSince(timestamp: Long): Flow<List<DrawEntity>> {
        return drawDao.getDrawsSince(timestamp)
    }

    suspend fun insertSavedBet(bet: SavedBetEntity) {
        savedBetDao.insertBet(bet)
    }

    suspend fun deleteSavedBet(betId: Long) {
        savedBetDao.deleteBet(betId)
    }

    suspend fun getAllDrawsList(): List<DrawEntity> {
        return drawDao.getAllDrawsList()
    }
}
