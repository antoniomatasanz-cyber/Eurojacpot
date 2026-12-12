package com.example.eurojacpot.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SavedBetEntity::class, DrawEntity::class], version = 11, exportSchema = false)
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
                    .fallbackToDestructiveMigration()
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
            // Clean start: No fake mock draws are prepopulated.
        }
    }
}
