package com.example.eurojacpot.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SavedBetEntity::class, DrawEntity::class], version = 12, exportSchema = false)
abstract class EurojackpotDatabase : RoomDatabase() {
    abstract fun savedBetDao(): SavedBetDao
    abstract fun drawDao(): DrawDao

    companion object {
        @Volatile
        private var INSTANCE: EurojackpotDatabase? = null

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Clean old hardcoded/duplicate draws while preserving saved_bets.
                db.execSQL("DELETE FROM draws")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_draws_drawDate_source` ON `draws` (`drawDate`, `source`)"
                )
            }
        }

        fun getDatabase(context: Context): EurojackpotDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EurojackpotDatabase::class.java,
                    "eurojackpot_database"
                )
                    .addMigrations(MIGRATION_11_12)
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
            // Clean start: Populated from assets & live sync in ViewModel.
        }
    }
}
