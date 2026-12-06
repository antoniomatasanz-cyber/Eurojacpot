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

    @Query("SELECT COUNT(*) FROM draws")
    suspend fun getDrawCount(): Int
}
