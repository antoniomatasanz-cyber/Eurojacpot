package com.example.eurojacpot.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedBetDao {
    @Query("SELECT * FROM saved_bets ORDER BY timestamp DESC")
    fun getAllSavedBets(): Flow<List<SavedBetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBet(bet: SavedBetEntity)

    @Query("DELETE FROM saved_bets WHERE id = :betId")
    suspend fun deleteBet(betId: Long)
}

@Dao
interface DrawDao {
    @Query("SELECT * FROM draws ORDER BY drawDate DESC")
    fun getAllDraws(): Flow<List<DrawEntity>>

    @Query("SELECT * FROM draws WHERE drawDate >= :sinceTimestamp ORDER BY drawDate DESC")
    fun getDrawsSince(sinceTimestamp: Long): Flow<List<DrawEntity>>

    @Query("SELECT * FROM draws ORDER BY drawDate DESC")
    suspend fun getAllDrawsList(): List<DrawEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDraws(draws: List<DrawEntity>)

    @Query("DELETE FROM draws WHERE drawDate = :drawDate AND source = :source")
    suspend fun deleteDrawByDateAndSource(drawDate: Long, source: String)

    @Query("SELECT COUNT(*) FROM draws")
    suspend fun getDrawCount(): Int

    @Query("SELECT MAX(drawDate) FROM draws")
    suspend fun getLatestDrawDate(): Long?

    @Query("DELETE FROM draws")
    suspend fun deleteAllDraws()
}
