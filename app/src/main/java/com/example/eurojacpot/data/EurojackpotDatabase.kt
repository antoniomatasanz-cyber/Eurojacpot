package com.example.eurojacpot.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Random

@Database(entities = [SavedBetEntity::class, DrawEntity::class], version = 1, exportSchema = false)
abstract class EurojackpotDatabase : RoomDatabase() {
    abstract fun savedBetDao(): SavedBetDao
    abstract fun drawDao(): DrawDao

    companion object {
        @Volatile
        private var INSTANCE: EurojackpotDatabase? = null

        fun getDatabase(context: Context): EurojackpotDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EurojackpotDatabase::class.java,
                    "eurojackpot_database"
                )
                    .addCallback(EurojackpotDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class EurojackpotDatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateInitialDraws(database.drawDao())
                }
            }
        }
    }
}

suspend fun populateInitialDraws(drawDao: DrawDao) {
    if (drawDao.getDrawCount() > 0) return

    val draws = mutableListOf<DrawEntity>()
    val calendar = Calendar.getInstance()
    val random = Random(42)

    for (i in 0 until 55) {
        calendar.add(Calendar.DAY_OF_YEAR, -4)
        val drawDate = calendar.timeInMillis

        val mainSet = mutableSetOf<Int>()
        while (mainSet.size < 5) {
            mainSet.add(random.nextInt(50) + 1)
        }
        val mainStr = mainSet.sorted().joinToString(",")

        val euroSet = mutableSetOf<Int>()
        while (euroSet.size < 2) {
            euroSet.add(random.nextInt(12) + 1)
        }
        val euroStr = euroSet.sorted().joinToString(",")

        draws.add(DrawEntity(drawDate = drawDate, mainNumbers = mainStr, euroNumbers = euroStr))
    }
    drawDao.insertDraws(draws)
}
