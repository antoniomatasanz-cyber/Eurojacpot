package com.example.eurojacpot.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_bets")
data class SavedBetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val mainNumbers: String,
    val euroNumbers: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "draws")
data class DrawEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val drawDate: Long,
    val mainNumbers: String,
    val euroNumbers: String,
    val source: String = "ONCE"
)
