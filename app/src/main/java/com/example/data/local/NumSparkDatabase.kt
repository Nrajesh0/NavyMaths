package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
    version = 6,
    exportSchema = false
)
abstract class NumSparkDatabase : RoomDatabase() {
    abstract fun numSparkDao(): NumSparkDao

    companion object {
        @Volatile
        private var INSTANCE: NumSparkDatabase? = null

        fun getInstance(context: Context): NumSparkDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NumSparkDatabase::class.java,
                    "numspark_offline.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
