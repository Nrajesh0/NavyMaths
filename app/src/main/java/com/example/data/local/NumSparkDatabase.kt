package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        SessionHistoryEntity::class,
        QuestProgressEntity::class,
        UnlockedRewardEntity::class,
        ClaimedChestEntity::class,
        DailyMissionEntity::class,
        OperationStatEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class NumSparkDatabase : RoomDatabase() {
    abstract fun numSparkDao(): NumSparkDao

    companion object {
        @Volatile
        private var INSTANCE: NumSparkDatabase? = null

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN musicEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN musicVolume REAL NOT NULL DEFAULT 0.55")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN sfxVolume REAL NOT NULL DEFAULT 0.85")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN mascotVoicesEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN musicStyleId TEXT NOT NULL DEFAULT 'auto'")
            }
        }

        fun getInstance(context: Context): NumSparkDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NumSparkDatabase::class.java,
                    "numspark_offline.db"
                )
                    .addMigrations(MIGRATION_7_8)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
